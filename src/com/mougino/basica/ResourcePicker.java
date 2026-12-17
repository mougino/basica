/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import static com.mougino.basica.Editor.GO_UP;
import static com.mougino.basica.Editor.getDisplayPath;
import static com.mougino.basica.Editor.goUp;

public class ResourcePicker extends Activity {
	public static final String EXTRA_RESOURCES = "com.mougino.basica.selectedResources";

	private ResourceListAdapter mAdapter;
	private Toast mToast = null;

	private String mRootPath; // canonical path to basica/data
	private String mDirPath;  // canonical current directory
	private final ArrayList<ResItem> mItems = new ArrayList<ResItem>();
	private final Set<String> mSelectedRelPaths = new LinkedHashSet<String>();

	private TextView mTvTitle;
	private TextView mTvPath;
	private ImageButton mBtnBack;
	private LinearLayout mActionBar;
	private Button mBtnSelect;

	private static class ResItem {
		final String name;
		final String relPath; // relative to data/
		final boolean isDir;
		final boolean isGoUp;
		final String sizeText;

		ResItem(String name, String relPath, boolean isDir, boolean isGoUp, String sizeText) {
			this.name = name;
			this.relPath = relPath;
			this.isDir = isDir;
			this.isGoUp = isGoUp;
			this.sizeText = sizeText;
		}
	}

	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
		int btnBg        = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int pathColor    = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		findViewById(R.id.resRoot).setBackgroundColor(barBg);
		findViewById(R.id.resHeader).setBackgroundColor(barBg);
		findViewById(R.id.resDivider).setBackgroundColor(dividerColor);
		mActionBar.setBackgroundColor(barBg);

		MainActivity.styleRoundIconButton(this, mBtnBack);
		mTvTitle.setTextColor(titleColor);
		mTvPath.setTextColor(pathColor);

		mBtnSelect.setBackgroundColor(btnBg);
		mBtnSelect.setTextColor(titleColor);
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		MainActivity.InitDirs();
		mRootPath = canonicalOrAbs(MainActivity.getFilePath(MainActivity.DATA_DIR, null));
		mDirPath  = mRootPath;

		setContentView(R.layout.resource_picker);

		mTvTitle   = (TextView) findViewById(R.id.tvResTitle);
		mTvPath    = (TextView) findViewById(R.id.tvResPath);
		mBtnBack   = (ImageButton) findViewById(R.id.btnResBack);
		mActionBar = (LinearLayout) findViewById(R.id.resActionBar);
		mBtnSelect = (Button) findViewById(R.id.btnSelectResource);

