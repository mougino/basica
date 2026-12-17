/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.StringTokenizer;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;

import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;

import android.content.pm.ActivityInfo;
import android.content.res.Resources;
import android.content.BroadcastReceiver; // Refs #14
import android.content.Intent; // Refs #14
import android.content.IntentFilter; // Refs #14

import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;

import android.support.preference.EditTextPreference;
import android.support.preference.ListPreference;
import android.support.preference.CheckBoxPreference;
import android.support.preference.Preference;
import android.support.preference.PreferenceActivity;
import android.support.preference.PreferenceManager;
import android.support.preference.PreferenceScreen;

import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import android.provider.Settings.System;
import android.widget.Toast; // Refs #14
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

// Called from Editor when user presses Menu->Settings

public class Settings extends PreferenceActivity implements
        OnSharedPreferenceChangeListener
{
	private static final String LOGTAG = "Settings";

	private static float  Small_font = 12;
	private static float  Medium_font = 18;
	private static float  Large_font = 24;
	private static int  Pref_screenID = 0;	// debug

	public static boolean changeBaseDrive = false;

	private void applyThemeColors() {
		boolean dark = isDarkMode(this);
		int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
		int bodyBg       = dark ? 0xFF161B22 : 0xFFF8FAFC;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int subColor     = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		View root = findViewById(R.id.prefsRoot);
		if (root != null) {
			root.setBackgroundColor(barBg);
			findViewById(R.id.prefsHeader).setBackgroundColor(barBg);
			findViewById(R.id.prefsDivider).setBackgroundColor(dividerColor);

			ImageButton btnBack = (ImageButton) findViewById(R.id.btnPrefsBack);
			MainActivity.styleRoundIconButton(this, btnBack);

			((TextView) findViewById(R.id.tvPrefsTitle)).setTextColor(titleColor);
			((TextView) findViewById(R.id.tvPrefsSubtitle)).setTextColor(subColor);
		}

		ListView lv = getListView();
		if (lv != null) {
			lv.setBackgroundColor(bodyBg);
			lv.setDivider(new ColorDrawable(dividerColor));
			lv.setDividerHeight(1);
			for (int i = 0; i < lv.getChildCount(); i++) {
				themePreferenceRow(lv.getChildAt(i));
			}
		}

		MainActivity.applySystemBarTheme(this, !dark);
	}

	private void themePreferenceRow(View row) {
		if (row == null) return;
		boolean dark = isDarkMode(this);
		int titleColor = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int subColor   = dark ? 0xFF94A3B8 : 0xFF475569;

		TextView tvTitle = (TextView) row.findViewById(R.id.title);
		TextView tvSum   = (TextView) row.findViewById(R.id.summary);
		if (tvTitle != null) tvTitle.setTextColor(titleColor);
		if (tvSum != null)   tvSum.setTextColor(subColor);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		super.onCreate(savedInstanceState);

		addPreferencesFromResource(R.xml.settings);
		setBaseDriveList();

		ImageButton btnBack = (ImageButton) findViewById(R.id.btnPrefsBack);
		if (btnBack != null) {
			btnBack.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					finish();
				}
			});
		}

		getListView().setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
			@Override
			public void onChildViewAdded(View parent, View child) {
				themePreferenceRow(child);
			}
			@Override
			public void onChildViewRemoved(View parent, View child) { }
		});

		for (String key : PreferenceManager.getDefaultSharedPreferences(this).getAll().keySet()) {
			Preference pref = findPreference(key);
			if (pref instanceof EditTextPreference)
			{
				EditTextPreference etp = (EditTextPreference) pref;
				pref.setSummary(etp.getText());
			}
		}

		// Refs #14: Set initial FTP summary and gray out notification sub-option if autostart is checked
		updateFtpPrefSummary();
		updateFtpNotifPrefState(getFtpAutostart(this));
	}

	@Override
	protected void onPause()
	{
		super.onPause();
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
		prefs.unregisterOnSharedPreferenceChangeListener(this);
		unregisterReceiver(mFtpStateReceiver); // Refs #14
	}

	@Override
	public void onResume()
	{
		super.onResume();
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
		prefs.registerOnSharedPreferenceChangeListener(this);
	 	applyThemeColors();

		// Refs #14: Refresh FTP summary on resume and listen for async start/stop broadcasts
		updateFtpPrefSummary();
		IntentFilter filter = new IntentFilter(ftpServer.FtpController.ACTION_STATE_CHANGED);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
		{
			registerReceiver(mFtpStateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
		}
		else
		{
			registerReceiver(mFtpStateReceiver, filter);
		}
	}

    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences,
            String key)
	{
		if ("dark_mode_pref".equals(key)) {
			applyThemeColors();
		}
        Preference pref = findPreference(key);
        if (pref instanceof EditTextPreference)
		{
            EditTextPreference etp = (EditTextPreference) pref;
            pref.setSummary(etp.getText());
        }
		// Refs #14: Update notification sub-option enabled state when autostart toggles
		if ("ftp_autostart".equals(key))
		{
			updateFtpNotifPrefState(sharedPreferences.getBoolean(key, false));
		}
											// update the defaultTextStyle.
		if (MainActivity.defaultTextStyle != null) MainActivity.defaultTextStyle.refresh();
    }//_onSharedPreferenceChanged

	// Refs #14: Helper to disable/gray out ftp_show_notif if ftp_autostart is enabled
	private void updateFtpNotifPrefState(boolean autostart)
	{
		Preference showNotifPref = findPreference("ftp_show_notif");
		if (showNotifPref != null)
		{
			showNotifPref.setEnabled(!autostart);
		}
	}

	// Refs #14: Refresh ftp_pref summary when FTP server starts/stops asynchronously
	private final BroadcastReceiver mFtpStateReceiver = new BroadcastReceiver()
	{
		@Override
		public void onReceive(Context context, Intent intent)
		{
			updateFtpPrefSummary();
		}
	};

	// Refs #14: Refresh ftp_pref and ftp_start_now state/summaries when FTP server starts or stops
	private void updateFtpPrefSummary()
	{
		boolean isRunning = (MainActivity.ftpserver != null && ftpServer.Server.serverRunning);
		String endpoint = isRunning ? (ftpServer.Server.myIP + ":" + MainActivity.ftpserver.controlPort) : "";

		Preference ftpPref = findPreference("ftp_pref");
		if (ftpPref instanceof PreferenceScreen)
		{
			ftpPref.setSummary(isRunning ? endpoint : "Change configuration");
		}

		Preference startNowPref = findPreference("ftp_start_now");
		if (startNowPref != null)
		{
			startNowPref.setEnabled(!isRunning);
			startNowPref.setSummary(isRunning
				? ("Running at " + endpoint)
				: "Start server and show status-bar notification");
		}
	}

	@Override
	public boolean onPreferenceTreeClick (PreferenceScreen preferenceScreen, Preference preference) {
		if (preference instanceof PreferenceScreen) {
			final android.app.Dialog dialog = ((PreferenceScreen) preference).getDialog();
			if (dialog != null && dialog.getWindow() != null) {
				final android.view.Window dWin = dialog.getWindow();

				// 1. Hide the Dialog's built-in ActionBar / title container immediately (dialog is already shown!)
				if (dialog.getActionBar() != null) {
					dialog.getActionBar().hide();
				}
				int actionBarId = getResources().getIdentifier("action_bar_container", "id", "android");
				if (actionBarId != 0) {
					View abContainer = dWin.getDecorView().findViewById(actionBarId);
					if (abContainer != null) abContainer.setVisibility(View.GONE);
				}
				int titleContainerId = getResources().getIdentifier("title_container", "id", "android");
				if (titleContainerId != 0) {
					View tContainer = dWin.getDecorView().findViewById(titleContainerId);
					if (tContainer != null) tContainer.setVisibility(View.GONE);
				}

				dWin.clearFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);

				// 2. Apply Light/Dark colors and system bar icon appearance immediately
				final boolean dark = isDarkMode(this);
				final int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
				final int bodyBg       = dark ? 0xFF161B22 : 0xFFF8FAFC;
				final int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
				final int subColor     = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
				final int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

				dWin.getDecorView().setBackgroundColor(barBg);
				if (Build.VERSION.SDK_INT >= 21) {
					dWin.setStatusBarColor(barBg);
					dWin.setNavigationBarColor(barBg);
				}
				if (Build.VERSION.SDK_INT >= 29) {
					dWin.setNavigationBarContrastEnforced(false);
				}
				if (Build.VERSION.SDK_INT >= 30 && dWin.getInsetsController() != null) {
					int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
					         | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
					int app = !dark ? mask : 0;
					dWin.getInsetsController().setSystemBarsAppearance(app, mask);
				}

				// 3. Wrap the PreferenceScreen's ListView in our custom header layout
				ListView dList = (ListView) dialog.findViewById(android.R.id.list);
				if (dList != null && dialog.findViewById(R.id.prefsRoot) == null) {
					ViewGroup oldParent = (ViewGroup) dList.getParent();
					if (oldParent != null) {
						oldParent.removeView(dList);
						View wrapper = getLayoutInflater().inflate(R.layout.preference_list_content, oldParent, false);
						ListView placeholder = (ListView) wrapper.findViewById(android.R.id.list);
						ViewGroup wrapperGroup = (ViewGroup) placeholder.getParent();
						int idx = wrapperGroup.indexOfChild(placeholder);
						ViewGroup.LayoutParams lp = placeholder.getLayoutParams();
						wrapperGroup.removeView(placeholder);
						wrapperGroup.addView(dList, idx, lp);
						oldParent.addView(wrapper);
					}
				}

				View dRoot = dialog.findViewById(R.id.prefsRoot);
				if (dRoot != null) {
					dRoot.setBackgroundColor(barBg);
					dialog.findViewById(R.id.prefsHeader).setBackgroundColor(barBg);
					dialog.findViewById(R.id.prefsDivider).setBackgroundColor(dividerColor);
					MainActivity.styleRoundIconButton(this, (ImageButton) dialog.findViewById(R.id.btnPrefsBack));
					((TextView) dialog.findViewById(R.id.tvPrefsTitle)).setText(preference.getTitle());
					((TextView) dialog.findViewById(R.id.tvPrefsTitle)).setTextColor(titleColor);
					((TextView) dialog.findViewById(R.id.tvPrefsSubtitle)).setText(
						preference.getSummary() != null ? preference.getSummary() : "basica configuration");
					((TextView) dialog.findViewById(R.id.tvPrefsSubtitle)).setTextColor(subColor);
					dialog.findViewById(R.id.btnPrefsBack).setOnClickListener(new View.OnClickListener() {
						@Override
						public void onClick(View v) { dialog.dismiss(); }
					});
				}

				if (dList != null) {
					dList.setBackgroundColor(bodyBg);
					dList.setDivider(new ColorDrawable(dividerColor));
					dList.setDividerHeight(1);
					dList.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
						@Override
						public void onChildViewAdded(View p, View c) { themePreferenceRow(c); }
						@Override
						public void onChildViewRemoved(View p, View c) { }
					});
				}
			}
		}

		String key = preference.getKey();
		// Refs #14: Trigger FTP server and notification immediately from settings
		if ("ftp_start_now".equals(key)) {
			ftpServer.FtpController.startServer(this);
			Toast.makeText(this, "FTP server started", Toast.LENGTH_SHORT).show();
			return true;
		}
		String title = preference.getTitle().toString();
		changeBaseDrive |= title.equals("Base Drive");
		return false;
	}

	public void setBaseDriveList()
	{
		ArrayList <String> list = new ArrayList <String>();
		String entries[];
							// -humpty 0300 get scoped storage dirs (API 19+)
		entries = getExtStorageDirs (getApplicationContext());
		list.addAll ( Arrays.asList(entries) );

		if (Build.VERSION.SDK_INT < 30)	// -humpty 0525 support legacy devices
		{								// deprecated since api29
//			entries = getStorageDirectories(defaultPath);	// legacy scan
			String defaultPath = Environment.getExternalStorageDirectory().getPath();
			list.add(defaultPath);
		}
		entries = list.toArray ( new String[list.size()] );
								// if no paths exist, at least try something
		if ( entries.length < 1 ) entries = new String[]{"/sdcard"};

		String values[] = entries.clone();
		final String sdcard = "/sdcard";
		String sdcardPath;
		try { sdcardPath = new File(sdcard).getCanonicalPath();	}
		catch (IOException e) { sdcardPath = ""; }
		for (int i=0; i<entries.length; i++)
			if (entries[i].equals(sdcardPath)) entries[i] = sdcard;
	}
