package com.cybertivity.powerjournal.database;
import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.TreeSet;
import org.hsqldb.jdbcDriver;
import org.hsqldb.util.*;
import com.cybertivity.powerjournal.*;

/**
 * Title:        PowerJournal
 * Description:  $Id$
 * Copyright:    Copyright (c) 2001-2004-2004-2004-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 18, 2001
 * @version 1.0
 */

public class EntryManager extends DBManager {

	public final static String V01_TABLE_NAME = "ENTRIES";
	private static EntryManager instance = null;
	private TreeSet entryIds = null;
	private ConfigManager configManager = null;
	private JournalManager journalManager = null;
	private String tableName = null;
	private boolean suppressPrivateEntries = true;
	private String encryptionPassword = null;


	public EntryManager(String journalName, JournalManager journalManagerArg,  String password, boolean isGuest) throws DBException {
		super(journalManagerArg.url, journalManagerArg.driver, journalManagerArg.user, journalManagerArg.password);
		tableName = journalName;
		journalManager = journalManagerArg;
		createDatabase(journalManager.getDBType(), journalManager.DB_NAME);
		if (!tableExists(tableName)) {
			createEntriesTables();
		}
		suppressPrivateEntries = isGuest;
		encryptionPassword = password;
	}


	public void changeJournal(String journalName) throws DBException {
		tableName = journalName;
		createTableIfMissing();
	}


	public boolean oldDatabaseVersionExists() throws DBException {
		return tableExists(V01_TABLE_NAME);
	}


	public void importFromPreviousVersion(boolean dropOldTable) throws DBException {
		ArrayList entries = getEntriesFromPreviousVersion();
		for (int i = 0; i < entries.size(); i++) {
			Entry entry = (Entry) entries.get(i);
			insertEntryToTable(entry);
		}
		if (dropOldTable) {
			executeSQL("DROP TABLE " + V01_TABLE_NAME);
		}
	}


	public static EntryManager getInstance(String journalName, JournalManager journalManagerArg,  String password, boolean isGuest, boolean forceNew) throws DBException {
		if (forceNew && instance != null) {
			instance = null;
		}
		if (instance == null) {
			instance = new EntryManager(journalName, journalManagerArg,  password, isGuest);
		}
		return instance;
	}


	public static EntryManager getInstance(String journalName, JournalManager journalManagerArg,  String password, boolean isGuest) throws DBException {
		return getInstance(journalName, journalManagerArg, password,isGuest, false);
	}


