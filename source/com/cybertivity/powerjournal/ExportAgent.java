package com.cybertivity.powerjournal;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import com.cybertivity.powerjournal.database.DBException;
import com.cybertivity.powerjournal.framework.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: ExportAgent.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created December 16, 2001
 * @version 1.0
 */

public class ExportAgent {

	public final static String HTML_PATH = "/com/cybertivity/powerjournal/resources/html";
	private File indexTemplate = null;
	private File entryTemplate = null;
//	private File allEntriesTemplate = null;
	private File linkTableTemplate = null;
	public final static String FILE_SEPARATOR = System.getProperty("file.separator");
	public String templateDirPath = "";
	public String powerJournalDir = null;
	public final static String ERROR_TITLE_EXPORT = "Export Error";
	public JFrame content = null;
	private final static String entryPageNamePrefix = "entry_";
	private final static String entryPageNameSuffix = ".html";
	public final static String TAG_JOURNAL_NAME = "@@JOURNAL_NAME@@";
	public final static String TAG_LINK_PREVIOUS = "@@PREVIOUS_LINK@@";
	public final static String TAG_LINK_NEXT = "@@NEXT_LINK@@";
	public final static String TAG_ENTRY_LIST = "@@ENTRYLIST@@";
	public final static String TAG_ENTRY_ID = "@@ENTRY_ID@@";
	public final static String TAG_ENTRY_PRIVATE = "@@ENTRY_PRIVATE@@";
	public final static String TAG_ENTRY_DATE = "@@ENTRY_DATE@@";
	public final static String TAG_ENTRY_DESCRIPTION = "@@ENTRY_DESCRIPTION@@";
	public final static String TAG_ENTRY_CONTENTS = "@@ENTRY_CONTENT@@";
	public final static String TAG_LINK_INDEX = "@@INDEX_LINK@@";
	private final static String TAG_HTML_TITLE_BEGIN = "<title>";
	private final static String TAG_HTML_TITLE_END = "</title>";
	private final static String TEXT_CR_LF = "\r\n";
	private final static String TEXT_LF = "\n";
	private final static String HTML_ANCHOR_OPEN_BEGIN = "<a href=\"";
	private final static String HTML_ANCHOR_OPEN_END = "\">";
	private final static String HTML_ANCHOR_CLOSE = "</a>";
	private final static String HTML_BREAK = "<br>";
	private final static String DIALOG_SUCCESS_TITLE = "Success";
	private final static String DIALOG_SUCCESS_MSG = "Export Complete!";
	private final static String DIALOG_CANCELED_TITLE = "Canceled";
	private final static String DIALOG_CANCELED_MSG = "Export Canceled!";


	public ExportAgent(String powerJournalDirArg, JFrame parent) {
		content = parent;
		powerJournalDir = powerJournalDirArg;
		templateDirPath = powerJournalDir + FILE_SEPARATOR + "templates";
		exportTemplates();
	}



	private File getExportDir(String filename) {
		JFileChooser fc = new JFileChooser();
		fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
		fc.setSelectedFile(new File(powerJournalDir + FILE_SEPARATOR + filename));
		int returnVal = fc.showSaveDialog(content);
		if (returnVal == JFileChooser.APPROVE_OPTION) {
			return fc.getSelectedFile();
		} else {
			return null;
		}
	}


	private File getExportDir2(String filename) {
		JFileChooser fc = new JFileChooser();
		fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		fc.setSelectedFile(new File(powerJournalDir + FILE_SEPARATOR + filename));
		int returnVal = fc.showDialog(content,"Select directory");
		if (returnVal == JFileChooser.APPROVE_OPTION) {
			return fc.getSelectedFile();
		} else {
			return null;
		}
	}

	private void exportTemplates() {
		//make sure template dir exists
		File templateDir = new File(templateDirPath);
		if (!templateDir.exists()) {
			templateDir.mkdir();
		}

		//make sure templates exist on disk
		indexTemplate = new File(templateDirPath + FILE_SEPARATOR + "index.html");
		createTemplate(indexTemplate, HtmlLib.INDEX_HTML);

		entryTemplate = new File(templateDirPath + FILE_SEPARATOR + "entry.html");
		createTemplate(entryTemplate, HtmlLib.SINGLE_ENTRY_HTML);

//		allEntriesTemplate = new File(templateDirPath + FILE_SEPARATOR + "index-all.html");
//		createTemplate(allEntriesTemplate, HtmlLib.INDEX_ALL_HTML);

		linkTableTemplate = new File(templateDirPath + FILE_SEPARATOR + "link-table.html");
		createTemplate(linkTableTemplate, HtmlLib.LINK_TABLE_HTML);
	}


