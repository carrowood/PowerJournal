package com.cybertivity.powerjournal;
import java.awt.BorderLayout;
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

/**
 * Title:        PowerJournal
 * Description:  $Id: SingleEntryView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 9, 2001
 * @version 1.0
 */

public class SingleEntryView extends EntryView {

	private JPanel panelTitle = null;
	private JPanel panelEntry = null;
	private JPanel panelControl = null;
	private HashMap buttons = new HashMap();
	private JLabel lblEntryNumber = null;
	private JLabel lblPosition = null;
	private JLabel lblJournalName = null;
	private JTextField txtDate = null;
	private JTextArea txtEntryContents = null;
	private JTextField txtEntryDesc = null;
	private JCheckBox chkPrivate = null;
	public final static String NEW_ENTRY_NUMBER_LABEL = "(NEXT)";
	public final static String INITIAL_ENTRY_NUMBER = "";
	public final static String EVENT_NEW = "New";
	public final static String EVENT_PREVIOUS = "Prev.";
	public final static String EVENT_LAST = "Last";
	public final static String EVENT_FIRST = "First";
	public final static String EVENT_NEXT = "Next";
	public final static String EVENT_DELETE = "Delete";
	public final static String EVENT_RELOAD = "Reload";
	public final static String EVENT_VIEW_ALL = "View All";
	private String appName = "";
	private boolean guestMode = true;
	private Entry lastDisplayedEntry = null;

	public SingleEntryView(String appNameArg, boolean guestModeArg) {
		appName = appNameArg;
		guestMode = guestModeArg;
		createWindow();
	}


	protected void cleanUp() { }


	protected void handleModelEvent(ModelEvent event) { }


	protected void displayEntries(ArrayList entries) { }


	private void createWindow() {
		content.removeAll();
		BorderLayout layout = new BorderLayout();
		content.setLayout(layout);
		panelTitle = buildPanelTitle();
		panelEntry = buildPanelEntry();
		panelControl = buildPanelControl();
		content.add(panelTitle, BorderLayout.NORTH);
		content.add(panelEntry, BorderLayout.CENTER);
		content.add(panelControl, BorderLayout.SOUTH);
	}


	private JPanel buildPanelTitle() {
		JPanel panel = new JPanel();
		BorderLayout layout = new BorderLayout();
		JLabel labelTitle = new JLabel();
		labelTitle.setFont(new java.awt.Font("SansSerif", 1, 20));
		labelTitle.setHorizontalAlignment(SwingConstants.CENTER);
		labelTitle.setHorizontalTextPosition(SwingConstants.CENTER);
		labelTitle.setText(appName);
		panel.add(labelTitle, BorderLayout.CENTER);
		return panel;
	}


	private JPanel buildPanelControl() {
		//create buttons
		JButton btnPrev = makeButton("<.", EVENT_PREVIOUS, Color.magenta);
		JButton btnNext = makeButton(">", EVENT_NEXT, Color.magenta);
		JButton btnFirst = makeButton("<<", EVENT_FIRST, Color.magenta);
		JButton btnLast = makeButton(">>", EVENT_LAST, Color.magenta);
		JButton btnNew = makeButton(EVENT_NEW, EVENT_NEW, Color.blue);
		JButton btnDelete = makeButton(EVENT_DELETE, EVENT_DELETE, Color.red);
		JButton btnReload = makeButton(EVENT_RELOAD, EVENT_RELOAD, Color.blue);
		JButton btnViewAll = makeButton(EVENT_VIEW_ALL, EVENT_VIEW_ALL, Color.blue);
		btnPrev.setToolTipText("Previous Entry");
		btnNext.setToolTipText("Next Entry");
		btnFirst.setToolTipText("First Entry");
		btnLast.setToolTipText("Last Entry");
		btnNew.setToolTipText("Create a new entry");
		btnDelete.setToolTipText("Delete current entry");
		btnReload.setToolTipText("Cancel changes and the reload current entry.");
		btnViewAll.setToolTipText("View a summary of all entries in this journal");
		//create JPanel and add buttons
		JPanel btnPanel = new JPanel();
		FlowLayout btnPanelLayout = new FlowLayout();
		btnPanel.setBorder(BorderFactory.createEtchedBorder());
		btnPanel.setLayout(btnPanelLayout);
		btnPanel.add(btnFirst, null);
		btnPanel.add(btnPrev, null);
		btnPanel.add(btnNext, null);
		btnPanel.add(btnLast, null);
		btnPanel.add(btnViewAll, null);
		btnPanel.add(btnNew, null);
		btnPanel.add(btnReload, null);
		btnPanel.add(btnDelete, null);
		//create Jpanel for copyright info
		JPanel copyrightPanel = new JPanel();
		JLabel copyrightLabel = new JLabel("© 2001-2004 Chris Arrowood");
		copyrightLabel.setForeground(Color.darkGray);
		copyrightPanel.add(copyrightLabel);
		//glue all of it together
		JPanel panel = new JPanel();
		BorderLayout layout = new BorderLayout();
		panel.setLayout(layout);
		panel.add(btnPanel, BorderLayout.CENTER);
		panel.add(copyrightPanel, BorderLayout.SOUTH);
		return panel;
	}


