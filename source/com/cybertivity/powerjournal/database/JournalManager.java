package com.cybertivity.powerjournal.database;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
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
 * @created November 30, 2001
 * @version 1.0
 */

public class JournalManager extends DBManager {

	/**
	 */
	public final static String TABLE_NAME = "JOURNALS";
	/**
	 */
	public final static String DB_NAME = "pj_data";
	private static JournalManager instance = null;
	/**
	 */
	private String dbType = null;


	public JournalManager(String dbTypeArg, String urlArg, String driverArg, String userArg, String passwordArg) throws DBException {
		super(urlArg, driverArg, userArg, passwordArg);
		dbType = dbTypeArg;
		createDatabase(dbType, DB_NAME);
		if (!tableExists(TABLE_NAME)) {
			createTable();
		}
	}


	public static JournalManager getInstance(String dbTypeArg, String urlArg, String driverArg, String userArg, String passwordArg, boolean forceNew) throws DBException {
		if (forceNew && instance != null) {
			instance = null;
		}
		if (instance == null) {
			instance = new JournalManager(dbTypeArg, urlArg, driverArg, userArg, passwordArg);
		}
		return instance;
	}


	public static JournalManager getInstance(String dbTypeArg, String urlArg, String driverArg, String userArg, String passwordArg) throws DBException {
		return getInstance(dbTypeArg, urlArg, driverArg, userArg, passwordArg, false);
	}


	public String getDBType(){
		return dbType;
	}

	public HashMap exportAllJournalEntries(EntryManager entryManager) throws DBException {
		HashMap journals = new HashMap();
		ArrayList journalNames = getAllJournalNames();
		Iterator iter = journalNames.iterator();
		while (iter.hasNext()) {
			String journalName = (String) iter.next();
			if (journalName != null) {
				entryManager.changeJournal(journalName);
				journals.put(journalName, entryManager.getEntries());
			}
		}
		return journals;
	}


	public HashMap exportAllJournalsConfig() throws DBException {
		HashMap journals = new HashMap();
		ArrayList journalNames = getAllJournalNames();
		Iterator iter = journalNames.iterator();
		while (iter.hasNext()) {
			String journalName = (String) iter.next();
			journals.put(journalName, getJournalHashedPassword(journalName));
		}
		return journals;
	}


	public boolean journalExists(String journalName) throws DBException {
		if (tableExists(journalName)) {
			return true;
		} else {
			return false;
		}
	}


	public boolean journalConfigExists(String journalName) throws DBException {
		boolean found = false;
		ArrayList journals = getAllJournalNames();
		for (int i = 0; i < journals.size(); i++) {
			String thisJournalName = (String) journals.get(i);
			if (thisJournalName.equalsIgnoreCase(journalName)) {
				found = true;
				break;
			}
		}
		return found;
	}


	public static boolean isValidJournalName(String name) {
		boolean isvalid = true;
		//only Aa-Zz and space
		if (!UtilLib.isAlphaNumeric(name, true)) {
			isvalid = false;
		}
		//must begin with a letter
		String test = name.substring(0, 1);
		if (!UtilLib.isAlpha(test, false)) {
			isvalid = false;
		}
		if (name.length()<3) {
			isvalid = false;
		}

		return isvalid;
	}


	public void createJournals(HashMap config) throws DBException {
		Set keys = config.keySet();
		Iterator iter = keys.iterator();
		while (iter.hasNext()) {
			String journalName = (String) iter.next();
			String journalHashedPassword = (String) config.get(journalName);
			//prevent dupes
			if (!journalConfigExists(journalName)) {
				createJournal(journalName, journalHashedPassword);
			}
		}
	}


	public static String makeUrl(String dbAddress, String dbPort, String dbType, String powerJournalDir, boolean specifyDatabase) {
		String url = "";
		if (dbType.equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
			url = "jdbc:hsqldb:" + powerJournalDir + "/";
		} else if (dbType.equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
			url = "jdbc:mysql://" + dbAddress + ":" + dbPort + "/";
		}
		if (specifyDatabase) {
			url += DB_NAME;
		}
		return url;
	}


	public static String makeUrl(String dbAddress, String dbPort, String dbType, String powerJournalDir) {
		return makeUrl(dbAddress, dbPort, dbType, powerJournalDir, true);
	}


	public String getUrl() {
		return url;
	}