//-------------------------------------------------
	private static String[] getExtStorageDirs(Context appContext)	// -humpty 0300, 0306
	{
	 File[] fdirs = appContext.getExternalFilesDirs(null);	// api 19+
	 int size = fdirs.length;

	 ArrayList<String> valid = new ArrayList<String>();	// capture only valid entries

	 for (int i=0;i<size;i++)
	 {
		if (fdirs[i] != null)							// (null means the mount failed)
			valid.add(getParentPath (fdirs[i]));		// add the parent path
	 }

	 String[] sdirs;
//	 if ( valid.size() < 1 ) sdirs = new String[]{"/sdcard"}; // no paths exist
	 sdirs = valid.toArray(new String[valid.size()]);

	 return sdirs;
	}//_getExtStorageDirs
//-----------------------------------------
	public static String getParentPath (File f)		// get parent path, return root on failure
	{
	 String s = f.getParent();

	 if (s == null) return ("/");			// no parent, just return root (should never happen)
	 return (s);							// else return the parent path without slash
	}//_getParentPath
//-----------------------------------------

	public static void setDefaultValues(Context context, boolean force)
	{
		if (force) {
			SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(context);
			pref.edit().clear().commit();
		}
		PreferenceManager.setDefaultValues(context, R.xml.settings, force);
	}

	public static float getFont(Context context) {

		String font = PreferenceManager.getDefaultSharedPreferences(context)
				.getString("font_pref", "Small");

		if (font.equals("Small")) return Small_font;
		if (font.equals("Medium")) return Medium_font;
		return Large_font;
	}

	public static Typeface getConsoleTypeface(Context context) {
		String font = PreferenceManager.getDefaultSharedPreferences(context)
				.getString("csf_pref", "MS");

		if (font.equals("MS")) return Typeface.MONOSPACE;
		if (font.equals("SS")) return Typeface.SANS_SERIF;
		if (font.equals("S")) return Typeface.SERIF;
		return Typeface.MONOSPACE;
	}

	public static boolean getConsoleMenu(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("console_menu", true);
	}

	public static boolean getLinedConsole(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("lined_console", true);
	}

	public static boolean getAutoComplete(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("auto_complete_editor", true);
	}

	public static boolean getLinedEditor(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("lined_editor", true);
	}

	public static boolean getEditorLineNumbers(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("line_numbers_editor", true);
	}

	@TargetApi(Build.VERSION_CODES.HONEYCOMB)
	public static boolean menuItemsToActionBar(Context context, Menu menu) {
		if (menu == null) return false;				// no action needed
		if (Build.VERSION.SDK_INT < 11) return false;

		int[][] idMap = {
			{ R.string.pref_MAB_run_key,    R.id.run    },
			{ R.string.pref_MAB_load_key,   R.id.load   },
			{ R.string.pref_MAB_save_key,   R.id.save   },
			{ R.string.pref_MAB_clear_key,  R.id.clear  },
			{ R.string.pref_MAB_search_key, R.id.search },
			{ R.string.pref_MAB_exit_key,   R.id.exit   },
		};
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		Resources res = context.getResources();
		for (int[] ids : idMap) {
			MenuItem item = menu.findItem(ids[1]);
			String key = res.getString(ids[0]);
			boolean defVal = (ids[1] == R.id.run || ids[1] == R.id.exit);
			int action = prefs.getBoolean(key, defVal)
				? MenuItem.SHOW_AS_ACTION_IF_ROOM : MenuItem.SHOW_AS_ACTION_NEVER;
			item.setShowAsAction(action);
		}
		return true;
	}

	public static boolean getEditorLineWrap(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("wrap_editor", false);
	}

	public static boolean getAutoIndent(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("autoindent", false);
	}

	public static boolean getGraphicAcceleration(Context context){
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("gr_accel", false);
	}

	public static void setGraphicAcceleration (Context context, boolean toggle)
	{											// set graphics Acceleration
		SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(context);

		SharedPreferences.Editor prefEdit = pref.edit();
		Resources res = context.getResources();
		
		prefEdit.putBoolean("gr_accel", toggle);
		prefEdit.commit();
	}//_setGraphicAcceleration

	public static String getEmptyConsoleColor(Context context) {
		return "background";
	}

	public static boolean isDarkMode(Context context) {
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("dark_mode_pref", false);
	}//_isDarkMode

 	public static int getOrientMode(Context context) {
		String SO = PreferenceManager.getDefaultSharedPreferences(context)
				.getString("so_pref", "0");			// internal 0..4
		return Integer.parseInt(SO) -1 ;			// output  -1..3 mode
	}//_getOrientMode

	public static int getOrientCode(int SO)	// input mode -1..3, output code
	{
		int RV = ActivityInfo.SCREEN_ORIENTATION_SENSOR;	// -1 => default 4
		if      (SO == 0) RV = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;	// 0
		else if (SO == 1) RV = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;	// 1
		else if (SO == 2) RV = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE; //8;
		else if (SO == 3) RV = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT; //9
		return RV;
	}//_getOrientCode

	public static int getScreenOrientation(Context context) {
		return getOrientCode( getOrientMode(context) );
	}//_getScreenOrientation

	public static int getOrientLock ()			// return 1 => locked
	{											// 		  0 => unlocked
												// 		  else undefined
		Context cx = MainActivity.mContextMgr.getContext(ContextManager.ACTIVITY_APP);
		int lock =-1;							// assume failed
		int auto_rotate = 
			android.provider.Settings.System.getInt(
				cx.getContentResolver(),
				android.provider.Settings.System.ACCELEROMETER_ROTATION,
				0);
		if (auto_rotate == 0) lock = 1;			// lock = no auto_rotate
		if (auto_rotate == 1) lock = 0;			// unlocked = auto_rotate
		return lock;
	}//_getOrientLock

