package com.cybertivity.powerjournal;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import com.cybertivity.powerjournal.framework.*;
import com.cybertivity.powerjournal.gridpanel.*;
import com.l2fprod.gui.plaf.skin.CompoundSkin;
import com.l2fprod.gui.plaf.skin.Skin;
import com.l2fprod.gui.plaf.skin.SkinLookAndFeel;

/**
 * Title:        PowerJournal
 * Description:  $Id: MainView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 17, 2001
 * @version 1.0
 */

public class MainView extends FrameView {

	private CardLayout cardLayout = null;
	private Container contentPane = null;
	private ActionFactory.DefaultAction quitAction = null;
	private ActionFactory.DefaultAction aboutAction = null;
	private ActionFactory.DefaultAction viewEntryAction = null;
	private ActionFactory.DefaultAction viewEntriesAction = null;
	private ActionFactory.DefaultAction optionsDatabaseAction = null;
	private ActionFactory.DefaultAction newJournalAction = null;
	private ActionFactory.DefaultAction deleteJournalAction = null;
	private ActionFactory.DefaultAction changePasswordAction = null;
	private ActionFactory.DefaultAction changeJournalAction = null;
	private ActionFactory.DefaultAction exportAsCSVAction = null;
	private ActionFactory.DefaultAction exportAsTextAction = null;
	private ActionFactory.DefaultAction exportAsHTMLAction = null;
	private ActionFactory.ToggleAction optionsUseSkinsAction = null;
	private ActionFactory.DefaultAction optionChooseSkinAction = null;
	private HashMap menus = new HashMap();
	private String appName = "";
	public final static String IMAGE_PATH = "/com/cybertivity/powerjournal/resources/images";
	private final static String SI_FRAME_ICON_NAME = "/draw32x32.gif";
	private boolean guestMode = true;
	private SingleEntryView singleEntryView = null;
	private EntryView entryView = null;
	private MultiEntryView multiEntryView = null;
	public final static String EVENT_EASTEREGG = "Easter Egg";
	String LOOK_AND_FEEL_WINDOWS = "com.sun.java.swing.plaf.windows.WindowsLookAndFeel";
	String LOOK_AND_FEEL_MOTIF = "com.sun.java.swing.plaf.motif.MotifLookAndFeel";



	public MainView(String appNameArg) {
		this.setLookAndFeel(LOOK_AND_FEEL_WINDOWS);
		this.getContent().addKeyListener(new KeyPressListener());
		appName = appNameArg;
		contentPane = content.getContentPane();
		content.addWindowListener(new DeadlyWindowListener());
		content.setTitle(appName);
		setFrameIcon();
		createActions();
		createMenu();
		createWindow();
		content.setResizable(true);
		content.setVisible(false);
		content.pack();
		moveToCenter();
	}


	public JFrame getContainer() {
		return content;
	}


	private void setFrameIcon() {
		Image SI_FRAME_ICON = Toolkit.getDefaultToolkit().getImage(this.getClass().getResource(IMAGE_PATH + SI_FRAME_ICON_NAME));
		content.setIconImage(SI_FRAME_ICON);
	}


	protected void cleanUp() { }


	protected void handleModelEvent(ModelEvent event) { }


	public void enableControls() {
		singleEntryView.enableControls();
		multiEntryView.enableControls();
		menusSetEnabled(true);
	}


	public void disableControls() {
		singleEntryView.disableControls();
		multiEntryView.disableControls();
		menusSetEnabled(false);
	}


	private void menusSetEnabled(boolean enable) {
		Set set = menus.keySet();
		Iterator iter = set.iterator();
		while (iter.hasNext()) {
			String name = (String) iter.next();
			JMenu menu = (JMenu) menus.get(name);
			menu.setEnabled(enable);
		}
	}


	/**
	 *  Sets the LookAndFeel attribute of the object
	 */
	public void setLookAndFeel(String lookAndFeel ) {
		try {
			UIManager.setLookAndFeel(lookAndFeel);
			SwingUtilities.updateComponentTreeUI(content);
		} catch (Exception e) {
		}
	}
	public String getLookAndFeel( ) {
		try {
			return UIManager.getLookAndFeel().getClass().getName();
		} catch (Exception e) {
			return "Unknown";
		}
	}

	public boolean updateSkin(String skinPath) {
		boolean success = true;
		if (skinPath != null) {
			if (optionsUseSkinsAction.getState()) {
				try {
					Skin skin = SkinLookAndFeel.loadThemePack(skinPath);
					SkinLookAndFeel.setSkin(skin);

					SkinLookAndFeel lnf = new SkinLookAndFeel();
					UIManager.setLookAndFeel(lnf);

					UIManager.getLookAndFeelDefaults().put("ClassLoader", lnf.getClass().getClassLoader());
					SwingUtilities.updateComponentTreeUI(content);
				} catch (Exception e) {
					Dialogs.showError("Unable to update skin", "The specified skin could not be loaded.\n\nMake sure it is a valid skin.");
					success = false;
				}
			}
		}
		return success;
	}


	/*
	 *  MainView has one instance of this. It listens out for window
	 *  closing events and notifies the controller.
	 */
	private class DeadlyWindowListener extends WindowAdapter {
		public void windowClosing(WindowEvent evt) {
			fireEvent(MainActionFactory.ACTION_QUIT);
		}
	}


	public void setVisible(boolean arg) {
		content.pack();
		content.setVisible(arg);
	}