	public ArrayList getAllJournalNames() throws DBException {
		String query = "SELECT journal FROM " + TABLE_NAME + "  ";
		ArrayList journals = new ArrayList();
		try {
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery(query);
			while (resultSet.next()) {
				journals.add(resultSet.getString("journal"));
			}
			statement.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return journals;
	}


	public void deleteJournal(String journalName) throws DBException {
		String query = "DELETE FROM " + TABLE_NAME + " WHERE journal = '" + journalName + "' ";
		executeSQL(query);
		query = "DROP TABLE " + journalName + " ";
		executeSQL(query);
	}


	public int getJournalCount() {
		try {
			ArrayList journals = getAllJournalNames();
			return journals.size();
		} catch (DBException ex) {
			return 0;
		}
	}


	public Integer createJournal(String journalName, String passwordArg ) throws DBException {
		Integer ID = null;
		journalName = journalName.trim();
		journalName = journalName.replace(' ', '_');
		//mysqql does not have bits
		try {
			passwordArg = PasswordLib.hashPassword(passwordArg.toLowerCase());
			conn = getConnection();
			String sql = "insert into " + TABLE_NAME + " values ( ?, ?, ?);";
			PreparedStatement p = conn.prepareStatement(sql);
			p.clearParameters();
			p.setNull(1, Types.INTEGER);
			p.setString(2, journalName);
			p.setString(3, passwordArg);
			p.executeUpdate();
			statement.close();
			//get new journal id
			ID = getJournalID(journalName);
		} catch (SQLException ex) {
			throw new DBException(ex.getMessage());
		} catch (java.security.NoSuchAlgorithmException ex) {
			throw new DBException(ex.getMessage());
		}
		return ID;
	}


	private Integer getJournalID(String journalName) throws DBException {
		Integer ID = null;
		try {
			String query = "SELECT id FROM " + TABLE_NAME + "  where journal = '" + journalName + "'";
			ArrayList journals = new ArrayList();
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery(query);
			//resultSet.setFetchSize(1);//this command started blowing up when I upgraded hSQLdb to 1.7.2.3
			resultSet.next();
			String idString = resultSet.getString("id");
			try {
				ID = new Integer(Integer.parseInt(idString));
			} catch (Exception ex) {
				//already handled by returning null
			}

			statement.close();
		} catch (SQLException ex) {
			throw new DBException(ex.getMessage());
		}
		return ID;
	}

	public void changePassword(String journalName, String plainTextPassword) throws DBException {
		try {
			String hashedPassword = PasswordLib.hashPassword(plainTextPassword.toLowerCase());
			String query = "UPDATE " + TABLE_NAME + " SET password = '" + hashedPassword + "' where journal = '" + journalName + "'";
			executeSQL(query);
		} catch (java.security.NoSuchAlgorithmException ex) {
			throw new DBException(ex.getMessage());
		}
	}


	private String getJournalHashedPassword(String journalName) throws DBException {
		String passwordString = null;
		try {
			String query = "SELECT password FROM " + TABLE_NAME + "  where journal = '" + journalName + "'";
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery(query);
			//resultSet.setFetchSize(1);//this command started blowing up when I upgraded hSQLdb to 1.7.2.3
			resultSet.next();
			passwordString = resultSet.getString("password");
			statement.close();
		} catch (SQLException ex) {
			throw new DBException(ex.getMessage());
		}
		return passwordString;
	}


	private void createTable() throws DBException {
		if (dbType.equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
			executeSQL("CREATE TABLE " + TABLE_NAME + " (id INT NOT NULL IDENTITY, journal LONGVARCHAR, password LONGVARCHAR) ");
		} else if (dbType.equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
			executeSQL("CREATE TABLE  " + TABLE_NAME + " (id INT UNSIGNED NOT NULL AUTO_INCREMENT, journal TEXT, password TEXT, PRIMARY KEY(id), UNIQUE(id), INDEX(id)) ");
		}
	}


	public String getHashedPassword(String journalName) throws DBException {
		String hashedPassword = null;
		try {
			String query = "SELECT password FROM " + TABLE_NAME + "  where journal = '" + journalName + "'";
			ArrayList journals = new ArrayList();
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery(query);
			//resultSet.setFetchSize(1);//this command started blowing up when I upgraded hSQLdb to 1.7.2.3
			resultSet.next();
			hashedPassword = resultSet.getString("password");
			statement.close();
		} catch (SQLException ex) {
			throw new DBException(ex.getMessage());
		}
		return hashedPassword;
	}


	public int getEntryCount() throws DBException {
		return getRowCount(TABLE_NAME);
	}

}
