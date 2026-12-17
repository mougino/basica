/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.Layout;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.TextView;

public class AutoComplete {

    private final Context mContext;
    private final EditText mEditText;
    private final TextView mSubtitleView;
    private final String mDefaultSubtitle;

    private ListPopupWindow mPopup;
    private View mAnchorView;
    private final List<SyntaxHighlighter.CommandEntry> mMatches =
            new ArrayList<SyntaxHighlighter.CommandEntry>();
    private BaseAdapter mAdapter;

    private int mReplaceStart = -1;
    private int mReplaceEnd = -1;
    private boolean mUpperCaseTyped = false;
    private boolean mSuppressNext = false;

    public AutoComplete(Context context, EditText editText,
                             TextView subtitleView, String defaultSubtitle) {
        mContext = context;
        mEditText = editText;
        mSubtitleView = subtitleView;
        mDefaultSubtitle = defaultSubtitle;
    }

    public void dismiss() {
        if (mPopup != null && mPopup.isShowing()) {
            mPopup.dismiss();
        }
    }

    public void update(boolean darkMode) {
        if (mSuppressNext) {
            mSuppressNext = false;
            return;
        }
        if (mEditText == null || mEditText.getText() == null) return;

        int cursor = mEditText.getSelectionStart();
        if (cursor < 0 || cursor != mEditText.getSelectionEnd()) {
            dismiss();
            resetSubtitle();
            return;
        }

        String text = mEditText.getText().toString();
        int lineStart = text.lastIndexOf('\n', cursor - 1) + 1;
        String beforeCursor = text.substring(lineStart, cursor);

        // Ignore inside comments (!, %, REM) or inside open quotes
        if (isInsideCommentOrString(beforeCursor)) {
            dismiss();
            resetSubtitle();
            return;
        }

        // 1. Update Parameter Hint Bar in subtitle
        updateParameterHint(beforeCursor);

        // 2. Extract current identifier or #metastatement prefix right before cursor
        int firstNonWs = lineStart;
        while (firstNonWs < cursor && (text.charAt(firstNonWs) == ' ' || text.charAt(firstNonWs) == '\t')) {
            firstNonWs++;
        }

        int wordStart = cursor;
        if (firstNonWs < cursor && text.charAt(firstNonWs) == '#') {
            wordStart = firstNonWs; // capture full "#..." prefix (including "#dim a", "#ver n", etc.)
        } else {
            while (wordStart > lineStart && isIdentChar(text.charAt(wordStart - 1))) {
                wordStart--;
            }
        }

        // Do not propose keywords when typing parameters after a leading command/keyword
        if (hasLeadingKeywordBefore(text, firstNonWs, wordStart)) {
            dismiss();
            return;
        }

        // Require at least 2 chars (or '#' + 1 char) and don't trigger on pure numbers
        String prefix = text.substring(wordStart, cursor);
        if (prefix.length() < 2 || Character.isDigit(prefix.charAt(0))) {
            dismiss();
            return;
        }

        String upperPrefix = prefix.toUpperCase(Locale.US);
        mMatches.clear();

        List<SyntaxHighlighter.CommandEntry> all =
                SyntaxHighlighter.getCommandEntries(mContext);
        for (SyntaxHighlighter.CommandEntry entry : all) {
            String upperKw = entry.keyword.toUpperCase(Locale.US);
            // Skip exact match if user already typed the full keyword
            if (upperKw.equals(upperPrefix) || upperKw.equals(upperPrefix + "(")) {
                continue;
            }
            if (upperKw.startsWith(upperPrefix)) {
                mMatches.add(entry);
                if (mMatches.size() >= 15) break;
            }
        }

        if (mMatches.isEmpty()) {
            dismiss();
            return;
        }

        mReplaceStart = wordStart;
        mReplaceEnd = cursor;
        mUpperCaseTyped = isMostlyUpperCase(prefix);

        showPopup(cursor, darkMode);
    }

