package com.cybertivity.powerjournal;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.*;
import com.cybertivity.powerjournal.framework.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: MultiEntryView.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 9, 2001
 * @version 1.0
 */

public class MultiEntryView extends EntryView implements ListSelectionListener, MouseListener {

	private String appName = "";
	private boolean guestMode = true;
	private JPanel panelTitle = null;
	private JPanel panelEntryGrid = null;
	private JPanel panelControl = null;
	private JTable table = null;
	private SortFilterModel sorter;
	private ArrayList entries = null;
	private HashMap buttons = new HashMap();
	public final static String EVENT_NEW = "New";
	public final static String EVENT_DELETE = "Delete";
	public final static String EVENT_VIEW_ENTRY = "View Entry";
	public final static String EVENT_VIEW_SELECTED = "View Selected";


	public MultiEntryView(String appNameArg, boolean guestModeArg, ArrayList entriesArg) {
		appName = appNameArg;
		guestMode = guestModeArg;
		entries = entriesArg;
		createWindow();
	}


	public void displayEntries(ArrayList entriesArg) {
		entries = entriesArg;
		createWindow();
		enableControls();
	}

	protected void setGuestMode(boolean guestModeArg){
		guestMode = guestModeArg;
	}


	protected String getSelectedEntryNumber() {
		// Get the data model for this table
		TableModel model = (TableModel) table.getModel();

		// Determine the selected item
		int row = table.getSelectedRow();
		if (row == -1) {
			return "";
		} else {
			Integer i = (Integer) model.getValueAt(row, 0);
			return i.toString();
		}
	}