	private JPanel buildPanelEntry() {
		JPanel panel = null;
		try {
			Insets insets = new Insets(2, 10, 0, 2);
			GridPanelColumn leftColumn = createLabelColumn();
			GridPanelColumn rightColumn = createTextBoxesColumn();
			ArrayList columns = new ArrayList();
			columns.add(0, leftColumn);
			columns.add(1, rightColumn);
			panel = GridPanelBuilder.createGridPanel(insets, columns);
			panel.setBorder(BorderFactory.createEtchedBorder());
		} catch (GridPanelException ex) {
			panel = new JPanel();
		}
		return panel;
	}



	private GridPanelColumn createTextBoxesColumn() {
		//create text boxes
		lblPosition = new JLabel("");
		lblJournalName = new JLabel("");
		lblEntryNumber = new JLabel(INITIAL_ENTRY_NUMBER);
		txtDate = new JTextField(17);
		txtEntryContents = new JTextArea("", 17, 45);
		txtEntryDesc = new JTextField(40);
		chkPrivate = new JCheckBox();
		//set up text area
		txtEntryContents.setBorder(txtEntryDesc.getBorder());
		txtEntryContents.setFont(txtEntryDesc.getFont());
		txtEntryContents.setWrapStyleWord(true);
		txtEntryContents.setLineWrap(true);
		//add to column
		GridPanelColumn column = new GridPanelColumn();
		column.add(lblJournalName, true, false);
		column.add(lblPosition, true, false);
		column.add(lblEntryNumber, true, false);
		column.add(chkPrivate, true, false);
		column.add(txtDate, true, false);
		column.add(txtEntryDesc, true, false);
		column.add(createEntryContentsPanel(txtEntryContents), true, true);
		return column;
	}


	private GridPanelColumn createLabelColumn() {
		GridPanelColumn column = new GridPanelColumn();
		float hAlign = GridPanelColumn.RIGHT_ALIGNMENT;
		float vAlign = GridPanelColumn.TOP_ALIGNMENT;
		int fill = GridPanelColumn.NONE_FILL;
		int anchor = GridPanelColumn.EAST_ANCHOR;
		JLabel jLabelJournal = new JLabel("Journal:");
		JLabel jLabelPostition = new JLabel("Postition:");
		JLabel jLabelID = new JLabel("ID:");
		JLabel jLabelPrivate = new JLabel("Private:");
		JLabel jLabelDate = new JLabel("Date:");
		JLabel jLabelDescription = new JLabel("Description:");
		JLabel jLabelEntry = new JLabel("Entry:");
		column.add(jLabelJournal, false, false, hAlign, vAlign, fill, anchor);
		column.add(jLabelPostition, false, false, hAlign, vAlign, fill, anchor);
		column.add(jLabelID, false, false, hAlign, vAlign, fill, anchor);
		column.add(jLabelPrivate, false, false, hAlign, vAlign, fill, anchor);
		column.add(jLabelDate, false, false, hAlign, vAlign, fill, anchor);
		column.add(jLabelDescription, false, false, hAlign, vAlign, fill, anchor);
		column.add(jLabelEntry, false, false, hAlign, vAlign, fill, anchor);
		return column;
	}