//------------------------------------------

	public static int getFtpPort(Context context)			// -humpty get ftp port
	{														// -1 => invalid port
		String s = PreferenceManager.getDefaultSharedPreferences(context)
				.getString("ftp_port", "2345");

		int ftpPort = -1;									// assume failed
		try { ftpPort=Integer.parseInt(s); }
		catch (Exception e) {ftpPort = -1;}					// probably wrong format

		if (ftpPort < 1025 || ftpPort>65535) ftpPort = -1;	// port range check

		return ftpPort;
	}//_getFtpPort

	public static String getFtpUsername(Context context)
	{
		String s = PreferenceManager.getDefaultSharedPreferences(context)
				.getString("ftp_username", "basica");
		return s;
	}//_getFtpUsername

	public static String getFtpPassword(Context context)
	{														// -1 => invalid port
		String s = PreferenceManager.getDefaultSharedPreferences(context)
				.getString("ftp_password", "basica");
		return s;
	}//_getFtpPassword

	// Refs #14: FTP autostart & startup notification getters
	public static boolean getFtpAutostart(Context context)
	{
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("ftp_autostart", false);
	}//_getFtpAutostart

	public static boolean getFtpShowNotif(Context context)
	{
		return PreferenceManager.getDefaultSharedPreferences(context)
				.getBoolean("ftp_show_notif", true);
	}//_getFtpShowNotif
//------------------------------------------
}//_class Settings
