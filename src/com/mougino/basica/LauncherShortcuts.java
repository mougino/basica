/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

public class LauncherShortcuts extends Activity {
	public static final String EXTRA_LS_FILENAME = "com.mougino.basica.fn";
	private EditText theText1;
	private EditText theText2;
	private EditText theText3;
	private Button browseProgButton;
	private Button browseIconButton;
	private Button okButton;
	private Button cancelButton;

	private String mAppName = "";
	private String mProgPath = "";
	private Bitmap mIcon = null;

	private boolean mHaveProgName = false;
	private boolean mHaveIconName = false;
	private boolean mHaveAppName = false;
	private boolean mProgExists = false;
	private boolean mIconExists = false;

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
		int bodyBg       = dark ? 0xFF161B22 : 0xFFF8FAFC;
		int inputBg      = dark ? 0xFF1E242D : 0xFFFFFFFF;
		int btnBg        = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int labelColor   = dark ? 0xFF94A3B8 : 0xFF475569;
		int hintColor    = dark ? 0xFF64748B : 0xFF94A3B8;
		int accentColor  = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		findViewById(R.id.scRoot).setBackgroundColor(barBg);
		findViewById(R.id.scHeader).setBackgroundColor(barBg);
		findViewById(R.id.scDivider).setBackgroundColor(dividerColor);
		findViewById(R.id.scBodyScroll).setBackgroundColor(bodyBg);

		MainActivity.styleRoundIconButton(this, (ImageButton) findViewById(R.id.btnScBack));
		TextView tvTitle = (TextView) findViewById(R.id.tvScTitle);
		tvTitle.setText(getString(R.string.app_name) + " shortcut");
		tvTitle.setTextColor(titleColor);
		((TextView) findViewById(R.id.tvScSubtitle)).setTextColor(accentColor);

		((TextView) findViewById(R.id.enter_text)).setTextColor(labelColor);
		((TextView) findViewById(R.id.enter_text2)).setTextColor(labelColor);
		((TextView) findViewById(R.id.enter_text3)).setTextColor(labelColor);

		EditText[] fields = { theText1, theText2, theText3 };
		for (EditText et : fields) {
			et.setTextColor(titleColor);
			et.setHintTextColor(hintColor);
			et.setBackground(makeInputBox(inputBg, dividerColor));
		}

		Button[] stdBtns = { browseProgButton, browseIconButton, cancelButton };
		for (Button b : stdBtns) {
			b.setBackgroundColor(btnBg);
			b.setTextColor(titleColor);
		}
		okButton.setBackgroundColor(accentColor);
		okButton.setTextColor(dark ? 0xFF0B111A : 0xFFFFFFFF);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		final Intent intent = getIntent();
		if (!Intent.ACTION_CREATE_SHORTCUT.equals(intent.getAction())) {
			finish();
			return;
		}

		ensureBasicPathsInitialized();
		setContentView(R.layout.get_sc_parms);

