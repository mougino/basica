/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.v4.app.OnBackPressedCallback;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import static com.mougino.basica.Editor.GO_UP;
import static com.mougino.basica.Editor.getDisplayPath;
import static com.mougino.basica.Editor.goUp;
import static com.mougino.basica.Editor.quote;

// Loads a file. Called from the Editor when user selects Menu->Load
public class LoadFile extends Activity {
	private static final String LOGTAG = "Load File";

	private LoadListAdapter mAdapter;
	private Toast mToast = null;

	private String mRootPath;
	private String mProgramPath;
	private final ArrayList<LoadItem> mItems = new ArrayList<LoadItem>();

	private TextView mTvTitle;
	private TextView mTvPath;
	private android.widget.ImageButton mBtnBack;

	private static class LoadItem {
		final String name;
		final boolean isDir;
		final boolean isGoUp;
		final String sizeText;
		boolean selected;

		LoadItem(String name, boolean isDir, boolean isGoUp, String sizeText) {
			this.name = name;
			this.isDir = isDir;
			this.isGoUp = isGoUp;
			this.sizeText = sizeText;
			this.selected = false;
		}
	}

	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg       = dark ? 0xFF000000 : 0xFFEDF2F7;
		int btnBg       = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int titleColor  = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int pathColor   = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor= dark ? 0xFF2D3139 : 0xFFCBD5E1;

		findViewById(R.id.loadRoot).setBackgroundColor(barBg);
		findViewById(R.id.loadHeader).setBackgroundColor(barBg);
		findViewById(R.id.loadDivider).setBackgroundColor(dividerColor);