	public void insertEntryToTable(Entry entry) throws DBException {
		String sql = "insert into " + tableName + " values ( ?, ?, ?, ?, ?)";
		int isPrivate = 1;
		//mysqql does not have bits
		if  (entry.getEntryPrivate()) {
			isPrivate = 1;
		}else{
			isPrivate = 0;
		}
		try {
			conn = getConnection();
			statement = conn.createStatement();
			PreparedStatement p = conn.prepareStatement(sql);
			p.clearParameters();
			p.setNull(1, Types.INTEGER);
			p.setTimestamp(2, entry.getEntryDate());
			p.setInt(3, isPrivate);
			if(isPrivate==1){
				p.setString(5, Base64.encode(EncryptionLib.encrypt(entry.getEntryContents(),encryptionPassword)));
				p.setString(4, Base64.encode(EncryptionLib.encrypt(entry.getEntryDescription(),encryptionPassword)));
			}else{
				p.setString(5, entry.getEntryContents());
				p.setString(4, entry.getEntryDescription());
			}
			p.executeUpdate();
			statement.close();
			cacheEntryIds(true);
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
	}


	private void cacheEntryIds(boolean force) throws DBException {
		if (entryIds == null || force) {
			try {
				entryIds = new TreeSet();
				conn = getConnection();
				statement = conn.createStatement();
				if (suppressPrivateEntries) {
					//public only
					resultSet = statement.executeQuery("select id from " + tableName + " where private='0'");
				}
				else {
					resultSet = statement.executeQuery("select id from " + tableName + " ");
				}
				//resultSet.setFetchSize(1000);//this command started blowing up when I upgraded hSQLdb to 1.7.2.3
				boolean more = resultSet.next();
				while (more) {
					entryIds.add(new Integer(resultSet.getInt("id")));
					more = resultSet.next();
				}
				statement.close();
			} catch (SQLException e) {
				throw new DBException("SQLException: " + e.getMessage());
			}
		}
	}


	private void cacheEntryIds() throws DBException {
		cacheEntryIds(false);
	}


	public ArrayList getEntries() throws DBException {
		ArrayList entries = new ArrayList();
		cacheEntryIds(true);
		Iterator iter = entryIds.iterator();
		while (iter.hasNext()) {
			Integer nextID = (Integer) iter.next();
			Entry entry = getEntryById("" + nextID.intValue());
			entries.add(entry);
		}
		return entries;
	}


	private ArrayList getEntriesFromPreviousVersion() throws DBException {
		ArrayList entries = new ArrayList();
		try {
			entryIds = new TreeSet();
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery("select * from " + V01_TABLE_NAME + " order by date ASC");
			//resultSet.setFetchSize(1000);//this command started blowing up when I upgraded hSQLdb to 1.7.2.3
			boolean more = resultSet.next();
			while (more) {
				entries.add(createEntryFromCurrentRowFromPreviousVersion());
				more = resultSet.next();
			}
			statement.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return entries;
	}


	private Entry getEntryFromQuery(String query) throws DBException {
		Entry returnEntry = null;
		try {
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery(query);
			//resultSet.setFetchSize(1);//this command started blowing up when I upgraded hSQLdb to 1.7.2.3
			boolean more = resultSet.next();
			if (more) {
				returnEntry = createEntryFromCurrentRow();
			}
			statement.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return returnEntry;
	}


	public Entry moveToFirstEntry() throws DBException {
		cacheEntryIds();
		if (!entryIds.isEmpty()) {
			Integer first = (Integer) entryIds.first();
			return getEntryFromQuery("select * from " + tableName
					 + " where id = '" + first.intValue() + "' ");
		} else {
			return null;
		}
	}


	public Entry moveToLastEntry() throws DBException {
		cacheEntryIds();
		if (!entryIds.isEmpty()) {
			Integer last = (Integer) entryIds.last();
			return getEntryFromQuery("select * from " + tableName
					 + " where id = '" + last.intValue() + "' ");
		} else {
			return null;
		}
	}


	public Entry moveToNextEntry(String currentEntryID) throws DBException {
		cacheEntryIds();
		Integer next = null;
		boolean found = false;
		if (!entryIds.isEmpty()) {
			try {
				if (currentEntryID == SingleEntryView.NEW_ENTRY_NUMBER_LABEL) {
					return moveToLastEntry();
				}
				Iterator iter = entryIds.iterator();
				while (iter.hasNext() && !found) {
					Integer test = (Integer) iter.next();
					if (test.intValue() == Integer.parseInt(currentEntryID)) {
						next = (Integer) iter.next();
						found = true;
					}
				}
			} catch (NumberFormatException e) {
				//do nothing; handled by boolean "found"
			} catch (NoSuchElementException e) {
				//do nothing; handled by boolean "found"
			}
		}
		if (found) {
			return getEntryFromQuery("select * from " + tableName
					 + " where id = '" + next.intValue() + "'  ");
		} else {
			return moveToLastEntry();
		}
	}


	public void deleteEntry(String currentEntryID) throws DBException {
		cacheEntryIds();
		if (currentEntryID != tableName) {
			executeSQL("delete from " + tableName + " where id = '" + currentEntryID + "'");
		}
		cacheEntryIds(true);
	}


	public Entry getEntryById(String currentEntryID) throws DBException {
		if (currentEntryID==null || currentEntryID.length()<1) {
			return null;
		}
		Entry entry = getEntryFromQuery("select * from " + tableName
				 + " where id = '" + currentEntryID + "'  ");
		if (entry!=null && !entry.getEntryPrivate()) {
			//not private
			return entry;
		}
		else if (entry!=null && entry.getEntryPrivate() && !suppressPrivateEntries) {
			//is private but this is the owner not a guest
			return entry;
		}
		else {
			//either null or a private entry requested by a guest
			return null;
		}

	}


	public Entry moveToPreviousEntry(String currentEntryID) throws DBException {
		cacheEntryIds();
		boolean found = false;
		Integer prev = null;
		if (!entryIds.isEmpty()) {
			try {
				if (currentEntryID == SingleEntryView.NEW_ENTRY_NUMBER_LABEL) {
					return moveToLastEntry();
				}
				Iterator iter = entryIds.iterator();
				while (iter.hasNext() && !found) {
					Integer test = (Integer) iter.next();
					if (test.intValue() == Integer.parseInt(currentEntryID)) {
						found = true;
					} else {
						prev = test;
					}
				}
			} catch (NumberFormatException e) {
				//do nothing; handled by boolean "found"
			} catch (NoSuchElementException e) {
				//do nothing; handled by boolean "found"
			} catch (NullPointerException e) {
				//do nothing; handled by boolean "found"
			}
		}
		if (found && (prev != null)) {
			return getEntryFromQuery("select * from " + tableName
					 + " where id = '" + prev.intValue() + "' ");
		} else {
			return moveToFirstEntry();
		}
	}


	public void updateCurrentEntry(Entry entry, int idNumber) throws DBException {
		int isPrivate = 1;
		String privateSQLString = null;
		//mysqql does not have bits
		if  (entry.getEntryPrivate()) {
			isPrivate = 1;
			privateSQLString = "private = '1' ";
		}else{
			isPrivate = 0;
			privateSQLString = "private = '0' ";
		}

		String sql = "update " + tableName + " set "
				 + "description = ?, "
				 + "contents = ?, "
				 + "date = ?, "
				 + privateSQLString
				 + "WHERE id =  ? ";
		try {
			conn = getConnection();
			statement = conn.createStatement();
			PreparedStatement p = conn.prepareStatement(sql);
			p.clearParameters();
			if (isPrivate==1) {
				p.setString(2, Base64.encode(EncryptionLib.encrypt(entry.getEntryContents(),encryptionPassword)));
				p.setString(1, Base64.encode(EncryptionLib.encrypt(entry.getEntryDescription(),encryptionPassword)));
			}
			else {
				p.setString(2, entry.getEntryContents());
				p.setString(1,entry.getEntryDescription());
			}
			p.setTimestamp(3, entry.getEntryDate());
			p.setInt(4, (new Integer(idNumber)).intValue());
			p.executeUpdate();
			statement.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
	}


	private Entry createEntryFromCurrentRow() throws DBException {
		Entry returnEntry = new Entry("", "");
		try {
			boolean isPrivate = true;
			if (resultSet.getInt("private")==0) {
				isPrivate = false;
			}
			returnEntry.setEntryDate(resultSet.getTimestamp("date"));
			returnEntry.setEntryNumber(resultSet.getInt("id"));
			returnEntry.setEntryPrivate(isPrivate);
			if (isPrivate) {
				returnEntry.setEntryContents(EncryptionLib.decrypt(Base64.decode(resultSet.getString("contents")),encryptionPassword));
				returnEntry.setEntryDescription(EncryptionLib.decrypt(Base64.decode(resultSet.getString("description")),encryptionPassword));
			}
			else {
				returnEntry.setEntryContents(resultSet.getString("contents"));
				returnEntry.setEntryDescription(resultSet.getString("description"));
			}
			returnEntry.setJournalName(tableName);
			returnEntry.setEntryPositionMemo(getPosition(resultSet.getInt("id")) + " of " + entryIds.size());
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return returnEntry;
	}
	private Entry createEntryFromCurrentRowFromPreviousVersion() throws DBException {
		Entry returnEntry = new Entry("", "");
		try {
			returnEntry.setEntryDate(resultSet.getTimestamp("date"));
			returnEntry.setEntryDescription(resultSet.getString("description"));
			returnEntry.setEntryNumber(resultSet.getInt("id"));
			returnEntry.setEntryPrivate(resultSet.getBoolean("private"));
			returnEntry.setEntryContents(resultSet.getString("contents"));
			returnEntry.setJournalName(tableName);
			returnEntry.setEntryPositionMemo(getPosition(resultSet.getInt("id")) + " of " + entryIds.size());
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return returnEntry;
	}

	private int getPosition(int id) throws DBException {
		cacheEntryIds();
		int count = 0;
		if (!entryIds.isEmpty()) {
			try {
				Iterator iter = entryIds.iterator();
				while (iter.hasNext()) {
					Integer test = (Integer) iter.next();
					count++;
					if (test.intValue() == id) {
						return count;
					}
				}
			} catch (NumberFormatException e) {
				return 0;
			} catch (NoSuchElementException e) {
				return 0;
			} catch (NullPointerException e) {
				return 0;
			}
		} else {
			return 0;
		}
		return count;
	}


	public void createEntriesTables() throws DBException {
		if (journalManager.getDBType().equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
			executeSQL("CREATE TABLE " + tableName + " (id INT NOT NULL IDENTITY, date DATETIME NOT NULL, private INT NOT NULL, description LONGVARCHAR, contents LONGVARCHAR)");
		} else if (journalManager.getDBType().equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
			executeSQL("CREATE TABLE  " + tableName + " (id INT UNSIGNED NOT NULL AUTO_INCREMENT, date DATETIME NOT NULL, private TINYINT NOT NULL, description TEXT, contents TEXT, PRIMARY KEY(id), UNIQUE(id), INDEX(id)) ");
		}
	}


	public int getEntryCount() throws DBException {
		return getRowCount(tableName);
	}


	private void createTableIfMissing() throws DBException {
		if (!tableExists(tableName)) {
			createEntriesTables();
		}
	}


	public void prepareDatabase() throws DBException {
		createTableIfMissing();
		if (getEntryCount() == 0) {
			createExampleEntry();
		}
	}

	public void setHidePrivateEntries(boolean isGuest){
		suppressPrivateEntries = isGuest;
	}


	private void createExampleEntry() throws DBException {
		String desc = "Welcome To " + MainController.APP_NAME + "!";
		String contents = ""
				 + "Thank you for trying " + MainController.APP_NAME + " and supporting open "
				 + "source software.\n\nThis sample entry contains tips to help "
				 + "you get started quickly.  It is safe to delete this entry.\n\n"
				 + "In " + MainController.APP_NAME + ", your entries are automagically saved for you "
				 + "anytime you leave the entry you are currently viewing.  There "
				 + "is no need need for the user to manually save their work since "
				 + "it is all done for you.\n\nYou move between the entries in your "
				 + "journal by using one of the buttons at the bottom labeled \"<<\", "
				 + "\"<\", \">\", or \">>\".  They mean \"First\", \"Previous\", "
				 + "\"Next\" and \"Last\" respectively.  This also where you find "
				 + "the buttons used to create a new entry and to delete the entry "
				 + "that is currently being displayed.\n\nEnjoy!";
		Entry entry = new Entry(desc, contents);
		insertEntryToTable(entry);
	}
}
