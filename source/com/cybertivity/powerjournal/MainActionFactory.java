/*
 * Title:     Similated Intelligence
 * Copyright: Copyright (c) 2001 Cybertivity
 * Company:   <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author    <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version   $Id: MainActionFactory.java,v 1.1 2003/04/18 12:27:00 chris Exp $
 */
package com.cybertivity.powerjournal;
import com.cybertivity.powerjournal.framework.ActionFactory;
import java.awt.Event;
import javax.swing.Action;
import javax.swing.KeyStroke;

/**
 *  Description of the Class
 *
 * @author     arrowood
 * @created    June 2, 2001
 */
public class MainActionFactory extends ActionFactory {

	public static final String ACTION_QUIT  = "Quit";
	public static final String ACTION_CANCEL = "Cancel";
	public static final String ACTION_ABOUT = "About";
	public static final String ACTION_VIEW_ENTRY = "View Entry";
	public static final String ACTION_VIEW_ALL_ENTRIES = "View All";
	public static final String ACTION_DB_OPTIONS = "Database Options";
	public static final String ACTION_NEW_JOURNAL = "New Journal";
	public static final String ACTION_DELETE_JOURNAL = "Delete Journal";
	public static final String ACTION_CHANGE_PASSWORD = "Change Password";
	public static final String ACTION_CHANGE_JOURNAL = "Select Journal";
	public static final String ACTION_EXPORT_CSV = "... as Comma Seperated Values";
	public static final String ACTION_EXPORT_TEXT = "... as Text";
	public static final String ACTION_EXPORT_HTML = "... as HTML";
	public static final String ACTION_SKINS_USE = "Use Skins";
	public static final String ACTION_SKINS_CHOOSE = "Change Skin";

	public MainActionFactory(String path) {
		super(path);
	}


	public DefaultAction createAction(String command) {
		DefaultAction action = super.createAction(command);


		if(command.equals(ACTION_QUIT)) {
			action = new QuitAction();
		} else if(command.equals(ACTION_CANCEL)) {
			action = new CancelAction();
		} else if(command.equals(ACTION_ABOUT)) {
			action = new AboutAction();
		} else if(command.equals(ACTION_VIEW_ENTRY)) {
			action = new ViewAction();
		} else if(command.equals(ACTION_VIEW_ALL_ENTRIES)) {
			action = new GenericAction(ACTION_VIEW_ALL_ENTRIES);
		} else if(command.equals(ACTION_DB_OPTIONS)) {
			action = new OptionsDatabaseAction();
		} else if(command.equals(ACTION_NEW_JOURNAL)) {
			action = new GenericAction(ACTION_NEW_JOURNAL);
		} else if(command.equals(ACTION_DELETE_JOURNAL)) {
			action = new GenericAction(ACTION_DELETE_JOURNAL,'D',Event.CTRL_MASK);
		} else if(command.equals(ACTION_CHANGE_PASSWORD)) {
			action = new GenericAction(ACTION_CHANGE_PASSWORD);
		} else if(command.equals(ACTION_CHANGE_JOURNAL)) {
			action = new GenericAction(ACTION_CHANGE_JOURNAL,'S',Event.CTRL_MASK);
		} else if(command.equals(ACTION_EXPORT_CSV)) {
			action = new GenericAction(ACTION_EXPORT_CSV);
		} else if(command.equals(ACTION_EXPORT_TEXT)) {
			action = new GenericAction(ACTION_EXPORT_TEXT);
		} else if(command.equals(ACTION_EXPORT_HTML)) {
			action = new GenericAction(ACTION_EXPORT_HTML);
		} else if(command.equals(ACTION_SKINS_CHOOSE)) {
			action = new GenericAction(ACTION_SKINS_CHOOSE);
		} else if(command.equals(ACTION_SKINS_USE)) {
			action = new GenericToggleAction(ACTION_SKINS_USE);
		}

		return action;
	}