	private void createTemplate(File template, String templateContents) {
		try {
			if (!template.exists()) {
				FileOutputStream out = new FileOutputStream(template.getAbsolutePath(), false);
				out.write(templateContents.getBytes());
				out.close();
			}
		} catch (FileNotFoundException e) {
		} catch (IOException e) {
		}
	}


	private String getTemplateContents(String templatePath) {
		String line;
		String fileContents = "";
		try {
			BufferedReader bufferedreader = new BufferedReader(new FileReader(templatePath));
			while ((line = bufferedreader.readLine()) != null) {
				fileContents += line + UtilLib.NEW_LINE;
			}
			bufferedreader.close();
		} catch (FileNotFoundException e) {
			return null;
		} catch (IOException e) {
			return null;
		}
		return fileContents;
	}



	public void exportHTML(ArrayList entries, String currentJournalName) {
		try {
			StringBuffer sb = new StringBuffer();
			String exportSubDirPath = "entries";
			String containingDirName = "Journal_Entries";
			File exportDir = getExportDir2("export");
			if (exportDir == null) {
				Dialogs.showInformation(content, DIALOG_CANCELED_TITLE, DIALOG_CANCELED_MSG);
			} else {
				//get templates from disk
				HashMap templateContents = loadTemplateContents();
				String indexTemplateContents = (String) templateContents.get(indexTemplate);
//				String indexAllTemplateContents = (String) templateContents.get(allEntriesTemplate);
				String entriesTemplateContents = (String) templateContents.get(entryTemplate);
				//both index and index-all will use the linkTableTemplateContents
				String linkTableTemplateContents = (String) templateContents.get(linkTableTemplate);

				//make subdir
				File topDir = makeExportSubDir(exportDir.getCanonicalPath() + FILE_SEPARATOR + containingDirName);
				File exportSubDir = makeExportSubDir(exportDir.getCanonicalPath() + FILE_SEPARATOR 
					+ containingDirName + FILE_SEPARATOR +  exportSubDirPath);

				//loop the entries
				Integer previousEntryNumber = null;
				Integer nextEntryNumber = null;
				String linkTableForIndex = "";
				for (int i = 0; i < entries.size(); i++) {
					Entry entry = (Entry) entries.get(i);
					String html = entriesTemplateContents;
					String nextLinkText = getNextLinkText(i, entries);
					html = parseExportTags(html, previousEntryNumber, nextLinkText, currentJournalName, entry);
					previousEntryNumber = new Integer(entry.getEntryNumber());

					//create index for the index.html page
					linkTableForIndex += linkTableTemplateContents;
					linkTableForIndex = (makeLinkTableForIndex(linkTableForIndex, exportSubDirPath, linkTableTemplateContents, currentJournalName, entry));

					//write entry page
					FileOutputStream out = new FileOutputStream(exportSubDir.getAbsolutePath() + FILE_SEPARATOR + entryPageNamePrefix + entry.getEntryNumber() + entryPageNameSuffix, false);
					out.write(html.getBytes());
					out.close();
				}
				//write index.html page
				indexTemplateContents = UtilLib.replaceAllOccurances(indexTemplateContents, TAG_JOURNAL_NAME, currentJournalName);
				indexTemplateContents = UtilLib.replaceAllOccurances(indexTemplateContents, TAG_ENTRY_LIST, linkTableForIndex);
				FileOutputStream out = new FileOutputStream(exportDir.getAbsolutePath() + FILE_SEPARATOR 
					+ containingDirName + FILE_SEPARATOR + "index.html", false);
				out.write(indexTemplateContents.getBytes());
				out.close();

				Dialogs.showInformation(content, DIALOG_SUCCESS_TITLE, DIALOG_SUCCESS_MSG);
			}
		} catch (FileNotFoundException e) {
			Dialogs.showError(content, ERROR_TITLE_EXPORT, e.getMessage());
		} catch (IOException e) {
			Dialogs.showError(content, ERROR_TITLE_EXPORT, e.getMessage());
		}
	}