		MainActivity.styleRoundIconButton(this, mBtnBack);
		mTvTitle.setTextColor(titleColor);
		mTvPath.setTextColor(pathColor);
	}

	// Add this helper method in LoadFile.java
	private void navigateUp() {
		if (isAtRoot()) {
			Toast_Now("Already at " + getDisplayPath(mRootPath));
			return;
		}
		String parentPath = canonicalOrAbs(goUp(mProgramPath));
		if (parentPath.equals(mProgramPath) || !parentPath.startsWith(mRootPath)) {
			Toast_Now("Directory Error: Cannot Go Up");
		} else {
			mProgramPath = parentPath;
			updateList();
		}
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		setContentView(R.layout.loadfile);

		mTvTitle = (TextView) findViewById(R.id.tvLoadTitle);
		mTvPath  = (TextView) findViewById(R.id.tvLoadPath);
		mBtnBack = (android.widget.ImageButton) findViewById(R.id.btnLoadBack);

		mBtnBack.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				setResult(RESULT_CANCELED);
				Toast_Kill();
				finish();
			}
		});

		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

		mRootPath = canonicalOrAbs(MainActivity.getSourcePath(null));
		String initialPath = canonicalOrAbs(Editor.ProgramPath);
		mProgramPath = initialPath.startsWith(mRootPath) ? initialPath : mRootPath;

		mAdapter = new LoadListAdapter();

		ListView lv = (ListView) findViewById(R.id.loadFile);
		lv.setAdapter(mAdapter);
		lv.setTextFilterEnabled(false);
		lv.setBackgroundColor(MainActivity.defaultTextStyle.mBackgroundColor);
		lv.setDivider(new ColorDrawable(MainActivity.defaultTextStyle.mLineColor));
		lv.setDividerHeight(1);

		updateList();

		lv.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (position < 0 || position >= mItems.size()) return;

				LoadItem item = mItems.get(position);
				if (item.isGoUp) {
					navigateUp();
					return;
				}

				if (item.isDir) {
					mProgramPath = canonicalOrAbs(new File(mProgramPath, item.name).getPath());
					updateList();
					return;
				}

				// Selected a .bas file
				item.selected = true;
				mAdapter.notifyDataSetChanged();

				FileLoader(item.name);
				setResult(RESULT_OK);
				Toast_Kill();
				finish();
			}
		});
	}

	@Override
	public void onBackPressed() {
		if (!isAtRoot()) {
			navigateUp();
			return;
		}
		setResult(RESULT_CANCELED);
		Toast_Kill();
		finish();
	}

	private void Toast_Kill() {
		if (mToast != null) { mToast.cancel(); mToast = null; }
	}

	private void Toast_Now(String msg) {
		Toast_Kill();
		mToast = MainActivity.toaster(this, msg);
	}

	private void updateList() {
		File dir = new File(mProgramPath);
		dir.mkdirs();

		String[] fileList = dir.list();
		if (fileList == null) {
			Toast_Now("System Error: " + mProgramPath);
			return;
		}

		ArrayList<String> dirs = new ArrayList<String>();
		ArrayList<String> files = new ArrayList<String>();
		for (String s : fileList) {
			File test = new File(mProgramPath, s);
			if (test.isDirectory()) {
				dirs.add(s);
			} else if (s.toLowerCase(Locale.getDefault()).endsWith(".bas")) {
				files.add(s);
			}
		}
		Collections.sort(dirs, String.CASE_INSENSITIVE_ORDER);
		Collections.sort(files, String.CASE_INSENSITIVE_ORDER);

		mItems.clear();
		if (!isAtRoot()) {
			mItems.add(new LoadItem(GO_UP, true, true, ""));
		}
		for (String d : dirs) {
			mItems.add(new LoadItem(d, true, false, ""));
		}
		for (String f : files) {
			File fileObj = new File(mProgramPath, f);
			mItems.add(new LoadItem(f, false, false, formatFileSize(fileObj.length())));
		}

		if (mTvPath != null) {
			mTvPath.setText(getDisplayPath(mProgramPath));
		}
		if (mAdapter != null) {
			mAdapter.notifyDataSetChanged();
		}
	}

	private String formatFileSize(long bytes) {
		if (bytes < 1024) return bytes + " B";
		double kb = bytes / 1024.0;
		if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb);
		double mb = kb / 1024.0;
		if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb);
		return String.format(Locale.US, "%.1f GB", mb / 1024.0);
	}

	private boolean isAtRoot() {
		return canonicalOrAbs(mProgramPath).equals(mRootPath);
	}

	private String canonicalOrAbs(String path) {
		File f = new File(path);
		try { return f.getCanonicalPath(); }
		catch (IOException e) { return f.getAbsolutePath(); }
	}

	private class LoadListAdapter extends BaseAdapter {
		private final LayoutInflater mInflater = LayoutInflater.from(LoadFile.this);

		@Override
		public int getCount() { return mItems.size(); }

		@Override
		public Object getItem(int position) { return mItems.get(position); }

		@Override
		public long getItemId(int position) { return position; }

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			if (convertView == null) {
				convertView = mInflater.inflate(R.layout.file_manager_item, parent, false);
			}

			LoadItem item = mItems.get(position);
			MainActivity.TextStyle style = MainActivity.defaultTextStyle;

			ImageView ivIcon = (ImageView) convertView.findViewById(R.id.ivItemIcon);
			TextView tvName  = (TextView) convertView.findViewById(R.id.tvItemName);
			TextView tvSize  = (TextView) convertView.findViewById(R.id.tvItemSize);

			convertView.setBackgroundColor(item.selected ? style.mHighlightColor : style.mBackgroundColor);

			tvName.setText(item.name);
			tvName.setTextColor(style.mTextColor);
			tvName.setTextSize(Settings.getFont(LoadFile.this));
			tvName.setTypeface(Typeface.MONOSPACE);

			if (item.isGoUp || item.isDir) {
				ivIcon.setVisibility(View.VISIBLE);
				ivIcon.setImageResource(R.drawable.ic_folder);
				tvSize.setVisibility(View.GONE);
			} else {
				ivIcon.setVisibility(View.VISIBLE);
				ivIcon.setImageResource(R.drawable.ic_file);
				tvSize.setText(item.sizeText);
				tvSize.setVisibility(View.VISIBLE);
			}

			return convertView;
		}
	}

	private void FileLoader(String aFileName) {
		MainActivity.clearProgram();
		Editor.DisplayText = "";

		Editor.ProgramPath = mProgramPath;
		Editor.ProgramFileName = aFileName;

		String FullFileName = new File(mProgramPath, aFileName).getPath();

		ArrayList<String> lines = new ArrayList<String>();
		int size = MainActivity.loadProgramFileToList(true, FullFileName, lines);
		if (size == 0) {
			String msg = "! Load Error: " + quote(aFileName) + " not found";
			lines.add(msg);
			size = msg.length() + 1;
		}

		Editor.DisplayText = MainActivity.loadProgramListToString(lines, size);
		Editor.InitialProgramSize = Editor.DisplayText.length();
		Editor.Saved = true;
		if (Editor.mText == null) {
			throw new RuntimeException("LoadFile: Editor.mText null");
		}
		Editor.mText.setText(Editor.DisplayText);
	}
}
