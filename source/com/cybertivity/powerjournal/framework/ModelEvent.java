
package com.cybertivity.powerjournal.framework;

/**
 * Title:        PowerJournal
 * Description:  
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */



public class ModelEvent {
	private Object initiator = null;
	private String field = "";
	private Object value = "";


	/**
	 *  Constructor for the ModelEvent object
	 *
	 * @param  initiator  Object that initiated the change
	 * @param  field      The field that has change
	 * @param  value      The new value of the field
	 */
	public ModelEvent(Object initiator, String field, Object value) {
		this.initiator = initiator;
		this.field = field;
		this.value = value;
	}


	/**
	 *  Gets the Initiator attribute of the ModelEvent object
	 *
	 * @return    The Initiator value
	 */
	public Object getInitiator() {
		return initiator;
	}


	/**
	 *  Gets the Field attribute of the ModelEvent object
	 *
	 * @return    The Field value
	 */
	public String getField() {
		return field;
	}


	/**
	 *  Gets the Value attribute of the ModelEvent object
	 *
	 * @return    The Value value
	 */
	public Object getValue() {
		return value;
	}
}

