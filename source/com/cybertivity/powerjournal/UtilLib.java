package com.cybertivity.powerjournal;
import java.util.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: UtilLib.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 4, 2001
 * @version 1.0
 */

public class UtilLib {

	public final static String NEW_LINE = System.getProperty("line.separator");


	/**
	 * determine if the supplied string contains alpha or numeric (A-Z,0-9) only.
	 * Creation date: unknown
	 *
	 * @param str The string to test
	 * @param fAllowSpaces Determines whether spaces are valid
	 * @return boolean
	 */
	public final static boolean isAlphaNumeric(String str, boolean fAllowSpaces) {
		int ich;
		int ichMax = str.length();
		char ch;
		StringBuffer sb = new StringBuffer(str);
		for (ich = 0; ich < ichMax; ich++) {
			ch = sb.charAt(ich);
			if ((ch >= 'A') && (ch <= 'Z')) {
				continue;
			} else if ((ch >= 'a') && (ch <= 'z')) {
				continue;
			} else if ((ch >= '0') && (ch <= '9')) {
				continue;
			} else if (fAllowSpaces && (ch == ' ')) {
				continue;
			} else {
				return false;
			}
		}
		return true;
	}


	/**
	 * Determine if the supplied string contains alpha (A-Z) only
	 * Creation date: unknown
	 *
	 * @param str The string to test
	 * @param fAllowSpaces Determines whether spaces are valid
	 * @return boolean
	 */
	public final static boolean isAlpha(String str, boolean fAllowSpaces) {
		int ich;
		int ichMax = str.length();
		char ch;
		StringBuffer sb = new StringBuffer(str);
		for (ich = 0; ich < ichMax; ich++) {
			ch = sb.charAt(ich);
			if ((ch >= 'A') && (ch <= 'Z')) {
				continue;
			} else if ((ch >= 'a') && (ch <= 'z')) {
				continue;
			} else if (fAllowSpaces && (ch == ' ')) {
				continue;
			} else {
				return false;
			}
		}
		return true;
	}


	/**
	 * Converts a set of strings to a single line of CSV values
	 * Replaces double quotes with single quotes
	 *
	 * @param stringSet The Set of string we wish to convert
	 * @param newLineReplacement Description of the Parameter
	 * @param commaReplacement Description of the Parameter
	 * @return A string of csv values
	 */

	public final static String convertToCSV(ArrayList stringSet, String newLineReplacement,
			String commaReplacement) {
		StringBuffer sb = new StringBuffer();

		Iterator iter = stringSet.iterator();
		while (iter.hasNext()) {
			String value = (String) iter.next();
			value=replaceAllOccurances(value, "\n", newLineReplacement);
			value=replaceAllOccurances(value, ",", commaReplacement);
			sb.append(value + ",");
		}
		//remove last comma
		sb.deleteCharAt(sb.length() - 1);
		sb.append(NEW_LINE);
		return sb.toString();
	}


	public final static String replaceAllOccurances(String stringToFix, String stringToFind, String replacementString) {
		//make sure we do not get into endless loop
		if (replacementString.indexOf(stringToFind)>=0) {
			return null;
		}
		while (stringToFix.indexOf(stringToFind) >= 0) {
			int index = stringToFix.indexOf(stringToFind);
			stringToFix = stringToFix.substring(0, index) + replacementString + stringToFix.substring(index + stringToFind.length(), stringToFix.length());
		}
		return stringToFix;
	}

/**
 * Sets the new char in given text to that of the system
 */

	public final static String fixNewLines(String stringToFix){
		stringToFix = replaceAllOccurances(stringToFix,"\r\n","<NEWLINE>");
		stringToFix = replaceAllOccurances(stringToFix,"\n","<NEWLINE>");
		stringToFix = replaceAllOccurances(stringToFix,"<NEWLINE>",NEW_LINE);
		return stringToFix;
	}
}
