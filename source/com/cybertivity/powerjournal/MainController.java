package com.cybertivity.powerjournal;
import java.io.File;
import java.net.URL;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import com.cybertivity.powerjournal.database.*;
import com.cybertivity.powerjournal.framework.*;

/**
 * Title:        PowerJournal
 * Description:  $Id$
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 19, 2001
 * @version 1.0
 */

public class MainController extends Controller {

	public final static String APP_NAME = "PowerJournal";
	public final static String APP_VERSION = "1.1";
	private MainView mainView = null;
	private EntryManager entryManager = null;
	private ConfigManager configManager = null;
	private JournalManager journalManager = null;
	public final static String FILE_SEPARATOR = System.getProperty("file.separator");
	private String powerJournalDefaultDir = System.getProperty("user.home") + FILE_SEPARATOR + ".PowerJournal";
	private String powerJournalDir = "";
	private ArrayList journals = new ArrayList();
	private NewJournalView newJournalView = null;
	private static String currentJournalName = null;
	private boolean isGuest = true;
	private String encryptionPassword = null;
	public final static String ERROR_TITLE_DB = "Database Error";
	public final static String ERROR_MESSAGE_DB = "Unable to connect to the database.  Please verify your settings.\n\n";
	public final static String ERROR_MESSAGE_UNSUPPORTED = "Error: MainController recieved an action that has not been implemented. ACTION:";
	public final static String ERROR_MESSAGE_EXIT = "\n\nThe program will now exit.";
	public final static String ERROR_MESSAGE_INVALID_ENTRY = "The entry you specified does not exists";
	public final static String ERROR_TITLE_INVALID_ENTRY = "Invalid Entry";
	public final static String ERROR_TITLE_ACTION_CANCELLED = "Action Canceled";
	public final static String ERROR_TITLE_MESSAGE_CANCELLED = "The action was canceled";
	public final static String DEFAULT_CONFIG_DB_USER = "sa";
	public final static String DEFAULT_CONFIG_DB_PASS = "";
	public final static String CARD_SINGLE = "Single";
	public final static String CARD_MULTI = "Multi";
	private SingleEntryController singleEntryController = null;
	private SingleEntryView singleEntryView = null;
	private MultiEntryController multiEntryController = null;
	private MultiEntryView multiEntryView = null;
	private JFrame content = null;
	public ExportAgent exportAgent = null;
	private String powerJournalSkinsDir = "";



