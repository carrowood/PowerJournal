package com.cybertivity.powerjournal;
import java.awt.BorderLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import com.cybertivity.powerjournal.framework.*;
import com.cybertivity.powerjournal.framework.DialogView;
import com.cybertivity.powerjournal.framework.Dialogs;
import com.cybertivity.powerjournal.framework.ModelEvent;
import com.cybertivity.powerjournal.gridpanel.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: ChooseJournalView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 1, 2001
 * @version 1.0
 */

public class ChooseJournalView extends DialogView {

	public final static String EVENT_CANCEL = "ChooseJournalView_Cancel";
	public final static String EVENT_OK = "ChooseJournalView_Ok";
	public final static String EVENT_NEW_JOURNAL = "ChooseJournalView_New";
	private JButton okButton = null;
	private JButton cancelButton = null;
	private JButton newButton = null;
	private JPasswordField journalPasswordTextField = null;
	private JComboBox journalsCombo = null;
	private ArrayList journals = null;
	private JCheckBox isGuest = null;
	private static ChooseJournalView instance = null;


	private ChooseJournalView(JFrame parent, ArrayList journalsArg) {		
		super(parent, true);
		journals = journalsArg;
		createWindow();
		content.setTitle("Choose a Journal");
		content.setResizable(false);
		content.pack();
		moveToCenter();
		instance=this;		
	}

	public static synchronized ChooseJournalView GetInstance(JFrame parent, ArrayList journalsArg){		
		if(instance==null){
			instance = new ChooseJournalView(parent, journalsArg);
		}
		return instance;
	}
	
	public Object clone() throws CloneNotSupportedException	{
		throw new CloneNotSupportedException(); 
		// that'll teach 'em
	}	
	
	private void createWindow() {
		content.getContentPane().add(createMainPanel());
		
		content.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		content.addWindowListener(
			new WindowAdapter() {
			    public void windowClosing(WindowEvent we) {
			        //setLabel("Thwarted user attempt to close window.");
			    }
			}
		);
		
	}


	public void setVisible(boolean arg) {
		if (arg) {
			journalPasswordTextField.setText("");
		}
		super.setVisible(arg);
	}


	private JPanel createMainPanel() {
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
		JLabel labelGuest = new JLabel("View as Guest:");
		labelGuest.setToolTipText("Guests have read-only access to public entries");
		column.add(labelGuest, false, false);
		return column;
	}


	private GridPanelColumn createMainPanelRightColumn() {
		GridPanelColumn column = new GridPanelColumn();
		journalsCombo = new JComboBox(journals.toArray());
		journalsCombo.setMaximumRowCount(3);
		journalPasswordTextField = new JPasswordField(10);
		journalPasswordTextField.addKeyListener(new KeyPressListener());
		isGuest = new JCheckBox("", false);
		isGuest.addItemListener(new CheckboxListener());
		isGuest.setToolTipText("Guests have read-only access to public entries");
		column.add(journalsCombo, false, false);
		column.add(journalPasswordTextField, false, false);
		column.add(isGuest, false, false);
		return column;
	}


	private JPanel createButtonPanel() {
		JPanel buttonPanel = new JPanel();
		FlowLayout layout = new FlowLayout();
		buttonPanel.setLayout(layout);
		okButton = makeButton("OK", EVENT_OK, null);
		cancelButton = makeButton("Cancel", EVENT_CANCEL, null);
		newButton = makeButton("New", EVENT_NEW_JOURNAL, null);
		buttonPanel.add(okButton);
		buttonPanel.add(newButton);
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


	class CheckboxListener implements ItemListener {
		public void itemStateChanged(ItemEvent e) {
			if (e.getItem() == isGuest) {
				if ((e.getStateChange() == ItemEvent.SELECTED)) {
					journalPasswordTextField.disable();
					journalPasswordTextField.setBackground(Color.lightGray);
				} else {
					journalPasswordTextField.enable();
					journalPasswordTextField.setBackground(Color.white);
				}
			}
		}
	}


	public boolean isGuest() {
		return isGuest.isSelected();
	}


	public String getJournalName() {
		return (String) journalsCombo.getSelectedItem();
	}


	public String getJournalPassword() {
		return journalPasswordTextField.getText();
	}


	protected void cleanUp() { }


	protected void handleModelEvent(ModelEvent event) { }


	public ArrayList getJournals() {
		return journals;
	}


	public void setJournals(ArrayList _journals) {
		journals = _journals;
	}


	class KeyPressListener extends KeyAdapter implements KeyListener {
		public void keyPressed(KeyEvent event) {
			int keyCode = event.getKeyCode();
			if (event.getModifiers() == 0) {
				if (keyCode == KeyEvent.VK_ENTER) {
					fireEvent(EVENT_OK);
				}
				//for some reason backspace wasn't working?!?!
				if(keyCode == KeyEvent.VK_BACK_SPACE){
					String pw = journalPasswordTextField.getText();
					if(pw.length()>0){
						journalPasswordTextField.setText(
							pw.substring(0,pw.length()-1)
						);
					}
				}
			}
			event.consume();
		}
	}
}
