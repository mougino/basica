/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import com.mougino.basica.MainActivity.ColoredTextAdapter;
import com.mougino.basica.MainActivity.TextStyle;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ListView;
import android.widget.TextView;

// Called from Editor when user selects Menu->Commands
// Displays command list residing in 01_commands.bas
public class CommandList extends Activity
{
	// Intent extra key to return selected command to Editor
	public static final String EXTRA_COMMAND = "com.mougino.basica.command";
	public static final String EXTRA_HINT    = "com.mougino.basica.command_hint";

	private ListView lv;
	private MainActivity.mOutputArray<String> output = new MainActivity.mOutputArray<String>();
	private static final String Chars = "abcdefghijklmnopqrstuvwxyz";
	private InputMethodManager IMM = null;
	private boolean showKB = true;
	private int mStarIndex = -1;

	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
		int btnBg        = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int subColor     = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		findViewById(R.id.helpRoot).setBackgroundColor(barBg);
		findViewById(R.id.helpHeader).setBackgroundColor(barBg);
		findViewById(R.id.helpDivider).setBackgroundColor(dividerColor);

		MainActivity.styleRoundIconButton(this, (android.widget.ImageButton) findViewById(R.id.btnHelpBack));

		((TextView) findViewById(R.id.tvHelpTitle)).setTextColor(titleColor);
		((TextView) findViewById(R.id.tvHelpSubtitle)).setTextColor(subColor);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		setContentView(R.layout.command_list);

		findViewById(R.id.btnHelpBack).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				setResult(RESULT_CANCELED);
				finish();
			}
		});

		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

		TextStyle style = new TextStyle(MainActivity.defaultTextStyle, Typeface.MONOSPACE);
		ColoredTextAdapter AA = new ColoredTextAdapter(this, output, style);

		lv = (ListView) findViewById(R.id.commands);
		lv.setAdapter(AA);
		lv.setTextFilterEnabled(false);
		lv.setBackgroundColor(AA.getBackgroundColor());
		lv.setDivider(new ColorDrawable(AA.getLineColor()));
		lv.setDividerHeight(1);
		lv.setFastScrollEnabled(true);

		String commandFile = "01_commands.bas";
		InputStream inputStream = null;
		try { inputStream = MainActivity.streamFromResource(MainActivity.SOURCE_SAMPLES_PATH, commandFile); }
		catch (Exception ex) { }

		if (inputStream != null) {
			InputStreamReader inputreader = new InputStreamReader(inputStream);
			BufferedReader buffreader = new BufferedReader(inputreader, 8192);
			String line;

			try {
				while ((line = buffreader.readLine()) != null) {
					if (mStarIndex < 0 && line.trim().equals("*")) {
						mStarIndex = output.size();
					}
					output.add(line);
				}
			} catch (IOException e1) {
				output.add("Error reading command list " + commandFile);
				MainActivity.closeStreams(buffreader, null);
			}
		} else {
			output.add("Command list " + commandFile + " not found");
		}

		// In CommandList.java OnItemClickListener:
		lv.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (position <= mStarIndex) return;
				String fullLine = output.get(position).trim();
				if (fullLine.isEmpty()) return;

				String insertText = null;
				for (SyntaxHighlighter.CommandEntry entry : SyntaxHighlighter.getCommandEntries(CommandList.this)) {
					if (entry.signature.equals(fullLine)) {
						insertText = entry.keyword;
						if (!entry.isFunc && !insertText.endsWith(":")) {
							insertText += " ";
						}
						break;
					}
				}
				// Fallback for lines skipped by SyntaxHighlighter (e.g. "'" or "? ...")
				if (insertText == null) {
					insertText = fullLine.startsWith("'") ? "'" : "? ";
				}

				Intent resultIntent = new Intent();
				resultIntent.putExtra(EXTRA_COMMAND, insertText);
				resultIntent.putExtra(EXTRA_HINT, fullLine);
				setResult(RESULT_OK, resultIntent);
				finish();
			}
		});
		lv.setFocusable(true);
		lv.setFocusableInTouchMode(true);
		IMM = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		IMM.hideSoftInputFromWindow(lv.getWindowToken(), 0);
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (!hasFocus || !showKB) return;
		lv.requestFocus();
		lv.postDelayed(new Runnable() {
			@Override
			public void run() {
				if (lv == null) return;
				IMM.showSoftInput(lv, InputMethodManager.SHOW_IMPLICIT);
			}
		}, 100);
		showKB = false;
	}

	@Override
	public boolean onKeyUp(int keyCode, KeyEvent event) {
		if (keyCode >= 29 && keyCode <= 54) {
			int n = keyCode - 29;
			char theChar = Chars.charAt(n);
			int z = output.size();
			for (int i = Math.max(0, mStarIndex + 1); i < z; ++i) {
				String line = output.get(i);
				if (line.isEmpty()) continue;	// in case 01_commands.bas ever contains a blank line
				char c = Character.toLowerCase(line.charAt(0));
				if ((c == theChar) || (c > theChar) || i == z - 1) {
					lv.setSelection(i);
					break;
				}
			}
		}
		return super.onKeyUp(keyCode, event);
	}
}