		findViewById(R.id.btnScBack).setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});

		theText1 = (EditText) findViewById(R.id.the_text1);
		theText2 = (EditText) findViewById(R.id.the_text2);
		theText3 = (EditText) findViewById(R.id.the_text3);

		theText1.setEnabled(false);
		theText1.setFocusable(false);
		theText2.setEnabled(false);
		theText2.setFocusable(false);

		browseProgButton = (Button) findViewById(R.id.browse_prog_button);
		browseIconButton = (Button) findViewById(R.id.browse_icon_button);
		okButton = (Button) findViewById(R.id.ok_button);
		cancelButton = (Button) findViewById(R.id.cancel_button);

		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

		browseProgButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				File rootDir = new File(MainActivity.getSourcePath(""));
				showFilePicker(rootDir, rootDir, new String[]{".bas"}, true);
			}
		});

		browseIconButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				File rootDir = new File(MainActivity.getDataPath(""));
				showFilePicker(rootDir, rootDir, new String[]{".png", ".jpg", ".jpeg", ".bmp", ".gif", ".webp"}, false);
			}
		});

		cancelButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				finish();
			}
		});

		okButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				handleOK();
			}
		});
	}

	// Extracted path initialization so it can be reused by file pickers and handleOK
	private void ensureBasicPathsInitialized() {
		String base = MainActivity.getFilePath();
		if ((base == null) || base.equals("")) {		// If basica has not been run in a while,
																// then filePath will be an empty string.
																// In this case, establish paths as
																// MainActivity.java does when it is run.
			Context cx = getApplicationContext();				// -humpty 0456 emulate setFilePaths
			File f = cx.getExternalFilesDir(null);
			String basePath = Settings.getParentPath (f);
			MainActivity.basePath = basePath;
			MainActivity.AppPath = getResources().getString(R.string.app_path);
			MainActivity.filePath = new File(basePath, MainActivity.AppPath).getPath();
		}
	}

	// Folder-browsing file picker for .bas programs and icon images
	private void showFilePicker(final File rootDir, final File currentDir, final String[] allowedExts, final boolean isProgramPicker) {
		ensureBasicPathsInitialized();

		if (currentDir == null || !currentDir.exists() || !currentDir.isDirectory()) {
			new AlertDialog.Builder(this)
				.setTitle("Error")
				.setMessage("Directory not found: " + (currentDir != null ? currentDir.getAbsolutePath() : ""))
				.setPositiveButton(R.string.ok_button_label, null)
				.show();
			return;
		}

		final List<File> entries = new ArrayList<File>();
		final List<String> labels = new ArrayList<String>();

		// Allow navigating up if inside a subdirectory of rootDir
		boolean hasParent = !currentDir.equals(rootDir) && currentDir.getParentFile() != null;
		if (hasParent) {
			entries.add(currentDir.getParentFile());
			labels.add(".. (Parent folder)");
		}

		File[] rawFiles = currentDir.listFiles();
		if (rawFiles != null) {
			Arrays.sort(rawFiles, new Comparator<File>() {
				@Override
				public int compare(File f1, File f2) {
					if (f1.isDirectory() && !f2.isDirectory()) return -1;
					if (!f1.isDirectory() && f2.isDirectory()) return 1;
					return f1.getName().compareToIgnoreCase(f2.getName());
				}
			});

			for (File f : rawFiles) {
				if (f.isDirectory()) {
					entries.add(f);
					labels.add("[" + f.getName() + "/]");
				} else if (hasAllowedExtension(f.getName(), allowedExts)) {
					entries.add(f);
					labels.add(f.getName());
				}
			}
		}

		// Build relative header path for context
		String relHeader = getRelativePath(rootDir, currentDir);
		String title = (isProgramPicker ? "Select Program" : "Select Icon")
				+ (relHeader.isEmpty() ? "" : " (/" + relHeader + ")");

		new AlertDialog.Builder(this)
			.setTitle(title)
			.setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					File selected = entries.get(which);
					if (selected.isDirectory()) {
						// Recurse into selected directory or parent directory
						showFilePicker(rootDir, selected, allowedExts, isProgramPicker);
					} else {
						String relPath = getRelativePath(rootDir, selected);
						if (isProgramPicker) {
							theText1.setText(relPath);
							// Copy .bas filename without extension into Shortcut Name
							String fileName = selected.getName();
							int dotIdx = fileName.lastIndexOf('.');
							String nameWithoutExt = (dotIdx > 0) ? fileName.substring(0, dotIdx) : fileName;
							theText3.setText(nameWithoutExt);
						} else {
							theText2.setText(relPath);
						}
					}
				}
			})
			.setNegativeButton(R.string.cancel_button_label, null)
			.show();
	}

	// Helper to validate file extensions case-insensitively
	private boolean hasAllowedExtension(String fileName, String[] allowedExts) {
		String lower = fileName.toLowerCase(Locale.ROOT);
		for (String ext : allowedExts) {
			if (lower.endsWith(ext)) {
				return true;
			}
		}
		return false;
	}

	// Helper to get path relative to source/ or data/ root
	private String getRelativePath(File rootDir, File target) {
		String rootPath = rootDir.getAbsolutePath();
		String targetPath = target.getAbsolutePath();
		if (targetPath.equals(rootPath)) {
			return "";
		}
		if (targetPath.startsWith(rootPath + File.separator)) {
			return targetPath.substring(rootPath.length() + 1);
		}
		return target.getName();
	}