	public MainController() {
		Security.addProvider(new com.sun.crypto.provider.SunJCE());

		mainView = new MainView(APP_NAME);
		mainView.addObserver(this);
		content = mainView.getContent();
		preparePowerJournalDir();
		exportAgent = new ExportAgent(powerJournalDir, content);
		try {
			configManager = ConfigManager.getInstance();
			getJournalManager();
			setInitialSkin();
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, e.getMessage() + ERROR_MESSAGE_EXIT);
			System.exit(1);
		}
		singleEntryView = new SingleEntryView(APP_NAME, isGuest);
		singleEntryController = new SingleEntryController(content, singleEntryView, isGuest);
		singleEntryController.addObserver(this);
		multiEntryView = new MultiEntryView(APP_NAME, isGuest, new ArrayList());
		multiEntryController = new MultiEntryController(content, multiEntryView, isGuest);
		multiEntryController.addObserver(this);
		mainView.addEntryView(singleEntryView, CARD_SINGLE);
		mainView.addEntryView(multiEntryView, CARD_MULTI);
		mainView.showEntryView(CARD_SINGLE);
		mainView.setVisible(true);
		mainView.disableControls();
		showChooseJournalView();
	}


	private boolean getJournalManager() throws DBException {
		boolean success = false;
		try {
			String currentDBType = configManager.getParameter(ConfigManager.KEY_DB_TYPE);
			String driver = null;
			String url = null;
			String dbUser = null;
			String dbPass = null;
			try {
				if (currentDBType.equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
					driver = DBManager.getDriverString(ConfigManager.VALUE_DB_VERSION_HSQL);
					url = JournalManager.makeUrl(null, null, ConfigManager.VALUE_DB_VERSION_HSQL, powerJournalDir);
					dbUser = DEFAULT_CONFIG_DB_USER;
					dbPass = DEFAULT_CONFIG_DB_PASS;
					journalManager = JournalManager.getInstance(ConfigManager.VALUE_DB_VERSION_HSQL, url, driver, dbUser, dbPass, true);
					success = true;
				} else if (currentDBType.equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
					String dbAddress = configManager.getParameter(ConfigManager.KEY_DB_ADDRESS);
					String dbPort = configManager.getParameter(ConfigManager.KEY_DB_PORT);
					driver = DBManager.getDriverString(currentDBType);
					url = JournalManager.makeUrl(dbAddress, dbPort, currentDBType, powerJournalDir);
					dbUser = configManager.getParameter(ConfigManager.KEY_DB_USERNAME);
					dbPass = configManager.getParameter(ConfigManager.KEY_DB_PASSWORD);
					journalManager = JournalManager.getInstance(currentDBType, url, driver, dbUser, dbPass, true);
					success = true;
				}
			} catch (DBException e) {
				Dialogs.showError(content, ERROR_TITLE_DB, ERROR_MESSAGE_DB + e.getMessage());
				mainView.disableControls();
				showDatabaseOptions();
			}
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, e.getMessage() + ERROR_MESSAGE_EXIT);
			System.exit(1);
		}

		return success;
	}



	private void showChooseJournalView() {
		try {
			journals = journalManager.getAllJournalNames();
		} catch (DBException ex) {
			//oops; guess there will not be much of a choice for the user
		}
		if (journals.size() == 0) {
			Dialogs.showInformation(content, "No Journals Found", "No journals were found.  The \"Create New Journal\" dialog will now appear.");
			showNewJournalView();
		} else {
			ChooseJournalView chooseJournalView = ChooseJournalView.GetInstance(content, journals);
			chooseJournalView.addObserver(this);
			chooseJournalView.setVisible(true);
		}
	}


	private void showChangePasswordView() {
		if (isGuest) {
			Dialogs.showError(content, "Unauthorized", "You are viewing this journal as a guest.  You are not allowed to change its password.");
		} else {
			ChangePasswordView cpv = ChangePasswordView.getInstance(content);
			cpv.addObserver(this);
			cpv.setVisible(true);
		}
	}

	private void createNewJournal(String journalName, String password, String passwordConfirmation) throws DBException {
		if (password.equalsIgnoreCase(passwordConfirmation)) {
			if (validPassword(password)){
				journalName = journalName.trim();
				if (JournalManager.isValidJournalName(journalName)) {
					journalName = journalName.replace(' ', '_');
					if (!journalManager.journalExists(journalName)) {
						Integer id = journalManager.createJournal(journalName, passwordConfirmation.toLowerCase());
						currentJournalName = journalName;
						encryptionPassword = password;
						isGuest = false;
						getEntryManager();
						multiEntryController.setGuestMode(false);
						singleEntryController.setGuestMode(false);
						singleEntryController.moveToFirstEntry();
						journals = journalManager.getAllJournalNames();
					} else {
						Dialogs.showError(content, "Create New Journal", "A journal with that name already exists.");
						showNewJournalView();
					}
				} else {
					Dialogs.showError(content, "Create New Journal", "Invalid journal name.\n\nA valid journal name only uses letters and\nnumbers and must begin with a letter.");
					showNewJournalView();
				}
			}else{
				Dialogs.showError(content, "Invalid Password", "The password must be at least 6 characters.");
				showNewJournalView();
			}
		} else {
			Dialogs.showError(content, "Create New Journal", "Your passwords do not match.");
			showNewJournalView();
		}
	}

	private boolean validPassword(String password){
		boolean isValid = true;
		if (password.length()<6 ){
			isValid = false;
		}
		return isValid;
	}

	private void getEntryManager() throws DBException {
		entryManager = EntryManager.getInstance(currentJournalName, journalManager, encryptionPassword, isGuest, true);
		//upgrade from v 0.1 if needed
		if (entryManager.oldDatabaseVersionExists()) {
			entryManager.importFromPreviousVersion(true);
			Dialogs.showInformation(content, "Import Successful", "Entries were found from an older version of this software.  They have been imported successfully into your new journal.");
		}
		//in case it is new and nothing was imported
		entryManager.prepareDatabase();
		singleEntryController.setEntryManager(entryManager);
		singleEntryController.setGuestMode(isGuest);
	}


	private void showNewJournalView() {
		newJournalView = NewJournalView.getInstance(content);
		newJournalView.addObserver(this);
		newJournalView.setVisible(true);
	}
	
	public static String getCurrentJournalName(){
		return currentJournalName;
	}



	public void handleModelEvent(ModelEvent event) { }


	/*
	 *  An event from one of the views OR controllers...
	 */
	public void handleViewEvent(ViewEvent event) {
		Object initiator = event.getInitiator();
		String action = event.getField();
		try {
			if (initiator instanceof MainView) {
				handleMainEvent(event);
			} else if (initiator instanceof DatabaseOptionsView) {
				handleDatabaseOptionsViewEvent(event);
			} else if (initiator instanceof NewJournalView) {
				handleNewJournalViewEvent(event);
			} else if (initiator instanceof ChooseJournalView) {
				handleChooseJournalViewEvent(event);
			} else if (initiator instanceof ChangePasswordView) {
				handleChangePasswordViewEvent(event);
			} else if (initiator instanceof SingleEntryController) {
				handleSingleEntryControllerEvent(event);
			} else if (initiator instanceof MultiEntryController) {
				handleMultiEntryControllerEvent(event);
			} else {
				throw new java.lang.UnsupportedOperationException(ERROR_MESSAGE_UNSUPPORTED + action);
			}
		} catch (Exception ex) {
			new ExceptionDialog(ex);
		}
	}


	public static void main(String[] args) {
		MainController mainController1 = new MainController();
	}


	private void doEasterEgg() {
		Dialogs.showInformation(content, "Credits", "Credits: Written and designed by Chris Arrowood.\n\n"
				 + "Sorry for such a lame easter egg, but my time \nhas been consumed with more important parts of this application.  \n Besides, what kind of idiot would hide an easter egg \nin an open source program?  Well... I guess I would.  I just like to be fun.\n\n:-)");
	}


	private void doAbout() {
		Dialogs.showInformation(content, "About",
				APP_NAME + " " + APP_VERSION + "\n\n"
				 + "Licensed under the GNU GENERAL PUBLIC LICENSE,  Version 2, June 1991\n"
				 + "The full text of the GPL license is at http://www.gnu.org/licenses/gpl.txt \n\n"
				 + "Copyright(C) 2001 by Chris Arrowood\n\n"
				 + "This application is written entirely in Java and took me about 6 weeks in late 2001.\n\n"
				 + "If you enjoy this software, send me a postcard from your part of the world.\nThe encouragement will go a long way!\n"
				 + "My postal address can be found at http://powerjournal.sourceforge.net/\n\n"
				 + "Thank you for supporting open source software!"
				);
	}


	private void handleDatabaseOptionsViewEvent(ViewEvent event) {
		String action = event.getField();
		Object arg = event.getValue();
		DatabaseOptionsView view = (DatabaseOptionsView) event.getInitiator();
		if (action.equals(DatabaseOptionsView.EVENT_CANCEL)) {
			view.closeDialog();
		} else if (action.equals(DatabaseOptionsView.EVENT_OK)) {
			changeDatabases(view);
		}
	}


	private void handleNewJournalViewEvent(ViewEvent event) throws DBException {
		String action = event.getField();
		Object arg = event.getValue();
		NewJournalView view = (NewJournalView) event.getInitiator();
		if (action.equals(NewJournalView.EVENT_CANCEL)) {
			if (journalManager.getJournalCount() == 0) {
				Dialogs.showInformation(content, "No Journals Found", "There are no journals defined.  Please create one before continuing");
				showNewJournalView();
			} else if (currentJournalName == null) {
				view.closeDialog();
				showChooseJournalView();
			} else {
				view.closeDialog();
			}
		} else if (action.equals(NewJournalView.EVENT_OK)) {
			view.closeDialog();
			createNewJournal(newJournalView.getJournalNameText(), newJournalView.getJournalPasswordText(), newJournalView.getJournalPasswordConfirmText());
			mainView.enableControls();
		}
	}


	private void changePassword(ChangePasswordView view) throws DBException {
		if (view.getJournalPasswordText().equalsIgnoreCase(view.getJournalPasswordConfirmText())) {
			journalManager.changePassword(currentJournalName, view.getJournalPasswordText());
			Dialogs.showInformation(content, "Change Password", "Your password has been successfully changed.");
		} else {
			Dialogs.showError(content, "Change Password", "Your passwords do not match.");
			showChangePasswordView();
		}
	}


	private void handleChangePasswordViewEvent(ViewEvent event) throws DBException {
		String action = event.getField();
		Object arg = event.getValue();
		ChangePasswordView view = (ChangePasswordView) event.getInitiator();
		if (action.equals(MainActionFactory.ACTION_CANCEL) ){
			//they are trying to close this window
		} else if (action.equals(ChangePasswordView.EVENT_CANCEL)) {
			view.closeDialog();
			view.cleanUp();
		} else if (action.equals(ChangePasswordView.EVENT_OK)) {
			changePassword(view);
			view.closeDialog();
			view.cleanUp();
		} else {
			throw new java.lang.UnsupportedOperationException(ERROR_MESSAGE_UNSUPPORTED + action);
		}
	}


	private void handleSingleEntryControllerEvent(ViewEvent event) throws DBException {
		String action = event.getField();
		Object arg = event.getValue();
		SingleEntryController controller = (SingleEntryController) event.getInitiator();
		if (action.equals(SingleEntryView.EVENT_VIEW_ALL)) {
			viewAll();
		} else if (action.equals(SingleEntryView.EVENT_DELETE)) {
			deleteEntry(singleEntryView);
		} else {
			throw new java.lang.UnsupportedOperationException(ERROR_MESSAGE_UNSUPPORTED + action);
		}
	}


	private void handleMultiEntryControllerEvent(ViewEvent event) throws DBException {
		String action = event.getField();
		Object arg = event.getValue();
		MultiEntryController controller = (MultiEntryController) event.getInitiator();
		if (action.equals(MultiEntryView.EVENT_VIEW_SELECTED)) {
			Entry entry = entryManager.getEntryById((String) arg);
			if (entry != null && !entry.equals("")) {
				mainView.displayEntry(entry, isGuest);
			} else {
				Dialogs.showError(content, ERROR_TITLE_INVALID_ENTRY, ERROR_MESSAGE_INVALID_ENTRY);
			}
		} else if (action.equals(MultiEntryView.EVENT_NEW)) {
			singleEntryController.newEntry();
			mainView.showEntryView(MainController.CARD_SINGLE);
		} else if (action.equals(MultiEntryView.EVENT_DELETE)) {
			deleteEntry(multiEntryView);
			viewAll();
			//to refresh
		} else {
			throw new java.lang.UnsupportedOperationException(ERROR_MESSAGE_UNSUPPORTED + action);
		}
	}


	private void deleteEntry(EntryView view) {
		try {
			Entry previousEntry = null;
			String currEntryNumber = view.getSelectedEntryNumber();
			if (currEntryNumber == null || currEntryNumber.length() < 1) {
				Dialogs.showError(content, ERROR_TITLE_INVALID_ENTRY, ERROR_MESSAGE_INVALID_ENTRY);
				return;
			}
			int ans = Dialogs.getConfirm(content, "Delete Current Entry?", "Are you sure you wish to delete the current entry?  You will not be able to recover this entry.");
			if (ans == JOptionPane.OK_OPTION) {
				if (currEntryNumber != SingleEntryView.NEW_ENTRY_NUMBER_LABEL) {
					previousEntry = entryManager.moveToPreviousEntry(view.getSelectedEntryNumber());
					entryManager.deleteEntry(currEntryNumber);
				}
				if (view instanceof MultiEntryView) {
					mainView.displayEntries(getAllEntries());
				} else if (view instanceof SingleEntryView) {
					view.displayEntry(previousEntry, isGuest);
				}
			} else {
				Dialogs.showInformation(content, ERROR_TITLE_ACTION_CANCELLED, ERROR_TITLE_MESSAGE_CANCELLED);
			}
		} catch (DBException  e) {
			Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
		}
	}


	private void handleChooseJournalViewEvent(ViewEvent event) throws DBException {
		String action = event.getField();
		Object arg = event.getValue();
		ChooseJournalView view = (ChooseJournalView) event.getInitiator();
		if (action.equals(MainActionFactory.ACTION_CANCEL) ){
			//they are trying to close this window
		} else if (action.equals(ChooseJournalView.EVENT_CANCEL)) {
			if (currentJournalName == null) {
				int ans = Dialogs.getConfirm(content, "Exit?", "Do you wish to exit this program?");
				if (ans == JOptionPane.OK_OPTION) {
					System.exit(0);
				}
			} else {
				view.closeDialog();
				view.cleanUp();
				mainView.enableControls();
			}
		} else if (action.equals(ChooseJournalView.EVENT_NEW_JOURNAL)) {
			view.closeDialog();
			view.cleanUp();
			showNewJournalView();
		} else if (action.equals(ChooseJournalView.EVENT_OK)) {
			if (view.isGuest()) {
				isGuest = true;
				encryptionPassword = null;
				currentJournalName = view.getJournalName();
				view.closeDialog();
				getEntryManager();
				singleEntryController.moveToFirstEntry();
				multiEntryController.setGuestMode(isGuest);
				mainView.showEntryView(MainController.CARD_SINGLE);
				mainView.enableControls();
			} else {
				isGuest = false;
				try {
					String hashedPassword = journalManager.getHashedPassword(view.getJournalName());
					String enteredPassword = PasswordLib.hashPassword(view.getJournalPassword().toLowerCase());
					if (enteredPassword.equals(hashedPassword)) {
						currentJournalName = view.getJournalName();
						encryptionPassword = view.getJournalPassword().toLowerCase();
						view.closeDialog();
						getEntryManager();
						singleEntryController.moveToFirstEntry();
						multiEntryController.setGuestMode(isGuest);
						mainView.showEntryView(MainController.CARD_SINGLE);
						mainView.enableControls();
					} else {
						Dialogs.showError(content, "Invalid Password", "The password you entered is invalid.");
					}
				} catch (NoSuchAlgorithmException e) {
					Dialogs.showError(content, "Security Error", e.getMessage() + ERROR_MESSAGE_EXIT);
				}
			}
		} else {
			throw new java.lang.UnsupportedOperationException(ERROR_MESSAGE_UNSUPPORTED + action);
		}
	}


	private void changeDatabases(DatabaseOptionsView view) {
		int export = JOptionPane.NO_OPTION;
		if (view.formHasChanged()) {
			if (!view.getDbPasswordText().equals(view.getDbPasswordConfirmText())) {
				Dialogs.showWarning(content, "Error", "The passwords do not match!");
				return;
			}
			if (isGuest) {
				export = JOptionPane.NO_OPTION;
			} else {
				export = JOptionPane.showConfirmDialog(content, "Would you like to export your entries to the new database?",
						"Export?", JOptionPane.YES_NO_OPTION);
			}
		}
		try {
			HashMap allJournalEntries = null;
			HashMap allJournalConfig = null;
			if (export == JOptionPane.YES_OPTION) {
				allJournalEntries = journalManager.exportAllJournalEntries(entryManager);
				allJournalConfig = journalManager.exportAllJournalsConfig();
			}
			String url = null;
			if (view.getDbType().equals(ConfigManager.VALUE_DB_VERSION_MYSQL)) {
				url = JournalManager.makeUrl(view.getDbAddressText(), view.getDbPortText(), view.getDbType(), powerJournalDir, false);
				journalManager = JournalManager.getInstance(view.getDbType(), url, DBManager.getDriverString(view.getDbType()), view.getDbUsernameText(), view.getDbPasswordText(), true);
			} else if (view.getDbType().equals(ConfigManager.VALUE_DB_VERSION_HSQL)) {
				url = JournalManager.makeUrl(view.getDbAddressText(), view.getDbPortText(), view.getDbType(), powerJournalDir, true);
				journalManager = JournalManager.getInstance(view.getDbType(), url, DBManager.getDriverString(view.getDbType()), DEFAULT_CONFIG_DB_USER, DEFAULT_CONFIG_DB_PASS, true);
			}
			entryManager = EntryManager.getInstance(currentJournalName, journalManager,  encryptionPassword, isGuest, true);
			if (view.saveConfig()) {
				view.closeDialog();
			}
			if (view.getDbChanged()) {
				if (export == JOptionPane.YES_OPTION) {
					journalManager.createJournals(allJournalConfig);
					Set keys = allJournalEntries.keySet();
					Iterator iter = keys.iterator();
					while (iter.hasNext()) {
						String journalName = (String) iter.next();
						ArrayList entries = (ArrayList) allJournalEntries.get(journalName);
						entryManager.changeJournal(journalName);
						for (int i = 0; i < entries.size(); i++) {
							Entry entry = (Entry) entries.get(i);
							entryManager.insertEntryToTable(entry);
						}
					}
				}
				entryManager.changeJournal(currentJournalName);
				entryManager.prepareDatabase();
				Entry entry = entryManager.moveToFirstEntry();
				mainView.displayEntry(entry, isGuest);
				currentJournalName = null;
				showChooseJournalView();
			}
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, ERROR_MESSAGE_DB + e.getMessage());
		}
	}


	private void handleMainEvent(ViewEvent event) {
		String action = event.getField();
		Object arg = event.getValue();
		if (action.equals(MainActionFactory.ACTION_QUIT)) {
			exit(0);
		} else if (action.equals(MainView.EVENT_EASTEREGG)) {
			doEasterEgg();
		} else if (action.equals(MainActionFactory.ACTION_ABOUT)) {
			doAbout();
		} else if (action.equals(MainActionFactory.ACTION_DELETE_JOURNAL)) {
			deleteJournal();
//		} else if (action.equals(MainActionFactory.ACTION_VIEW)) {
//			viewEntry();
		} else if (action.equals(MainActionFactory.ACTION_DB_OPTIONS)) {
			showDatabaseOptions();
		} else if (action.equals(MainActionFactory.ACTION_CHANGE_JOURNAL)) {
			showChooseJournalView();
		} else if (action.equals(MainActionFactory.ACTION_CHANGE_PASSWORD)) {
			showChangePasswordView();
		} else if (action.equals(MainActionFactory.ACTION_NEW_JOURNAL)) {
			showNewJournalView();
		} else if (action.equals(MainActionFactory.ACTION_VIEW_ENTRY)) {
			viewEntry();
		} else if (action.equals(MainActionFactory.ACTION_VIEW_ALL_ENTRIES)) {
			viewAll();
		} else if (action.equals(MainActionFactory.ACTION_EXPORT_CSV)) {
			exportCSV();
		} else if (action.equals(MainActionFactory.ACTION_EXPORT_TEXT)) {
			exportText();
		} else if (action.equals(MainActionFactory.ACTION_EXPORT_HTML)) {
			exportHTML();
		} else if (action.equals(MainActionFactory.ACTION_SKINS_CHOOSE)) {
			chooseSkin();
		} else if (action.equals(MainActionFactory.ACTION_SKINS_USE)) {
			setUseSkinsValue();
		} else {
			throw new java.lang.UnsupportedOperationException(ERROR_MESSAGE_UNSUPPORTED + action);
		}
	}

	private void exportCSV(){
		if (!isGuest) {
			int ans = askExportPrivate();
			if(ans==JOptionPane.YES_OPTION){
				//public and private both
				exportAgent.exportCSV(getAllEntries(), currentJournalName);
			}else if(ans==JOptionPane.NO_OPTION){
				//only public
				entryManager.setHidePrivateEntries(true);
				exportAgent.exportCSV(getAllEntries(), currentJournalName);
				entryManager.setHidePrivateEntries(false);
			}else{
				//must have canceled
			}
		}
		else {
			//public only; this is a guest; Guest mode is already set.
			exportAgent.exportCSV(getAllEntries(), currentJournalName);
		}
	}

	private void exportText(){
		if (!isGuest) {
			int ans = askExportPrivate();
			if(ans==JOptionPane.YES_OPTION){
				//public and private both
				exportAgent.exportText(getAllEntries(), currentJournalName);
			}else if(ans==JOptionPane.NO_OPTION){
				//only public
				entryManager.setHidePrivateEntries(true);
				exportAgent.exportText(getAllEntries(), currentJournalName);
				entryManager.setHidePrivateEntries(false);
			}else{
				//must have canceled
			}
		}
		else {
			//public only; this is a guest; Guest mode is already set.
			exportAgent.exportText(getAllEntries(), currentJournalName);
		}
	}

	private void exportHTML(){
		if (!isGuest) {
			int ans = askExportPrivate();
			if(ans==JOptionPane.YES_OPTION){
				//public and private both
				exportAgent.exportHTML (getAllEntries(), currentJournalName);
			}else if(ans==JOptionPane.NO_OPTION){
				//only public
				entryManager.setHidePrivateEntries(true);
				exportAgent.exportHTML(getAllEntries(), currentJournalName);
				entryManager.setHidePrivateEntries(false);
			}else{
				//must have canceled
			}
		}
		else {
			//public only; this is a guest; Guest mode is already set.
			exportAgent.exportHTML(getAllEntries(), currentJournalName);
		}
	}

	private int askExportPrivate(){
		return Dialogs.getConfirm(content, "Export Private Entries?", "Do you want to export your private entries as well as your public entries?");
	}

	private void chooseSkin() {
		JFileChooser fc = new JFileChooser();
		fc.setCurrentDirectory(new File(powerJournalSkinsDir));
		int returnVal = fc.showSaveDialog(content);
		if (returnVal == JFileChooser.APPROVE_OPTION) {
			File skin = fc.getSelectedFile();
			mainView.setUseSkins(true);
			if (mainView.updateSkin(skin.getAbsolutePath())) {
				setConfigParameter(configManager.KEY_SKIN_PREFERENCE, skin.getAbsolutePath());
			}
		}
	}


	private void setUseSkinsValue() {
		boolean useSkins = mainView.getUseSkins();
		if (useSkins) {
			setConfigParameter(configManager.KEY_USE_SKINS, "1");
			//enable skin from db
			try {
				mainView.updateSkin(configManager.getParameter(configManager.KEY_SKIN_PREFERENCE));
			} catch (DBException e) {
				Dialogs.showError(content, ERROR_TITLE_DB, ERROR_MESSAGE_DB + e.getMessage());
				showDatabaseOptions();
			}
		} else {
			setConfigParameter(configManager.KEY_USE_SKINS, "0");
			Dialogs.showInformation(content, "Skins Disabled", "The skins have been disabled, however the change will not take effect until the program is restarted.");
		}
	}


	private void setInitialSkin() throws DBException {
		String useSkins = configManager.getParameter(ConfigManager.KEY_USE_SKINS);
		if (useSkins == null) {
			useSkins = "1";
			setConfigParameter(configManager.KEY_USE_SKINS, "1");
		}
		if (useSkins.equals("1")) {
			mainView.setUseSkins(true);
			mainView.updateSkin(configManager.getParameter(ConfigManager.KEY_SKIN_PREFERENCE));
		} else {
			mainView.setUseSkins(false);
		}
	}


	private void setConfigParameter(String key, String value) {
		try {
			configManager.setParameter(key, value);
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, ERROR_MESSAGE_DB + e.getMessage());
			showDatabaseOptions();
		}
	}


	private ArrayList getAllEntries() {
		try {
			return entryManager.getEntries();
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, ERROR_MESSAGE_DB + e.getMessage());
			showDatabaseOptions();
			return null;
		}
	}


	protected String getEntryNumberFromUser() {
		return JOptionPane.showInputDialog(content, "Enter an entry number:", "View Entry", JOptionPane.QUESTION_MESSAGE);
	}


	private void viewAll() {
		if (!isGuest) {
			if (singleEntryController.saveCurrentEntry()) {
				mainView.displayEntries(getAllEntries());
			}
		} else {
			mainView.displayEntries(getAllEntries());
		}
	}


	private void viewEntry() {
		String entryNumber = getEntryNumberFromUser();
		if (entryNumber != null && !entryNumber.equals("")) {
			Entry entry = null;
			try {
				Integer i = new Integer(entryNumber);
				try {
					entry = entryManager.getEntryById(i.toString());
				} catch (DBException e) {
					Dialogs.showError(content, MainController.ERROR_TITLE_DB, e.getMessage());
				}
				if (entry != null) {
					mainView.displayEntry(entry, isGuest);
				} else {
					Dialogs.showWarning(content, ERROR_TITLE_INVALID_ENTRY, ERROR_MESSAGE_INVALID_ENTRY);
				}
			} catch (NumberFormatException ex) {
				Dialogs.showWarning(content, ERROR_TITLE_INVALID_ENTRY, ERROR_MESSAGE_INVALID_ENTRY);
			}
		}
	}


	private void showDatabaseOptions() {
		try {
			DatabaseOptionsView databaseOptionsView = DatabaseOptionsView.getInstance(content);
			databaseOptionsView.addObserver(this);
			databaseOptionsView.setVisible(true);
			mainView.enableControls();
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, e.getMessage() + ERROR_MESSAGE_EXIT);
			exit(1);
		}
	}


	private void exit(int resultCode) {
		if (!singleEntryView.getSelectedEntryNumber().equals(SingleEntryView.INITIAL_ENTRY_NUMBER)) {
			singleEntryController.saveCurrentEntry();
		}
		//SHUTDOWN COMPACT - for hsqldb's
		try{
			if(journalManager.getDBType()!=null){
				ConfigManager.getInstance().shutDownDatabase(journalManager.getDBType());
			}
		}catch(DBException ex){
			//ignore, we are shutting down
		}
		System.exit(resultCode);
	}


	private void deleteJournal() {
		try {
			if (isGuest) {
				Dialogs.showError(content, "Unauthorized", "You are viewing this journal as a guest.  You are not allowed to delete it.");
			} else {
				int ans = Dialogs.getConfirm(content, "Delete Journal?", "Delete \"" + currentJournalName + "\"?\n\nAre you sure you wish to delete this journal?\nOnce deleted, you will not be able to recover it.");
				if (ans == JOptionPane.OK_OPTION) {
					journalManager.deleteJournal(currentJournalName);
					Dialogs.showInformation(content, "Journal Deleted", "The journal has been deleted.");
					getJournalManager();
					//will this create a new Journal if none exists?
					currentJournalName = null;
					showChooseJournalView();
				} else {
					Dialogs.showInformation(content, ERROR_TITLE_ACTION_CANCELLED, ERROR_TITLE_MESSAGE_CANCELLED);
				}
			}
		} catch (DBException e) {
			Dialogs.showError(content, ERROR_TITLE_DB, e.getMessage());
		}
	}



	private void preparePowerJournalDir() {
		ensureDirExists(new File(powerJournalDefaultDir));
		powerJournalDir = powerJournalDefaultDir;
		powerJournalSkinsDir = "." + FILE_SEPARATOR + "skins";
		ensureDirExists(new File(powerJournalSkinsDir));
	}


	private void ensureDirExists(File dir) {
		if ((!dir.exists()) || (!dir.isDirectory())) {
			dir.mkdir();
		}
	}

}
