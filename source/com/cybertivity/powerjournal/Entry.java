package com.cybertivity.powerjournal;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Title:        PowerJournal
 * Description:  $Id: Entry.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 18, 2001
 * @version 1.0
 */

public class Entry {

	private Timestamp entryDate = null;
	private int entryNumber = 0;
	private String entryDescription = null;
	private String entryContents = null;
	private boolean isNull = true;
	private boolean entryPrivate = false;
	private String entryPositionMemo = "";
	private String journalName = "";
	public final static String DATE_FORMAT = "MM-dd-yyyy h:mm:ss a";


	public Entry(String entryDescriptionArg, String entryContentsArg) {
		long now = new Date().getTime();
		entryDate = new Timestamp(now);
		entryDescription = entryDescriptionArg;
		entryContents = entryContentsArg;
		isNull = false;
	}


	public Timestamp getEntryDate() {
		return entryDate;
	}


	public String getEntryDateAsString() {
		SimpleDateFormat df = new SimpleDateFormat(DATE_FORMAT);
		return df.format(new Date(entryDate.getTime()));
	}


	public void setEntryDate(Timestamp _entryDate) {
		entryDate = _entryDate;
		isNull = false;
	}


	public int getEntryNumber() {
		return entryNumber;
	}


	public void setEntryNumber(int _entryNumber) {
		entryNumber = _entryNumber;
		isNull = false;
	}


	public String getEntryDescription() {
		return fixNull(entryDescription);
	}


	public void setEntryDescription(String _entryDescription) {
		entryDescription = _entryDescription;
		isNull = false;
	}


	public String getEntryContents() {
		return fixNull(entryContents);
	}


	public void setEntryContents(String _entryContents) {
		entryContents = _entryContents;
		isNull = false;
	}


	public boolean getIsNull() {
		return isNull;
	}


	public boolean getEntryPrivate() {
		return entryPrivate;
	}


	public void setEntryPrivate(boolean _entryPrivate) {
		entryPrivate = _entryPrivate;
		isNull = false;
	}


	private String fixNull(String arg) {
		if (arg == null) {
			return "";
		} else {
			return arg;
		}
	}
	public String getEntryPositionMemo() {
		return entryPositionMemo;
	}
	public void setEntryPositionMemo(String _entryPositionMemo) {
		entryPositionMemo = _entryPositionMemo;
	}
	public String getJournalName() {
		return journalName;
	}
	public void setJournalName(String _journalName) {
		journalName = _journalName;
	}
}
