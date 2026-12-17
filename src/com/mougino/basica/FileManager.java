/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v4.app.OnBackPressedCallback;
import android.text.InputType;
import android.view.View;
import android.view.Window;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import android.content.ClipData;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import static com.mougino.basica.Editor.GO_UP;
import static com.mougino.basica.Editor.getDisplayPath;
import static com.mougino.basica.Editor.goUp;

/**
 * Basic file browser supporting navigation, multi-select (long-press),
 * Copy, Cut, Paste, single-item Rename, and Delete with confirmation.
 * Added header overflow menu for creating folders and importing files via SAF.
 */
public class FileManager extends Activity {
	private static final String LOGTAG = "FilesManager";
	private static final int REQ_IMPORT_FILES = 1001;
	private static final int MENU_NEW_FOLDER = 1;
	private static final int MENU_IMPORT_FILES = 2;

	private FileListAdapter mAdapter;
	private Toast mToast = null;

	private String mRootPath; // top basica root
	private String mDirPath; // absolute current path
	private final ArrayList<FileItem> mItems = new ArrayList<FileItem>();

	private final Set<String> mSelectedNames = new HashSet<String>();
	private final ArrayList<File> mClipboardFiles = new ArrayList<File>();
	private ClipboardMode mClipboardMode = ClipboardMode.NONE;

	private TextView mTvTitle;
	private TextView mTvPath;
	private LinearLayout mActionBar;
	private android.widget.ImageButton mBtnBack;
	private Button mBtnCopy;
	private Button mBtnCut;
	private Button mBtnRename;
	private Button mBtnDelete;
	private Button mBtnMore;

	private enum ClipboardMode {
		NONE, COPY, CUT
	}

	private static class FileItem {
		final String name;
		final boolean isDir;
		final boolean isGoUp;
		final String sizeText;
		boolean selected;

		FileItem(String name, boolean isDir, boolean isGoUp, String sizeText, boolean selected) {
			this.name = name;
			this.isDir = isDir;
			this.isGoUp = isGoUp;
			this.sizeText = sizeText;
			this.selected = selected;
		}
	}

	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg      = dark ? 0xFF000000 : 0xFFEDF2F7; // pure black in dark mode, soft ice-gray in light mode
		int btnBg      = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int titleColor = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int pathColor  = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int deleteColor= dark ? 0xFFF87171 : 0xFFC62828;

		View header = findViewById(R.id.filesHeader);
		((View) header.getParent()).setBackgroundColor(barBg); // paints behind top status bar & bottom nav bar!
		header.setBackgroundColor(barBg);
		mActionBar.setBackgroundColor(barBg);

		MainActivity.styleRoundIconButton(this, mBtnBack);
		mBtnMore.setBackgroundColor(btnBg);
		mBtnMore.setTextColor(titleColor);

		mTvTitle.setTextColor(titleColor);
		mTvPath.setTextColor(pathColor);

