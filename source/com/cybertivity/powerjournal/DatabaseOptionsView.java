package com.cybertivity.powerjournal;
import java.awt.BorderLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JFrame;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import com.cybertivity.powerjournal.framework.DialogView;
import com.cybertivity.powerjournal.framework.Dialogs;
import com.cybertivity.powerjournal.framework.ModelEvent;
import com.cybertivity.powerjournal.gridpanel.*;
import com.cybertivity.powerjournal.database.*;
/**
 * Title:        PowerJournal
 * Description:  $Id: DatabaseOptionsView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 25, 2001
 * @version 1.0
 */

public class DatabaseOptionsView extends DialogView {

	/**
	 */
	public final static String HSQL_OPTION = "hSQL";
	/**
	 */
	public final static String MYSQL_OPTION = "MySQL";
	/**
	 */
	public final static String EVENT_CANCEL = "DatabaseOptionsView_Cancel";
	/**
	 */
	public final static String EVENT_OK = "DatabaseOptionsView_Ok";
	private JTextField dbAddressTextField = null;
	private JTextField dbPortTextField = null;
	private JTextField dbUsernameTextField = null;
	private JTextField dbPasswordTextField1 = null;
	private JTextField dbPasswordTextField2 = null;
	private JPanel databaseConfigPanel = null;
	private ConfigManager configManager = null;
	private JButton okButton = null;
	private JButton cancelButton = null;
	private static DatabaseOptionsView instance = null;
	private JRadioButton dbChoiceHSQL = null;
	private JRadioButton dbChoiceMySQL = null;
	private boolean dbChanged = false;
	private ButtonGroup group = null;
	private String originalDBAddress = "";
	private String originalDBPort = "";
	private String originalDBPassword = "";
	private String originalDBUsername = "";
	private String originalDBType = "";


	private DatabaseOptionsView(JFrame parent) throws DBException {
		super(parent,true);
		configManager = ConfigManager.getInstance();
		createWindow();
		content.setResizable(false);
		content.setTitle("Database Options");
		content.addWindowListener(new DeadlyWindowListener());
		content.pack();
		moveToCenter();
	}


	public static DatabaseOptionsView getInstance(JFrame parent) throws DBException {
		if (instance == null) {
			instance = new DatabaseOptionsView(parent);
		}
		return instance;
	}


	public void setVisible(boolean arg) {
		if (arg) {
			autoPopulateFromDB();
			dbChanged = false;
		}
		super.setVisible(arg);
	}


	protected void cleanUp() { }


	private void createWindow() throws DBException {
		content.getContentPane().add(createDatabaseTypePanel());
	}


	private JPanel createDatabaseTypePanel() throws DBException {
		JPanel panel = null;
		try {
			JPanel buttonPanel = createButtonPanel();
			Insets insets = new Insets(2, 10, 0, 2);
			GridPanelColumn leftColumn = createMainPanelLeftColumn();
			GridPanelColumn rightColumn = createMainPanelRightColumn();
			ArrayList columns = new ArrayList();
			columns.add(0, leftColumn);
			columns.add(1, rightColumn);
			panel = GridPanelBuilder.createGridPanel(insets, columns, buttonPanel, BorderLayout.SOUTH);
			panel.setBorder(BorderFactory.createEtchedBorder());
		} catch (GridPanelException ex) {
			panel = new JPanel();
		}
		return panel;
	}


	private JPanel createButtonPanel() {
		JPanel buttonPanel = new JPanel();
//		BoxLayout layout = new BoxLayout(buttonPanel,BoxLayout.X_AXIS);
		FlowLayout layout = new FlowLayout();
		buttonPanel.setLayout(layout);
		okButton = makeButton("OK", EVENT_OK, null);
		cancelButton = makeButton("Cancel", EVENT_CANCEL, null);
		buttonPanel.add(okButton);
		buttonPanel.add(cancelButton);
		return buttonPanel;
	}


	private GridPanelColumn createMainPanelLeftColumn() {
		GridPanelColumn column = new GridPanelColumn();
		column.add(new JLabel("Type:"), false, false);
		column.add(new JLabel("Config:"), false, false);
		return column;
	}


	private GridPanelColumn createMainPanelRightColumn() throws DBException {
		GridPanelColumn column = new GridPanelColumn();
		column.add(createDBConfigPanel(), false, false);
		column.add(0, createDBChoicesPanel(), false, false);
		return column;
	}


