package com.cybertivity.powerjournal.gridpanel;
import java.util.ArrayList;
import javax.swing.JComponent;
import java.awt.GridBagConstraints;

/**
 * Title:        PowerJournal
 * Description:  $Id: GridPanelColumn.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 3, 2001
 * @version 1.0
 */

public class GridPanelColumn {

	public static final float RIGHT_ALIGNMENT = JComponent.RIGHT_ALIGNMENT;
	public static final float LEFT_ALIGNMENT = JComponent.LEFT_ALIGNMENT;
	public static final float TOP_ALIGNMENT = JComponent.TOP_ALIGNMENT;
	public static final float BOTTOM_ALIGNMENT = JComponent.BOTTOM_ALIGNMENT;
	public static final int EAST_ANCHOR = GridBagConstraints.EAST;
	public static final int WEST_ANCHOR = GridBagConstraints.WEST;
	public static final int NORTH_ANCHOR = GridBagConstraints.NORTH;
	public static final int SOUTH_ANCHOR = GridBagConstraints.SOUTH;
	public static final int VERTICAL_FILL = GridBagConstraints.VERTICAL;
	public static final int HORIZONTAL_FILL = GridBagConstraints.HORIZONTAL;
	public static final int NONE_FILL = GridBagConstraints.NONE;
	public static final int BOTH_FILL = GridBagConstraints.BOTH;


	private ArrayList contents = new ArrayList();


	public GridPanelColumn() { }


	public void add(JComponent component, boolean horizontalResizeArg, boolean verticalResizeArg) {
		contents.add(new GridComponent(component, horizontalResizeArg, verticalResizeArg));
	}


	public void add(int index, JComponent component, boolean horizontalResizeArg, boolean verticalResizeArg) {
		contents.add(index, new GridComponent(component, horizontalResizeArg, verticalResizeArg));
	}


	public void add(int index, JComponent component, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg) {
		contents.add(index, new GridComponent(component, horizontalResizeArg, verticalResizeArg, horizontalAlignmentArg, verticalAlignmentArg));
	}


	public void add(JComponent component, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg) {
		contents.add(new GridComponent(component, horizontalResizeArg, verticalResizeArg, horizontalAlignmentArg, verticalAlignmentArg));
	}
	public void add(JComponent component, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg,int gridBagConstraintsFill) {
		contents.add(new GridComponent(component, horizontalResizeArg, verticalResizeArg, horizontalAlignmentArg, verticalAlignmentArg,gridBagConstraintsFill));
	}
	public void add(JComponent component, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg,int gridBagConstraintsFill, int gridBagConstraintsAnchor) {
		contents.add(new GridComponent(component, horizontalResizeArg, verticalResizeArg, horizontalAlignmentArg, verticalAlignmentArg,gridBagConstraintsFill,gridBagConstraintsAnchor));
	}

	public int size() {
		return contents.size();
	}


	public GridComponent get(int index) {
		return (GridComponent) contents.get(index);
	}
}
