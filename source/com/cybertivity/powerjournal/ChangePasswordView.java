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
import javax.swing.JDialog;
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
 * Description:  $Id: ChangePasswordView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class ChangePasswordView extends DialogView {

	public final static String EVENT_CANCEL = "ChangePasswordView_Cancel";
	public final static String EVENT_OK = "ChangePasswordView_Ok";
	private static ChangePasswordView instance = null;
	private JButton okButton = null;
	private JButton cancelButton = null;
	private JPasswordField journalPasswordTextField1 = null;
	private JPasswordField journalPasswordTextField2 = null;


	private ChangePasswordView(JFrame parent) {
		super(parent,true);
		createWindow();
		content.setTitle("Change Journal Password");
		content.setResizable(false);
		content.pack();
		moveToCenter();
	}


	public static ChangePasswordView getInstance(JFrame parent) {
		if (instance == null) {
			instance = new ChangePasswordView(parent);
		}
		return instance;
	}


	protected void cleanUp() { }


	protected void handleModelEvent(ModelEvent event) { }


	private void createWindow() {
		content.getContentPane().add(createJournalPanel());
		
		content.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		content.addWindowListener(
			new WindowAdapter() {
			    public void windowClosing(WindowEvent we) {
			        //setLabel("Thwarted user attempt to close window.");
			    }
			}
		);		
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
		column.add(new JLabel("New Password:"), false, false);
		column.add(new JLabel("Confirm Password:"), false, false);
		return column;
	}


	private GridPanelColumn createMainPanelRightColumn() {
		GridPanelColumn column = new GridPanelColumn();
		journalPasswordTextField1 = new JPasswordField(10);
		journalPasswordTextField2 = new JPasswordField(10);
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