		mBtnCopy.setBackgroundColor(btnBg);
		mBtnCopy.setTextColor(titleColor);
		mBtnCut.setBackgroundColor(btnBg);
		mBtnCut.setTextColor(titleColor);
		mBtnRename.setBackgroundColor(btnBg);
		mBtnDelete.setBackgroundColor(btnBg);
		mBtnDelete.setTextColor(deleteColor);
	}

	private void navigateUp() {
		if (isAtRoot()) {
			Toast_Now("Already at " + getDisplayPath(mRootPath));
			return;
		}
		String upPath = canonicalOrAbs(goUp(mDirPath));
		if (upPath.equals(mDirPath) || !upPath.startsWith(mRootPath)) {
			Toast_Now("Directory Error: Cannot Go Up");
		} else {
			mSelectedNames.clear();
			mDirPath = upPath;
			updateList();
		}
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE); // Use our custom header bar with Back button
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		MainActivity.InitDirs();
		mRootPath = canonicalOrAbs(MainActivity.getFilePath());
		mDirPath = mRootPath;

		setContentView(R.layout.file_manager);

		mTvTitle = (TextView) findViewById(R.id.tvFilesTitle);
		mTvPath = (TextView) findViewById(R.id.tvFilesPath);
		mActionBar = (LinearLayout) findViewById(R.id.filesActionBar);
		mBtnBack = (android.widget.ImageButton) findViewById(R.id.btnFilesBack);
		mBtnCopy = (Button) findViewById(R.id.btnFileCopy);
		mBtnCut = (Button) findViewById(R.id.btnFileCut);
		mBtnRename = (Button) findViewById(R.id.btnFileRename);
		mBtnDelete = (Button) findViewById(R.id.btnFileDelete);
		mBtnMore = (Button) findViewById(R.id.btnFilesMore);
		mBtnMore.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				showMoreMenu(v);
			}
		});
		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

		mAdapter = new FileListAdapter();

		ListView lv = (ListView) findViewById(R.id.deleteFile);
		lv.setAdapter(mAdapter);
		lv.setTextFilterEnabled(false);
		lv.setBackgroundColor(MainActivity.defaultTextStyle.mBackgroundColor);
		lv.setDivider(new ColorDrawable(MainActivity.defaultTextStyle.mLineColor));
		lv.setDividerHeight(1);

		// Top-left Back button: cancel any pending action and return immediately to
		// Editor
		mBtnBack.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				clearStateAndExit();
			}
		});

		// Long-press: select item and open contextual action bar
		lv.setOnItemLongClickListener(new OnItemLongClickListener() {
			@Override
			public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
				if (position < 0 || position >= mItems.size())
					return true;
				String name = mItems.get(position).name;
				if (GO_UP.equals(name))
					return true;

				// If a Copy/Cut was pending, cancel it and start fresh selection
				if (mClipboardMode != ClipboardMode.NONE) {
					mClipboardMode = ClipboardMode.NONE;
					mClipboardFiles.clear();
				}

				toggleSelection(name, position);
				return true;
			}
		});

		// Short tap: toggle selection if already selecting, otherwise navigate
		// directories
		lv.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (position < 0 || position >= mItems.size())
					return;
				String name = mItems.get(position).name;

				if (GO_UP.equals(name)) {
					navigateUp();
					return;
				}

				// If currently in multi-select mode, single tap toggles selection
				if (!mSelectedNames.isEmpty()) {
					toggleSelection(name, position);
					return;
				}

				File target = new File(mDirPath, name);
				if (target.isDirectory()) {
					mDirPath = canonicalOrAbs(target.getPath());
					updateList();
				} else {
					Toast_Now("Long-press to select files");
				}
			}
		});

		setupActionBarListeners();
		updateList();
	}

	private void setupActionBarListeners() {
		// Copy OR Paste
		mBtnCopy.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (mClipboardMode == ClipboardMode.NONE) {
					startClipboardOperation(ClipboardMode.COPY);
				} else {
					performPaste();
				}
			}
		});

		// Cut OR Cancel copy / Cancel cut
		mBtnCut.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (mClipboardMode == ClipboardMode.NONE) {
					startClipboardOperation(ClipboardMode.CUT);
				} else {
					mClipboardMode = ClipboardMode.NONE;
					mClipboardFiles.clear();
					updateActionBar();
					Toast_Now("Cancelled");
				}
			}
		});

		// Rename (enabled only when 1 item is selected)
		mBtnRename.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (mSelectedNames.size() != 1)
					return;
				String oldName = mSelectedNames.iterator().next();
				promptRename(oldName);
			}
		});

		// Delete (shows confirmation dialog)
		mBtnDelete.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (mSelectedNames.isEmpty())
					return;
				confirmDelete();
			}
		});
	}

	private void toggleSelection(String name, int position) {
		if (mSelectedNames.contains(name)) {
			mSelectedNames.remove(name);
			mItems.get(position).selected = false;
		} else {
			mSelectedNames.add(name);
			mItems.get(position).selected = true;
		}
		mAdapter.notifyDataSetChanged();
		updateActionBar();
	}

	private void startClipboardOperation(ClipboardMode mode) {
		if (mSelectedNames.isEmpty())
			return;
		mClipboardFiles.clear();
		for (String name : mSelectedNames) {
			mClipboardFiles.add(new File(mDirPath, name));
		}
		mClipboardMode = mode;
		mSelectedNames.clear();
		clearListSelectionHighlights();
		updateActionBar();
		Toast_Now((mode == ClipboardMode.COPY ? "Copy: " : "Cut: ")
				+ mClipboardFiles.size() + " item(s) — navigate & tap Paste");
	}

	private void updateActionBar() {
		if (mClipboardMode != ClipboardMode.NONE) {
			mActionBar.setVisibility(View.VISIBLE);
			mBtnCopy.setText("Paste");
			mBtnCopy.setEnabled(true);
			mBtnCopy.setAlpha(1.0f);

			mBtnCut.setText(mClipboardMode == ClipboardMode.COPY ? "Cancel copy" : "Cancel cut");
			mBtnCut.setEnabled(true);
			mBtnCut.setAlpha(1.0f);

			mBtnRename.setVisibility(View.GONE);
			mBtnDelete.setVisibility(View.GONE);
			mTvTitle.setText(getString(R.string.fileman_name) + " (" + (mClipboardMode == ClipboardMode.COPY ? "Copy " : "Cut ")
					+ mClipboardFiles.size() + ")");
			return;
		}

		int count = mSelectedNames.size();
		if (count == 0) {
			mActionBar.setVisibility(View.GONE);
			mTvTitle.setText(getResources().getString(R.string.fileman_name));
			return;
		}

		mActionBar.setVisibility(View.VISIBLE);
		mBtnCopy.setText("Copy");
		mBtnCopy.setEnabled(true);
		mBtnCopy.setAlpha(1.0f);

		mBtnCut.setText("Cut");
		mBtnCut.setEnabled(true);
		mBtnCut.setAlpha(1.0f);

		mBtnRename.setVisibility(View.VISIBLE);
		boolean single = (count == 1);
		int enabledText = Settings.isDarkMode(this) ? 0xFFE6EDF3 : 0xFF1A2230;
		mBtnRename.setEnabled(single);
		mBtnRename.setAlpha(single ? 1.0f : 0.4f);
		mBtnRename.setTextColor(single ? enabledText : Color.GRAY);
		mBtnDelete.setVisibility(View.VISIBLE);
		mBtnDelete.setEnabled(true);
		mBtnDelete.setAlpha(1.0f);
		mTvTitle.setText(getString(R.string.fileman_name) + " (" + count + " selected)");
	}

	private void promptRename(final String oldName) {
		final AlertDialog.Builder alert = new AlertDialog.Builder(this);
		final EditText input = new EditText(this);
		input.setText(oldName);
		input.setInputType(InputType.TYPE_CLASS_TEXT);
		input.selectAll();
		alert.setTitle("Rename");
		alert.setView(input);
		alert.setCancelable(true);
		alert.setPositiveButton("OK", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				String newName = input.getText().toString().trim();
				if (newName.isEmpty() || newName.contains("/") || newName.equals(".") || newName.equals("..")) {
					Toast_Now("Invalid name");
					return;
				}
				if (newName.equals(oldName))
					return;
				File src = new File(mDirPath, oldName);
				File dst = new File(mDirPath, newName);
				if (dst.exists()) {
					Toast_Now("Destination already exists");
					return;
				}
				if (src.renameTo(dst)) {
					mSelectedNames.clear();
					updateList();
					Toast_Now("Renamed to " + newName);
				} else {
					Toast_Now("Rename failed");
				}
			}
		});
		alert.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.cancel();
			}
		});
		alert.show();
	}

	private void confirmDelete() {
		final ArrayList<String> targets = new ArrayList<String>(mSelectedNames);
		Collections.sort(targets);

		String msg = (targets.size() == 1)
			? "Delete " + Editor.quote(targets.get(0)) + "?"
			: "Delete " + targets.size() + " selected items?";

		AlertDialog.Builder alertBuild = new AlertDialog.Builder(this);
		alertBuild
			.setTitle("Confirm Delete")
			.setMessage(msg)
			.setCancelable(true)
			.setPositiveButton("DELETE", new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int id) {
					dialog.cancel();
					int deleted = 0;
					for (String name : targets) {
						File f = new File(mDirPath, name);
						if (deleteRecursive(f)) deleted++;
					}
					mSelectedNames.clear();
					updateList();
					Toast_Now("Deleted " + deleted + " item(s)");
				}
			})
			.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int id) {
					dialog.cancel();
				}
			});

		alertBuild.show();
	}

	private void performPaste() {
		if (mClipboardFiles.isEmpty() || mClipboardMode == ClipboardMode.NONE)
			return;
		final File destDir = new File(mDirPath);
		final String destDirCanon = canonicalOrAbs(destDir.getPath());
		boolean anyConflict = false;
		for (File src : mClipboardFiles) {
			String srcCanon = canonicalOrAbs(src.getPath());
			if (src.isDirectory()
					&& (destDirCanon.equals(srcCanon) || destDirCanon.startsWith(srcCanon + File.separator))) {
				Toast_Now("Cannot paste folder into itself");
				return;
			}
			File dst = new File(destDir, src.getName());
			if (dst.exists() && !canonicalOrAbs(dst.getPath()).equals(srcCanon)) {
				anyConflict = true;
			}
		}
		if (anyConflict) {
			new AlertDialog.Builder(this)
					.setTitle("Overwrite existing?")
					.setMessage("One or more items already exist in this folder. Overwrite them?")
					.setPositiveButton("Overwrite", new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							executePaste(destDir);
						}
					})
					.setNegativeButton("Cancel", null)
					.show();
		} else {
			executePaste(destDir);
		}
	}

	private void executePaste(File destDir) {
		int count = 0;
		for (File src : mClipboardFiles) {
			if (!src.exists())
				continue;
			File dst = new File(destDir, src.getName());
			String srcCanon = canonicalOrAbs(src.getPath());
			String dstCanon = canonicalOrAbs(dst.getPath());
			if (srcCanon.equals(dstCanon)) {
				if (mClipboardMode == ClipboardMode.CUT) {
					count++;
					continue;
				} else {
					dst = makeUniqueCopyTarget(destDir, src);
				}
			} else if (dst.exists()) {
				deleteRecursive(dst);
			}
			if (mClipboardMode == ClipboardMode.CUT) {
				if (src.renameTo(dst)) {
					count++;
				} else if (copyRecursive(src, dst) && deleteRecursive(src)) {
					count++;
				}
			} else {
				if (copyRecursive(src, dst)) {
					count++;
				}
			}
		}
		String verb = (mClipboardMode == ClipboardMode.COPY) ? "Copied " : "Moved ";
		mClipboardMode = ClipboardMode.NONE;
		mClipboardFiles.clear();
		mSelectedNames.clear();
		updateList();
		Toast_Now(verb + count + " item(s)");
	}

	// Auto-number duplicates as "name (1).ext", "name (2).ext", etc. (or "folder (1)" for directories)
	private File makeUniqueCopyTarget(File dir, File src) {
		String name = src.getName();
		String base = name;
		String ext = "";
		if (!src.isDirectory()) {
			int dot = name.lastIndexOf('.');
			if (dot > 0) {
				base = name.substring(0, dot);
				ext = name.substring(dot);
			}
		}
		int n = 1;
		File candidate;
		do {
			candidate = new File(dir, base + " (" + n + ")" + ext);
			n++;
		} while (candidate.exists());
		return candidate;
	}

	private boolean copyRecursive(File src, File dst) {
		if (src.isDirectory()) {
			if (!dst.exists() && !dst.mkdirs())
				return false;
			String[] children = src.list();
			if (children != null) {
				for (String child : children) {
					if (!copyRecursive(new File(src, child), new File(dst, child)))
						return false;
				}
			}
			return true;
		} else {
			InputStream in = null;
			OutputStream out = null;
			try {
				in = new FileInputStream(src);
				out = new FileOutputStream(dst);
				byte[] buf = new byte[8192];
				int len;
				while ((len = in.read(buf)) > 0) {
					out.write(buf, 0, len);
				}
				return true;
			} catch (IOException e) {
				return false;
			} finally {
				MainActivity.closeStreams(in, out);
			}
		}
	}

	private boolean deleteRecursive(File target) {
		if (target == null || !target.exists())
			return false;
		if (target.isDirectory()) {
			File[] children = target.listFiles();
			if (children != null) {
				for (File child : children) {
					if (!deleteRecursive(child))
						return false;
				}
			}
		}
		return target.delete();
	}

	private void updateList() {
		ArrayList<String> dirs = new ArrayList<String>();
		ArrayList<String> files = new ArrayList<String>();
		File dir = new File(mDirPath);
		String[] entries = dir.list();
		if (entries != null) {
			for (String s : entries) {
				File test = new File(mDirPath, s);
				if (test.isDirectory()) {
					dirs.add(s);
				} else {
					files.add(s);
				}
			}
		}
		Collections.sort(dirs, String.CASE_INSENSITIVE_ORDER);
		Collections.sort(files, String.CASE_INSENSITIVE_ORDER);

		mItems.clear();

		if (!isAtRoot()) {
			mItems.add(new FileItem(GO_UP, true, true, "", false));
		}

		for (String d : dirs) {
			mItems.add(new FileItem(d, true, false, "", mSelectedNames.contains(d)));
		}
		for (String f : files) {
			File fileObj = new File(mDirPath, f);
			mItems.add(new FileItem(f, false, false, formatFileSize(fileObj.length()), mSelectedNames.contains(f)));
		}

		if (mTvPath != null) {
			mTvPath.setText(getDisplayPath(mDirPath));
		}

		if (mAdapter != null) {
			mAdapter.notifyDataSetChanged();
		}
		updateActionBar();
	}

	// Format byte count as B / KB / MB / GB
	private String formatFileSize(long bytes) {
		if (bytes < 1024) {
			return bytes + " B";
		}
		double kb = bytes / 1024.0;
		if (kb < 1024) {
			return String.format(Locale.US, "%.1f KB", kb);
		}
		double mb = kb / 1024.0;
		if (mb < 1024) {
			return String.format(Locale.US, "%.1f MB", mb);
		}
		double gb = mb / 1024.0;
		return String.format(Locale.US, "%.1f GB", gb);
	}

	private void clearListSelectionHighlights() {
		for (FileItem item : mItems) {
			item.selected = false;
		}
		if (mAdapter != null) {
			mAdapter.notifyDataSetChanged();
		}
	}

	private class FileListAdapter extends BaseAdapter {
		private final LayoutInflater mInflater = LayoutInflater.from(FileManager.this);

		@Override
		public int getCount() {
			return mItems.size();
		}

		@Override
		public Object getItem(int position) {
			return mItems.get(position);
		}

		@Override
		public long getItemId(int position) {
			return position;
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			if (convertView == null) {
				convertView = mInflater.inflate(R.layout.file_manager_item, parent, false);
			}

			FileItem item = mItems.get(position);
			MainActivity.TextStyle style = MainActivity.defaultTextStyle;

			ImageView ivIcon = (ImageView) convertView.findViewById(R.id.ivItemIcon);
			TextView tvName = (TextView) convertView.findViewById(R.id.tvItemName);
			TextView tvSize = (TextView) convertView.findViewById(R.id.tvItemSize);

			convertView.setBackgroundColor(item.selected ? 0x444DA6FF : style.mBackgroundColor);

			tvName.setText(item.name);
			tvName.setTextColor(style.mTextColor);
			tvName.setTextSize(Settings.getFont(FileManager.this));
			tvName.setTypeface(Typeface.MONOSPACE);

			if (item.isGoUp) {
				ivIcon.setVisibility(View.VISIBLE);
				ivIcon.setImageResource(R.drawable.ic_folder);
				tvSize.setVisibility(View.GONE);
			} else if (item.isDir) {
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

	private boolean isAtRoot() {
		return canonicalOrAbs(mDirPath).equals(mRootPath);
	}

	private String canonicalOrAbs(String path) {
		File f = new File(path);
		try {
			return f.getCanonicalPath();
		} catch (IOException e) {
			return f.getAbsolutePath();
		}
	}

	private void clearStateAndExit() {
		mSelectedNames.clear();
		mClipboardFiles.clear();
		mClipboardMode = ClipboardMode.NONE;
		Toast_Kill();
		finish();
	}

	@Override
	public void onBackPressed() {
		// 1. First cancel active selection or clipboard operation
		if (!mSelectedNames.isEmpty() || mClipboardMode != ClipboardMode.NONE) {
			mSelectedNames.clear();
			mClipboardFiles.clear();
			mClipboardMode = ClipboardMode.NONE;
			clearListSelectionHighlights();
			updateActionBar();
			return;
		}
		// 2. Next, go up one folder if not at root
		if (!isAtRoot()) {
			navigateUp();
			return;
		}
		// 3. Finally, exit to Editor if already at root
		clearStateAndExit();
	}

	private void Toast_Kill() {
		if (mToast != null) {
			mToast.cancel();
			mToast = null;
		}
	}

	private void Toast_Now(String msg) {
		Toast_Kill();
		mToast = MainActivity.toaster(this, msg);
	}

	// Overflow menu with "Create new folder" and "Import files here"
	private void showMoreMenu(View anchor) {
		final boolean dark = Settings.isDarkMode(this);
		final int bgColor   = dark ? 0xFF1E242D : 0xFFFFFFFF;
		final int borderCol = dark ? 0xFF334155 : 0xFFCBD5E1;
		final int textColor = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		final int iconTint  = dark ? 0xFF38BDF8 : 0xFF0E8A9E;

		final String[] titles = {
			"Create new folder",
			"Import files here"
		};
		final int[] icons = {
			R.drawable.ic_folder,
			R.drawable.ic_menu_import
		};

		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
		bg.setColor(bgColor);
		bg.setCornerRadius(android.util.TypedValue.applyDimension(
			android.util.TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()));
		bg.setStroke((int) android.util.TypedValue.applyDimension(
			android.util.TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()), borderCol);

		final android.widget.ListPopupWindow popup = new android.widget.ListPopupWindow(this);
		popup.setAnchorView(anchor);
		popup.setModal(true);
		popup.setBackgroundDrawable(bg);
		popup.setWidth((int) android.util.TypedValue.applyDimension(
			android.util.TypedValue.COMPLEX_UNIT_DIP, 200, getResources().getDisplayMetrics()));

		int itemH = (int) android.util.TypedValue.applyDimension(
			android.util.TypedValue.COMPLEX_UNIT_DIP, 44, getResources().getDisplayMetrics());
		popup.setHeight(itemH * titles.length + 8);

		popup.setAdapter(new BaseAdapter() {
			@Override public int getCount() { return titles.length; }
			@Override public Object getItem(int pos) { return titles[pos]; }
			@Override public long getItemId(int pos) { return pos; }

			@Override
			public View getView(int pos, View convertView, ViewGroup parent) {
				if (convertView == null) {
					convertView = getLayoutInflater().inflate(R.layout.editor_menu_item, parent, false);
				}
				ImageView iv = (ImageView) convertView.findViewById(R.id.ivMenuIcon);
				TextView tv  = (TextView) convertView.findViewById(R.id.tvMenuTitle);

				iv.setImageResource(icons[pos]);
				if (pos == 1) {
					iv.setColorFilter(iconTint);
				} else {
					iv.clearColorFilter(); // keep ic_folder's signature cyan fill
				}
				tv.setText(titles[pos]);
				tv.setTextColor(textColor);
				return convertView;
			}
		});

		popup.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
				popup.dismiss();
				if (pos == 0) {
					promptNewFolder();
				} else if (pos == 1) {
					launchFileImporter();
				}
			}
		});
		popup.show();
	}

	// Create a subfolder in mDirPath
	private void promptNewFolder() {
		final AlertDialog.Builder alert = new AlertDialog.Builder(this);
		final EditText input = new EditText(this);
		input.setHint("Folder name");
		input.setInputType(InputType.TYPE_CLASS_TEXT);
		alert.setTitle("Create new folder");
		alert.setView(input);
		alert.setCancelable(true);
		alert.setPositiveButton("Create", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				String folderName = input.getText().toString().trim();
				if (folderName.isEmpty() || folderName.contains("/") || folderName.equals(".") || folderName.equals("..")) {
					Toast_Now("Invalid folder name");
					return;
				}
				File newDir = new File(mDirPath, folderName);
				if (newDir.exists()) {
					Toast_Now("Already exists");
					return;
				}
				if (newDir.mkdirs()) {
					updateList();
					Toast_Now("Created " + folderName);
				} else {
					Toast_Now("Failed to create folder");
				}
			}
		});
		alert.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.cancel();
			}
		});
		alert.show();
	}

	// Launch system document picker with multi-select (no storage permissions required)
	private void launchFileImporter() {
		Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
		intent.addCategory(Intent.CATEGORY_OPENABLE);
		intent.setType("*/*");
		intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
		try {
			startActivityForResult(intent, REQ_IMPORT_FILES);
		} catch (Exception e) {
			Toast_Now("No file picker available");
		}
	}

	// Handle selected URIs from document picker
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if (requestCode != REQ_IMPORT_FILES || resultCode != RESULT_OK || data == null) {
			return;
		}

		ArrayList<Uri> uris = new ArrayList<Uri>();
		ClipData clipData = data.getClipData();
		if (clipData != null) {
			for (int i = 0; i < clipData.getItemCount(); i++) {
				Uri uri = clipData.getItemAt(i).getUri();
				if (uri != null) {
					uris.add(uri);
				}
			}
		} else if (data.getData() != null) {
			uris.add(data.getData());
		}

		if (uris.isEmpty()) {
			return;
		}

		int imported = 0;
		File destDir = new File(mDirPath);
		for (Uri uri : uris) {
			if (importSingleUri(uri, destDir)) {
				imported++;
			}
		}

		updateList();
		Toast_Now("Imported " + imported + " item(s)");
	}

	// Stream URI content into current directory, auto-numbering conflicts via makeUniqueCopyTarget
	private boolean importSingleUri(Uri uri, File destDir) {
		String fileName = queryDisplayName(uri);
		if (fileName == null || fileName.trim().isEmpty()) {
			fileName = "imported_file";
		}
		fileName = new File(fileName).getName();

		File dst = new File(destDir, fileName);
		if (dst.exists()) {
			dst = makeUniqueCopyTarget(destDir, dst);
		}

		InputStream in = null;
		OutputStream out = null;
		try {
			in = getContentResolver().openInputStream(uri);
			if (in == null) {
				return false;
			}
			out = new FileOutputStream(dst);
			byte[] buf = new byte[8192];
			int len;
			while ((len = in.read(buf)) > 0) {
				out.write(buf, 0, len);
			}
			return true;
		} catch (IOException e) {
			if (dst.exists()) {
				dst.delete();
			}
			return false;
		} finally {
			MainActivity.closeStreams(in, out);
		}
	}

	// Resolve original filename from content URI
	private String queryDisplayName(Uri uri) {
		String result = null;
		if ("content".equals(uri.getScheme())) {
			Cursor cursor = null;
			try {
				cursor = getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null);
				if (cursor != null && cursor.moveToFirst()) {
					int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
					if (idx >= 0) {
						result = cursor.getString(idx);
					}
				}
			} catch (Exception ignored) {
			} finally {
				if (cursor != null) {
					cursor.close();
				}
			}
		}
		if (result == null) {
			result = uri.getLastPathSegment();
		}
		return result;
	}
}