package com.cybertivity.powerjournal.database;
import java.io.*;
import java.sql.*;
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
 * @author Administrator
 * @created December 1, 2001
 * @@author <A HREF="mailto:chris.arrowood@@cybertivity.com">Chris Arrowood</A>
 * @@created November 24, 2001
 * @@version 1.0
 */

public class ConfigManager extends DBManager {

	public final static String TABLE_NAME = "CONFIG";
	private static ConfigManager instance = null;
	private TreeSet entryIds = null;
	private final static String configDBDefaultDir = System.getProperty("user.home") + "/.PowerJournal";
	public final static String KEY_DB_VERSION = "Database Version";
	public final static String VALUE_DB_VERSION_HSQL = "hSQL";
	public final static String VALUE_DB_VERSION_MYSQL = "MySQL";
	public final static String KEY_DB_TYPE = "Entry Database Type";
	public final static String KEY_DB_PASSWORD = "Database Password";
	public final static String KEY_DB_USERNAME = "Database Username";
	public final static String KEY_DB_ADDRESS = "Database Address";
	public final static String KEY_DB_PORT = "Database Port";
	public final static String KEY_SKIN_PREFERENCE = "Skin Preference";
	public final static String KEY_USE_SKINS = "Use Skins";

	private final String[] defaultParameterNames = {
			KEY_DB_VERSION,	    //0
			KEY_DB_TYPE,	    //1
			KEY_DB_USERNAME,	//2
			KEY_DB_PASSWORD,	//3
			KEY_DB_ADDRESS,	    //4
			KEY_DB_PORT,	    //5
			KEY_SKIN_PREFERENCE,//6
			KEY_USE_SKINS       //7
	};

	private final String[] defaultParameterValues = {
			MainController.APP_VERSION,	        //0
			DatabaseOptionsView.HSQL_OPTION,	//1
			"root",	                            //2
			"secret",	                        //3
			"127.0.0.1",	                    //4
			"3306",	                            //5
			"skins/aquathemepack.zip",	        //6
			"1"                                 //7
	};


	public ConfigManager() throws DBException {
		super("jdbc:hsqldb:" + configDBDefaultDir + "/pj_config", "org.hsqldb.jdbcDriver", "sa", "");
		if (!tableExists(TABLE_NAME)) {
			createTable();
		}
		verifyDefaultValues();
	}


	public static ConfigManager getInstance() throws DBException {
		if (instance == null) {
			instance = new ConfigManager();
		}
		return instance;
	}


	public String getParameter(String parameterKey) throws DBException {
		return getParameterFromQuery("select * from " + TABLE_NAME
				 + " where key = '" + parameterKey + "'; ");
	}


	public void setParameter(String parameterKey, String parameterValue) throws DBException {
		String sql = "update " + TABLE_NAME + " set "
				 + "value = '" + parameterValue + "' "
				 + "WHERE key =  '" + parameterKey + "' ";
		executeSQL(sql);
	}


	private String getParameterFromQuery(String query) throws DBException {
		String returnString = null;
		try {
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery(query);
			//resultSet.setFetchSize(1);  //this command started blowing up when I upgraded hSQLdb to 1.7.2.3
			boolean more = resultSet.next();
			if (more) {
				returnString = resultSet.getString("value");
			}
			statement.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return returnString;
	}


	private void createTable() throws DBException {
		executeSQL("CREATE TABLE " + TABLE_NAME + " (id INT NOT NULL IDENTITY, key LONGVARCHAR, value LONGVARCHAR) ");
	}


	public int getEntryCount() throws DBException {
		return getRowCount(TABLE_NAME);
	}

	private void verifyDefaultValues() throws DBException {
		try {
			for (int i = 0; i < defaultParameterNames.length; i++) {
				if (getParameter(defaultParameterNames[i])==null) {
					insertParameter(defaultParameterNames[i], defaultParameterValues[i]);
				}
			}
		} catch (SQLException ex) {
			throw new DBException(ex.getMessage());
		}
	}

	private void insertParameter(String name, String value)throws SQLException {
		conn = getConnection();
		String sql = "insert into " + TABLE_NAME + " values ( ?, ?, ?); CALL IDENTITY()";
		PreparedStatement p = conn.prepareStatement(sql);
		p.clearParameters();
		p.setNull(1, Types.INTEGER);
		p.setString(2, name);
		p.setString(3, value);
		p.executeUpdate();
		statement.close();
	}
}
