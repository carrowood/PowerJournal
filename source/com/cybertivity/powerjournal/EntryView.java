package com.cybertivity.powerjournal;
import com.cybertivity.powerjournal.framework.*;
import java.util.ArrayList;

/**
 * Title:        PowerJournal
 * Description:  $Id: EntryView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 9, 2001
 * @version 1.0
 */

public abstract class EntryView extends PanelView {

	public EntryView() { }


	protected abstract void enableControls();


	protected abstract void disableControls();


	protected abstract void displayEntry(Entry displayEntry, boolean guestModeArg, boolean isNewEntry);


	protected abstract void displayEntry(Entry displayEntry, boolean guestModeArg);

	protected abstract void displayEntries(ArrayList entries);

	protected abstract String getSelectedEntryNumber();

}