	private JPanel createEntryContentsPanel(JTextArea textInputArea) {
		JPanel textEntryPanel = new JPanel();
		textInputArea.setEditable(true);
		JScrollPane textScroller = new JScrollPane(textInputArea);
		textScroller.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		textScroller.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		textEntryPanel.setLayout(new BorderLayout());
		textEntryPanel.add(textScroller, BorderLayout.CENTER);
		return textEntryPanel;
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
		if (buttons != null) {
			buttons.put(name, btn);
		}
		return btn;
	}


	protected void displayEntry(Entry displayEntry, boolean guestModeArg, boolean isNewEntry) {
		guestMode = guestModeArg;
		if (displayEntry != null) {
			if (isNewEntry) {
				lblEntryNumber.setText(NEW_ENTRY_NUMBER_LABEL);
				lblPosition.setText("(New)");
			} else {
				lblEntryNumber.setText("" + displayEntry.getEntryNumber());
				lblPosition.setText(displayEntry.getEntryPositionMemo());
			}
			txtDate.setText(displayEntry.getEntryDateAsString());
			txtEntryContents.setText(displayEntry.getEntryContents());
			txtEntryDesc.setText(displayEntry.getEntryDescription());
			chkPrivate.setSelected(displayEntry.getEntryPrivate());
			lblJournalName.setText(displayEntry.getJournalName().replace('_', ' '));
			if (isNewEntry) {
				txtEntryDesc.requestFocus();
			}
			lastDisplayedEntry = displayEntry;
		} else {
			displayEntry(new Entry("", ""), guestMode, true);
			if (guestMode) {
				Dialogs.showError(content, "Entry not found", "The entry you specified does not exist.");
			} else {
				Dialogs.showError(content, "Entry not found", "The entry you specified does not exist. A new one has been created for you.");
			}
		}
		enableControls();
	}


	private void buttonsSetEnabled(boolean enable) {
		Set set = buttons.keySet();
		Iterator iter = set.iterator();
		while (iter.hasNext()) {
			String name = (String) iter.next();
			JButton btn = (JButton) buttons.get(name);
			if (guestMode && (name.equals(EVENT_NEW))) {
				btn.setEnabled(false);
			} else if (guestMode && (name.equals(EVENT_DELETE))) {
				btn.setEnabled(false);
			} else if (guestMode && (name.equals(EVENT_RELOAD))) {
				btn.setEnabled(false);
			} else {
				btn.setEnabled(enable);
			}
		}
	}


	protected void enableControls() {
		txtDate.enable();
		txtEntryContents.enable();
		txtEntryDesc.enable();
		buttonsSetEnabled(true);
		chkPrivate.setEnabled(!guestMode);
		txtDate.setEditable(!guestMode);
		txtEntryContents.setEditable(!guestMode);
		txtEntryDesc.setEditable(!guestMode);
	}


	protected void disableControls() {
		txtDate.disable();
		txtEntryContents.disable();
		txtEntryDesc.disable();
		buttonsSetEnabled(false);
	}


	protected void displayEntry(Entry entry, boolean guestMode) {
		displayEntry(entry, guestMode, false);
	}


	public String getDisplayedEntryDescription() {
		return txtEntryDesc.getText();
	}


	public String getDisplayedEntryDate() {
		return txtDate.getText();
	}


	public String getDisplayedEntryContents() {
		return txtEntryContents.getText();
	}


	protected String getSelectedEntryNumber() {
		return lblEntryNumber.getText();
	}


	public String getDisplayedJournalName() {
		return lblJournalName.getText();
	}


	public boolean getDisplayedEntryIsPrivate() {
		return chkPrivate.isSelected();
	}

/**
 *  This returns the last entry that this view was asked to display.  It does
 *  not reflect any changes that might have been made to it in the GUI text
 *  boxes.  It is useful to compare the values of the textboxes against this
 *  to see if it has changes and needs saving.
 */
	public Entry getLastDisplayedEntry(){
		return lastDisplayedEntry;
	}

}
