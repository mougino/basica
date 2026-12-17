/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.Layout;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.EditText;

public class SyntaxHighlighter {

    public static class CommandEntry {
        public final String keyword;   // e.g. "GR.CIRCLE"
        public final String signature; // e.g. "Gr.circle obj_nvar, x, y, radius"
        public final boolean isFunc;

        public CommandEntry(String keyword, String signature, boolean isFunc) {
            this.keyword = keyword;
            this.signature = signature;
            this.isFunc = isFunc;
        }
    }

private static final Set<String> KEYWORDS = new HashSet<String>();
private static final Set<String> FUNCTIONS = new HashSet<String>();
private static final List<String> METASTATEMENTS = new ArrayList<String>();
private static final List<CommandEntry> COMMAND_ENTRIES = new ArrayList<CommandEntry>();
private static boolean sLoaded = false;

    private static class SyntaxColorSpan extends ForegroundColorSpan {
        public SyntaxColorSpan(int color) { super(color); }
    }
    private static class SyntaxStyleSpan extends StyleSpan {
        public SyntaxStyleSpan(int style) { super(style); }
    }

    public static synchronized void ensureLoaded(Context ctx) {
        if (sLoaded) return;
        sLoaded = true;

        // Only secondary clause keywords, aliases, and operators
        // not listed as line-leading commands in 01_commands.bas
        String[] extraKeywords = {
            "THEN", "ENDIF", "TO", "STEP", "REPEAT",
            "AND", "OR", "NOT", "IS", "PRESERVE", "INCR", "DECR",
            "BINARY", "TEXT", "ZIP",    // ACCESS from OPEN
            "READ", "WRITE", "APPEND",  // MODE from OPEN
            "AS", "CHR"                 // clauses from OPEN
        };
        for (String kw : extraKeywords) {
            KEYWORDS.add(kw);
        }

        try {
            BufferedReader br = MainActivity.getBufferedReader(
                MainActivity.SOURCE_SAMPLES_PATH, "01_commands.bas",
                MainActivity.Encryption.NO_DECRYPTION
            );
            if (br == null) {
                java.io.InputStream is = MainActivity.streamFromResource(
                    MainActivity.SOURCE_SAMPLES_PATH, "01_commands.bas"
                );
                if (is != null) {
                    br = new BufferedReader(new java.io.InputStreamReader(is));
                }
            }
            if (br == null) return;

            String line;
            boolean pastHeader = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!pastHeader) {
                    if (line.equals("*")) pastHeader = true;
                    continue;
                }
                if (line.isEmpty()
                        || line.startsWith("'")
                        || line.startsWith("!")
                        || line.startsWith("%")
                        || line.startsWith("?")) {
                    continue;
                }

                String sig = line;
                String token;

                if (sig.startsWith("#")) {
                    // Two-word metastatements: #DIM ALL, #VER NUM, #VER STR; single-word: #APP, #PERM, etc.
                    String upperSig = sig.toUpperCase(Locale.US);
                    if (upperSig.startsWith("#DIM ALL") || upperSig.startsWith("#VER NUM") || upperSig.startsWith("#VER STR")) {
                        token = sig.substring(0, 8);
                    } else {
                        int end = 1;
                        while (end < sig.length() && isIdentChar(sig.charAt(end))) end++;
                        token = sig.substring(0, end);
                    }
                    String lowerMeta = token.toLowerCase(Locale.US);
                    if (!METASTATEMENTS.contains(lowerMeta)) {
                        METASTATEMENTS.add(lowerMeta);
                    }
                    COMMAND_ENTRIES.add(new CommandEntry(token, sig, false));
                    continue;
                }

                // Handle multi-word commands in 01_commands.bas (e.g., "LINE INPUT", "END IF", "SELECT CASE")
                int end = 0;
                while (end < sig.length()) {
                    char c = sig.charAt(end);
                    if (Character.isLetterOrDigit(c) || c == '.' || c == '_'
                            || c == '$' || c == ':' || c == '(') {
                        end++;
                    } else {
                        break;
                    }
                }
                if (end == 0) continue;

                token = sig.substring(0, end);
                String upper = token.toUpperCase(Locale.US);

                // Check for a second all-caps keyword (e.g. "LINE INPUT", "END IF", "EXIT FOR", "SELECT CASE")
                if (!upper.endsWith("(") && !upper.endsWith(":") && end < sig.length() && sig.charAt(end) == ' ') {
                    int nextStart = end + 1;
                    int nextEnd = nextStart;
                    while (nextEnd < sig.length() && isIdentChar(sig.charAt(nextEnd))) nextEnd++;
                    if (nextEnd > nextStart) {
                        String secondWord = sig.substring(nextStart, nextEnd);
                        if (secondWord.equals(secondWord.toUpperCase(Locale.US))
                                && !secondWord.endsWith("$")) {
                            KEYWORDS.add(secondWord);
                            token = sig.substring(0, nextEnd);
                        }
                    }
                }

                if (upper.endsWith("(")) {
                    String fnName = upper.substring(0, upper.length() - 1);
                    FUNCTIONS.add(fnName);
                    COMMAND_ENTRIES.add(new CommandEntry(token, sig, true));
                } else if (!upper.endsWith(":")) {
                    KEYWORDS.add(upper);
                    COMMAND_ENTRIES.add(new CommandEntry(token, sig, false));
                } else {
                    COMMAND_ENTRIES.add(new CommandEntry(token, sig, false));
                }
            }
            br.close();
        } catch (Exception ignored) {
        }
    }

    public static List<CommandEntry> getCommandEntries(Context ctx) {
        ensureLoaded(ctx);
        return COMMAND_ENTRIES;
    }

    public static void highlightVisible(EditText editText, boolean darkMode) {
        if (editText == null) return;
        Editable text = editText.getText();
        if (text == null || text.length() == 0) return;

        ensureLoaded(editText.getContext());

        Layout layout = editText.getLayout();
        int startOffset = 0;
        int endOffset = text.length();

        if (layout != null) {
            int scrollY = editText.getScrollY();
            int height = editText.getHeight();
            int firstLine = Math.max(0, layout.getLineForVertical(scrollY) - 25);
            int lastLine = Math.min(layout.getLineCount() - 1,
                    layout.getLineForVertical(scrollY + height) + 25);
            startOffset = layout.getLineStart(firstLine);
            endOffset = layout.getLineEnd(lastLine);
        }

        SyntaxColorSpan[] oldColors = text.getSpans(startOffset, endOffset, SyntaxColorSpan.class);
        for (SyntaxColorSpan s : oldColors) text.removeSpan(s);
        SyntaxStyleSpan[] oldStyles = text.getSpans(startOffset, endOffset, SyntaxStyleSpan.class);
        for (SyntaxStyleSpan s : oldStyles) text.removeSpan(s);

        int colComment = darkMode ? 0xFF6E7681 : 0xFF64748B;
        int colString  = darkMode ? 0xFF3FB950 : 0xFF0D9488;
        int colKeyword = darkMode ? 0xFF38BDF8 : 0xFF0369A1;
        int colFunc    = darkMode ? 0xFFC084FC : 0xFF7C3AED;
        int colLabel   = darkMode ? 0xFFFBBF24 : 0xFFB45309;
        int colNumber  = darkMode ? 0xFFFB923C : 0xFFC2410C;
        int colMeta    = darkMode ? 0xFFF472B6 : 0xFFBE185D; // metastatements

        String src = text.toString();

        int lineStart = startOffset;
        while (lineStart < endOffset) {
            int lineEnd = src.indexOf('\n', lineStart);
            if (lineEnd < 0 || lineEnd > endOffset) lineEnd = endOffset;

            int i = lineStart;
            while (i < lineEnd && (src.charAt(i) == ' ' || src.charAt(i) == '\t')) i++;

            if (i < lineEnd) {
                if (src.charAt(i) == '#') {     // metastatements
                    int metaStart = i;
                    String restLower = src.substring(metaStart, lineEnd).toLowerCase(Locale.US);
                    for (String meta : METASTATEMENTS) {
                        if (restLower.startsWith(meta)) {
                            int metaEnd = metaStart + meta.length();
                            if (metaEnd == lineEnd || !isIdentChar(src.charAt(metaEnd))) {
                                applySpan(text, metaStart, metaEnd, colMeta, Typeface.BOLD);
                                i = metaEnd;
                                break;
                            }
                        }
                    }
                }
                while (i < lineEnd) {
                    char c = src.charAt(i);

                    if (c == '\'') {
                        applySpan(text, i, lineEnd, colComment, Typeface.ITALIC);
                        break;
                    }

                    if (c == '"') {
                        int strStart = i++;
                        while (i < lineEnd) {
                            char sc = src.charAt(i);
                            if (sc == '"') {
                                if (i + 1 < lineEnd && src.charAt(i + 1) == '"') {
                                    i += 2;
                                    continue;
                                }
                                i++;
                                break;
                            }
                            i++;
                        }
                        applySpan(text, strStart, i, colString, Typeface.NORMAL);
                        continue;
                    }

                    if ((Character.isDigit(c) 
                            || (c == '.' && i + 1 < lineEnd && Character.isDigit(src.charAt(i + 1))))   // basica supports .5
                            && (i == lineStart || !isIdentChar(src.charAt(i - 1)))) {
                        int numStart = i;
                        while (i < lineEnd
                                && (Character.isDigit(src.charAt(i)) || src.charAt(i) == '.')) i++;
                        if (i < lineEnd && (src.charAt(i) == 'e' || src.charAt(i) == 'E')) {
                            i++;
                            if (i < lineEnd && (src.charAt(i) == '+' || src.charAt(i) == '-')) i++;
                            while (i < lineEnd && Character.isDigit(src.charAt(i))) i++;
                        }
                        applySpan(text, numStart, i, colNumber, Typeface.NORMAL);
                        continue;
                    }

                    if (Character.isLetter(c) || c == '_') {
                        int wordStart = i;
                        while (i < lineEnd && isIdentChar(src.charAt(i))) i++;
                        String word = src.substring(wordStart, i);
                        String upper = word.toUpperCase(Locale.US);

                        if (upper.equals("REM")
                                && wordStart == firstNonSpace(src, lineStart, lineEnd)) {
                            applySpan(text, wordStart, lineEnd, colComment, Typeface.ITALIC);
                            break;
                        } else if (i < lineEnd && src.charAt(i) == ':') {
                            i++;
                            applySpan(text, wordStart, i, colLabel, Typeface.BOLD);
                        } else if (i < lineEnd && src.charAt(i) == '('
                                && FUNCTIONS.contains(upper)) {
                            applySpan(text, wordStart, i, colFunc, Typeface.NORMAL);
                        } else if (KEYWORDS.contains(upper)) {
                            applySpan(text, wordStart, i, colKeyword, Typeface.BOLD);
                        }
                        continue;
                    }

                    if (c == '_' && (i == lineStart || !isIdentChar(src.charAt(i - 1)))) {
                        int after = firstNonSpace(src, i + 1, lineEnd);
                        if (after == lineEnd || src.charAt(after) == '\'') {
                            applySpan(text, i, i + 1, colKeyword, Typeface.BOLD);
                            i++;
                            continue;
                        }
                    }

                    i++;
                }
            }
            lineStart = lineEnd + 1;
        }
    }

    private static boolean isIdentChar(char c) {
        return Character.isLetterOrDigit(c)
                || c == '.' || c == '_' || c == '$';
    }

    private static int firstNonSpace(String s, int start, int end) {
        while (start < end && (s.charAt(start) == ' ' || s.charAt(start) == '\t')) start++;
        return start;
    }

    private static void applySpan(Editable text, int start, int end, int color, int style) {
        if (start >= end) return;
        text.setSpan(new SyntaxColorSpan(color), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (style != Typeface.NORMAL) {
            text.setSpan(new SyntaxStyleSpan(style), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }
}
