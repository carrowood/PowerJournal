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
 * @@created November 18, 2001
 * @@version 1.0
 */

public class DBManager {

	/**
	 */
	protected ResultSet resultSet = null;
	/**
	 */
	protected String url = null;
	/**
	 */
	protected String driver = null;
	/**
	 */
	protected String user = null;
	/**
	 */
	protected String password = null;
	/**
	 */
	protected Statement statement = null;
	/**
	 */
	protected Connection conn = null;


	public DBManager(String urlArg, String driverArg, String userArg, String passwordArg) throws DBException {
		url = urlArg;
		driver = driverArg;
		user = userArg;
		password = passwordArg;
		try {
			Class.forName(driver);
		} catch (ClassNotFoundException e) {
			throw new DBException("ClassNotFoundException: " + e.getMessage());
		}
	}


	public static String getDriverString(String dbType) {
		String driver = "";
		if (dbType.equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
			driver = "org.hsqldb.jdbcDriver";
		} else if (dbType.equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
			driver = "org.gjt.mm.mysql.Driver";
		} else {
			throw new UnsupportedOperationException();
		}
		return driver;
	}


	protected Connection getConnection(boolean forceNew) throws SQLException {
		if (conn == null || forceNew || conn.isClosed()) {
			conn = DriverManager.getConnection(url, user, password);
		}
		return conn;
	}


	protected Connection getConnection() throws SQLException {
		return getConnection(false);
	}


	public void executeSQL(String sql) throws DBException {
		try {
			conn = getConnection();
			statement = conn.createStatement();
			statement.execute(sql);
			statement.close();
			conn.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
	}


	public void createDatabase(String dbType, String dbName) throws DBException {
		try {
			conn = getConnection(true);
			statement = conn.createStatement();
			if (dbType.equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
				statement.execute("CREATE DATABASE IF NOT EXISTS " + dbName);
				if (url.endsWith("/")) {
					url = url + dbName;
				}
			}
			statement.close();
			conn.close();
		} catch (SQLException e) {
			throw new DBException(e.getMessage());
		}
	}

	
	public void shutDownDatabase(String dbType) {
		if(dbType==null){
			return;
		}
		try {
			conn = getConnection(true);
			statement = conn.createStatement();
			if (dbType.equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
				statement.execute("SHUTDOWN COMPACT");
			}
			statement.close();
			conn.close();
		} catch (SQLException e) {
			//ignore; we are shutting down anyway
		}
	}	


	public boolean tableExists(String tableName) throws DBException {
		boolean returnValue = true;
		try {
			conn = getConnection();
			statement = conn.createStatement();
			statement.execute("select * from " + tableName + ";");
			statement.close();
			conn.close();
		} catch (SQLException e) {
			returnValue = false;
		}
		return returnValue;
	}


	public int getRowCount(String table) throws DBException {
		int returnValue = 0;
		try {
			conn = getConnection();
			statement = conn.createStatement();
			resultSet = statement.executeQuery("select count(*) as cnt from " + table);
			if (resultSet.next()) {
				returnValue = resultSet.getInt(1);
			}
			statement.close();
			conn.close();
		} catch (SQLException e) {
			throw new DBException("SQLException: " + e.getMessage());
		}
		return returnValue;
	}
}