    private void showPopup(int cursor, final boolean darkMode) {
        if (mEditText.getWindowToken() == null || !mEditText.hasWindowFocus()) {
            return;
        }
        Layout layout = mEditText.getLayout();
        if (layout == null) return;

        ViewGroup parent = (ViewGroup) mEditText.getParent();
        if (parent == null) return;

        if (mAnchorView == null) {
            mAnchorView = new View(mContext);
            mAnchorView.setVisibility(View.INVISIBLE);
            parent.addView(mAnchorView, new ViewGroup.LayoutParams(1, 1));
        }

        int line = layout.getLineForOffset(cursor);
        float cursorX = layout.getPrimaryHorizontal(cursor) - mEditText.getScrollX()
                + mEditText.getPaddingLeft();
        int lineBottom = layout.getLineBottom(line) - mEditText.getScrollY()
                + mEditText.getPaddingTop();

        float d = mContext.getResources().getDisplayMetrics().density;
        int popupW = (int) Math.min(parent.getWidth() - (16 * d), 280 * d);
        int clampedX = (int) Math.max(8 * d, Math.min(cursorX, parent.getWidth() - popupW - (8 * d)));

        mAnchorView.setX(clampedX);
        mAnchorView.setY(Math.max(0, Math.min(lineBottom, parent.getHeight())));

        final int bgCol   = darkMode ? 0xFF1E242D : 0xFFFFFFFF;
        final int bordCol = darkMode ? 0xFF38BDF8 : 0xFF0E8A9E;
        final int kwCol   = darkMode ? 0xFF38BDF8 : 0xFF0369A1;
        final int sigCol  = darkMode ? 0xFF94A3B8 : 0xFF64748B;

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgCol);
        bg.setCornerRadius(8 * d);
        bg.setStroke((int) (1 * d), bordCol);

