/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class Search extends Activity {
	private LinearLayout vLayout;
	private LinearLayout tLayout;
	private String originalText;        // The original text
	private EditText rText;				// The replace text
	private String replaceText;
	private EditText sText;				// The search text
	private String searchText;
	private Button nextButton;			// The buttons
	private Button prevButton;
	private Button doneButton;
	private Button replaceButton;
	private Button replaceAllButton;
	private CheckBox caseSenBox;		// case sensitive box
	private Editor.LinedEditText theTextView;	// The EditText TextView
	private int Index;					// Indexes into the text
	private int nextIndex;

	private boolean mChanged = false;
	private boolean isSearchCaseSensitive = false;
	private Toast mToast = null;

	@Override
	public void applyOverrideConfiguration(android.content.res.Configuration overrideConfiguration) {
		if (overrideConfiguration != null) {
			int uiMode = overrideConfiguration.uiMode;
			overrideConfiguration.setTo(getBaseContext().getResources().getConfiguration());
			overrideConfiguration.uiMode = (uiMode & ~android.content.res.Configuration.UI_MODE_NIGHT_MASK)
				| (Settings.isDarkMode(getBaseContext())
					? android.content.res.Configuration.UI_MODE_NIGHT_YES
					: android.content.res.Configuration.UI_MODE_NIGHT_NO);
		}
		super.applyOverrideConfiguration(overrideConfiguration);
	}

	private GradientDrawable makeInputBox(int bgColor, int borderColor) {
		float d = getResources().getDisplayMetrics().density;
		GradientDrawable gd = new GradientDrawable();
		gd.setColor(bgColor);
		gd.setCornerRadius(6 * d);
		gd.setStroke((int) (1 * d), borderColor);
		return gd;
	}

	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
		int btnBg        = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int inputBg      = dark ? 0xFF161B22 : 0xFFFFFFFF;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int labelColor   = dark ? 0xFF94A3B8 : 0xFF475569;
		int accentColor  = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		vLayout.setBackgroundColor(barBg);
		findViewById(R.id.searchHeader).setBackgroundColor(barBg);
		findViewById(R.id.searchPanel).setBackgroundColor(barBg);
		findViewById(R.id.searchDividerTop).setBackgroundColor(dividerColor);
		findViewById(R.id.searchDividerBottom).setBackgroundColor(dividerColor);

		MainActivity.styleRoundIconButton(this, (ImageButton) findViewById(R.id.btnSearchBack));
		((TextView) findViewById(R.id.tvSearchTitle)).setTextColor(titleColor);
		((TextView) findViewById(R.id.tvSearchSubtitle)).setTextColor(accentColor);

		((TextView) findViewById(R.id.lblFind)).setTextColor(labelColor);
		((TextView) findViewById(R.id.lblReplace)).setTextColor(labelColor);

		MainActivity.TextStyle style = MainActivity.defaultTextStyle;
		tLayout.setBackgroundColor(style.mBackgroundColor);
		theTextView.setTextColor(style.mTextColor);
		theTextView.setHighlightColor(style.mHighlightColor);

		sText.setTextColor(titleColor);
		sText.setBackground(makeInputBox(inputBg, dividerColor));
		rText.setTextColor(titleColor);
		rText.setBackground(makeInputBox(inputBg, dividerColor));

		caseSenBox.setTextColor(titleColor);
		caseSenBox.setBackground(makeInputBox(inputBg, dividerColor));

		Button[] btns = { prevButton, nextButton, replaceButton, replaceAllButton };
		for (Button b : btns) {
			b.setBackgroundColor(btnBg);
			b.setTextColor(titleColor);
		}
		doneButton.setBackgroundColor(accentColor);
		doneButton.setTextColor(dark ? 0xFF0B111A : 0xFFFFFFFF);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		setTheme(Settings.isDarkMode(this) ? R.style.Dark_App_Theme : R.style.App_Theme);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		super.onCreate(savedInstanceState);
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		originalText = Editor.DisplayText;		// Save in case of BACK Key

		setContentView(R.layout.search);

		rText = (EditText) findViewById(R.id.replace_text);
		sText = (EditText) findViewById(R.id.search_text);
		tLayout = (LinearLayout) findViewById(R.id.text_layout);
		vLayout = (LinearLayout) findViewById(R.id.searchRoot);

		caseSenBox = (CheckBox) findViewById(R.id.case_chkbox);
		prevButton = (Button) findViewById(R.id.prev_button);
		nextButton = (Button) findViewById(R.id.next_button);
		replaceButton = (Button) findViewById(R.id.replace_button);
		replaceAllButton = (Button) findViewById(R.id.replace_all_button);
		doneButton = (Button) findViewById(R.id.done_button);

		findViewById(R.id.btnSearchBack).setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				onBackPressed();
			}
		});

		theTextView = (Editor.LinedEditText) findViewById(R.id.the_text);
		theTextView.setTypeface(android.graphics.Typeface.MONOSPACE);
		theTextView.getPreferences(this);
		theTextView.setHorizontallyScrolling(!Settings.getEditorLineWrap(this));

		InputFilter[] filters = theTextView.getFilters();
		if (filters.length != 0) {
			theTextView.setFilters(new InputFilter[0]);
		}

		theTextView.setText(Editor.DisplayText);

		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));
		SyntaxHighlighter.highlightVisible(theTextView, Settings.isDarkMode(this));

		final android.os.Handler highlightHandler = new android.os.Handler();
		final Runnable highlightRunnable = new Runnable() {
			@Override
			public void run() {
				SyntaxHighlighter.highlightVisible(theTextView, Settings.isDarkMode(Search.this));
			}
		};

		theTextView.addTextChangedListener(new android.text.TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int after) {}

			@Override
			public void afterTextChanged(android.text.Editable s) {
				highlightHandler.removeCallbacks(highlightRunnable);
				highlightHandler.postDelayed(highlightRunnable, 120);
			}
		});

		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

		if (Editor.selectionStart != Editor.selectionEnd) {
			int s = Editor.selectionStart;
			int e = Editor.selectionEnd;
			if (e < s) {
				s = e;
				e = Editor.selectionStart;
			}
			sText.setText(Editor.DisplayText.substring(s, e));
		}

		highlightAllMatches();

		sText.addTextChangedListener(new android.text.TextWatcher() {
			@Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			@Override public void onTextChanged(CharSequence s, int start, int before, int after) {}
			@Override
			public void afterTextChanged(android.text.Editable s) {
				highlightHandler.removeCallbacks(highlightRunnable);
				highlightHandler.postDelayed(highlightRunnable, 120);
				highlightAllMatches();
			}
		});

		caseSenBox.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
				highlightAllMatches();
			}
		});

		Index = -1;
		nextIndex = 0;

		nextButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				Editor.DisplayText = theTextView.getText().toString();
				if (nextIndex < 0) nextIndex = 0;
				if (doNext()) return;
				nextIndex = -1;
				Toast_Now(searchText + " not found.");
			}
		});

		prevButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				Editor.DisplayText = theTextView.getText().toString();
				if (doPrev()) return;
				Toast_Now(searchText + " not found.");
			}
		});

		replaceButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (Index < 0) {
					Editor.DisplayText = theTextView.getText().toString();
					if (nextIndex < 0) nextIndex = 0;
					if (!doNext()) {
						Toast_Now(searchText.isEmpty() ? "Nothing to search for" : searchText + " not found.");
					}
					return;
				}
				doReplace();
			}
		});

		replaceAllButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				doReplaceAll();
			}
		});

		doneButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				Editor.DisplayText = theTextView.getText().toString();
				Editor.mText.setText(Editor.DisplayText);
				if (!mChanged) {
					mChanged = !originalText.equals(Editor.DisplayText);
				}
				if (mChanged) {
					Editor.Saved = false;
				}
				if (nextIndex < 0) nextIndex = 0;
				if (Index < 0) {
					Index = Editor.selectionStart;
					nextIndex = Editor.selectionEnd;
				} else if (nextIndex < Index) {
					int ni = nextIndex;
					nextIndex = Index;
					Index = ni;
				}
				Editor.mText.setSelection(Index, nextIndex);
				Toast_Kill();
				finish();
			}
		});

		Toast_Now("Back cancels all changes");
	}

	@Override
	public void onBackPressed() {
		Editor.DisplayText = originalText;
		Editor.mText.setText(Editor.DisplayText);
		Editor.mText.setSelection(Editor.selectionStart, Editor.selectionEnd);
		Toast_Now("All changes canceled");
		finish();
	}

	@Override
	protected void onResume() {
		super.onResume();
		vLayout.requestFocus();
	}

	private boolean doNext() {
		searchText = sText.getText().toString();
		if (searchText.isEmpty()) {
			return false;
		}
		isSearchCaseSensitive = caseSenBox.isChecked();

		String MirrorText = "" + Editor.DisplayText;
		if (!isSearchCaseSensitive) {
			searchText = searchText.toLowerCase();
			MirrorText = MirrorText.toLowerCase();
		}

		int startFrom = (nextIndex > 0) ? nextIndex : 0;
		int found = MirrorText.indexOf(searchText, startFrom);

		// Wrap around to the first match if we reached the end of the file
		if (found < 0 && startFrom > 0) {
			found = MirrorText.indexOf(searchText, 0);
		}
		if (found < 0) {
			Index = -1;
			nextIndex = 0;
			return false;
		}

		Index = found;
		nextIndex = Index + searchText.length();
		theTextView.setSelection(Index, nextIndex);
		highlightAllMatches();
		theTextView.requestFocus();
		return true;
	}

	private boolean doPrev() {
		searchText = sText.getText().toString();
		if (searchText.isEmpty()) {
			return false;
		}
		isSearchCaseSensitive = caseSenBox.isChecked();

		String MirrorText = "" + Editor.DisplayText;
		if (!isSearchCaseSensitive) {
			searchText = searchText.toLowerCase();
			MirrorText = MirrorText.toLowerCase();
		}

		// Search backward from just before the current match (or from end if none selected)
		int searchFrom = (Index > 0) ? Index - 1 : MirrorText.length();
		int found = (Index == 0) ? -1 : MirrorText.lastIndexOf(searchText, searchFrom);

		// Wrap around to the last match in the file if we reached the top
		if (found < 0) {
			found = MirrorText.lastIndexOf(searchText);
		}
		if (found < 0) {
			Index = -1;
			nextIndex = 0;
			return false;
		}

		Index = found;
		nextIndex = Index + searchText.length();
		theTextView.setSelection(Index, nextIndex);
		highlightAllMatches();
		theTextView.requestFocus();
		return true;
	}

	private void doReplace() {
		if (nextIndex < 0 || Index < 0) return;
		replaceText = rText.getText().toString();
		StringBuilder S = new StringBuilder(Editor.DisplayText);
		S.replace(Index, nextIndex, replaceText);
		mChanged = true;
		Editor.DisplayText = S.toString();
		theTextView.setText(Editor.DisplayText);
		SyntaxHighlighter.highlightVisible(theTextView, Settings.isDarkMode(this));
		nextIndex = Index + replaceText.length();

		// Automatically advance to the next match if any remain
		if (!doNext()) {
			Index = -1;
			nextIndex = 0;
			highlightAllMatches();
			theTextView.setSelection(Math.min(Editor.DisplayText.length(), Math.max(0, nextIndex)));
			theTextView.requestFocus();
		}
	}

	private void doReplaceAll() {
		searchText = sText.getText().toString();
		if (searchText.isEmpty()) {
			Toast_Now("Nothing to search for");
			return;
		}
		isSearchCaseSensitive = caseSenBox.isChecked();

		int count = 0;
		Index = 0;
		nextIndex = 0;
		searchText = sText.getText().toString();
		int sl = searchText.length();
		replaceText = rText.getText().toString();
		int rl = replaceText.length();
		String workingText = ("" + Editor.DisplayText);
		String mirrorText = workingText;
		StringBuilder S = new StringBuilder("");

		if (!isSearchCaseSensitive) {
			searchText = searchText.toLowerCase();
			mirrorText = mirrorText.toLowerCase();
		}

		do {
			nextIndex = Index;
			Index = mirrorText.indexOf(searchText, Index);
			if (Index >= 0) {
				S.append(workingText.substring(nextIndex, Index));
				S.append(replaceText);
				count = count + 1;
				Index = Index + sl;
			}
		} while (Index >= 0);

		if (count > 0) { mChanged = true; }
		else           { rl = 0; }

		Index = S.length();
		S.append(workingText.substring(nextIndex));

		nextIndex = Index;
		Index -= rl;

		Toast_Now(count + " items replaced");

		Editor.DisplayText = S.toString();
		theTextView.setText(Editor.DisplayText);
		SyntaxHighlighter.highlightVisible(theTextView, Settings.isDarkMode(this));
		highlightAllMatches();
		theTextView.setSelection(Index, nextIndex);
		theTextView.requestFocus();
	}

	private static class SearchMatchSpan extends android.text.style.BackgroundColorSpan {
		public SearchMatchSpan(int color) {
			super(color);
		}
	}

	private void highlightAllMatches() {
		if (theTextView == null) return;
		android.text.Editable editable = theTextView.getText();
		TextView subtitle = (TextView) findViewById(R.id.tvSearchSubtitle);
		if (editable == null) return;

		SearchMatchSpan[] oldSpans = editable.getSpans(0, editable.length(), SearchMatchSpan.class);
		for (SearchMatchSpan span : oldSpans) {
			editable.removeSpan(span);
		}

		String query = sText.getText().toString();
		if (query.isEmpty()) {
			if (subtitle != null) subtitle.setText("Search and replace in program");
			return;
		}

		String haystack = editable.toString();
		if (!caseSenBox.isChecked()) {
			query = query.toLowerCase(java.util.Locale.US);
			haystack = haystack.toLowerCase(java.util.Locale.US);
		}

		int matchColor = Settings.isDarkMode(this) ? 0x66F59E0B : 0x66FACC15;
		int qLen = query.length();
		int pos = 0;
		int count = 0;
		int currentMatch = 1;

		while ((pos = haystack.indexOf(query, pos)) >= 0) {
			editable.setSpan(
				new SearchMatchSpan(matchColor),
				pos,
				pos + qLen,
				android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
			);
			count++;
			if (pos == Index) {
				currentMatch = count;
			}
			pos += qLen;
		}

		if (subtitle != null) {
			if (count == 0) {
				subtitle.setText("No matches");
			} else if (count == 1) {
				subtitle.setText("1 match");
			} else {
				subtitle.setText("Match " + currentMatch + " of " + count);
			}
		}
	}

	private void Toast_Kill() {
		if (mToast != null) { mToast.cancel(); mToast = null; }
	}

	private void Toast_Now(String msg) {
		Toast_Kill();
		mToast = MainActivity.toaster(this, msg);
	}
}//Search
