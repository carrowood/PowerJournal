package com.cybertivity.powerjournal;
import java.awt.Container;
import java.io.File;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import com.cybertivity.powerjournal.database.*;
import com.cybertivity.powerjournal.framework.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: SingleEntryController.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 9, 2001
 * @version 1.0
 */

public class SingleEntryController extends EntryController {

	private SingleEntryView view = null;
	private Container content = null;
	private boolean isGuest = true;
	private EntryManager entryManager = null;


	public SingleEntryController(Container contentArg, SingleEntryView singleEntryView, boolean isGuestArg) {
		content = contentArg;
		isGuest = isGuestArg;
		view = singleEntryView;
		singleEntryView.addObserver(this);
	}


	public void handleModelEvent(ModelEvent event) {

	}


	public void handleViewEvent(ViewEvent event) {
		Object initiator = event.getInitiator();
		String action = event.getField();
		try {
			if (initiator instanceof SingleEntryView) {
				handleSingleEntryView(event);
			} else {
				throw new java.lang.UnsupportedOperationException("Error: MainController recieved an action that has not been implemented. ACTION:" + action);
			}
		} catch (Exception ex) {
			new ExceptionDialog(ex);
		}
	}


	private void handleSingleEntryView(ViewEvent event) {
		String action = event.getField();
		Object arg = event.getValue();
		if (action.equals(SingleEntryView.EVENT_FIRST)) {
			if (saveCurrentEntry()) {
				moveToFirstEntry();
			}
		} else if (action.equals(SingleEntryView.EVENT_PREVIOUS)) {
			if (saveCurrentEntry()) {
				moveToPreviousEntry();
			}
		} else if (action.equals(SingleEntryView.EVENT_NEXT)) {
			if (saveCurrentEntry()) {
				moveToNextEntry();
			}
		} else if (action.equals(SingleEntryView.EVENT_LAST)) {
			if (saveCurrentEntry()) {
				moveToLastEntry();
			}
		} else if (action.equals(SingleEntryView.EVENT_NEW)) {
			if (saveCurrentEntry()) {
				newEntry();
			}
		} else if (action.equals(SingleEntryView.EVENT_RELOAD)) {
			reloadEntry();
		} else if (action.equals(SingleEntryView.EVENT_DELETE)) {
			deleteEntry();
		} else if (action.equals(SingleEntryView.EVENT_VIEW_ALL)) {
			fireEvent(SingleEntryView.EVENT_VIEW_ALL,"");
		} else {
			throw new java.lang.UnsupportedOperationException("Error: MainController recieved an action that has not been implemented. ACTION:" + action);
		}
	}


	protected void setEntryManager(EntryManager entryManagerArg) {
		entryManager = entryManagerArg;
	}


	protected void setGuestMode(boolean guestMode) {
		isGuest = guestMode;
	}


	protected void moveToFirstEntry() {
		try {
			Entry entry = entryManager.moveToFirstEntry();
			view.displayEntry(entry, isGuest);
		} catch (DBException e) {
			Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
		}
	}


	private void moveToNextEntry() {
		try {
			view.displayEntry(entryManager.moveToNextEntry(view.getSelectedEntryNumber()), isGuest);
		} catch (DBException e) {
			Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
		}
	}


	private void moveToPreviousEntry() {
		try {
			view.displayEntry(entryManager.moveToPreviousEntry(view.getSelectedEntryNumber()), isGuest);
		} catch (DBException e) {
			Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
		}
	}


	private void moveToLastEntry() {
		try {
			Entry entry = entryManager.moveToLastEntry();
			view.displayEntry(entry, isGuest);
		} catch (DBException e) {
			Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
		}
	}

	protected boolean saveCurrentEntry() {
		boolean success = true;
		if (!isGuest && entryHasChanged()) {
			try {
				SimpleDateFormat sdf = new SimpleDateFormat(Entry.DATE_FORMAT);
				Date date = sdf.parse(view.getDisplayedEntryDate());
				Timestamp dateTimeStamp = new Timestamp(date.getTime());
				Entry entry = new Entry("", "");
				entry.setEntryContents(view.getDisplayedEntryContents());
				entry.setEntryDescription(view.getDisplayedEntryDescription());
				entry.setEntryDate(dateTimeStamp);
				entry.setEntryPrivate(view.getDisplayedEntryIsPrivate());
				if (view.getSelectedEntryNumber().equals(SingleEntryView.NEW_ENTRY_NUMBER_LABEL)) {
					entryManager.insertEntryToTable(entry);
				} else {
					entryManager.updateCurrentEntry(entry, Integer.parseInt(view.getSelectedEntryNumber()));
				}
			} catch (ParseException e) {
				Dialogs.showError(content, "Entry Error", "The date and time that you entered are invalid.\n\nUse the following format:\n" + Entry.DATE_FORMAT);
				success = false;
			} catch (DBException e) {
				Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
				success = false;
			}
		}
		return success;
	}

	private boolean entryHasChanged(){
		boolean hasChanged = false;
		Entry originalEntry = view.getLastDisplayedEntry();
		if (!originalEntry.getEntryContents().equals(view.getDisplayedEntryContents())) return true;
		if (!originalEntry.getEntryDateAsString().equals(view.getDisplayedEntryDate())) return true;
		if (!originalEntry.getEntryDescription().equals(view.getDisplayedEntryDescription())) return true;
		if (originalEntry.getEntryPrivate()!=view.getDisplayedEntryIsPrivate()) return true;
		return hasChanged;
	}

	protected void newEntry() {
		Entry newEntry = new Entry("", "");
		view.displayEntry(newEntry, isGuest, true);
	}


	protected void deleteEntry() {
		fireEvent(SingleEntryView.EVENT_DELETE,"");
	}


	private void reloadEntry() {
		try {
			int ans = Dialogs.getConfirm(content, "Reload Current Entry?", "Are you sure you wish to reload the current entry?  You will lose any changes that have been made to this entry.");
			if (ans == JOptionPane.OK_OPTION) {
				Entry entry = entryManager.getEntryById(view.getSelectedEntryNumber());
				view.displayEntry(entry, isGuest);
			} else {
				Dialogs.showInformation(content, "Action Canceled", "The action was canceled");
			}
		} catch (DBException e) {
			Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
		}
	}

}