		mBtnBack.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				setResult(RESULT_CANCELED);
				toastKill();
				finish();
			}
		});

		mBtnSelect.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (mSelectedRelPaths.isEmpty()) return;
				Intent result = new Intent();
				result.putStringArrayListExtra(EXTRA_RESOURCES, new ArrayList<String>(mSelectedRelPaths));
				setResult(RESULT_OK, result);
				toastKill();
				finish();
			}
		});

		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

		mAdapter = new ResourceListAdapter();
		ListView lv = (ListView) findViewById(R.id.resListView);
		lv.setAdapter(mAdapter);
		lv.setTextFilterEnabled(false);
		lv.setBackgroundColor(MainActivity.defaultTextStyle.mBackgroundColor);
		lv.setDivider(new ColorDrawable(MainActivity.defaultTextStyle.mLineColor));
		lv.setDividerHeight(1);

		lv.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (position < 0 || position >= mItems.size()) return;
				ResItem item = mItems.get(position);

				if (item.isGoUp) {
					navigateUp();
					return;
				}
				if (item.isDir) {
					mDirPath = canonicalOrAbs(new File(mDirPath, item.name).getPath());
					updateList();
					return;
				}

				// Toggle file selection
				if (mSelectedRelPaths.contains(item.relPath)) {
					mSelectedRelPaths.remove(item.relPath);
				} else {
					mSelectedRelPaths.add(item.relPath);
				}
				mAdapter.notifyDataSetChanged();
				updateActionBar();
			}
		});

		updateList();
	}

	private void navigateUp() {
		if (isAtRoot()) return;
		String upPath = canonicalOrAbs(goUp(mDirPath));
		if (upPath.equals(mDirPath) || !upPath.startsWith(mRootPath)) {
			toastNow("Directory Error: Cannot Go Up");
		} else {
			mDirPath = upPath;
			updateList();
		}
	}

	@Override
	public void onBackPressed() {
		if (!mSelectedRelPaths.isEmpty()) {
			mSelectedRelPaths.clear();
			mAdapter.notifyDataSetChanged();
			updateActionBar();
			return;
		}
		if (!isAtRoot()) {
			navigateUp();
			return;
		}
		setResult(RESULT_CANCELED);
		toastKill();
		finish();
	}

	private void updateActionBar() {
		int count = mSelectedRelPaths.size();
		if (count == 0) {
			mActionBar.setVisibility(View.GONE);
			mTvTitle.setText("Resource Picker");
		} else {
			mActionBar.setVisibility(View.VISIBLE);
			mTvTitle.setText("Resource Picker (" + count + " selected)");
		}
	}

	private void updateList() {
		File dir = new File(mDirPath);
		dir.mkdirs();
		String[] entries = dir.list();
		if (entries == null) {
			toastNow("System Error: " + mDirPath);
			return;
		}

		ArrayList<String> dirs = new ArrayList<String>();
		ArrayList<String> files = new ArrayList<String>();
		for (String s : entries) {
			File test = new File(mDirPath, s);
			if (test.isDirectory()) dirs.add(s);
			else files.add(s);
		}
		Collections.sort(dirs, String.CASE_INSENSITIVE_ORDER);
		Collections.sort(files, String.CASE_INSENSITIVE_ORDER);

		mItems.clear();
		if (!isAtRoot()) {
			mItems.add(new ResItem(GO_UP, "", true, true, ""));
		}
		for (String d : dirs) {
			mItems.add(new ResItem(d, "", true, false, ""));
		}
		for (String f : files) {
			File fileObj = new File(mDirPath, f);
			String rel = toRelativeDataPath(fileObj);
			mItems.add(new ResItem(f, rel, false, false, formatFileSize(fileObj.length())));
		}

		if (mTvPath != null) {
			mTvPath.setText(getDisplayPath(mDirPath));
		}
		if (mAdapter != null) {
			mAdapter.notifyDataSetChanged();
		}
		updateActionBar();
	}

	private String toRelativeDataPath(File file) {
		String canon = canonicalOrAbs(file.getPath());
		String prefix = mRootPath + File.separator;
		if (canon.startsWith(prefix)) {
			return canon.substring(prefix.length()).replace(File.separatorChar, '/');
		}
		return file.getName();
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
		return canonicalOrAbs(mDirPath).equals(mRootPath);
	}

	private String canonicalOrAbs(String path) {
		File f = new File(path);
		try { return f.getCanonicalPath(); }
		catch (IOException e) { return f.getAbsolutePath(); }
	}

	private void toastKill() {
		if (mToast != null) { mToast.cancel(); mToast = null; }
	}

	private void toastNow(String msg) {
		toastKill();
		mToast = MainActivity.toaster(this, msg);
	}

	private class ResourceListAdapter extends BaseAdapter {
		private final LayoutInflater mInflater = LayoutInflater.from(ResourcePicker.this);

		@Override public int getCount() { return mItems.size(); }
		@Override public Object getItem(int position) { return mItems.get(position); }
		@Override public long getItemId(int position) { return position; }

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			if (convertView == null) {
				convertView = mInflater.inflate(R.layout.file_manager_item, parent, false);
			}
			ResItem item = mItems.get(position);
			MainActivity.TextStyle style = MainActivity.defaultTextStyle;

			ImageView ivIcon = (ImageView) convertView.findViewById(R.id.ivItemIcon);
			TextView tvName  = (TextView) convertView.findViewById(R.id.tvItemName);
			TextView tvSize  = (TextView) convertView.findViewById(R.id.tvItemSize);

			boolean isSelected = !item.isDir && mSelectedRelPaths.contains(item.relPath);
			convertView.setBackgroundColor(isSelected ? 0x444DA6FF : style.mBackgroundColor);

			tvName.setText(item.name);
			tvName.setTextColor(style.mTextColor);
			tvName.setTextSize(Settings.getFont(ResourcePicker.this));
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
}
