package com.cybertivity.powerjournal;
import com.cybertivity.powerjournal.database.*;
import com.cybertivity.powerjournal.framework.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: EntryController.java,v 1.1 2003/04/18 12:27:00 chris Exp $
 * Copyright:    Copyright (c) 2001
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 9, 2001
 * @version 1.0
 */

public abstract class EntryController extends Controller {

	protected abstract void moveToFirstEntry();


	protected abstract void setEntryManager(EntryManager entryManagerArg);


	protected abstract void setGuestMode(boolean guestMode);

}
