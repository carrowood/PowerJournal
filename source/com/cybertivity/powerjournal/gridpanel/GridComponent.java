package com.cybertivity.powerjournal.gridpanel;
import java.awt.GridBagConstraints;
import javax.swing.JComponent;

/**
 * Title:        PowerJournal
 * Description:  $Id: GridComponent.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 24, 2001
 * @version 1.0
 */

public class GridComponent {

	private JComponent component;
	private boolean verticalResize;
	private boolean horizontalResize;
	private float horizontalAlignment = JComponent.LEFT_ALIGNMENT;
	private float verticalAlignment = JComponent.CENTER_ALIGNMENT;
	private int gridBagConstraintsFill = GridBagConstraints.BOTH;
	private int gridBagConstraintsAnchor = GridBagConstraints.EAST;


	public GridComponent(JComponent componentArg, boolean horizontalResizeArg, boolean verticalResizeArg) {
		component = componentArg;
		verticalResize = verticalResizeArg;
		horizontalResize = horizontalResizeArg;
	}


	public GridComponent(JComponent componentArg, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg) {
		component = componentArg;
		verticalResize = verticalResizeArg;
		horizontalResize = horizontalResizeArg;
		horizontalAlignment = horizontalAlignmentArg;
		verticalAlignment = verticalAlignmentArg;
	}

	public GridComponent(JComponent componentArg, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg, int gridBagConstraintsFillArg) {
		component = componentArg;
		verticalResize = verticalResizeArg;
		horizontalResize = horizontalResizeArg;
		horizontalAlignment = horizontalAlignmentArg;
		verticalAlignment = verticalAlignmentArg;
		gridBagConstraintsFill=gridBagConstraintsFillArg;
	}

	public GridComponent(JComponent componentArg, boolean horizontalResizeArg, boolean verticalResizeArg, float horizontalAlignmentArg, float verticalAlignmentArg, int gridBagConstraintsFillArg, int gridBagConstraintsAnchorArg) {
		component = componentArg;
		verticalResize = verticalResizeArg;
		horizontalResize = horizontalResizeArg;
		horizontalAlignment = horizontalAlignmentArg;
		verticalAlignment = verticalAlignmentArg;
		gridBagConstraintsFill=gridBagConstraintsFillArg;
		gridBagConstraintsAnchor=gridBagConstraintsAnchorArg;
	}


	public boolean getVerticalResize() {
		return verticalResize;
	}


	public boolean getHorizontalResize() {
		return horizontalResize;
	}


	public JComponent getJComponent() {
		return component;
	}


	public float getHorizontalAlignment() {
		return horizontalAlignment;
	}



	public float getVerticalAlignment() {
		return verticalAlignment;
	}


	public int getGridBagConstraintsFill() {
		return gridBagConstraintsFill;
	}
	public int getGridBagConstraintsAnchor() {
		return gridBagConstraintsAnchor;
	}

}
