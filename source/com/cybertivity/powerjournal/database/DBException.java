package com.cybertivity.powerjournal.database;

/**
 * Title:        PowerJournal
 * Description:  $Id: DBException.java,v 1.1 2003/04/18 12:27:00 chris Exp $
 * Copyright:    Copyright (c) 2001
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author Administrator
 * @created December 1, 2001
 * @@author <A HREF="mailto:chris.arrowood@@cybertivity.com">Chris Arrowood</A>
 * @@version 1.0
 */

public class DBException extends Exception {

	public DBException() {
		super();
	}


	public DBException(String msg) {
		super(msg);
	}
}