	private JPanel createDBConfigPanel() {
		databaseConfigPanel = new JPanel();
		try {
			Insets insets = new Insets(2, 10, 0, 2);
			GridPanelColumn rightColumn = createDBConfigRightColumn();
			GridPanelColumn leftColumn = createDBConfigLeftColumn();
			ArrayList columns = new ArrayList();
			columns.add(0, leftColumn);
			columns.add(1, rightColumn);
			databaseConfigPanel = GridPanelBuilder.createGridPanel(insets, columns);
			databaseConfigPanel.setBorder(BorderFactory.createEtchedBorder());
//			autoPopulateFromDB();
		} catch (GridPanelException ex) {
			databaseConfigPanel = new JPanel();
		}
		return databaseConfigPanel;
	}


	private void autoPopulateFromDB() {
		try {
			//cache values from db
			originalDBAddress = configManager.getParameter(ConfigManager.KEY_DB_ADDRESS);
			originalDBPort = configManager.getParameter(ConfigManager.KEY_DB_PORT);
			originalDBPassword = configManager.getParameter(ConfigManager.KEY_DB_PASSWORD);
			originalDBUsername = configManager.getParameter(ConfigManager.KEY_DB_USERNAME);
			originalDBType = configManager.getParameter(ConfigManager.KEY_DB_TYPE);
			//populate fields
			dbAddressTextField.setText(originalDBAddress);
			dbPortTextField.setText(originalDBPort);
			dbUsernameTextField.setText(originalDBUsername);
			dbPasswordTextField1.setText(originalDBPassword);
			dbPasswordTextField2.setText(originalDBPassword);

			if (originalDBType.equals(HSQL_OPTION)) {
				dbChoiceHSQL.setSelected(true);
				setDBConfigPanelEnabled(false);
			} else if (originalDBType.equals(MYSQL_OPTION)) {
				dbChoiceMySQL.setSelected(true);
				setDBConfigPanelEnabled(true);
			}
		} catch (DBException e) {
			Dialogs.showError(content, "Database Error", "Your selections could not be displayed due to an error!\n\n" + e.getMessage());
		}

	}


	private GridPanelColumn createDBConfigLeftColumn() {
		GridPanelColumn column = new GridPanelColumn();
		column.add(new JLabel("Address:"), false, false);
		column.add(new JLabel("Port:"), false, false);
		column.add(new JLabel("Username:"), false, false);
		column.add(new JLabel("Password:"), false, false);
		column.add(new JLabel("Confirm:"), false, false);
		return column;
	}


	private GridPanelColumn createDBConfigRightColumn() {
		GridPanelColumn column = new GridPanelColumn();
		dbAddressTextField = new JTextField(25);
		dbPortTextField = new JTextField(5);
		dbUsernameTextField = new JTextField(10);
		dbPasswordTextField1 = new JPasswordField(10);
		dbPasswordTextField2 = new JPasswordField(10);
		column.add(dbAddressTextField, false, false);
		column.add(dbPortTextField, false, false);
		column.add(dbUsernameTextField, false, false);
		column.add(dbPasswordTextField1, false, false);
		column.add(dbPasswordTextField2, false, false);
		return column;
	}


	public boolean saveConfig() {
		boolean isSaved = false;
		try {
			String currentDBType = configManager.getParameter(ConfigManager.KEY_DB_TYPE);
			if (dbChoiceHSQL.isSelected()) {
				//see if selection changes
				if (!ConfigManager.VALUE_DB_VERSION_HSQL.equals(currentDBType)) {
					dbChanged = true;
				}
				configManager.setParameter(ConfigManager.KEY_DB_TYPE, ConfigManager.VALUE_DB_VERSION_HSQL);
				isSaved = true;
			} else if (dbChoiceMySQL.isSelected()) {
				if (dbPasswordTextField1.getText().equals(dbPasswordTextField2.getText())) {
					//see if selection changes
					if (!ConfigManager.VALUE_DB_VERSION_MYSQL.equals(currentDBType)) {
						dbChanged = true;
					}
					configManager.setParameter(ConfigManager.KEY_DB_TYPE, ConfigManager.VALUE_DB_VERSION_MYSQL);
					configManager.setParameter(ConfigManager.KEY_DB_ADDRESS, dbAddressTextField.getText());
					configManager.setParameter(ConfigManager.KEY_DB_PASSWORD, dbPasswordTextField1.getText());
					configManager.setParameter(ConfigManager.KEY_DB_PORT, dbPortTextField.getText());
					configManager.setParameter(ConfigManager.KEY_DB_USERNAME, dbUsernameTextField.getText());
					isSaved = true;
				} else {
					isSaved = false;
					Dialogs.showWarning(content, "Error", "The passwords do not match!");
				}
			}
		} catch (DBException e) {
			Dialogs.showError(content, "Database Error", "Your selections were not saved due to an error!\n\n" + e.getMessage());
		}
		return isSaved;
	}