	private void createWindow() {
		content.removeAll();
		BorderLayout layout = new BorderLayout();
		content.setLayout(layout);
		panelTitle = buildPanelTitle();
		panelEntryGrid = buildPanelEntryGrid();
		panelControl = buildPanelControl();
		content.add(panelTitle, BorderLayout.NORTH);
		content.add(panelEntryGrid, BorderLayout.CENTER);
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
		//create JPanel
		JPanel btnPanel = new JPanel();
		FlowLayout btnPanelLayout = new FlowLayout();
		btnPanel.setBorder(BorderFactory.createEtchedBorder());

		//create buttons
		JButton btnNew = makeButton(EVENT_NEW, EVENT_NEW, Color.blue);
		JButton btnDelete = makeButton(EVENT_DELETE, EVENT_DELETE, Color.red);
		JButton btnView = makeButton(EVENT_VIEW_SELECTED, EVENT_VIEW_SELECTED, Color.blue);
		btnNew.setToolTipText("Create a new entry");
		btnDelete.setToolTipText("Delete current entry");
		btnView.setToolTipText("View the selected entry");

		//add buttons
		btnPanel.add(btnView, null);
		btnPanel.add(btnNew, null);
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


	private JPanel buildPanelEntryGrid() {
		JPanel panelEntryGrid = null;
		BorderLayout layout = new BorderLayout();
		panelEntryGrid = new JPanel();
		panelEntryGrid.setLayout(layout);
		table = buildEntryGrid();
		JScrollPane scroll = new JScrollPane(table);
		panelEntryGrid.add(scroll, BorderLayout.CENTER);
		return panelEntryGrid;
	}


	private JTable buildEntryGrid() {
		DataModel model = new DataModel(entries);
		sorter = new SortFilterModel(model);
		//create table and set attributes
		JTable table = new JTable(sorter);
		table.setCellSelectionEnabled(false);
		table.setRowSelectionAllowed(true);
		table.setColumnSelectionAllowed(false);
		table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setAutoResizeMode(table.AUTO_RESIZE_LAST_COLUMN);
		table.setShowGrid(true);

		// Handle the listener
		ListSelectionModel selectionModel = table.getSelectionModel();
		selectionModel.addListSelectionListener(this);

		// Handle mouse events like double click
		table.addMouseListener(this);

		// set up double click handler for column headers
		sorter.addMouseListener(table);

		// Speed up the table by disabling tooltips
		// From the JTable FAQ at http://www.chka.de/swing/table/faq.html
		ToolTipManager.sharedInstance().unregisterComponent(table);
		ToolTipManager.sharedInstance().unregisterComponent(table.getTableHeader());

		//set coulumn attributes
		TableColumnModel columnModel = table.getColumnModel();
		for (int i = 0; i < model.getColumnCount(); i++) {
			TableColumn thisColumn = columnModel.getColumn(i);
			thisColumn.setPreferredWidth(model.getPreferredColumnWidth(i));
			thisColumn.setResizable(model.getIsColumnResizable(i));
		}
		return table;
	}



	// Handler for list selection changes
	// I do not think I wil be using this but I am leaving here for
	// future reference
	public void valueChanged(ListSelectionEvent event) {
		// See if this is a valid table selection
		if (event.getSource() == table.getSelectionModel()
				 && event.getFirstIndex() >= 0) {
			// Get the data model for this table
			TableModel model = (TableModel) table.getModel();

			// Determine the selected item
//			String string = (String) model.getValueAt(
//					table.getSelectedRow(),
//					table.getSelectedColumn());

			// Sometimes it will fire twice
			// However, you may also miss events by doing this!
			if (!event.getValueIsAdjusting()) {
				//System.out.println( "Value selected = " + string );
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
		if (buttons != null) {
			buttons.put(name, btn);
		}
		return btn;
	}


	protected void cleanUp() { }


	protected void enableControls() {
		buttonsSetEnabled(true);
	}


	protected void displayEntry(Entry displayEntry, boolean guestModeArg) { }


	protected void handleModelEvent(ModelEvent event) { }


	protected void displayEntry(Entry displayEntry, boolean guestModeArg, boolean isNewEntry) { }


	protected void disableControls() {
		buttonsSetEnabled(false);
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
			} else {
				btn.setEnabled(enable);
			}
		}
	}


	class DataModel extends AbstractTableModel {

		private ArrayList entriesToTabulate;
		public final static int columnNameIndex = 0;
		public final static int columnPreferredWidthIndex = 1;
		public final static int columnIsResizeableIndex = 2;
		public final static int columnClassTypeIndex = 3;
		private final Object[][] columns = {
				{"ID", new Integer(25), new Boolean(true), new Integer(0)},
				{"Private", new Integer(45), new Boolean(true), new Boolean(true)},
				{"Date", new Integer(150), new Boolean(true), ""},
				{"Desc", new Integer(400), new Boolean(true), ""}
				};


		public DataModel(ArrayList arg) {
			entriesToTabulate = arg;
		}


		public Class getColumnClass(int c) {
			return columns[c][columnClassTypeIndex].getClass();
		}


		public int getRowCount() {
			return entriesToTabulate.size();
		}


		public String getColumnName(int c) {
			return (String) columns[c][columnNameIndex];
		}


		public int getColumnCount() {
			return columns.length;
		}


		public int getPreferredColumnWidth(int col) {
			Integer value = (Integer) columns[col][columnPreferredWidthIndex];
			return value.intValue();
		}


		public boolean getIsColumnResizable(int col) {
			Boolean value = (Boolean) columns[col][columnIsResizeableIndex];
			return value.booleanValue();
		}


		public Object getValueAt(int row, int col) {
			Object returnString = "Error";
			Entry entry = (Entry) entries.get(row);
			try {
				if (col == 0) {
					returnString = new Integer(entry.getEntryNumber());
				} else if (col == 1) {
					returnString = new Boolean(entry.getEntryPrivate());
				} else if (col == 2) {
					SimpleDateFormat df = new SimpleDateFormat(Entry.DATE_FORMAT);
					returnString = df.format(new Date(entry.getEntryDate().getTime()));
				} else if (col == 3) {
					returnString = "" + entry.getEntryDescription();
				}
			} catch (NullPointerException npe) {
				returnString = "(Null)";
			}
			return returnString;
		}

	}


	class SortFilterModel extends AbstractTableModel {
		public SortFilterModel(TableModel m) {
			model = m;
			rows = new Row[model.getRowCount()];
			for (int i = 0; i < rows.length; i++) {
				rows[i] = new Row();
				rows[i].index = i;
			}
		}


		public void sort(int c) {
			sortColumn = c;
			Arrays.sort(rows);
			fireTableDataChanged();
		}


		public void addMouseListener(final JTable table) {
			table.getTableHeader().addMouseListener(
				new MouseAdapter() {
					public void mouseClicked(MouseEvent event) {
						// check for double click
//						if (event.getClickCount() < 2) {
//							return;
//						}

						// find column of click and
						int tableColumn
								 = table.columnAtPoint(event.getPoint());

						// translate to table model index and sort
						int modelColumn
								 = table.convertColumnIndexToModel(tableColumn);
						sort(modelColumn);
					}
				});
		}


		/*
		 *  compute the moved row for the three methods that access
		 *  model elements
		 */
		public Object getValueAt(int r, int c) {
			return model.getValueAt(rows[r].index, c);
		}


		public boolean isCellEditable(int r, int c) {
			return model.isCellEditable(rows[r].index, c);
		}


		public void setValueAt(Object aValue, int r, int c) {
			model.setValueAt(aValue, rows[r].index, c);
		}


		/*
		 *  delegate all remaining methods to the model
		 */
		public int getRowCount() {
			return model.getRowCount();
		}


		public int getColumnCount() {
			return model.getColumnCount();
		}


		public String getColumnName(int c) {
			return model.getColumnName(c);
		}


		public Class getColumnClass(int c) {
			return model.getColumnClass(c);
		}


		/*
		 *  this inner class holds the index of the model row
		 *  Rows are compared by looking at the model row entries
		 *  in the sort column
		 */
		private class Row implements Comparable {
			/**
			 */
			public int index;


			public int compareTo(Object other) {
				Row otherRow = (Row) other;
				Object a = model.getValueAt(index, sortColumn);
				Object b = model.getValueAt(otherRow.index, sortColumn);
				if (a instanceof Comparable) {
					return ((Comparable) a).compareTo(b);
				} else {
					return index - otherRow.index;
				}
			}
		}


		private TableModel model;
		private int sortColumn;
		private Row[] rows;
	}


	public void mouseClicked(MouseEvent e) {
		if (e.getClickCount() == 2) {
			Point p = e.getPoint();
			int row = table.rowAtPoint(p);
			int column = table.columnAtPoint(p);

			TableModel model = (TableModel) table.getModel();
			Integer lastEntryDoubleClicked = (Integer) model.getValueAt(table.getSelectedRow(), 0);
			fireEvent(MultiEntryView.EVENT_VIEW_ENTRY, lastEntryDoubleClicked.toString());
		}
	}


	public void mousePressed(MouseEvent e) { }


	public void mouseReleased(MouseEvent e) { }


	public void mouseEntered(MouseEvent e) { }


	public void mouseExited(MouseEvent e) { }
}