	public ToggleAction createToggleAction(String command) {
		ToggleAction action = super.createToggleAction(command);

		if(command.equals(ACTION_SKINS_USE)) {
			action = new GenericToggleAction(ACTION_SKINS_USE);
		}

		return action;
	}

	private class OptionsDatabaseAction extends DefaultAction {
		public OptionsDatabaseAction() {
			super(ACTION_DB_OPTIONS);
			putValue(Action.NAME, ACTION_DB_OPTIONS);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(TOOL_TIP, ACTION_DB_OPTIONS);
			putValue(ACTION_COMMAND_KEY, ACTION_DB_OPTIONS);
//			putValue(ACCELERATOR_KEY,
//					KeyStroke.getKeyStroke('E', Event.CTRL_MASK, false));
		}
	}

	private class ViewAction extends DefaultAction {
		public ViewAction() {
			super(ACTION_VIEW_ENTRY);
			putValue(Action.NAME, ACTION_VIEW_ENTRY);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(TOOL_TIP, "View Entry");
			putValue(ACTION_COMMAND_KEY, ACTION_VIEW_ENTRY);
			putValue(ACCELERATOR_KEY,
					KeyStroke.getKeyStroke('E', Event.CTRL_MASK, false));
		}
	}

	private class QuitAction extends DefaultAction {
		public QuitAction() {
			super(ACTION_QUIT);
			putValue(Action.NAME, ACTION_QUIT);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(TOOL_TIP, "Quit application");
			putValue(ACTION_COMMAND_KEY, ACTION_QUIT);
			putValue(ACCELERATOR_KEY,
					KeyStroke.getKeyStroke('Q', Event.CTRL_MASK, false));
		}
	}


	private class CancelAction extends DefaultAction {
		public CancelAction() {
			super(ACTION_CANCEL);
			putValue(Action.NAME, ACTION_CANCEL);
			//putValue(Action.SMALL_ICON, getIcon("Stop16.gif"));
			//putValue(LARGE_ICON, getIcon("Stop24.gif"));
			putValue(TOOL_TIP, "Cancel query");
			putValue(ACTION_COMMAND_KEY, "cancel");
			putValue(ACCELERATOR_KEY, null);
		}
	}


	private class AboutAction extends DefaultAction {
		public AboutAction() {
			super(ACTION_ABOUT);
			putValue(Action.NAME, ACTION_ABOUT);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(ACTION_COMMAND_KEY, ACTION_ABOUT);
			putValue(ACCELERATOR_KEY, null);
		}
	}

	private class GenericAction extends DefaultAction {
		public GenericAction(String actionName) {
			super(actionName);
			putValue(Action.NAME, actionName);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(ACTION_COMMAND_KEY, actionName);
			putValue(ACCELERATOR_KEY, null);
		}
		public GenericAction(String actionName, char keyStroke, int mask) {
			super(actionName);
			putValue(Action.NAME, actionName);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(ACTION_COMMAND_KEY, actionName);
			putValue(ACCELERATOR_KEY, null);
			putValue(ACCELERATOR_KEY,
					KeyStroke.getKeyStroke(keyStroke, mask, false));
		}
	}

	private class GenericToggleAction extends ToggleAction {
		public GenericToggleAction(String actionName) {
			super(actionName);
			putValue(Action.NAME, actionName);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(ACTION_COMMAND_KEY, actionName);
			putValue(ACCELERATOR_KEY, null);
		}
		public GenericToggleAction(String actionName, char keyStroke, int mask) {
			super(actionName);
			putValue(Action.NAME, actionName);
			putValue(Action.SMALL_ICON, null);
			putValue(LARGE_ICON, null);
			putValue(ACTION_COMMAND_KEY, actionName);
			putValue(ACCELERATOR_KEY, null);
			putValue(ACCELERATOR_KEY,
					KeyStroke.getKeyStroke(keyStroke, mask, false));
		}
	}

}

