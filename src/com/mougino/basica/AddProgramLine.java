/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import static com.mougino.basica.Format.ASCII_SPACE;
import static com.mougino.basica.Format.ASCII_QUOTE;
import static com.mougino.basica.Format.QUOTES;
import static com.mougino.basica.Format.WHITESPACE;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.util.Log;


public class AddProgramLine {
	private static final String LOGTAG = "AddProgramLine";
	private static String KW_IF = "if";
	private static String KW_THEN = "then";
	private static String KW_ELSE = "else";
	private static String KW_END = "end";

	// Regular expressions
	private static final String WS_REGEX			= "[" + WHITESPACE + "]*";
	private static final String IGNORED_LEAD_REGEX	= "[" + WHITESPACE + ":]*";		// ignore leading characters whitespace & colon
	// ENDIF, optional leading/trailing whitespace, optional whitespace between END and IF
	private static final String ENDIF_REGEX			= ".*" + WS_REGEX + KW_END + WS_REGEX + KW_IF + WS_REGEX;
	// Optional whitespace around the "." of certain keywords
	private static final String ARRAY_LOAD_REGEX	= "^array" + WS_REGEX + "\\." + WS_REGEX + "load(.*)";
	private static final Pattern ARRAY_LOAD_PATTERN	= Pattern.compile(ARRAY_LOAD_REGEX);
	private static final String LIST_ADD_REGEX		= "^list" + WS_REGEX + "\\." + WS_REGEX + "add(.*)";
	private static final Pattern LIST_ADD_PATTERN	= Pattern.compile(LIST_ADD_REGEX);
	private static final String SENSORS_OPEN_REGEX	= "^sensors" + WS_REGEX + "\\." + WS_REGEX + "open.*";
	private static final Pattern SENSORS_OPEN_PATTERN = Pattern.compile(SENSORS_OPEN_REGEX, Pattern.CASE_INSENSITIVE);
	private static final String SQL_UPDATE_REGEX	= "^sql" + WS_REGEX + "\\." + WS_REGEX + "update.*";
	private static final Pattern SQL_UPDATE_PATTERN = Pattern.compile(SQL_UPDATE_REGEX, Pattern.CASE_INSENSITIVE);

	private static final Pattern[] SPECIAL_COMMANDS = { ARRAY_LOAD_PATTERN, LIST_ADD_PATTERN };	// special when looking at ~ continuation

	private enum IfState { NONE, THEN, ELSE };			// states when converting single-line IF/THEN/ELSE to IF/THEN/ELSE/ENDIF.
	private IfState mIfState = IfState.NONE;

	public static ArrayList<Integer> lineCharCounts;
	public static int charCount = 0;
	private String mMerge = null;						// collects lines joined by ~ continuation character

	private final ArrayList<String> mIncludeFiles;		// prevent recursive INCLUDE

	// new basica metastatements
	private static final String META_INCLUDE  = "#include";
	private static final String META_DIM_ALL  = "#dim all";
	private static final String[] COMPILER_METAS = {
		"#app", "#ico", "#perm", "#pkg", "#res", "#ver num", "#ver str"
	};

	public AddProgramLine() {
		charCount = 0;									// Character count = 0
		lineCharCounts = new ArrayList<Integer>();		// create a new list of line char counts
		lineCharCounts.add(0);							// First line starts with a zero char count
		MainActivity.lines = new ArrayList<Run.ProgramLine>();
		mIncludeFiles = new ArrayList<String>();
	}

	public void AddLine(String line) {
		/* Adds one line to Basic.lines
		 * Each line will have all white space characters removed and all characters
		 * converted to lower case (unless they are within quotes).
		 */
		String[] parts = new String[2];						// [0] is part before first colon, [1] is the rest
		if (getFirstStatement(line, parts)) {				// true if parts[0] contains complete statement.
			if (parts[0].length() == 0) { return; }			// blank line or comment

			convertIfThenElse(parts);						// detect single-line IF/THEN/ELSE with multi-command block(s)
			String stmt = parts[0].trim();					// keep normalized single spaces, trim ends

			if (stmt.startsWith("#")) {				// new basica metastatements
				handleMetastatement(stmt, parts);
			} else {
				stmt += "\n";
				lineCharCounts.add(charCount);
				MainActivity.lines.add(new Run.ProgramLine(stmt));
			}
		} else {											// not a complete statement, save it for later
			mMerge = parts[0]
					.substring(0, parts[0].length() - 1)	// delete the '_' continuation character
					.trim();								// and any whitespace next to it
			parts[0] = "";
		}
		if (parts[1].length() != 0) {
			AddLine(parts[1]);							// do the rest of the line
		}
		if ((mMerge == null) &&							// if no continuation, this is end of line
			(mIfState != IfState.NONE)) {				// was a single-line IF conversion left incomplete?
			String stmt = parts[0];
			stmt = "endif\n";							// complete it now
			lineCharCounts.add(charCount);
			MainActivity.lines.add(new Run.ProgramLine(stmt));
			// Log.d(LOGTAG, "Program line:" + stmt);
			mIfState = IfState.NONE;
		}
	}

