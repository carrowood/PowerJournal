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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import com.cybertivity.powerjournal.framework.DialogView;
import com.cybertivity.powerjournal.framework.Dialogs;
import com.cybertivity.powerjournal.framework.ModelEvent;
import com.cybertivity.powerjournal.gridpanel.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: NewJournalView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 30, 2001
 * @version 1.0
 */

public class NewJournalView extends DialogView {

	/**
	 */
	public final static String EVENT_CANCEL = "NewJournalView_Cancel";
	/**
	 */
	public final static String EVENT_OK = "NewJournalView_Ok";
	private static NewJournalView instance = null;
	private JButton okButton = null;
	private JButton cancelButton = null;
	private JTextField journalNameTextField = null;
	private JPasswordField journalPasswordTextField1 = null;
	private JPasswordField journalPasswordTextField2 = null;


	private NewJournalView(JFrame parent) {
		super(parent,true);
		createWindow();
		content.setTitle("Create New Journal");
		content.setResizable(false);
		content.addWindowListener(new DeadlyWindowListener());
		content.pack();
		moveToCenter();
	}


	public static NewJournalView getInstance(JFrame parent) {
		if (instance == null) {
			instance = new NewJournalView(parent);
		}
		return instance;
	}


	protected void cleanUp() { }


	protected void handleModelEvent(ModelEvent event) { }


	private void createWindow() {
		content.getContentPane().add(createJournalPanel());
	}


	private JPanel createJournalPanel() {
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
		} catch (GridPanelException ex) {
			panel = new JPanel();
		}
		return panel;
	}


	private GridPanelColumn createMainPanelLeftColumn() {
		GridPanelColumn column = new GridPanelColumn();
		column.add(new JLabel("Journal Name:"), false, false);
		column.add(new JLabel("Journal Password:"), false, false);
		column.add(new JLabel("Confirm Password:"), false, false);
		return column;
	}


	private GridPanelColumn createMainPanelRightColumn() {
		GridPanelColumn column = new GridPanelColumn();
		journalNameTextField = new JTextField("My Journal", 20);
		journalPasswordTextField1 = new JPasswordField(10);
		journalPasswordTextField2 = new JPasswordField(10);
		column.add(journalNameTextField, false, false);
		column.add(journalPasswordTextField1, false, false);
		column.add(journalPasswordTextField2, false, false);
		return column;
	}


	private JPanel createButtonPanel() {
		JPanel buttonPanel = new JPanel();
		FlowLayout layout = new FlowLayout();
		buttonPanel.setLayout(layout);
		okButton = makeButton("OK", EVENT_OK, null);
		cancelButton = makeButton("Cancel", EVENT_CANCEL, null);
		buttonPanel.add(okButton);
		buttonPanel.add(cancelButton);
		return buttonPanel;
	}


	private class DeadlyWindowListener extends WindowAdapter {
		public void windowClosing(WindowEvent evt) {
			fireEvent(EVENT_CANCEL);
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
				public void actionPerformed(ActionEvent e) {
					fireEvent(action);
				}
			});
		return btn;
	}


	public String getJournalNameText() {
		return journalNameTextField.getText();
	}


	public String getJournalPasswordText() {
		return journalPasswordTextField1.getText();
	}


	public String getJournalPasswordConfirmText() {
		return journalPasswordTextField2.getText();
	}


	public void setVisible(boolean arg) {
		if (arg) {
			journalPasswordTextField1.setText("");
			journalPasswordTextField2.setText("");
		}
		super.setVisible(arg);
	}

}
