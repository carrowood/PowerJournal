package com.cybertivity.powerjournal;

/**
 * Title:        PowerJournal
 * Description:  $Id: HtmlLib.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 15, 2001
 * @version 1.0
 */

public class HtmlLib {

	public final static String SINGLE_ENTRY_HTML = "<html>" + UtilLib.NEW_LINE
			 + "<head>" + UtilLib.NEW_LINE
			 + "<title></title>" + UtilLib.NEW_LINE
			 + "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=iso-8859-1\">" + UtilLib.NEW_LINE
			 + "</head>" + UtilLib.NEW_LINE
			 + "" + UtilLib.NEW_LINE
			 + "<body bgcolor=\"#FFFFFF\">" + UtilLib.NEW_LINE
			 + "<p align=\"center\"><font face=\"Arial, Helvetica, sans-serif\" size=\"4\"><b>@@JOURNAL_NAME@@</b></font></p>" + UtilLib.NEW_LINE
			 + "<table border=\"0\" cellspacing=\"10\" cellpadding=\"10\" align=\"center\">" + UtilLib.NEW_LINE
			 + "<tr> " + UtilLib.NEW_LINE
			 + "    <td><font size=\"2\">@@PREVIOUS_LINK@@</font></td>" + UtilLib.NEW_LINE
			 + "    <td> " + UtilLib.NEW_LINE
			 + "      <div align=\"center\"><font size=\"2\">@@INDEX_LINK@@</font></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td> " + UtilLib.NEW_LINE
			 + "      <div align=\"center\"><font size=\"2\">@@NEXT_LINK@@</font></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "</tr>" + UtilLib.NEW_LINE
			 + "</table>" + UtilLib.NEW_LINE
			 + "<p align=\"center\">&nbsp;</p>" + UtilLib.NEW_LINE
			 + "<table border=\"0\" align=\"center\" cellpadding=\"5\" cellspacing=\"5\" width=\"550\">" + UtilLib.NEW_LINE
			 + "<tr> " + UtilLib.NEW_LINE
			 + "    <td align=\"right\" valign=\"top\"> " + UtilLib.NEW_LINE
			 + "      <div align=\"right\"><b>Entry ID</b></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"100%\">@@ENTRY_ID@@</td>" + UtilLib.NEW_LINE
			 + "</tr>" + UtilLib.NEW_LINE
			 + "<tr> " + UtilLib.NEW_LINE
			 + "    <td align=\"right\" valign=\"top\"> " + UtilLib.NEW_LINE
			 + "      <div align=\"right\"><b>Private</b></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"100%\">@@ENTRY_PRIVATE@@</td>" + UtilLib.NEW_LINE
			 + "</tr>" + UtilLib.NEW_LINE
			 + "<tr> " + UtilLib.NEW_LINE
			 + "    <td align=\"right\" valign=\"top\"> " + UtilLib.NEW_LINE
			 + "      <div align=\"right\"><b>Date</b></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"100%\">@@ENTRY_DATE@@</td>" + UtilLib.NEW_LINE
			 + "</tr>" + UtilLib.NEW_LINE
			 + "<tr> " + UtilLib.NEW_LINE
			 + "    <td align=\"right\" valign=\"top\"> " + UtilLib.NEW_LINE
			 + "      <div align=\"right\"><b>Description</b></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"100%\">@@ENTRY_DESCRIPTION@@</td>" + UtilLib.NEW_LINE
			 + "</tr>" + UtilLib.NEW_LINE
			 + "<tr> " + UtilLib.NEW_LINE
			 + "    <td align=\"right\" valign=\"top\"> " + UtilLib.NEW_LINE
			 + "      <div align=\"right\"><b>Content</b></div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"100%\">@@ENTRY_CONTENT@@</td>" + UtilLib.NEW_LINE
			 + "</tr>" + UtilLib.NEW_LINE
			 + "</table>" + UtilLib.NEW_LINE
			 + "<p>&nbsp;</p>" + UtilLib.NEW_LINE
			 + "<p align=\"center\"><font face=\"Arial, Helvetica, sans-serif\" size=\"2\">Exported " + UtilLib.NEW_LINE
			 + "from <a href=\"http://powerjournal.sourceforge.net\">PowerJournal</a>!</font></p>" + UtilLib.NEW_LINE
			 + "</body>" + UtilLib.NEW_LINE
			 + "</html>"
			;

	public final static String INDEX_HTML = "<html>" + UtilLib.NEW_LINE
			 + "<head>" + UtilLib.NEW_LINE
			 + "<title></title>" + UtilLib.NEW_LINE
			 + "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=iso-8859-1\">" + UtilLib.NEW_LINE
			 + "</head>" + UtilLib.NEW_LINE
			 + "" + UtilLib.NEW_LINE
			 + "<body bgcolor=\"#FFFFFF\">" + UtilLib.NEW_LINE
			 + "<p align=\"center\"><font face=\"Arial, Helvetica, sans-serif\" size=\"4\"><b>@@JOURNAL_NAME@@</b></font></p>" + UtilLib.NEW_LINE
			 + "<p align=\"center\">@@ENTRYLIST@@</p>" + UtilLib.NEW_LINE
			 + "<p align=\"center\"><font face=\"Arial, Helvetica, sans-serif\" size=\"2\">Exported " + UtilLib.NEW_LINE
			 + "from <a href=\"http://powerjournal.sourceforge.net\">PowerJournal</a>!</font></p>" + UtilLib.NEW_LINE
			 + "</body>" + UtilLib.NEW_LINE
			 + "</html>" + UtilLib.NEW_LINE;

	public final static String INDEX_ALL_HTML = "";

	public final static String LINK_TABLE_HTML = "<table border=\"0\" align=\"center\" cellpadding=\"5\" cellspacing=\"5\" width=\"550\">" + UtilLib.NEW_LINE
			 + "  <tr> " + UtilLib.NEW_LINE
			 + "    <td align=\"right\" valign=\"top\"> " + UtilLib.NEW_LINE
			 + "      <div align=\"right\" width=\"5%\">@@ENTRY_ID@@</div>" + UtilLib.NEW_LINE
			 + "    </td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"40%\">@@ENTRY_DATE@@</td>" + UtilLib.NEW_LINE
			 + "    <td valign=\"top\" align=\"left\" width=\"55%\">@@ENTRY_DESCRIPTION@@</td>" + UtilLib.NEW_LINE
			 + "  </tr>" + UtilLib.NEW_LINE
			 + "</table>" + UtilLib.NEW_LINE;

}