	private String makeLinkTableForIndex(String html, String exportSubDirPath, String linkTableTemplateContents, String currentJournalName, Entry entry) {
		if (html.length() <= 0) {
			html = linkTableTemplateContents;
		}
		String link = "<a name=\""+entry.getEntryNumber()+"\"></a>"
				 + HTML_ANCHOR_OPEN_BEGIN + exportSubDirPath + "/"
				 + entryPageNamePrefix + entry.getEntryNumber()
				 + entryPageNameSuffix + HTML_ANCHOR_OPEN_END
				 + entry.getEntryNumber() + HTML_ANCHOR_CLOSE;
		html = UtilLib.replaceAllOccurances(html, TAG_ENTRY_ID, link);
		html = parseExportTags(html, null, "", currentJournalName, entry);
		return html;
	}


	private File makeExportSubDir(String exportDir) {
		//make sure export dir exists
		File exportSubDir = new File(exportDir);
		if (!exportSubDir.exists()) {
			exportSubDir.mkdir();
		}
		return exportSubDir;
	}


	private HashMap loadTemplateContents() {
		HashMap html = new HashMap();
		String indexTemplateContents = getTemplateContents(indexTemplate.getAbsolutePath());
//		String allEntriesTemplateContents = getTemplateContents(allEntriesTemplate.getAbsolutePath());
		String entryTemplateContents = getTemplateContents(entryTemplate.getAbsolutePath());
		String linkTableTemplateContents = getTemplateContents(linkTableTemplate.getAbsolutePath());

		//make sure we didnt encounter error loading them
		if (indexTemplateContents == null) {
			indexTemplateContents = HtmlLib.INDEX_HTML;
		}
//		if (allEntriesTemplateContents == null) {
//			allEntriesTemplateContents = HtmlLib.INDEX_ALL_HTML;
//		}
		if (entryTemplateContents == null) {
			entryTemplateContents = HtmlLib.SINGLE_ENTRY_HTML;
		}
		if (linkTableTemplate == null) {
			linkTableTemplateContents = HtmlLib.LINK_TABLE_HTML;
		}
		html.put(indexTemplate, indexTemplateContents);
//		html.put(allEntriesTemplate, allEntriesTemplateContents);
		html.put(entryTemplate, entryTemplateContents);
		html.put(linkTableTemplate, linkTableTemplateContents);
		return html;
	}


	private String getNextLinkText(int index, ArrayList entries) {
		if (index + 1 < entries.size()) {
			Entry nextEntry = (Entry) entries.get(index + 1);
			return HTML_ANCHOR_OPEN_BEGIN + entryPageNamePrefix + nextEntry.getEntryNumber() + entryPageNameSuffix + HTML_ANCHOR_OPEN_END + "Next" + HTML_ANCHOR_CLOSE;
		} else {
			return "Next";
		}
	}


	private String parseExportTags(String html, Integer previousEntryNumber,
			String nextLinkText, String currentJournalName, Entry entry) {
		//fix newlines
		String entryContents = UtilLib.replaceAllOccurances(entry.getEntryContents(), TEXT_CR_LF, HTML_BREAK);
		entryContents = UtilLib.replaceAllOccurances(entryContents, TEXT_LF, HTML_BREAK);
		String entryDesc = UtilLib.replaceAllOccurances(entry.getEntryDescription(), TEXT_CR_LF, HTML_BREAK);
		entryDesc = UtilLib.replaceAllOccurances(entryDesc, TEXT_CR_LF, HTML_BREAK);
		//replace tags
		if (previousEntryNumber == null) {
			html = UtilLib.replaceAllOccurances(html, TAG_LINK_PREVIOUS, "Previous");
		} else {
			html = UtilLib.replaceAllOccurances(html, TAG_LINK_PREVIOUS, HTML_ANCHOR_OPEN_BEGIN + entryPageNamePrefix + previousEntryNumber.intValue() + entryPageNameSuffix + HTML_ANCHOR_OPEN_END + "Previous" + HTML_ANCHOR_CLOSE);
		}
		html = UtilLib.replaceAllOccurances(html, TAG_LINK_NEXT, nextLinkText);
		html = UtilLib.replaceAllOccurances(html, TAG_JOURNAL_NAME, currentJournalName);
		html = UtilLib.replaceAllOccurances(html, TAG_ENTRY_ID, "" + entry.getEntryNumber());
		html = UtilLib.replaceAllOccurances(html, TAG_ENTRY_PRIVATE, new Boolean(entry.getEntryPrivate()).toString());
		html = UtilLib.replaceAllOccurances(html, TAG_ENTRY_DATE, entry.getEntryDateAsString());
		html = UtilLib.replaceAllOccurances(html, TAG_ENTRY_DESCRIPTION, entryDesc);
		html = UtilLib.replaceAllOccurances(html, TAG_ENTRY_CONTENTS, entryContents);
		html = UtilLib.replaceAllOccurances(html, TAG_HTML_TITLE_BEGIN + TAG_HTML_TITLE_END, TAG_HTML_TITLE_BEGIN + currentJournalName + " - Entry # " + entry.getEntryNumber() + TAG_HTML_TITLE_END);
		html = UtilLib.replaceAllOccurances(html, TAG_LINK_INDEX, HTML_ANCHOR_OPEN_BEGIN + "../index.html#" + entry.getEntryNumber() + HTML_ANCHOR_OPEN_END + "Back To Index" + HTML_ANCHOR_CLOSE);
		return html;
	}



