package com.cybertivity.powerjournal;
import java.awt.Container;
import com.cybertivity.powerjournal.database.*;
import com.cybertivity.powerjournal.framework.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: MultiEntryController.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 9, 2001
 * @version 1.0
 */

public class MultiEntryController extends EntryController {

	private MultiEntryView view = null;
	private Container content = null;
	private boolean isGuest = true;
	private EntryManager entryManager = null;


	public MultiEntryController(Container contentArg, MultiEntryView multiEntryView, boolean isGuestArg) {
		content = contentArg;
		isGuest = isGuestArg;
		view = multiEntryView;
		multiEntryView.addObserver(this);
	}


	protected void setEntryManager(EntryManager entryManagerArg) {
		entryManager = entryManagerArg;
	}


	protected void setGuestMode(boolean guestMode) {
		isGuest = guestMode;
		view.setGuestMode(guestMode);
	}


	public void handleModelEvent(ModelEvent event) { }


	protected void moveToFirstEntry() { }


	public void handleViewEvent(ViewEvent event) {
		Object initiator = event.getInitiator();
		String action = event.getField();
		try {
			if (initiator instanceof MultiEntryView) {
				handleMultiEntryView(event);
			} else {
				throw new java.lang.UnsupportedOperationException("Error: MultiEntryController recieved an action that has not been implemented. ACTION:" + action);
			}
		} catch (Exception ex) {
			new ExceptionDialog(ex);
		}
	}

	private void handleMultiEntryView(ViewEvent event) {
		String action = event.getField();
		Object arg = event.getValue();
		if (action.equals(MultiEntryView.EVENT_NEW)) {
			fireEvent(SingleEntryView.EVENT_NEW,"");
		} else if (action.equals(MultiEntryView.EVENT_DELETE)) {
			fireEvent(MultiEntryView.EVENT_DELETE,view.getSelectedEntryNumber());
		} else if (action.equals(MultiEntryView.EVENT_VIEW_ENTRY)) {
			//from a double click, we know the entry id
			fireEvent(MultiEntryView.EVENT_VIEW_SELECTED,(String)arg);
		} else if (action.equals(MultiEntryView.EVENT_VIEW_SELECTED)) {
			//pressed the view button; get the entry id
			fireEvent(MultiEntryView.EVENT_VIEW_SELECTED,view.getSelectedEntryNumber());
		} else {
			throw new java.lang.UnsupportedOperationException("Error: MultiEntryController recieved an action that has not been implemented. ACTION:" + action);
		}
	}

}