	private void createMenu() {
		JMenuBar menuBar = new JMenuBar();
		JMenu menuMain = new JMenu("Main");
		JMenu menuView = new JMenu("Entry");
		JMenu menuExport = new JMenu("Export");
		JMenu menuOptions = new JMenu("Options");
		JMenu menuHelp = new JMenu("Help");

		menus.put("Main", menuMain);
		menus.put("View", menuView);
		menus.put("Export", menuExport);
		menus.put("Options", menuOptions);
		menus.put("Help", menuHelp);

		//populate menu main
		viewEntryAction.menuItemFactory(menuView);
		viewEntriesAction.menuItemFactory(menuView);
		exportAsCSVAction.menuItemFactory(menuExport);
		exportAsTextAction.menuItemFactory(menuExport);
		exportAsHTMLAction.menuItemFactory(menuExport);
		newJournalAction.menuItemFactory(menuMain);
		changeJournalAction.menuItemFactory(menuMain);
		deleteJournalAction.menuItemFactory(menuMain);
		changePasswordAction.menuItemFactory(menuMain);
		quitAction.menuItemFactory(menuMain);

		//populate menu options
		optionsDatabaseAction.menuItemFactory(menuOptions);
		optionsUseSkinsAction.menuItemFactory(menuOptions);
		optionChooseSkinAction.menuItemFactory(menuOptions);

		//populate menu help
		aboutAction.menuItemFactory(menuHelp);

		menuBar.add(menuMain);
		menuBar.add(menuView);
		menuBar.add(menuExport);
		menuBar.add(menuOptions);
		menuBar.add(menuHelp);

		content.setJMenuBar(menuBar);
	}


	private void createActions() {
		MainActionFactory factory =
				new MainActionFactory(IMAGE_PATH);
		quitAction = factory.createAction(MainActionFactory.ACTION_QUIT);
		aboutAction = factory.createAction(MainActionFactory.ACTION_ABOUT);
		viewEntryAction = factory.createAction(MainActionFactory.ACTION_VIEW_ENTRY);
		viewEntriesAction = factory.createAction(MainActionFactory.ACTION_VIEW_ALL_ENTRIES);
		newJournalAction = factory.createAction(MainActionFactory.ACTION_NEW_JOURNAL);
		deleteJournalAction = factory.createAction(MainActionFactory.ACTION_DELETE_JOURNAL);
		changePasswordAction = factory.createAction(MainActionFactory.ACTION_CHANGE_PASSWORD);
		changeJournalAction = factory.createAction(MainActionFactory.ACTION_CHANGE_JOURNAL);
		//export menu
		exportAsCSVAction = factory.createAction(MainActionFactory.ACTION_EXPORT_CSV);
		exportAsTextAction = factory.createAction(MainActionFactory.ACTION_EXPORT_TEXT);
		exportAsHTMLAction = factory.createAction(MainActionFactory.ACTION_EXPORT_HTML);
		//options menu
		optionsDatabaseAction = factory.createAction(MainActionFactory.ACTION_DB_OPTIONS);
		optionChooseSkinAction = factory.createAction(MainActionFactory.ACTION_SKINS_CHOOSE);
		optionsUseSkinsAction = factory.createToggleAction(MainActionFactory.ACTION_SKINS_USE);

		//add listeners
		quitAction.addActionListener(actionListener);
		aboutAction.addActionListener(actionListener);
		viewEntryAction.addActionListener(actionListener);
		viewEntriesAction.addActionListener(actionListener);
		optionsDatabaseAction.addActionListener(actionListener);
		newJournalAction.addActionListener(actionListener);
		deleteJournalAction.addActionListener(actionListener);
		changePasswordAction.addActionListener(actionListener);
		changeJournalAction.addActionListener(actionListener);
		exportAsCSVAction.addActionListener(actionListener);
		exportAsTextAction.addActionListener(actionListener);
		exportAsHTMLAction.addActionListener(actionListener);
		optionChooseSkinAction.addActionListener(actionListener);
		optionsUseSkinsAction.addActionListener(actionListener);
	}


	private void createWindow() {
		contentPane.removeAll();
		cardLayout = new CardLayout();
		contentPane.setLayout(cardLayout);
	}


	public void addEntryView(EntryView entryViewArg, String name) {
		contentPane.add(entryViewArg.getContent(), name);
		if (name.equals(MainController.CARD_SINGLE)) {
			singleEntryView = (SingleEntryView) entryViewArg;
		} else if (name.equals(MainController.CARD_MULTI)) {
			multiEntryView = (MultiEntryView) entryViewArg;
		}
		entryView = entryViewArg;
		content.pack();
		moveToCenter();
	}


	public void showEntryView(String name) {
		cardLayout.show(contentPane, name);
	}


	public void displayEntries(ArrayList entries) {
		multiEntryView.displayEntries(entries);
		cardLayout.show(contentPane, MainController.CARD_MULTI);
		content.pack();
	}


	protected void displayEntry(Entry entry, boolean guestMode) {
		cardLayout.show(contentPane, MainController.CARD_SINGLE);
		singleEntryView.displayEntry(entry, guestMode);
		content.pack();
	}



	class KeyPressListener extends KeyAdapter implements KeyListener {
		public void keyPressed(KeyEvent event) {
			int keyCode = event.getKeyCode();
			if ((event.getModifiers() == (InputEvent.SHIFT_MASK + InputEvent.CTRL_MASK + InputEvent.ALT_MASK))) {
				if (keyCode == KeyEvent.VK_ENTER) {
					fireEvent(EVENT_EASTEREGG);
				}
			}
			event.consume();
		}
	}
	public boolean getUseSkins() {
		return optionsUseSkinsAction.getState();
	}
	public void setUseSkins(boolean _useSkins) {
		optionsUseSkinsAction.setState(_useSkins);
		if (!_useSkins) {
			updateSkin(null);
		}

	}


	public void setUseSkins(String enabled){
		if (enabled==null) {
			enabled="1";
		}
		if (enabled.equals("1")) {
			setUseSkins(true);
		}
		else {
			setUseSkins(false);
		}

	}
}
