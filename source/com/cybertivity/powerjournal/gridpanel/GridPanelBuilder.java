package com.cybertivity.powerjournal.gridpanel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Title:        PowerJournal
 * Description:  $Id: GridPanelBuilder.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Takes an array of GridPanelColumns and lays them out on a JPanel from left to
 * right. Each JComponent in the column is a row.
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 24, 2001
 * @version 1.0
 */

public class GridPanelBuilder {

	private static void assertEqualSizes(ArrayList columnArray) throws GridPanelException {
		if (columnArray.size() > 0) {
			int sizeOfFirstColumn = 0;
			for (int i = 0; i < columnArray.size(); i++) {
				GridPanelColumn gridPanelColumn = (GridPanelColumn) columnArray.get(i);
				if (i == 0) {
					sizeOfFirstColumn = gridPanelColumn.size();
				}
				if (gridPanelColumn.size() != sizeOfFirstColumn) {
					throw new GridPanelException("All GridPanelColumns must be the same size");
				}
			}
		}
	}

	public static JPanel createGridPanel(Insets insets, ArrayList columnArray,
			JPanel buttonPanel, String buttonPanelPosition,JPanel labelPanel, String labelPanelPosition) throws GridPanelException {
		JPanel outerPanel = new JPanel(new BorderLayout());
		JPanel centerPanel = createCenterPanel(insets, columnArray);
		outerPanel.add(centerPanel, BorderLayout.CENTER);
		if (buttonPanel != null) {
			outerPanel.add(buttonPanel, buttonPanelPosition);
		}
		if (labelPanel != null) {
			outerPanel.add(labelPanel, labelPanelPosition);
		}
		return outerPanel;
	}

	public static JPanel createGridPanel(Insets insets, ArrayList columnArray,
			JPanel buttonPanel, String buttonPanelPosition) throws GridPanelException {
		JPanel outerPanel = new JPanel(new BorderLayout());
		JPanel centerPanel = createCenterPanel(insets, columnArray);
		outerPanel.add(centerPanel, BorderLayout.CENTER);
		if (buttonPanel != null) {
			outerPanel.add(buttonPanel, buttonPanelPosition);
		}
		return outerPanel;
	}


	public static JPanel createGridPanel(Insets insets, ArrayList columnArray) throws GridPanelException {
		JPanel outerPanel = new JPanel(new BorderLayout());
		JPanel centerPanel = createCenterPanel(insets, columnArray);
		outerPanel.add(centerPanel, BorderLayout.CENTER);
		return createGridPanel(insets, columnArray, null, null);
	}


	private static JPanel createCenterPanel(Insets insets, ArrayList columnArray) throws GridPanelException {
		GridBagLayout gbl = new GridBagLayout();
		JPanel contents = new JPanel(gbl);
		GridBagConstraints gbc = null;
		gbc = new GridBagConstraints();
		gbc.insets = insets;
		assertEqualSizes(columnArray);
		for (int i = 0; i < columnArray.size(); i++) {
			GridPanelColumn gridPanelColumn = (GridPanelColumn) columnArray.get(i);
			contents = addGridPanel(gridPanelColumn, i, contents, gbc, gbl);
		}
		return contents;
	}


	private static JPanel addGridPanel(GridPanelColumn gridPanelColumn, int horizontalPosition, JPanel panel, GridBagConstraints gbc, GridBagLayout gbl) {
		for (int i = 0; i < gridPanelColumn.size(); i++) {
			GridComponent gridComponent = gridPanelColumn.get(i);
			gbc.gridx = horizontalPosition;
			gbc.gridy = i;
			if (gridComponent.getHorizontalResize()) {
				gbc.weightx = 1.0;
			} else {
				gbc.weightx = 0.0;
			}
			if (gridComponent.getVerticalResize()) {
				gbc.weighty = 1.0;
			} else {
				gbc.weighty = 0.0;
			}
			JComponent component = gridComponent.getJComponent();
			component.setAlignmentX(gridComponent.getHorizontalAlignment());
			component.setAlignmentY(gridComponent.getVerticalAlignment());
			gbc.anchor = gridComponent.getGridBagConstraintsAnchor();
			gbc.fill = gridComponent.getGridBagConstraintsFill();
			gbl.setConstraints(component, gbc);
			panel.add(component);
		}
		return panel;
	}
}