	public void exportCSV(ArrayList entries, String currentJournalName) {
		try {
			StringBuffer sb = new StringBuffer();
			String fileNameAndPath = "";
			File exportDir = getExportDir(currentJournalName + ".csv");
			if (exportDir == null) {
				Dialogs.showInformation(content, DIALOG_CANCELED_TITLE, DIALOG_CANCELED_MSG);
			} else {
				fileNameAndPath = exportDir.getAbsolutePath();
				for (int i = 0; i < entries.size(); i++) {
					Entry entry = (Entry) entries.get(i);
					ArrayList values = new ArrayList();
					values.add("" + entry.getEntryNumber());
					values.add(entry.getEntryDateAsString());
					values.add(new Boolean(entry.getEntryPrivate()).toString());
					values.add(entry.getEntryDescription());
					values.add(entry.getEntryContents());
					sb.append(UtilLib.convertToCSV(values, "<newline>", "<comma>"));
				}
				FileOutputStream out = new FileOutputStream(fileNameAndPath, false);
				out.write(sb.toString().getBytes());
				out.close();
				Dialogs.showInformation(content, DIALOG_SUCCESS_TITLE, DIALOG_SUCCESS_MSG);
			}
		} catch (FileNotFoundException e) {
			Dialogs.showError(content, ERROR_TITLE_EXPORT, e.getMessage());
		} catch (IOException e) {
			Dialogs.showError(content, ERROR_TITLE_EXPORT, e.getMessage());
		}
	}


	public void exportText(ArrayList entries, String currentJournalName) {
		try {
			StringBuffer sb = new StringBuffer();
			String fileNameAndPath = "";
			File exportDir = getExportDir(currentJournalName + ".txt");
			if (exportDir == null) {
				Dialogs.showInformation(content, DIALOG_CANCELED_TITLE, DIALOG_CANCELED_MSG);
			} else {
				fileNameAndPath = exportDir.getAbsolutePath();
				for (int i = 0; i < entries.size(); i++) {
					Entry entry = (Entry) entries.get(i);
					sb.append("ENTRY:  " + entry.getEntryNumber() + UtilLib.NEW_LINE);
					sb.append("DATE:  " + entry.getEntryDateAsString() + UtilLib.NEW_LINE);
					sb.append("PRIVATE:  " + new Boolean(entry.getEntryPrivate()).toString() + UtilLib.NEW_LINE);
					sb.append("DESC:  " + UtilLib.fixNewLines(entry.getEntryDescription()) + UtilLib.NEW_LINE);
					sb.append("CONTENTS:  " + UtilLib.fixNewLines(entry.getEntryContents()) + UtilLib.NEW_LINE);
					sb.append(UtilLib.NEW_LINE);
					sb.append("----------------------------------------------------------------------");
					sb.append(UtilLib.NEW_LINE + UtilLib.NEW_LINE);
				}
				FileOutputStream out = new FileOutputStream(fileNameAndPath, false);
				out.write(sb.toString().getBytes());
				out.close();
				Dialogs.showInformation(content, DIALOG_SUCCESS_TITLE, DIALOG_SUCCESS_MSG);
			}
		} catch (FileNotFoundException e) {
			Dialogs.showError(content, ERROR_TITLE_EXPORT, e.getMessage());
		} catch (IOException e) {
			Dialogs.showError(content, ERROR_TITLE_EXPORT, e.getMessage());
		}
	}

}
