/**
 * Title:        PowerJournal
 * Description:  
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

package com.cybertivity.powerjournal.framework;



public class ViewEvent {
	private Object initiator = null;
	private String field = "";
	private Object value = "";


	/**
	 *  Constructor for the ViewEvent object
	 *
	 * @param  initiator  Object that initiated the change
	 * @param  field      The field that has change
	 * @param  value      The new value of the field
	 */
	public ViewEvent(Object initiator, String field, Object value) {
		this.initiator = initiator;
		this.field = field;
		this.value = value;
	}


	/**
	 *  Gets the Initiator attribute of the ViewEvent object
	 *
	 * @return    The Initiator value
	 */
	public Object getInitiator() {
		return initiator;
	}


	/**
	 *  Gets the field attribute of the ViewEvent object
	 *
	 * @return    The field that is being changed
	 */
	public String getField() {
		return field;
	}


	/**
	 *  Gets the value attribute of the ViewEvent object
	 *
	 * @return    The new value pf the changed field
	 */
	public Object getValue() {
		return value;
	}
}