	private JPanel createDBChoicesPanel() throws DBException {
		JPanel panel = new JPanel();
		BoxLayout box = new BoxLayout(panel, BoxLayout.Y_AXIS);
		panel.setLayout(box);

		// Create the radio buttons.
		dbChoiceHSQL = new JRadioButton(ConfigManager.VALUE_DB_VERSION_HSQL + " (Default)");
		dbChoiceHSQL.setActionCommand(HSQL_OPTION);
		dbChoiceMySQL = new JRadioButton(ConfigManager.VALUE_DB_VERSION_MYSQL);
		dbChoiceMySQL.setActionCommand(MYSQL_OPTION);

		// Group the radio buttons.
		group = new ButtonGroup();
		group.add(dbChoiceHSQL);
		group.add(dbChoiceMySQL);

		// Register a listener for the radio buttons.
		RadioListener myListener = new RadioListener();
		dbChoiceHSQL.addActionListener(myListener);
		dbChoiceMySQL.addActionListener(myListener);

		panel.add(dbChoiceHSQL);
		panel.add(dbChoiceMySQL);
		return panel;
	}


	private void setDBConfigPanelEnabled(boolean arg) {
		dbAddressTextField.setEnabled(arg);
		dbPortTextField.setEnabled(arg);
		dbUsernameTextField.setEnabled(arg);
		dbPasswordTextField1.setEnabled(arg);
		dbPasswordTextField2.setEnabled(arg);
	}


	private class DeadlyWindowListener extends WindowAdapter {
		public void windowClosing(WindowEvent evt) {
			fireEvent(EVENT_CANCEL);
		}
	}


	class RadioListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			if (e.getActionCommand().equals(HSQL_OPTION)) {
				setDBConfigPanelEnabled(false);
			} else if (e.getActionCommand().equals(MYSQL_OPTION)) {
				setDBConfigPanelEnabled(true);
			}
		}
	}


	private JButton makeButton(String name, final String action, Color color) {
		JButton btn = new JButton();
		btn.setText(name);
		if (color != null) {
			btn.setForeground(color);
		}

		btn.addActionListener(
			new java.awt.event.ActionListener() {
				//private final String actionFinal = action;
				public void actionPerformed(ActionEvent e) {
					fireEvent(action);
				}
			});
		return btn;
	}


	protected void handleModelEvent(ModelEvent event) { }


	/**
	 *  True if the database options were successfully written to the config db
	 *
	 * @return The dbChanged value
	 */
	public boolean getDbChanged() {
		return dbChanged;
	}


	public boolean formHasChanged() {
		boolean formHasChanged = false;
		if (!originalDBAddress.equals(dbAddressTextField.getText())) {
			formHasChanged = true;
		}
		if (!originalDBPort.equals(dbPortTextField.getText())) {
			formHasChanged = true;
		}
		if (!originalDBPassword.equals(dbPasswordTextField1.getText())) {
			formHasChanged = true;
		}
		if (!originalDBPassword.equals(dbPasswordTextField2.getText())) {
			formHasChanged = true;
		}
		if (!originalDBUsername.equals(dbUsernameTextField.getText())) {
			formHasChanged = true;
		}
		if (dbChoiceHSQL.isSelected()) {
			if (!originalDBType.equals(HSQL_OPTION)) {
				formHasChanged = true;
			}
		} else if (dbChoiceMySQL.isSelected()) {
			if (!originalDBType.equals(MYSQL_OPTION)) {
				formHasChanged = true;
			}
		}
		return formHasChanged;
	}


	public String getDbAddressText() {
		return dbAddressTextField.getText();
	}


	public String getDbPortText() {
		return dbPortTextField.getText();
	}


	public String getDbUsernameText() {
		return dbUsernameTextField.getText();
	}


	public String getDbPasswordText() {
		return dbPasswordTextField1.getText();
	}
	public String getDbPasswordConfirmText() {
		return dbPasswordTextField2.getText();
	}

	public String getDbType() {
		if (dbChoiceHSQL.isSelected()) {
			return ConfigManager.VALUE_DB_VERSION_HSQL;
		} else if (dbChoiceMySQL.isSelected()) {
			return ConfigManager.VALUE_DB_VERSION_MYSQL;
		} else {
			throw new UnsupportedOperationException();
		}
	}


	public String getOriginalDBAddress() {
		return originalDBAddress;
	}


	public String getOriginalDBPort() {
		return originalDBPort;
	}


	public String getOriginalDBPassword() {
		return originalDBPassword;
	}


	public String getOriginalDBUsername() {
		return originalDBUsername;
	}


	public String getOriginalDBType() {
		return originalDBType;
	}
}