	private void handleMetastatement(String stmt, String[] parts) {	// new basica
		// Per manual.md: "Each metastatement must stand alone in a line,
		// you cannot chain metastatements with a colon (:) like for normal statements."
		if (parts[1].length() != 0) {
			parts[1] = ""; // stop chaining
			String err = "END \"Metastatement cannot be chained with ':'\"\n";
			lineCharCounts.add(charCount);
			MainActivity.lines.add(new Run.ProgramLine(err));
			return;
		}

		if (stmt.startsWith(META_INCLUDE) &&
			(stmt.length() == META_INCLUDE.length() ||
			!isWordChar(stmt.charAt(META_INCLUDE.length())))) {
			doInclude(stmt);
			return;
		}

		if (stmt.equals(META_DIM_ALL)) {
			MainActivity.dimAll = true;
			return;
		}

		for (String meta : COMPILER_METAS) {
			if (stmt.startsWith(meta) &&
				(stmt.length() == meta.length() ||
				!isWordChar(stmt.charAt(meta.length())))) {
				// Compiler-only metastatement: ignored in interpreter/editor mode
				return;
			}
		}

		// Unknown metastatement
		String err = "END \"Unknown metastatement: " + stmt + "\"\n";
		lineCharCounts.add(charCount);
		MainActivity.lines.add(new Run.ProgramLine(err));
	}

private static boolean isWordChar(char c) {	// basica no more supports @ and # in a variable name
		return (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') ||
			c == '_' || c == '$' || c == '.';
	}

	private static boolean hasLineContinuation(String s) {
		if (s == null || !s.endsWith("_")) return false;
		if (s.length() == 1) return true;
		char prev = s.charAt(s.length() - 2);
		return !isWordChar(prev);
	}

	private boolean getFirstStatement(String line, String[] parts) {
		parts[0] = parts[1] = "";							// default: no statements
		if ((line == null) || (line.length() == 0)) {
										return true;		// no statements
		} else {
			line = line.replaceFirst(IGNORED_LEAD_REGEX, "");// skip leading whitespace and colons
			if (line.startsWith("'"))	return true;		// toss whole-line comment
		}

		cleanLine(line, parts);								// strip end-of-line comments and convert to lower-case
															// parts[0] is part before first colon, [1] is the rest
		if (mMerge == null) {								// if no previous line to merge
			line = parts[0];
			if (line.startsWith("rem") &&					// toss REM lines, but not vars like "remark = 9"
				(line.length() == 3 || !isWordChar(line.charAt(3)))) {
				parts[0] = parts[1] = "";
				return true;
			}
			if (line.length() == 0) {
				return getFirstStatement(parts[1], parts);	// empty statement, look for another one
			}
		} else {											// previous line ended in '~'
			parts[0] = mergeLines(mMerge, parts[0]);
			mMerge = null;
		}
		return (!hasLineContinuation(parts[0]));			// complete statement unless it ends with '_'
	}

	private void convertIfThenElse(String[] parts) {
		// Detect single-line IF/THEN/ELSE with multiple commands.
		// If found convert it to IF/THEN/ELSE/ENDIF with colons.
		String stmt = parts[0];
		int k;
		switch (mIfState) {
			case NONE:
				if (!stmt.startsWith(KW_IF)) break;		// not an IF
				if (stmt.length() > 2 && isWordChar(stmt.charAt(2))) break; // e.g. "iff = 1"
				if (parts[1].length() == 0) break;		// not multi-command line
				k = Format.FindKeyWord(KW_THEN, stmt, 2);
				if (k == -1) break;						// no THEN found, required for single-line IF

				changeSplit(parts, k + 4);				// move THEN to parts[1]
				mIfState = IfState.THEN;				// have THEN, looking for ELSE, EOL, or ENDIF
				break;

			case THEN:
				k = Format.FindKeyWord(KW_ELSE, stmt, 0);
				if (k == -1) break;						// ELSE not found

				if (k > 0) { 							// ELSE found, but not at beginning
					changeSplit(parts, k);				// put ELSE in parts[1] and catch it later
				} else {
					changeSplit(parts, 4);				// found at beginning, isolate it
					mIfState = IfState.ELSE;			// have ELSE, looking for ENDIF or EOL
				}
				break;

			case ELSE:
				if (stmt.matches(ENDIF_REGEX)) {		// if have ENDIF, this was not really
					mIfState = IfState.NONE;			// a single-line IF
				}
				break;
		}
	}

	private static void changeSplit(String[] parts, int where) {	// move characters from parts[0] to parts[1]
		if (where >= (parts[0].length() - 1)) return;
		StringBuilder hold = new StringBuilder(parts[0].substring(where));
		parts[0] = parts[0].substring(0, where);
		if (parts[1].length() != 0) { hold.append(':').append(parts[1]); }
		parts[1] = hold.toString();
	}

	private void cleanLine(String line, String[] parts) {	// clean up the line: remove excess whitespace,
															// fix quotes and ^nbsp, and convert to lower-case
															// return parts: [0] line up to first colon [1] the rest
		StringBuilder sb = new StringBuilder();
		int linelen = line.length();

		parts[1] = "";
		boolean doSpace = false;
		boolean firstColon = true;
		for (int i = 0; i < linelen; ++i) {
			char c = line.charAt(i);
			if (c == '\'') {									// toss end-of-line comment
				break;
			} else if (c == ':') {							// complete statement in sb
				if  ( firstColon &&
					  ( (SQL_UPDATE_PATTERN.matcher(line).matches()) ||	// unless command is SQL.Update
					    ((mMerge != null) && (SQL_UPDATE_PATTERN.matcher(mMerge).matches()))
					  )
					) { // If SQL.Update, assume first : is part of the command, even if it isn't.
					sb.append(c);
					firstColon = false;
					continue;
				} else
				if  ( (SENSORS_OPEN_PATTERN.matcher(line).matches()) ||	// or command is Sensors.Open
					  ((mMerge != null) && (SENSORS_OPEN_PATTERN.matcher(mMerge).matches()))
					) {	// If Sensors.open, assume the rest of the line is part of the command, even if it isn't.
					sb.append(c);
					continue;
				} else {									// it might be a label
					if (doSpace) { doSpace = false; }		// ignore space before ':'
					int i2 = skipWhitespace(line, i + 1);	// skip following whitespace and/or comment
					if (i2 == linelen) {					// only whitespace or comment 
						sb.append(c);						// potentially a label
						break;
					}
					c = line.charAt(i2);
					if (c == ':') {
						sb.append(c);						// potentially a label
						parts[1] = line.substring(i2 + 1);  // followed by other statements
						break;
					}
				}
				parts[1] = line.substring(i + 1);
				break;
			} else if (WHITESPACE.indexOf(c) != -1) {		// collapse spaces, tabs, and &nbsp
				doSpace = true;								// to a single space
			} else {
				if (doSpace) {
					sb.append(ASCII_SPACE);
					doSpace = false;
				}
				if (QUOTES.indexOf(c) != -1) {				// clean up quoted string
					i = doQuotedString(line, i, sb);
				} else {
					c = Character.toLowerCase(c);			// convert character to lower case
					sb.append(c);							// and add it to the line
				}
			}
		}
		parts[0] = sb.toString();
	}

	private int skipWhitespace(String line, int index) {	// get index of next non-whitespace
		int linelen = line.length();
		for ( ; index < linelen; ++index) {
			char c = line.charAt(index);
			if (c == '\'') { index = linelen; break; }		// treat comment '\'' as eol
			if (WHITESPACE.indexOf(c) == -1) break;			// any other non-whitespace character
		}
		return index;
	}

	private int doQuotedString(String line, int index, StringBuilder s) {
		int linelen = line.length();
		s.append(ASCII_QUOTE);							// Opening quote
		while (true) {
			if (++index >= linelen) { break; }
			char c = line.charAt(index);
			if (QUOTES.indexOf(c) != -1) {
				// VB/PB/FB style: doubled quote ("") inside a string represents a literal quote
				if (index + 1 < linelen && QUOTES.indexOf(line.charAt(index + 1)) != -1) {
					s.append(ASCII_QUOTE).append(ASCII_QUOTE);
					++index;
					continue;
				}
				break;									// Closing quote
			}
			s.append(c);
		}
		s.append(ASCII_QUOTE);							// Closing quote
		return index;
	}

	private String mergeLines(String base, String addition) {
		if (base.length() == 0) { return addition; }
		if (addition.length() == 0) { return base; }

		StringBuilder sb = new StringBuilder(base);
		for (int i = 0; i < SPECIAL_COMMANDS.length; ++i) {
			Matcher m = SPECIAL_COMMANDS[i].matcher(base);
			if (m.matches() &&										// command allows continuable data
				(m.group(1).length() != 0))							// the command is not alone on the line
			{
				char lastChar = sb.charAt(sb.length() - 1);
				char nextChar = addition.charAt(0);
				if (lastChar != ',' && nextChar != ',') {			// no comma between adjacent parameters
					sb.append(',');									// insert comma between parameters
					break;
				}
			}
		}
		return sb.append(addition).toString();
	}

	private void doInclude(String stmt) {
		// If fileName is enclosed in quotes, the quotes preserved its case in AddLine().
		String fileName = stmt.substring(META_INCLUDE.length()).trim().replace("\"", "");

		for (String f : mIncludeFiles) {
			if (f.equals(fileName)) return;							// don't do recursive #INCLUDE
		}
		mIncludeFiles.add(fileName);

		BufferedReader buf = null;
		try { buf = MainActivity.getBufferedReader(MainActivity.SOURCE_DIR, fileName, MainActivity.Encryption.ENABLE_DECRYPTION); }
		catch (Exception e) { }
		if (buf == null) {
			String t = "END \"Error opening #INCLUDE file " + fileName + "\"";
			AddLine(t);
			return;
		}

		try {
			String data;
			while ((data = buf.readLine()) != null) {
				AddLine(data);
			}
		} catch (IOException e) {
			AddLine("END \"Error reading #INCLUDE file " + fileName + "\"");
		} finally {
			MainActivity.closeStreams(buf, null);
		}
	}

}