//		 Do not allow exiting the form by BACK key press
//		 The dialog has a Cancel key for that purpose
//	-humpty: Actually, we will allow BACK key to finish by default.

	private void handleOK() {

		// The user has pressed OK

		// Use shared path initialization helper
		ensureBasicPathsInitialized();

		String progFileName = theText1.getText().toString().trim();	// the BASIC! program file name
		String iconFileName = theText2.getText().toString().trim();	// the icon bitmap file name
		String appName = theText3.getText().toString().trim();		// the launcher shortcut name

		mHaveProgName = (progFileName != null && !progFileName.equals(""));
		mHaveIconName = (iconFileName != null && !iconFileName.equals(""));
		mHaveAppName = (appName != null && !appName.trim().equals(""));

		String progPath="";
//~		if (Basic.isAPK) progPath = progFileName;	// unreliable since Basic might not be initialised
		boolean isAPK = getResources().getBoolean(R.bool.is_apk);	// -humpty 0290
		if (isAPK) progPath = progFileName;			// dont prefix sourcePath for APK
		else progPath = mHaveProgName ? MainActivity.getSourcePath(progFileName) : "";

		String iconPath = mHaveIconName ? MainActivity.getDataPath(iconFileName) : "";

		mProgExists = mHaveProgName && new File(progPath).exists();
		mIconExists = mHaveIconName && new File(iconPath).exists();

		mAppName = appName;
		mProgPath = progPath;
		mIcon = mIconExists ? BitmapFactory.decodeFile(iconPath) : null;	// get the actual bitmap

		if (isAPK) { setupShortcut(); return; }			// no warnings for APK
		if (mHaveAppName && mProgExists && (mIcon != null)) {
			setupShortcut();									// go finish the shortcut setup
		} else {
			showWarning();
		}
		return;
	}

	private void setupShortcut(){

		Intent shortcutIntent = new Intent(Intent.ACTION_MAIN);		// tells launcher what to launch
		shortcutIntent.setClassName(this, MainActivity.class.getName());	// which is Basic.java

		shortcutIntent.putExtra(EXTRA_LS_FILENAME, mProgPath);		// use the full path for the program to load

		shortcutIntent.setAction(Intent.ACTION_MAIN);

		shortcutIntent.setFlags(
//								  Intent.FLAG_ACTIVITY_SINGLE_TASK // no such thing
								 Intent.FLAG_ACTIVITY_CLEAR_TASK
								| Intent.FLAG_ACTIVITY_NEW_TASK
//								 Intent.FLAG_ACTIVITY_CLEAR_TOP
//								| Intent.FLAG_ACTIVITY_SINGLE_TOP
//								| Intent.FLAG_ACTIVITY_NO_HISTORY
								);

		if (android.os.Build.VERSION.SDK_INT < 26)
		{
			Intent intent = new Intent();
			intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
			intent.putExtra(Intent.EXTRA_SHORTCUT_NAME, mAppName);		// set the title
			intent.putExtra(Intent.EXTRA_SHORTCUT_ICON, mIcon);			// set the icon bitmap
			setResult(RESULT_OK, intent);								// tell caller all is ok
			finish();
			return;
		}

		Icon icon = mIcon!=null ? Icon.createWithBitmap(mIcon)
					:Icon.createWithResource (this, android.R.mipmap.sym_def_app_icon)
					; // R.drawable.icon
		ShortcutInfo pinShortcutInfo =
		new ShortcutInfo.Builder(this, mAppName)
			.setIcon(icon)
			.setShortLabel(mAppName)
			.setIntent(shortcutIntent)
			.build();
		ShortcutManager sm = getSystemService(ShortcutManager.class);
		sm.requestPinShortcut(pinShortcutInfo, null);
		finish();
	}

	private void showWarning() {
		final String prefix = "  ";
		final String defIconMsg = "\n    (shortcut will use default Android icon)\n";
		final TextView text = new EditText(this);
		final Resources res = getResources();

		String msg = "";
		if (!mHaveProgName) { msg += prefix + res.getText(R.string.no_prog_name) + '\n'; }
		if (!mHaveIconName) { msg += prefix + res.getText(R.string.no_icon_name) + defIconMsg; }
		if (!mHaveAppName) { msg += prefix + res.getText(R.string.no_shortcut_name) + '\n'; }
		if (mHaveProgName && !mProgExists) { msg += prefix + res.getText(R.string.no_prog_file) + '\n'; }
		if (mHaveIconName && !mIconExists) { msg += prefix + res.getText(R.string.no_icon_file) + defIconMsg; }
		if (mIconExists && (mIcon == null)) { msg += prefix + res.getText(R.string.no_icon) + defIconMsg; }
		msg += "\n" + res.getText(R.string.instr_1) + '\n' + res.getText(R.string.instr_2);
		text.setText(msg);

		new AlertDialog.Builder(this)
			.setCancelable(true)
			.setTitle("Warning")
			.setView(text)
			.setPositiveButton(R.string.ok_button_label, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dlg, int id) {
						setupShortcut();
					}
				})
			.setNegativeButton(R.string.cancel_button_label, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dlg, int id) {
					}
				})
			.setOnCancelListener(new DialogInterface.OnCancelListener() {
					public void onCancel(DialogInterface dlg) {
					}
				})
			.create().show();
	}//_showWarning
}//_LauncherShortcuts