        if (mPopup == null) {
            mPopup = new ListPopupWindow(mContext);
            mPopup.setModal(false);
            mPopup.setInputMethodMode(ListPopupWindow.INPUT_METHOD_NEEDED);
            mPopup.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                    if (pos >= 0 && pos < mMatches.size()) {
                        insertCompletion(mMatches.get(pos));
                    }
                    dismiss();
                }
            });
        }

        mAdapter = new BaseAdapter() {
            @Override public int getCount() { return mMatches.size(); }
            @Override public Object getItem(int pos) { return mMatches.get(pos); }
            @Override public long getItemId(int pos) { return pos; }

            @Override
            public View getView(int pos, View convertView, ViewGroup p) {
                LinearLayout row;
                TextView tvKw, tvSig;
                float dens = mContext.getResources().getDisplayMetrics().density;

                if (convertView == null) {
                    row = new LinearLayout(mContext);
                    row.setOrientation(LinearLayout.VERTICAL);
                    int padH = (int) (12 * dens);
                    int padV = (int) (6 * dens);
                    row.setPadding(padH, padV, padH, padV);

                    tvKw = new TextView(mContext);
                    tvKw.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                    tvKw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    tvKw.setSingleLine(true);

                    tvSig = new TextView(mContext);
                    tvSig.setTypeface(Typeface.MONOSPACE);
                    tvSig.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                    tvSig.setSingleLine(true);

                    row.addView(tvKw);
                    row.addView(tvSig);
                } else {
                    row = (LinearLayout) convertView;
                    tvKw = (TextView) row.getChildAt(0);
                    tvSig = (TextView) row.getChildAt(1);
                }

                SyntaxHighlighter.CommandEntry item = mMatches.get(pos);
                tvKw.setText(mUpperCaseTyped
                        ? item.keyword.toUpperCase(Locale.US) : item.keyword);
                tvKw.setTextColor(kwCol);
                tvSig.setText(item.signature);
                tvSig.setTextColor(sigCol);
                return row;
            }
        };

        mPopup.setAnchorView(mAnchorView);
        mPopup.setBackgroundDrawable(bg);
        mPopup.setWidth(popupW);
        int itemH = (int) (46 * d);
        int maxH = (int) (mContext.getResources().getDisplayMetrics().heightPixels * 0.30f);
        mPopup.setHeight(Math.min(maxH, itemH * mMatches.size() + (int) (8 * d)));
        mPopup.setAdapter(mAdapter);
        mPopup.show();
    }

    private void insertCompletion(SyntaxHighlighter.CommandEntry entry) {
        Editable text = mEditText.getText();
        if (text == null || mReplaceStart < 0 || mReplaceEnd > text.length()) return;

        String insert = mUpperCaseTyped
                ? entry.keyword.toUpperCase(Locale.US) : entry.keyword;
        if (!entry.isFunc && !insert.endsWith(":")) {
            insert += " ";
        }

        mSuppressNext = true;
        text.replace(mReplaceStart, mReplaceEnd, insert);
        int newPos = mReplaceStart + insert.length();
        mEditText.setSelection(newPos, newPos);

        if (mSubtitleView != null) {
            mSubtitleView.setText(entry.signature);
        }
    }

    private void updateParameterHint(String beforeCursor) {
        if (mSubtitleView == null) return;
        String trimmed = beforeCursor.trim();
        if (trimmed.isEmpty()) {
            resetSubtitle();
            return;
        }

        // Check if cursor is inside a function call like MID$("abc", 
        String lookup = null;
        int lastOpenParen = trimmed.lastIndexOf('(');
        if (lastOpenParen > 0) {
            int start = lastOpenParen - 1;
            while (start >= 0 && isIdentChar(trimmed.charAt(start))) start--;
            lookup = trimmed.substring(start + 1, lastOpenParen + 1).toUpperCase(Locale.US);
        } else if (trimmed.startsWith("#")) {
            String upperTrimmed = trimmed.toUpperCase(Locale.US);
            List<SyntaxHighlighter.CommandEntry> all =
                    SyntaxHighlighter.getCommandEntries(mContext);
            for (SyntaxHighlighter.CommandEntry entry : all) {
                String kw = entry.keyword.toUpperCase(Locale.US);
                if (kw.startsWith("#") && (upperTrimmed.equals(kw) || upperTrimmed.startsWith(kw + " "))) {
                    mSubtitleView.setText(entry.signature);
                    return;
                }
            }
            resetSubtitle();
            return;
        } else {
            // Check multi-word or single-word command at the start of the line
            String upperTrimmed = trimmed.toUpperCase(Locale.US);
            List<SyntaxHighlighter.CommandEntry> all =
                    SyntaxHighlighter.getCommandEntries(mContext);
            for (SyntaxHighlighter.CommandEntry entry : all) {
                String kw = entry.keyword.toUpperCase(Locale.US);
                if (!entry.isFunc && !kw.startsWith("#")
                        && upperTrimmed.startsWith(kw + " ")) {
                    mSubtitleView.setText(entry.signature);
                    return;
                }
            }
        }
        resetSubtitle();
    }

    private void resetSubtitle() {
        if (mSubtitleView != null && !mDefaultSubtitle.equals(mSubtitleView.getText().toString())) {
            mSubtitleView.setText(mDefaultSubtitle);
        }
    }

    private static boolean isIdentChar(char c) {
        return Character.isLetterOrDigit(c)
                || c == '.' || c == '_' || c == '$';
    }

    private static boolean isMostlyUpperCase(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) return Character.isUpperCase(c);
        }
        return false;
    }

    private boolean hasLeadingKeywordBefore(String text, int firstNonWs, int wordStart) {
        if (wordStart <= firstNonWs) {
            return false; // cursor is still on the first token of the line
        }
        // Allow two-word metastatements like "#DIM ALL", "#VER NUM", "#VER STR"
        if (text.charAt(firstNonWs) == '#') {
            return false;
        }
        // If there is already a completed word before the current token (e.g. "PRINT myVar"),
        // we are in the parameter/expression zone
        int firstEnd = firstNonWs;
        while (firstEnd < wordStart && isIdentChar(text.charAt(firstEnd))) {
            firstEnd++;
        }
        if (firstEnd > firstNonWs) {
            // Exception: allow second word of multi-word commands (e.g., "END IF", "LINE INPUT", "SELECT CASE", "EXIT FOR")
            String firstWord = text.substring(firstNonWs, firstEnd).toUpperCase(Locale.US);
            if (firstWord.equals("END") || firstWord.equals("EXIT")
                    || firstWord.equals("LINE") || firstWord.equals("SELECT")
                    || firstWord.equals("CASE") || firstWord.equals("ELSE")) {
                // Only if there isn't already a second word before wordStart
                int afterFirst = firstEnd;
                while (afterFirst < wordStart && (text.charAt(afterFirst) == ' ' || text.charAt(afterFirst) == '\t')) {
                    afterFirst++;
                }
                if (afterFirst == wordStart) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public void applyExternalHint(String signature) {
        mSuppressNext = true;
        dismiss();
        if (mSubtitleView != null && signature != null && !signature.isEmpty()) {
            mSubtitleView.setText(signature);
        }
    }

    private static boolean isInsideCommentOrString(String lineBeforeCursor) {
        String trimmed = lineBeforeCursor.trim();
        if (trimmed.startsWith("'") || trimmed.toUpperCase(Locale.US).startsWith("REM")) {
            return true;
        }
        boolean inQuotes = false;
        for (int i = 0; i < lineBeforeCursor.length(); i++) {
            char c = lineBeforeCursor.charAt(i);
            if (c == '\\' && inQuotes && i + 1 < lineBeforeCursor.length()) {
                i++;
                continue;
            }
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == '\'' && !inQuotes) {
                return true;
            }
        }
        return inQuotes;
    }
}
