/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.KeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.PBEParameterSpec;

// -humpty : Permissions fixes for devices >=23
import android.Manifest;							// but also use Compat libs to cater for target<23 but device is >=23
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;			// permission defs
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.ActivityCompat;		// Compat library - requestPermissions
import android.support.v4.app.OnBackPressedCallback;
import android.support.v4.app.OnBackPressedDispatcher;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import ext.ValignImageSpan;
import ftpServer.Server;							// -humpty 0301 keep hold of the ftp server

public class MainActivity extends Activity {

	private static final String LOGTAG = "basic";

	public static final String SOURCE_DIR    = "source";
	public static final String DATA_DIR      = "data";
	public static final String SAMPLES_DIR   = "sample programs";
	public static final String SOURCE_SAMPLES_PATH = SOURCE_DIR + '/' + SAMPLES_DIR;

	public static String AppPath = "rfo-basic";				// Set to the path name for application directories
	public static boolean isAPK = false;					// If building APK, set true
	private static boolean apkCreateDataDir;				// If APK needs a /data/ directory, set true

	public static boolean DoAutoRun = false;
	public static String filePath = "";
	public static String basePath = "";						// -humpty 0301 also used for ftpServer worker
	public static String currentDataDir = "";				// basica
	public static Server ftpserver = null;					// null = OFF (stopped) else ON (running)
	public static boolean dimAll = false; 					// new basica: set true by #DIM ALL metastatement

	public static ArrayList<Run.ProgramLine> lines;			// Program lines for execution

	public static ContextManager mContextMgr = null;
	public static String mBasicPackage = "";				// not valid but not null

	private TextView mProgressText;
	private Dialog mProgressDialog;
	private ImageView mSplash;								// ImageView for splash screen

	public static int	DensityDpi = 160;			// app screen density
	public static int	DensitySpi = 160;			// app scaled density
	public static float DensityDpiSF = 1.0f;		// dpi as a factor
	public static float DensitySpiSF = 1.0f;		// spi as a factor
	public static int	MaxHeightPX  = 1000;		// for capping

	public static TextStyle defaultTextStyle;

	public static boolean checkSDCARD(char mount) {			// mount is 'w' for writable,
															// 'r' for either readable or writable
		String state = Environment.getExternalStorageState();
		if (Environment.MEDIA_MOUNTED.equals(state)) { return true; }	// mounted for both read and write
		if (Environment.MEDIA_MOUNTED_READ_ONLY.equals(state) && (mount == 'r')) { return true; }
		return false;
	}
	private	String[] dPerms = new String[]
	{
	// dPerms_start
		Manifest.permission.WRITE_EXTERNAL_STORAGE,
		Manifest.permission.ACCESS_COARSE_LOCATION,
		Manifest.permission.ACCESS_FINE_LOCATION,
		"android.permission.ACCESS_LOCAL_NETWORK",
		Manifest.permission.BLUETOOTH_SCAN,
		Manifest.permission.BLUETOOTH_CONNECT,
		Manifest.permission.CAMERA,
		Manifest.permission.RECORD_AUDIO,
		Manifest.permission.POST_NOTIFICATIONS,
	// dPerms_end
	};
	public static void setFilePaths() {		// set both basePath and filePath public so LauncherShortcuts can use it
		Context cx = mContextMgr.getContext(ContextManager.ACTIVITY_APP); // -humpty 0300 scoped storage changes
		File f = cx.getExternalFilesDir(null);
		basePath = Settings.getParentPath (f);
		currentDataDir = "";											// basica
		MainActivity.basePath = basePath;
		MainActivity.filePath = new File(basePath, AppPath).getPath();	// add AppPath and fix slashes
	}

	public static String getBasePath() {
		return basePath;
	}

	public static String getFilePath() {
		return filePath;
	}

	public static void styleRoundIconButton(Activity activity, android.widget.ImageButton btn) {
		boolean dark = Settings.isDarkMode(activity);
		int bgColor   = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int iconColor = dark ? 0xFFE6EDF3 : 0xFF1A2230;

		float density = activity.getResources().getDisplayMetrics().density;
		android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
		shape.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		shape.setColor(bgColor);

		btn.setBackground(shape);
		btn.setColorFilter(iconColor);
	}

	// A "" parameter adds a file separator. A null argument does not.
	public static String getFilePath(String subdir, String subPath) {
		String path = subPath;
		File file = null;

		// if (!subPath.startsWith("/"))			// enable absolute paths
		if (path==null || !path.startsWith("/"))	// enable absolute paths -humpty 0434
		{											// build relative path
			StringBuilder bldPath = new StringBuilder(filePath);
			if (subdir != null) { bldPath.append(File.separatorChar).append(subdir); }
			if (subPath != null) { bldPath.append(File.separatorChar).append(subPath); }
			path = bldPath.toString();
		}
		file = new File(path);
		try                  { path = file.getCanonicalPath(); }
		catch(IOException e) { path = file.getAbsolutePath(); }
		return path;
	}

	public static String getSourcePath(String subPath) {
		return getFilePath(SOURCE_DIR, subPath);
	}

	public static String getSamplesPath(String subPath) {
		return getFilePath(SOURCE_SAMPLES_PATH, subPath);
	}

	public static String getDataPath(String subPath) {				// basica change: CHDIR uses currentDataDir
		if (subPath != null && subPath.startsWith("/")) {
			return getFilePath(DATA_DIR, subPath);
		}
		if (currentDataDir != null && !currentDataDir.isEmpty()) {
			String combined = (subPath == null || subPath.isEmpty())
					? currentDataDir
					: currentDataDir + File.separatorChar + subPath;
			return getFilePath(DATA_DIR, combined);
		}
		return getFilePath(DATA_DIR, subPath);
	}

	public static String getAppFilePath(String subdir, String subPath) { // path for assets
														// same as getFilePath() but no basePath
		StringBuilder sb = new StringBuilder(AppPath);
		if (subdir != null) { sb.append(File.separatorChar).append(subdir); }
		if (subPath != null) { sb.append(File.separatorChar).append(subPath); }
		String path = sb.toString();								// path may have ".." elements AssetManager can't handle
		File file = new File(path.toString());						// get canonical path to remove them
		try { path = file.getCanonicalPath().substring(1); }		// strip leading '/' from canonical path
		catch (IOException e) { Log.w(LOGTAG, "getAppFilePath - getCanonicalPath: " + e); }
		return path;												// unmodified path if getCanonicalPath threw exception
	}

	public static ContextManager getContextManager() {
		return mContextMgr;
	}

	public static void clearContextManager() {			// unregister Run-related Contexts
		mContextMgr.clearProgramContexts();				// but keep ACTIVITY_APP context
	}

	public static void applySystemBarTheme(Activity activity, boolean darkStatusIcons) {
		boolean dark = Settings.isDarkMode(activity);

		if (Build.VERSION.SDK_INT >= 31) {
			android.app.UiModeManager umm =
				(android.app.UiModeManager) activity.getSystemService(Context.UI_MODE_SERVICE);
			if (umm != null) {
				umm.setApplicationNightMode(dark
					? android.app.UiModeManager.MODE_NIGHT_YES
					: android.app.UiModeManager.MODE_NIGHT_NO);
			}
		}

		int barColor = dark ? 0xFF000000 : 0xFFEDF2F7;
		Window window = activity.getWindow();
		window.getDecorView().setBackgroundColor(dark ? 0xFF000000 : 0xFFF8FAFC);
		if (Build.VERSION.SDK_INT >= 21) {
			window.setStatusBarColor(dark ? barColor : (darkStatusIcons ? barColor : 0xFF1A2230));
			window.setNavigationBarColor(barColor);
		}
		if (Build.VERSION.SDK_INT >= 29) {
			window.setNavigationBarContrastEnforced(false);
		}
		Astyle.setDarkStaText(activity, darkStatusIcons);
		Astyle.setDarkNavText(activity, !dark);
	}

	private void initVars() {
		// Some of these may not need initialization; if so I choose to err on the side of caution
		Context appContext = getApplicationContext();
		mContextMgr = new ContextManager(appContext);
		mBasicPackage = appContext.getPackageName();

		Resources res = getResources();
		AppPath = res.getString(R.string.app_path);
		isAPK   = res.getBoolean(R.bool.is_apk);
		apkCreateDataDir     = res.getBoolean(R.bool.apk_create_data_dir);

		DoAutoRun = false;

		Resources appRes = appContext.getResources();	// set densities
		DisplayMetrics dms = appRes.getDisplayMetrics();
		float pix	= TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 160, dms);
		DensityDpi	= (int)pix;
		DensityDpiSF= pix/160.0f;
		float spix	= TypedValue.applyDimension (TypedValue.COMPLEX_UNIT_SP, 160, dms);
		DensitySpi	= (int)spix;
		DensitySpiSF= spix/160.0f;
		MaxHeightPX = dms.heightPixels;
	}//_InitVars

	private boolean checkPermission(String p)
	{
		switch (p)
		{
			case Manifest.permission.BLUETOOTH_SCAN :
			case Manifest.permission.BLUETOOTH_CONNECT :
				if (Build.VERSION.SDK_INT < 31)	return true;
				break;
			case Manifest.permission.READ_PHONE_NUMBERS :
				if (Build.VERSION.SDK_INT < 26)	return true;
				break;
			case Manifest.permission.READ_PHONE_STATE :
				if (Build.VERSION.SDK_INT < 23)	return true;
				break;
			case Manifest.permission.POST_NOTIFICATIONS :
				if (Build.VERSION.SDK_INT < 33)	return true;
				break;
			case Manifest.permission.WRITE_EXTERNAL_STORAGE :
				if (Build.VERSION.SDK_INT >= 30) return true;
				break;
			case "android.permission.ACCESS_LOCAL_NETWORK" :
				if (Build.VERSION.SDK_INT < 37) return true;
				break;
		}//_switch
		int res = checkCallingOrSelfPermission(p);
		return (res == PackageManager.PERMISSION_GRANTED);
	}//_checkPermission
											// -humpty : Run time permissions handling
	protected static Intent _restartIntent;			// restarts activity after permissions done
	private int REQ_PERMS_ID = 1234;			// unique request code for run time permissions

	@Override
	public void onRequestPermissionsResult (int		requestCode,
											String	permissions[],
											int[]	grantResults)
	{
	 if (requestCode != REQ_PERMS_ID) return;	// not our request

	 if (grantResults.length<1) return;			// no grant results

//	 toaster(this, "Permissions Done.");	// - debug

	 _restartIntent.putExtra("Permissions_Done", true);		// let restart know we're done
	 finish();								// finish and
	 startActivity(_restartIntent);			// restart
	}//_onRequestPermissionsResult


	/** Called when the activity is first created. */
	@Override
	public void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);				// Set up of fresh start
//		Log.v(LOGTAG, "Basic.onCreate: " + this);

		_restartIntent = getIntent();					// make a copy of our intent
		Bundle b = _restartIntent.getExtras();			// .. and get flags from it

		if ((b != null) && b.getBoolean("NoCreate"))	// -humpty : accomodate for no-creation
		{
//		 toaster(this, "NoCreate !.");			// - debug
		 finish();										// do nothing
		 return;
		}
														// -humpty : get runtime permissions API 23+
		if (android.os.Build.VERSION.SDK_INT >= 23)		// Marshmallow 23+ (6.0+) uses run time permissions
		{
		 boolean Permissions_Done = false;				// assume not yet asked

		 if (b != null) Permissions_Done= b.getBoolean("Permissions_Done");	// Permissions Done ?

		 if (!Permissions_Done)			// don't ask for permssions more than once per session
		 {
										// Ask always. (user must tap 'Don't ask again' to stop it
										// one member of each group is NOT enough
			int totPerms = dPerms.length;
									// get permissions not granted
			ArrayList<String> chkperms = new ArrayList<String>();
			for (int i=0; i<totPerms;i++)
				if (!checkPermission (dPerms[i])) chkperms.add(dPerms[i]);
			if (chkperms.size()>0)
			{
				String[] perms = new String[chkperms.size()];
				chkperms.toArray (perms);

				ActivityCompat.requestPermissions	// Request Dangerous Run-time permissions Dialog (async)
				(
				 this,
				 perms,
				 REQ_PERMS_ID									// our request ID
				);
//					 toaster(this, "No man's land.");		// don't know what happens after this ?!!
//					 Thread.yield();						// unstable
				return;										// dead code the activity ??
			} else Log.d(LOGTAG, "onCreate> All GRANTED");
		 }//_if not asked before
		}//_if >= Marshmallow
									// continue ONLY IF..
        onCreate2(savedInstanceState); // ..< Marshmallow OR permissions done
	}//_OnCreate

	public void onCreate2(Bundle savedInstanceState)	// -humpty : Permissions Done. Continue as normal..
	{
		// If brought back to front while Run is already alive in this process,
		// do not wipe mContextMgr or Basic.lines
		if (!isAPK && mContextMgr != null)
		{
			Intent myIntent = getIntent();
			String shortcutFile = myIntent.getStringExtra(LauncherShortcuts.EXTRA_LS_FILENAME);
			boolean hasData = (myIntent.getData() != null);
			if ((shortcutFile == null || shortcutFile.isEmpty()) && !hasData)
			{
				if (mContextMgr.getContext(ContextManager.ACTIVITY_RUN) != null)
				{
					finish();
					return;
				}
			}
		}

		initVars();
		Settings.setDefaultValues(this, isAPK);	// if isAPK, force to default settings

		defaultTextStyle = new TextStyle();

		setFilePaths(); // set both basePath and filePath public so LauncherShortcuts can use it

		if (isAPK) {
			createForAPK();
		} else {
			// Refs #14: FTP server startup/notification moved to Editor.onCreate() based on user preferences
			createForSB();
		}
	}//_OnCreate2

	private void createForSB() 							// Create code for Standard Basic
	{
		// -humpty 0449 A shortcut or .bas intent will always override a current run.

		/* If Basic is entered from a launcher shortcut, then there will an Intent with a
		 * bundle. The bundle will contain the shortcut launcher program name.
		 * Auto run will be called with a new bundle with just the filename.
		 */

//		Context cx = mContextMgr.getContext(ContextManager.ACTIVITY_APP);

		Intent myIntent = getIntent();
		String FileName = myIntent.getStringExtra(LauncherShortcuts.EXTRA_LS_FILENAME);	// Launched by shortcut?
		Bundle savedState = myIntent.getBundleExtra(Editor.EXTRA_RESTART);				// Restart from editor?

		if (FileName == null) 				// Launched with a .bas as argument?
		{
			if (myIntent.getData() != null) FileName = myIntent.getData().getPath();
		}
		if ((FileName != null) && !FileName.equals(""))	// launched by shortcut or as a file share intent
		{
//			mContextMgr is unreliable as it could be a new instance or task
			Run.Stop = true;				// make sure any old running instance stops
			Run.Exit = true;				// ..and exits
			if (Run.mInterpreter !=null) Run.mInterpreter.interrupt();

			InitDirs();
			clearProgram();
			AutoRun autoRun = new AutoRun(this, FileName, false, null);
			Intent intent = autoRun.load();								// load the program
			startActivity(intent);										// run the program
			finish();
			return;
		}
		// Else Not a launcher short cut nor file share intent.
		/* If we have entered Basic and there is a program running, then we should not
		 * interfere with that run. We will just exit this attempt. A program running
		 * is indicated by Run context != null.
		 */
		if (mContextMgr.getContext(ContextManager.ACTIVITY_RUN) != null) {
			finish();
			return;
		}
		InitDirs();											// Initialize Basic directories every time
															// The user may have put in a new SD Card
		clearProgram();										// Clear the basic program
	  	if (!AreSamplesLoaded())	// The sample files have not been loaded
		{
			runBackgroundLoader();	// Start the background thread to load samples and graphics
			return;
		}
									// sample files already loaded
		DoAutoRun = false;
		Intent intent = new Intent(MainActivity.this, Editor.class);
		if (savedState != null) {									// if restarted by Editor
			intent.putExtra(Editor.EXTRA_RESTART, savedState);		// send saved state back
		}
		intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
		startActivity (intent);										// to the Editor
		finish();
	}//_createForSB

	private void createForAPK() {										// Create code for APK
		String ArgPath = "";
		Intent myIntent = getIntent();		// -humpty 0290 Launched as a Launcher shortcut OR
											// .. as a file share intent with an argument?
		ArgPath = myIntent.getStringExtra(LauncherShortcuts.EXTRA_LS_FILENAME);	// Launched by shortcut?

		if (ArgPath == null) 				// Launched with an file share path ?
		{
			if (myIntent.getData() != null)
				ArgPath = myIntent.getData().getPath();		// try to get a path from file share Uri
			if (ArgPath != null)
			{
				int i = ArgPath.lastIndexOf(":");			// if Uri is scoped
				if (i > -1)
				{
					ArgPath = "/"+ArgPath.substring(i+1);	// cut it
					int j = ArgPath.indexOf(mBasicPackage);
					if (j>-1)								// if package in path
					{										// use it as base
						ArgPath = ArgPath.substring(j+mBasicPackage.length()+1);
															// make relative to package
						ArgPath = getRelativePath(ArgPath, mBasicPackage+"/"+AppPath+"/"+DATA_DIR);
					}
					// else fall through and treat as absolute path
				}	// else not scoped
				else	// fallback to old method
					ArgPath = getRelativePath(ArgPath, getDataPath(null)); // make it relative to data/
			}
			if (ArgPath == null) ArgPath = "";
		}

		Run.called_with = ArgPath; // either shortcut data or fileshare path or empty
		runBackgroundLoader();
	}

	private void runBackgroundLoader() {

		setContentView(R.layout.splash);		// always have a splash screen but sometimes it is blank
		Astyle.setStatusBar (this, false); 		// hide status bar

		mSplash = (ImageView)findViewById(R.id.splash);
		if (!isAPK) mSplash.setBackgroundColor (0);

		Resources res = getResources();
		boolean displaySplash = res.getBoolean(R.bool.splash_display);	// Display splash screen?
		int imageID = R.drawable.blank;
		if (displaySplash) {
			int id = res.getIdentifier("splash", "drawable", getPackageName());
			if (id > 0) { imageID = id; }						// if a splash image exists use it
		}
		mSplash.setImageResource(imageID);

		mProgressText = new TextView(this);						// Create dialog for displaying load progress
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		mProgressDialog = builder.setView(mProgressText).setCancelable(false).setIcon(R.mipmap.icon).create();

		// Loading can take a while, so we have to start a background thread to do it.
		// The background thread will make calls to the UI thread to show the progress.
		// Once the files are loaded, the Loader will start the loaded program running.

		(new Loader()).execute("");								// Start thread to load samples and graphics

	}

	public static void InitDirs() {

		// Initializes (creates) the directories used by Basic

		if (checkSDCARD('w')) {									// Insure that SD card is mounted and writable
			File sdDir;
			if (!isAPK) {
				sdDir = new File(getSourcePath(null));			// source directory
				sdDir.mkdirs();

				sdDir = new File(getSamplesPath(null));			// sample programs directory
				sdDir.mkdirs();

				sdDir = new File(getDataPath(null));			// data directory
				sdDir.mkdirs();
			}

			if (isAPK && apkCreateDataDir) {
				sdDir = new File(getDataPath(null));			// data directory
				sdDir.mkdirs();
			}
		}
	}

	public static void clearProgram() {
		dimAll = false;	// basica
		Run.running_bas = "";
		Context appContext = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
		String DisplayText = appContext.getString(R.string.subsequent_load_text);
		lines = new ArrayList<Run.ProgramLine>();			// The lines array list is the program
		lines.add(new Run.ProgramLine(""));			// add an empty string to lines
		Editor.DisplayText = DisplayText;					// Display text in the editor
	}

	private static boolean AreSamplesLoaded() {		// Sample program files have not been loaded
													// if the sample programs directory is empty
		String samplesPath = getSamplesPath(null);
		File sdDir = new File(samplesPath);
		sdDir.mkdirs();
		String FL[] = sdDir.list();

		if ((FL != null) && (FL.length != 0)) {		// if the help directory is not empty
			if (!BuildConfig.DEBUG) {				// In debug builds, always wipe and re-dump samples
				ArrayList<String> FL1 = new ArrayList<String>(Arrays.asList(FL));
				Collections.sort(FL1);				// Convert to array list to easily sort
				String f0 = FL1.get(0);				// The top of the list should be the "00_vxx.xx ..." file
				if (f0.startsWith("00_v") && f0.length() >= 9) {
					Context appContext = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
					String version = appContext.getString(R.string.version).substring(0, 5);
					String fileVersion = f0.substring(4, 9).replace('_', '.');
					if (version.equals(fileVersion)) {
						return true;				// Versions match, correct files are loaded
					}
				}
			}
			for (String fileName : FL) {			// Recursively empty the directory
				File file = new File(samplesPath + File.separatorChar + fileName);
				deletePath(file, true);
			}
		}
		return false;
	}

	/******************************* static file/resource utilities ******************************/

	public static String getRawFileName(String input) {
		// Converts a file name to an Android internal resource name.
		// Upper-case characters are converted to lower-case.
		// If there is a dot in the name, the dot and everything after it are dropped.

		// MyFile.png = myfile
		// bigSound.mp3 = bigsound
		// Earth.jpg = earth

		if (input == null) return "";
		String output = input.toLowerCase(Locale.getDefault());	// Convert to lower case
		int index = output.indexOf(".");						// Find the dot
		if (index == -1) return output;							// if no dot, return as is
		return output.substring(0, index);						// else isolate stuff in front of dot
	}

	public static String getAlternateRawFileName(String input) {
		// Converts a file name with upper and lower case characters to a lower case filename.
		// The dot extension is appended to the end of the filename preceded by "_".
		// Any other dots in the file are also converted to "_".

		// MyFile.png = myfile_png
		// bigSound.mp3 = bigsound_mp3
		// Earth.jpg = earth_jpg
		// Earth.blue.jpg = earth_blue_jpg

		// if there is no dot extension, returns original string

		Locale locale = Locale.getDefault();
		int idx = input.lastIndexOf("/");
		return idx >= 0 ? input.substring(idx + 1).toLowerCase(locale).replace(".", "_")
						: input.toLowerCase(locale).replace(".", "_");	// Convert to lower case, convert all '.' to '_'
	}

	public static int getRawResourceID(String fileName) {
		if (fileName == null) fileName = "";
		int resID = 0;													// 0 is not a valid resource ID
		for (int attempt = 1; (resID == 0) && (attempt <= 2); ++attempt) {
			String rawFileName =
				(attempt == 1) ? getAlternateRawFileName(fileName) :	// Convert conventional filename to raw resource name, BASIC!-style
				(attempt == 2) ? getRawFileName(fileName) : "";			// If first try didn't work, try again, Android-style.
			if (!rawFileName.equals("")) {
				Context appContext = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
				Resources res = appContext.getResources();
				String fullName = mBasicPackage + ":raw/" + rawFileName;// "fully-qualified resource name"
				resID = res.getIdentifier(fullName, null, null);		// Get the resource ID
			}
		}
		return resID;
	}

	public static InputStream streamFromResource(String dir, String path) throws Exception {
		Context appContext = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
		InputStream inputStream = null;
		int resID = getRawResourceID(path);
		if (resID != 0) {
			Resources res = appContext.getResources();					// open an input stream from raw resource
			inputStream = res.openRawResource(resID);					// this call may throw NotFoundException
		} else {
			inputStream = appContext.getAssets().						// open an input stream from an asset
							open(getAppFilePath(dir, path));			// this call may throw IOException
		}
		return inputStream;
	}

	public static BufferedReader getBufferedReader(String dir, String path, boolean enableDecryption) throws Exception {
		File file = new File((dir == null)	? path						// no dir, use path as given
											: getFilePath(dir, path));	// dir is SOURCE_DIR, DATA_DIR, etc
		BufferedReader buf = null;
		if (file.exists()) {
			buf = new BufferedReader(new FileReader(file));				// open an input stream from the file
		} else if (isAPK) {
			InputStream inputStream = streamFromResource(dir, path);
			if (inputStream != null) {
				Context appContext = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
				Resources res = appContext.getResources();
				if (enableDecryption & res.getBoolean(R.bool.apk_programs_encrypted)) {
					inputStream = getDecryptedStream(inputStream);
				}
				buf = new BufferedReader(new InputStreamReader(inputStream));
			}
		}
		return buf;
	}

	public static BufferedInputStream getBufferedInputStream(String dir, String path) throws Exception {
		File file = new File((dir == null)	? path						// no dir, use path as given
											: getFilePath(dir, path));	// dir is SOURCE_DIR, DATA_DIR, etc
		BufferedInputStream buf = null;
		if (file.exists()) {
			buf = new BufferedInputStream(new FileInputStream(file));	// open an input stream from the file
		} else if (isAPK) {
			InputStream inputStream = streamFromResource(dir, path);	// this call may throw an exception
			if (inputStream != null) { buf = new BufferedInputStream(inputStream); }
		}
		return buf;
	}

	public static InputStream getDecryptedStream(InputStream inputStream) throws Exception {
		// Decrypt program that was encrypted with PBEWithMD5AndDES
		String PW = mBasicPackage;
		Cipher cipher = new MainActivity.Encryption(Cipher.DECRYPT_MODE, PW).cipher();
		return new CipherInputStream(inputStream, cipher);
	}

	/**
	 * Get the relative path from one file to another.
	 * If one of the provided resources does not exist,
	 * it is assumed to be a file unless it ends with '/'.
	 */
	public static String getRelativePath(String targetPath, String basePath) {

      // Normalize the paths and split on File separator
      String normalizedTargetPath = targetPath;
      String normalizedBasePath = basePath;
      try {
        normalizedTargetPath = new File(targetPath).getCanonicalPath().replaceAll("/$", "");
        normalizedBasePath = new File(basePath).getCanonicalPath().replaceAll("/$", "");
      }
      catch (IOException e) { Log.w(LOGTAG, "getRelativePath - getCanonicalPath: " + e); }
      String[] base = normalizedBasePath.split(Pattern.quote("/"));
      String[] target = normalizedTargetPath.split(Pattern.quote("/"));

      // First get all the common elements. Store them as a string,
      // and also count how many of them there are.
      StringBuilder common = new StringBuilder();
      int commonIndex = 0;
      while (commonIndex < target.length && commonIndex < base.length
              && target[commonIndex].equals(base[commonIndex])) {
          common.append(target[commonIndex] + "/");
          commonIndex++;
      }

      if (commonIndex == 0) {
          // No single common path element. This most likely indicates differing drives.
          // These paths cannot be relativized.
          return targetPath;
      }

      // The number of directories we have to backtrack depends on whether the base is a file or a dir.
      // For example, the relative path from /foo/bar/baz/gg/ff to /foo/bar/baz will produce:
      // ".." if ff is a file
      // "../.." if ff is a directory

      // The following is a heuristic to figure out if the base refers to a file or dir.
      boolean baseIsFile = true;
      File baseResource = new File(normalizedBasePath);
      if (baseResource.exists()) {
          baseIsFile = baseResource.isFile();
      } else if (basePath.endsWith("/")) {
          baseIsFile = false;
      }

      StringBuilder relative = new StringBuilder();
      if (base.length != commonIndex) {
          int numDirsUp = baseIsFile ? base.length - commonIndex - 1 : base.length - commonIndex;
          for (int i = 0; i < numDirsUp; i++) {
              relative.append("../");
          }
      }

		/* v1.91 fix v1.90.02 bug:
		 * If you rotate the device while running the Editor,
		 * this method is called, and:
		 *   normalizedTargetPath and normalizedBasePath are the same
		 *   common is <either normalized path> + "/"
		 * So common.length() is one more than normalizedTargetPath.length()
		 * and the substring() call crashes.
		 * In this case you want to append nothing (empty substring), so I wrapped
		 * the append in a length test. Works, but it's a hack. TODO: fix it right.
		 */
		if (normalizedTargetPath.length() > common.length() ) {
			relative.append(normalizedTargetPath.substring(common.length()));
		}
		return relative.toString();
	}

	public static int loadProgramFileToList(boolean isFullPath, String path, ArrayList<String> list) {

		// MES 2013/01/13 - We got in a jam when moving resources to assets.
		// Files and assets have a different base path. For backward compatibility,
		// we're letting callers use the full path if they only want a file.
		// If a caller wants to use an asset "file", it must set isFullPath false
		// and use a path relative to "source" so getBufferedReader can find the asset.

		int size = 0;
		BufferedReader buf = null;
		String dir = isFullPath ? null : MainActivity.SOURCE_DIR;
		try { buf = getBufferedReader(dir, path, MainActivity.Encryption.ENABLE_DECRYPTION); }
		catch (Exception e) { return size; }
		if (buf==null) return 0;

		// Save running bas path after making it relative to basica/source
		Run.running_bas = getRelativePath(isFullPath ? path : MainActivity.getSourcePath(path), MainActivity.getSourcePath(null));

		// Read the file. Insert the the lines into the ArrayList.
		String data = null;
		do {
			try { data = buf.readLine(); }
			catch (IOException e) { data = null; }
			if (data != null) {
				list.add(data);											// add the line
				size += data.length() + 1;
			}
		} while (data != null);											// while not EOF and no error

		if (list.isEmpty()) {
			list.add("!");
			size = 2;
		}
		return size;
	}

	public static String loadProgramListToString(ArrayList<String> list, int size) {
		StringBuilder sb = new StringBuilder(size);
		for (String line : list)	 {									// Copy the lines to the String
			sb.append(line + '\n');
		}
		return sb.toString();
	}

																// build program in Basic.lines
	public static void loadProgramFromString(String text, AddProgramLine APL) {
		if (APL == null) { APL = new AddProgramLine(); }
		StringBuilder sb = new StringBuilder();
		int length = text.length();
		int offset = AddProgramLine.charCount;
		for (int k = 0; k < length; ++k) {
			char c = text.charAt(k);							// grab the display text
			if (c == '\n') {
				AddProgramLine.charCount = k + offset;			// and add it to Basic.Lines
				APL.AddLine(sb.toString());						// with some editing
				sb.setLength(0);
			} else {
				sb.append(c);
			}
		}
		if (sb.length() != 0) {									// if last line has no newline
			AddProgramLine.charCount = length + offset;			// add the line now
			APL.AddLine(sb.toString());
		}
	}

	public static IOException closeStreams(InputStream in, OutputStream out) {
		IOException ex = null;
		if (in != null) {
			try { in.close(); }
			catch (IOException e) { ex = e; }
		}
		if (out != null) {
			try {
				out.flush();
				out.close();
			} catch (IOException e) {
				//Log.v(LOGTAG, "I/O Exception 4");
				if (ex == null) { ex = e; }
			}
		}
		return ex;
	}

	public static IOException closeStreams(Reader in, Writer out) {
		IOException ex = null;
		if (in != null) {
			try { in.close(); }
			catch (IOException e) { ex = e; }
		}
		if (out != null) {
			try {
				out.flush();
				out.close();
			} catch (IOException e) {
				//Log.v(LOGTAG, "I/O Exception 4");
				if (ex == null) { ex = e; }
			}
		}
		return ex;
	}

	/************************************* background loader *************************************/

	// The loading of the sample files and graphics is done in a background AsyncTask rather than the UI thread.
	// Progress is shown by sending progress messages to the UI thread.

	public class Loader extends AsyncTask<String, String, String>{

		private String mProgressMarker;						// Displayed as a unit of progress while files are loading
		private boolean mDisplayProgress;
		private Resources mRes;
		private int mUpdates;
		private int maxUpdateCount = 0;						// Change to maximum number of progress messages, if known.

		@Override
		protected void onPreExecute() {
			mRes = MainActivity.this.getResources();
			String[] loadingMsg = mRes.getStringArray(R.array.loading_msg);	// Displayed while files are loading
			mProgressMarker = mRes.getString(R.string.progress_marker);
			mDisplayProgress = (loadingMsg != null) && (loadingMsg.length != 0);
			if (!mDisplayProgress) { return; }

			String title = loadingMsg[0];
			int last = loadingMsg.length - 1;
			for (int m = 1; m < last; ++m) {
				title += '\n' + loadingMsg[m];
			}
			if ((last > 0) && (loadingMsg[last].length() > 0)) {
				title += '\n' + loadingMsg[last];
			}
			mProgressDialog.setTitle(title);
			mProgressDialog.show();
			// mProgressText.setGravity(Gravity.CENTER_HORIZONTAL);
			mProgressText.setText("");

			mUpdates = 0;
		}

		@Override
		protected void onProgressUpdate(String... str) {				// Called when publishProgress() is executed.
			if (!mDisplayProgress) return;

			++mUpdates;
			for (String s : str) {
				s = mProgressText.getText() + s;
				mProgressText.setText(s);
			}
			int h = mProgressText.getHeight();
			int maxh = mSplash.getHeight() * 2 / 3;
			if (h > maxh) {
				StringBuilder msg = new StringBuilder("Continuing load (");
				if (maxUpdateCount != 0) {						// If the max is known
					msg.append((mUpdates * 100)/maxUpdateCount);// convert progress to a percent
					msg.append('%');
				} else {
					msg.append(mUpdates);						// else just use the number of progress line
				}
				msg.append(")\n");
				mProgressText.setText(msg);
			}
		}

		private void delaySplash(long startTime)	// delay splash screen for minimum time
		{
			if (mRes.getBoolean(R.bool.splash_display)) {		// if displaying splash screen, enforce minimum duration
				// This code was provided by forum user Luca_G, posted 2015/06/02.
				int splashTime = mRes.getInteger(R.integer.splash_time);
				int delay = splashTime - (int)(System.currentTimeMillis() - startTime);
				if (delay > 1) {
					try { Thread.sleep(delay); }
					catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
				}
			}
		}//_delaySplash

		@Override
		protected String doInBackground(String... str) {
			Intent doNext = (isAPK) ? doBGforAPK() : doBGforSB();
			startActivity(doNext);			// Start program (APK) or the Editor (SB)
			if (mProgressDialog != null) { mProgressDialog.dismiss(); }
			finish();
			return "";
		}

		private Intent doBGforSB() {								// Background code for Standard Basic
			long startTime = System.currentTimeMillis();		// for splash screen timing

			if (new File(getFilePath()).exists()) {
				copyAssets(AppPath);
				doFirstLoad();									// First load shows a first load basic program
			} else {
				doCantLoad();									// Can't load: show an error message
			}
			DoAutoRun = false;
			if (mProgressDialog!=null & mProgressDialog.isShowing())
				mProgressDialog.dismiss();
			delaySplash(startTime);

			Intent intent = new Intent(MainActivity.this, Editor.class);
			// This LOADPATH setting will also force LoadFile to show the samples directory
			intent.putExtra(Editor.EXTRA_LOADPATH, SAMPLES_DIR);// start in 'sample programs'
			return intent;										// go to the Editor
		}

		private Intent doBGforAPK() {								// Background code of APK
			long startTime = System.currentTimeMillis();		// for splash screen timing
			InitDirs();											// Initialize Basic directories every time
			LoadGraphicsForAPK();								// Load the sound and graphics files

			lines = new ArrayList<Run.ProgramLine>();			// Program will be loaded into this array list
			LoadTheProgram();									// Load the basic program into memory
			if (mProgressDialog!=null & mProgressDialog.isShowing())
				mProgressDialog.dismiss();
			delaySplash(startTime);

			// Save running bas path should be relative to basica/source	// -humpty 0438
			Run.running_bas = mRes.getString(R.string.my_program);

			DoAutoRun = true;
			return new Intent(MainActivity.this, Run.class);			// Go run the program
		}

		private void copyAssets(String path) {	// Recursively copy all the assets in the named subdirectory to the SDCard
			String[] dirs = null;
			try { dirs = getAssets().list(path); }				// Get the names of subdirectories and files in this directory
			catch (IOException e) { Log.e(LOGTAG, "copyAssets: " + e); }
			if (dirs == null || dirs.length == 0) return;

			new File(getBasePath() + File.separatorChar + path).mkdirs();	// Create subdirectory to copy into
			for (String dir : dirs) {
				String child = path + File.separatorChar + dir;
				String[] sub = null;
				try { sub = getAssets().list(child); } catch (IOException ignored) {}
				if (sub != null && sub.length > 0) {
					copyAssets(child);							// Step into the new subdirectory
				} else {
					copyAssetToFile(child);						// File, not directory. Copy it.
				}
			}
		}

		private void copyAssetToFile(String path) {
			if (path.endsWith(".bas") || path.endsWith(".txt") || path.endsWith(".html")) {
				copyTextAssetToFile(path);
			} else {
				copyBinaryAssetToFile(path);
			}
		}

		private void copyTextAssetToFile(String path) {
			BufferedReader in = null;
			BufferedWriter out = null;

			publishProgress(mProgressMarker);						// Show progress for each program loaded
			File file = new File(getBasePath() + File.separatorChar + path);
			try {
				in = new BufferedReader(new InputStreamReader(getAssets().open(path)));
				out = new BufferedWriter(new FileWriter(file));
				String line;
				while ((line = in.readLine()) != null) {			// Read and write one line at a time
					line +=  "\n";
					out.write(line);
				}
			} catch (IOException e) {
				Log.w(LOGTAG, "copyTextAssetToFile: " + e);
			}
			closeStreams(in,out);
		}

		private void copyBinaryAssetToFile(String path) {
			BufferedInputStream in = null;
			BufferedOutputStream out = null;

			File file = new File(getBasePath() + File.separatorChar + path);
			byte[] bytes = new byte[8192];
			int count = 0;
			try {													// Open the asset and copy it to the file
				in = new BufferedInputStream(getAssets().open(path));
				out = new BufferedOutputStream(new FileOutputStream(file));
				do {
					count = in.read(bytes, 0, 8192);
					if (count > 0) {
						out.write(bytes, 0, count);
						publishProgress(mProgressMarker);			// Show progress for each chunk, up to 8K
					}
				} while (count != -1);
			} catch (IOException e) {
				Log.w(LOGTAG, "copyBinaryAssetToFile: " + e);
			}
			closeStreams(in,out);
		}

		private void LoadGraphicsForAPK() {

			// Loads icons and audio to the SDcard.
			// The files to create are listed in setup.xml:load_file_names.
			// The names are relative to "<AppPath>/data/".
			// The content is copied from res/raw/ or assets/.

			String[] loadFileNames = mRes.getStringArray(R.array.load_file_names);
			for (String fileName : loadFileNames) {
				if (fileName.equals("")) continue;
				Load1Graphic(DATA_DIR, fileName);
			}
		}

		private void Load1Graphic(String dir, String fileName) {
			BufferedInputStream in = null;
			BufferedOutputStream out = null;

			File file = new File(getFilePath(dir, fileName));	// path must name a file
			File parent = new File(file.getParent());			// get the directory the path is in
			if (!parent.exists()) { parent.mkdirs(); }			// create the directory if it does not exist
			if (!parent.exists()) {
				Log.w(LOGTAG, "Load1Graphic: can not create directory " + file.getPath());
				return;
			}

			byte[] bytes = new byte[8192];						// copy the file
			int count = 0;
			try {												// source may be either a resource or an asset
				in = new BufferedInputStream(streamFromResource(dir, fileName), 8192);
				out = new BufferedOutputStream(new FileOutputStream(file));
				do {
					count = in.read(bytes, 0, 8192);
					if (count > 0) {
						out.write(bytes, 0, count);
						publishProgress(mProgressMarker);		// show progress for each chunk, up to 8K
					}
				} while (count != -1);
			} catch (Exception e) {
				Log.w(LOGTAG, "Load1Graphic: " + e);
			}
			closeStreams(in, out);
		}

		public void doFirstLoad() {
			// The first load is a short program of comments that will be displayed by the Editor
			Editor.DisplayText = getString(R.string.first_load_text); // Initialize the Display Program Lines
		}

		public void doCantLoad() {
			// A short program of comments that will be displayed
			// by the Editor to indicate the Base Drive is not writable
			Editor.DisplayText="! Error writing storage.\n";
		}

		private void LoadTheProgram() {
			// Reads the program file from res/raw or assets/<AppPath>/source and puts it into memory
			dimAll = false;	// basica
			AddProgramLine APL = new AddProgramLine();
			String name = mRes.getString(R.string.my_program);
			InputStream inputStream = null;
			try {
				inputStream = streamFromResource(SOURCE_DIR, name);
				if ((inputStream != null) && mRes.getBoolean(R.bool.apk_programs_encrypted)) {
					inputStream = getDecryptedStream(inputStream);
				}
			} catch (Exception ex) {										// If not found or can't decrypt, give up
				Log.e(LOGTAG, "LoadTheProgram - error getting stream from resource: " + ex);
				return;
			}

			BufferedReader buffreader = new BufferedReader(new InputStreamReader(inputStream));
			String line = "";
			int count = 0;

			try {
				while ((line = buffreader.readLine()) != null) {			// Read and write one line at a time
					APL.AddLine(line);										// add the line to memory
					++count;
					if (count >= 200) {										// Show progress every 200 lines.
						publishProgress(mProgressMarker);
						count = 0;
					}
				}
			} catch (IOException e) {
				Log.e(LOGTAG, "LoadTheProgram - error reading, about line " + count + ": " + e);
			} finally {
				if (buffreader != null) {
					try { buffreader.close(); }
					catch (IOException e) {}
				}
			}
		}
	} // class Loader

	/************************************** utility classes **************************************/

	public static class TextStyle {
		public int mTextColor;
		public int mBackgroundColor;
		public int mLineColor;
		public int mHighlightColor;
		public int mAlign;
		public float mSize;
		public float mScaleX;
		public Typeface mTypeface;
		public int mFontStyle;// Typeface.default,monospace,sans_serif,serif,bold,italic, bold_italic
		public int mFontStyleX;// antialias => bit 0, underline => bit 1, strikethrough => bit 2
		public int mPadding;
		public boolean mWrap;
		public Bitmap mBitmap;
		public int mBitAlign;

		public TextStyle() {				// default constructor uses setup.xml values and Preferences settings
			refresh();
		}

		public TextStyle(TextStyle from, Typeface typeface) {	// clone from, override typeface
			this(from);
			mTypeface = typeface;
		}

		public TextStyle(TextStyle from) {
			this(from.mTextColor, from.mBackgroundColor,
				from.mLineColor, from.mHighlightColor, from.mAlign,
				from.mSize, from.mScaleX,
				from.mTypeface, from.mFontStyle, from.mFontStyleX,
				from.mPadding, from.mWrap, from.mBitmap, from.mBitAlign);
		}

		public TextStyle(
			int fg, int bg, int lc, int hl, int al, float size, float scalex,
			Typeface typeface, int fontstyle, int fontstylex,
			int padding, boolean wrap,
			Bitmap bmp, int balign)
		{
			mTextColor = fg; mBackgroundColor = bg;
			mLineColor = lc; mHighlightColor = hl; mAlign = al;
			mSize = size; mScaleX = scalex; mTypeface = typeface;
			mFontStyle = fontstyle; mFontStyleX = fontstylex;
			mPadding = padding; mWrap = wrap;
			mBitmap = bmp; mBitAlign=balign;
		}

		public void refresh() {									// set fields from setup.xml values and Preferences settings
			Context appContext = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
			getScreenColors(appContext);
			mSize = Settings.getFont(appContext);
			mScaleX = 1.0f;
			mTypeface = Settings.getConsoleTypeface(appContext);
			mFontStyle = Typeface.NORMAL;
			mFontStyleX = 1;									// only antialias is on
			mPadding = (int) (5.0f * DensityDpiSF);
			mWrap = true;
			mBitmap = null;
			mBitAlign = 0;
		}

		public void getScreenColors(Context appContext) {
			if (Settings.isDarkMode(appContext)) {
				mBackgroundColor = 0xFF161B22; // deep slate dark
				mTextColor       = 0xFFE6EDF3; // crisp off-white text
				mLineColor       = 0xFF2D3139; // subtle slate divider
				mHighlightColor  = 0x4414B8CE; // translucent basica cyan
			} else {
				mBackgroundColor = 0xFFF8FAFC; // crisp ice-tinted white (matches File Manager)
				mTextColor       = 0xFF1A2230; // deep slate-navy text
				mLineColor       = 0xFFCBD5E1; // subdued cool-gray lines/dividers
				mHighlightColor  = 0x4414B8CE; // translucent basica cyan selection
			}
		}
	} // class ScreenColors

	// ************************* mStySpan class *************************
	// for mStyList											-humpty 0322
	public static class mStySpan
	{
		TextStyle tStyle;
		int	  tStart;
		int   tEnd;

		public mStySpan (TextStyle mStyle, int start, int end)
		{
			super();
			tStyle = mStyle;
			tStart = start;
			tEnd   = end;
		}
	}//_mStySpan
	// ************************* mStyList class *************************
	// for mOutputArray										-humpty 0322
	public static class mStyList
	{
		private ArrayList <mStySpan> stySpans;
		public boolean selected = false;

		public mStyList (TextStyle mStyle)
		{
			super();
			stySpans = new ArrayList<mStySpan>();
			stySpans.add (new mStySpan (mStyle, 0, 0));		// underlying span
		}

		public void set (TextStyle mStyle)			// change underlying style
		{
			stySpans.get(0).tStyle = mStyle;
		}

		public void add (TextStyle mStyle, int start, int end)	// add a span
		{
			int oldSize = stySpans.size();

			for (int i=1; i<oldSize; i++)					// for all styles
			{
				mStySpan span = stySpans.get(i);
				boolean overlap=false;

				if ( (start <= span.tStart) && (end > span.tStart) )	// check left overlap
				{
					overlap=true;
					span.tStart = end;
					if (span.tStart >= span.tEnd) span.tStart = -1;		// check full overlap
				}
				else if ( (start < span.tEnd) && (end >= span.tEnd) )	// check right overlap
				{
					overlap=true;
					span.tEnd = start;
//					if (span.tEnd <= span.tStart) span.tStart = -1;		// can't happen
				}
				else if ( (start > span.tStart) && (end < span.tEnd) )		// new span is in the middle
				{															
					overlap=true;
					stySpans.add (new mStySpan (span.tStyle, end, span.tEnd)); // split the old span
					span.tEnd = start;
				}
				if ((overlap) && (span.tStyle.mBitmap!=null))
				{								// old bitmaps not allowed to overlap
					span.tStyle.mBitmap.recycle();
					span.tStyle.mBitmap=null;
				}
			}//_for styles

			for (int i=oldSize-1; i>0; i--)					// delete unused spans
			{
				mStySpan span = stySpans.get(i);
				if (span.tStart < 0 )
				{
					if (span.tStyle.mBitmap!=null)
					{
						span.tStyle.mBitmap.recycle();
						span.tStyle.mBitmap=null;
					}
					stySpans.remove(i);
				}
			}//_for
			stySpans.add (new mStySpan (mStyle, start, end));	// add the new span
		}//_add

		public void shrink (int len)						// shrink spans
		{
			int oldSize = stySpans.size();

			for (int i=1; i<oldSize; i++)					// for all styles
			{
				mStySpan span = stySpans.get(i);

				if (len == 0) {span.tStart = -1; continue;}		// empty line, delete all

				if ( (span.tEnd > len) )						// if span out of range
				{
					span.tEnd =  len;							// shrink span
					if (span.tStart >= len) span.tStart = -1;	// over shrunk
					continue;
				}
			}//_for styles

			for (int i=oldSize-1; i>0; i--)					// delete unused spans
			{
				mStySpan span = stySpans.get(i);
				if (span.tStart < 0 ) stySpans.remove(i);
			}//_for
		}//_shrink
	}//_mStyleList
	// ************************* mOutputArray class *************************
	// for ColoredTextAdapter								-humpty 0317
	public static class mOutputArray<String> extends ArrayList<String>
	{
		private ColoredTextAdapter mAdapter;
		public  ArrayList<mStyList> styLists;

		public mOutputArray()
		{
			super();
			styLists = new ArrayList<mStyList>();
		}
		public mOutputArray(int capacity)
		{
			super(capacity);
			styLists = new ArrayList<mStyList>();
		}
		@Override
		public boolean add (String s)
		{
			styLists.add (new mStyList (mAdapter.mTextStyle)); // preload with current style
			return super.add(s);
		}
		@Override
		public boolean addAll (Collection<? extends String> coll)
		{
			for (int i=0; i<coll.size();i++) styLists.add(new mStyList (mAdapter.mTextStyle));
			return super.addAll (coll);
		}
		public void set (int pos, String s, int start, int end)	// set with span
		{
			mStyList styList = styLists.get (pos);
			styList.add (mAdapter.mTextStyle, start, end );		// add new span
			super.set(pos,s);
		}//_set span
		public void set (int pos, String s, int len)			// set with length
		{
			mStyList styList = styLists.get (pos);
			styList.shrink (len);						// shrink spans
			if (len==0)									// if clear all
				styList.set(mAdapter.mTextStyle);		// replace underlying style
			super.set(pos,s);
		}//_set length

		@Override
		public void clear ()
		{
			for (int i=0; i<styLists.size();i++)
			{
				mStyList styList = styLists.get(i);
				for (int j=1; j < styList.stySpans.size(); j++)	// for all spans
				{
					mStySpan stySpan = styList.stySpans.get(j);
					if (stySpan.tStyle.mBitmap != null)
					{
						stySpan.tStyle.mBitmap.recycle();
						stySpan.tStyle.mBitmap=null;
					}
				}
				styList.stySpans.clear();
			}
			styLists.clear();
			super.clear();
		}
		@Override
		public void trimToSize () { styLists.trimToSize(); super.trimToSize(); }
		@Override
		public void ensureCapacity (int cap) { styLists.ensureCapacity (cap); super.ensureCapacity(cap); }

	}//_mOutputArray

	public static class ColoredTextAdapter extends ArrayAdapter<String>
	{
		public final Activity mActivity;
		public final mOutputArray<String> mList;
		public TextStyle mTextStyle;
//		public  int mPadding=-1;	// -humpty 0312 top & bottom text padding(px) default=ignore
									// -humpty 0317 padding is now carried in the style

		public ColoredTextAdapter(Activity activity, mOutputArray<String> alist, TextStyle style, Typeface typeface) {
			this(activity, alist, style);
			mTextStyle.mTypeface = typeface;
		}

		public ColoredTextAdapter(Activity activity, mOutputArray<String> alist, TextStyle style) {
			super(activity, R.layout.simple_list_layout, alist);	// -humpty 0310 just use one layout
			mActivity = activity;
			mList = alist; mList.mAdapter = this;
			mTextStyle = style;
		}
		public void refresh()			{ mTextStyle = new TextStyle();}
		public int getTextColor() 		{ return mTextStyle.mTextColor; }
		public int getBackgroundColor()	{ return mTextStyle.mBackgroundColor; }
		public int getLineColor() 		{ return mTextStyle.mLineColor; }
		public int getHighlightColor()	{ return mTextStyle.mHighlightColor; }
		public Typeface getTypeFace()	{ return mTextStyle.mTypeface; }
		public int getPadding() 		{ return mTextStyle.mPadding; }
		public float getTextScaleX()	{ return mTextStyle.mScaleX; }
		public float getTextSizePx()	{ return getPixSize (mTextStyle.mSize);	}

		public void setTextColor (int color)				// -humpty 0311
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mTextColor = color; }

		public void setBackgroundColor (int color)
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mBackgroundColor = color;	}

		public void setLineColor (int color)
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mLineColor = color; }

		public void setHighlightColor (int color)
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mHighlightColor = color;	}

		public void setAlign (int align)
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mAlign = align;	}

		public void setTypeface (Typeface typeface)			// -humpty 0318
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mTypeface = typeface;	}

		public void setFontStyle (int fontstyle)
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mFontStyle = fontstyle; }

		public void setAntiAlias (boolean anti)				// -humpty 0332
		{	mTextStyle = new TextStyle (mTextStyle);
			if (anti)	mTextStyle.mFontStyleX |= 1;
			else		mTextStyle.mFontStyleX &= (~1);
		}
		public void setUnderline (boolean under)			// -humpty 0332
		{	mTextStyle = new TextStyle (mTextStyle);
			if (under)	mTextStyle.mFontStyleX |= 2;
			else		mTextStyle.mFontStyleX &= (~2);
		}
		public void setStrikeThrough (boolean strike)		// -humpty 0332
		{	mTextStyle = new TextStyle (mTextStyle);
			if (strike)	mTextStyle.mFontStyleX |= 4;
			else		mTextStyle.mFontStyleX &= (~4);
		}
		public void setWrap (boolean wrap)				// -humpty 0319
		{ mTextStyle = new TextStyle (mTextStyle); mTextStyle.mWrap = wrap;	}

		public void	setTextSize (int height)	// apparently, we are the only one using mSize
		{										// so we will allow -ve numbers for SP
												// and 0 defaults to Preferences
			mTextStyle = new TextStyle (mTextStyle);
			if (height == 0)  mTextStyle.mSize = (int) Settings.getFont(mActivity);
			else mTextStyle.mSize = (float) height;
		}//_setTextSize

		public void	setTextScaleX (int percent)
		{
			mTextStyle = new TextStyle (mTextStyle);
			mTextStyle.mScaleX = (float) percent/100;
		}//_setTextScaleX

		public void setPadding (int px)			// set padding top & bottom (pixels)
		{
			mTextStyle = new TextStyle (mTextStyle);
			mTextStyle.mPadding = px;
		}//_setPadding

		public void setBitmap (Bitmap bmp, int align)				// -humpty 
		{
			mTextStyle = new TextStyle (mTextStyle);
			mTextStyle.mBitmap = bmp;
			mTextStyle.mBitAlign = align;
		}//_setBitmap
//-------------------------
		@Override
		public View getView(int position, View convertView, ViewGroup parent)
		{
			View view = convertView;
			TextView tv;
			TextStyle style;
			mStyList styList;

			if (view == null)
			{
//				int viewID = Settings.getLOadapter(mActivity);	// don't use 3 layouts,
				int viewID = R.layout.simple_list_layout;		// -humpty 0310 only use one layout

				LayoutInflater inflater = (LayoutInflater) mActivity.getLayoutInflater();
				view = inflater.inflate(viewID, null);
				tv = (TextView) view.findViewById(R.id.the_text);
				view.setTag(tv);
			}//_if new view
			else tv = (TextView) view.getTag();

			tv.setText(mList.get(position));		// update the text

			styList = mList.styLists.get(position);
			style   = styList.stySpans.get(0).tStyle;
			if (styList.selected) reverseColor (style);
			style_Line (tv, style);					// apply line style
			if (styList.selected) reverseColor (style);
			if (styList.stySpans.size()>1)
				style_Spans (tv, styList);			// apply span styles

			return view;
		}//_getView
//-------------------------
		public int getLinePadding ()					// get LR padding of textview
		{
				int viewID = R.layout.simple_list_layout;
				LayoutInflater inflater = (LayoutInflater) mActivity.getLayoutInflater();
				View view = inflater.inflate(viewID, null);
				TextView tv = (TextView) view.findViewById(R.id.the_text);
//				style_Line (tv, mTextStyle);		// we don't actually change the padding
				int indent = tv.getPaddingLeft()+tv.getPaddingRight();
				tv=null; view=null; inflater=null; 
				return indent;
		}//_getLinePadding
//-------------------------
//		public void reverseColor ()
//		{
//			reverseColor (mTextStyle);
//		}//_reverseColor

	} // class ColoredTextAdapter

	/**************************** utilities / classes **************************************/

	public static void reverseColor (TextStyle style)
	{
		int temp = style.mTextColor;
		style.mTextColor = style.mBackgroundColor;
		style.mBackgroundColor = temp;
	}//_reverseColor TextStyle
//-----------------------------------------
	public static void style_Line (TextView tv, TextStyle style)	// style a line
	{
		tv.setTextColor(style.mTextColor);
		tv.setBackgroundColor(style.mBackgroundColor);
		tv.setHighlightColor(style.mHighlightColor);
		tv.setLineSpacing(0,1);

		tv.setPadding (tv.getPaddingLeft(), style.mPadding,
						tv.getPaddingRight(), style.mPadding);
		if (style.mPadding==0)	tv.setIncludeFontPadding(false);
		else					tv.setIncludeFontPadding(true);

		if (style.mSize < 0)			// want SP size ?
			tv.setTextSize (TypedValue.COMPLEX_UNIT_SP, (style.mSize * -1) );
		else							// else apparently DIP was always the default
			tv.setTextSize (TypedValue.COMPLEX_UNIT_DIP,style.mSize);

		tv.setTextScaleX(style.mScaleX);

		tv.setTypeface(style.mTypeface, style.mFontStyle);	// typeface (fontstyle incl.)

		tv.setHorizontallyScrolling (!style.mWrap);			// wrapping

		tv.getPaint().setAntiAlias		( (style.mFontStyleX & 1)==1 );	// antiAlias
		tv.getPaint().setUnderlineText	( (style.mFontStyleX & 2)==2 );	// underline
		tv.getPaint().setStrikeThruText	( (style.mFontStyleX & 4)==4 );	// strikeThrough

		if (style.mAlign == 0) return;			// zero = not supported
		int gravity = style.mAlign==2 ? Gravity.CENTER_HORIZONTAL
								: (style.mAlign==3 ? Gravity.RIGHT : Gravity.LEFT);
		gravity = gravity | (tv.getGravity() & ~Gravity.HORIZONTAL_GRAVITY_MASK);
		tv.setGravity (gravity);
	}//_style_Line
//-----------------------------------------
	public static void style_Spans (TextView tv, mStyList styList)	// style spans
	{
													// ignore padding, highlight, wrap
		SpannableString tSpan=new SpannableString(tv.getText());

		for (int i=1; i < styList.stySpans.size(); i++)	// for all spans
		{
			mStySpan stySpan = styList.stySpans.get(i);
			TextStyle style = stySpan.tStyle;
			int start = stySpan.tStart;
			int end = stySpan.tEnd;

			tSpan.setSpan(new ForegroundColorSpan(style.mTextColor),		// text color
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
			tSpan.setSpan(new BackgroundColorSpan(style.mBackgroundColor),	// back color
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

			tSpan.setSpan (new AbsoluteSizeSpan ( (int) getPixSize(style.mSize) ),
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);			// text size

			tSpan.setSpan (new TF_Span(style.mTypeface,	(style.mFontStyleX & 1)==1),
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);	// typeface, antialias

			tSpan.setSpan (new StyleSpan(style.mFontStyle),			// normal, bold, italic,..etc
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

			if ((style.mFontStyleX & 2)==2) tSpan.setSpan (new UnderlineSpan(),
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);	// underline

			if ((style.mFontStyleX & 4)==4) tSpan.setSpan (new StrikethroughSpan(),
					start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);	// strikeThrough

			if (style.mBitmap != null)
			{
				Context cx = mContextMgr.getContext(ContextManager.ACTIVITY_APP);
				if (style.mBitAlign > 0)
				{
				 Drawable d = new BitmapDrawable(cx.getResources(), style.mBitmap);
				 d.setBounds(0,0,d.getIntrinsicWidth(),d.getIntrinsicHeight());
				 tSpan.setSpan(	new ValignImageSpan (d, 0, style.mBitAlign),
								start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE
							  );
				}
				else
				 tSpan.setSpan(	new ImageSpan
								(cx,
								 style.mBitmap,
								 style.mBitAlign * -1	// 0,1, or 2
								),
								start,end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE
							  );
			}//_if bitmap
		}//_for all spans
		tv.setText (tSpan, TextView.BufferType.SPANNABLE);
	}//_style_Spans
//-----------------------------------------
	public static class TF_Span extends MetricAffectingSpan
	{
		private final Typeface typeface;
		private final boolean antialias;

		public TF_Span(Typeface typeface, boolean antialias)
						{ this.typeface = typeface; this.antialias = antialias; }
		@Override
		public void updateDrawState(TextPaint ds) { applyCustomTypeFace(ds, typeface, antialias); }
		@Override
		public void updateMeasureState(TextPaint paint) { applyCustomTypeFace(paint, typeface, antialias); }

		private static void applyCustomTypeFace(TextPaint paint, Typeface tf, boolean antialias)
		{
			paint.setTypeface(tf);
			paint.setAntiAlias(antialias);
		}//_apply
	}//_TF_Span
//-----------------------------------------
	public static float getPixSize (float size)	// convert DP or SP(-ve) to pixels
	{
		if (size<0)
				return (float)(size * DensitySpiSF *-1.0);	// always (+ve)
		else	return (float)(size * DensityDpiSF);
	}//_getPixSize
//-----------------------------------------
	public static float capHeight (float val)	// cap large values
	{											// preserves +DP or -SP
		int maxh = MainActivity.MaxHeightPX;
		float denDP = DensityDpiSF;
		float denSP = DensitySpiSF;

		if (Math.abs(val) > (float)(maxh/(val<0?denSP:denDP)))
			val = Math.signum(val) * (float)(maxh/(val<0?denSP:denDP));
		return val;
	}//_capHeight
//-----------------------------------------
    public static double trunc2dp (double d)	// truncate to 2 decimal places
    {											// only if d < 21474836

												// -humpty 0474
//		return Double.parseDouble(String.format("%.2f",d-0.005));
//		return Double.parseDouble(String.format(Locale.US,"%.2f",d-0.005));

		if (d>(Integer.MAX_VALUE/100)) return d;	// don't bother if too large
		return 	((double)((int)(d*100))) / 100.0;	// truncate using an int
    }//_trunc2dp
//-----------------------------------------
	public static Toast toaster(Context cx, CharSequence msg)
	{										// Tell the user "msg" via Toast
		if ((msg == null) || msg.equals("")) return null;
		if (cx == null)
		{
//			cx = Basic.getContextManager().getContext();
			cx = MainActivity.getContextManager().getContext(ContextManager.ACTIVITY_APP);
		}
		Toast toast = Toast.makeText(cx, msg, Toast.LENGTH_SHORT);
		// -humpty 0531 position is decided by android (Api 30+)
//		toast.setGravity(Gravity.TOP|Gravity.CENTER, 0, 50);			// default: short, high toast
		toast.show();
		return toast;
	}//_toaster
//-----------------------------------------
	public static class Encryption {
		public static final boolean ENABLE_DECRYPTION = true;
		public static final boolean NO_DECRYPTION = false;

		private final static byte[] SALT = {							// 8-byte Salt
			(byte)0xA9, (byte)0x9B, (byte)0xC8, (byte)0x32,
			(byte)0x56, (byte)0x35, (byte)0xE3, (byte)0x03
		};
		private final static int ITERATION_COUNT = 19;

		private Cipher mCipher = null;
		public Cipher cipher() { return mCipher; }

		public Encryption(int mode, String PW) throws Exception {
			try {
				// Create the key
				KeySpec keySpec = new PBEKeySpec(PW.toCharArray(), SALT, ITERATION_COUNT);
				SecretKey key = SecretKeyFactory.getInstance(
						"PBEWithMD5AndDES").generateSecret(keySpec);
				mCipher = Cipher.getInstance(key.getAlgorithm());

				// Prepare the parameter to the ciphers
				AlgorithmParameterSpec paramSpec = new PBEParameterSpec(SALT, ITERATION_COUNT);

				// Create the ciphers
				mCipher.init(mode, key, paramSpec);
			}
			catch (Exception e) {
				throw e;
			}
		}
	} // class Encryption
//-----------------------------------------
											// find index with binary search
	public static int bSearch (String[] haystack, String needle)
	{										// >=0 = found index
        int low = 0;						// -ve = not found
		int high = haystack.length - 1;
		while (high >= low)
		{								// overflow resilient
			int mid = low + ((high-low) >>> 1); // (low+high) / 2;
			int cmp = haystack[mid].compareTo(needle);
			if (cmp ==0)	return mid;	// found is always +ve or 0
			if (cmp > 0)	high = mid - 1;
			else			low = mid + 1;
		}
//		return -(low+1);	// coded (-1*insert_point - 1) always -ve
		return -1;			// not found
	}//_bSearch
//-----------------------------------------
	public static int deletePath (File path, boolean recurse)	// for FILE.DELETE
								// delete a file or dir with optional recursion
								// without recursion, dir must be empty
								// return 	1  => path error
								//			2  => could not delete
								//			98 => security (can't happen)
								//			99 => unknown
	{
		if (!path.exists()) return 1;					// no such file or path
	  
		int rc = 99;									// assume failed
		if (path.isDirectory() && recurse)
		{
			for (File f : path.listFiles())
			{
				rc = deletePath(f, true);
				if (rc != 0) return rc;
			}
		}//_is dir
		// is file or dir
		try	{ if (!path.delete()) return 2; }		// could not delete
		catch(SecurityException e) { return 98; }	// should not happen
		return 0;							// success
	}//_deletePath
//-----------------------------------------
	public static String getWordAt( String s, int pos )
	{								// get word inside space
		int len = s.length();
		int beg = pos;
		int end = pos;

		if	(	len < 1				// empty string
			||	pos < 0				// invalid range
			||	pos >= len
			||	s.charAt(pos)==' '	// or points to a blank
			) return "";			// no word here
			while ( --beg >= 0 && s.charAt(beg)!=' ' );	// find begining
		while ( ++end < len && s.charAt(end)!=' ' );	// find end
		return (s.substring (beg+1, end));	// inclusive, exclusive
	}//_getWordAt
//-----------------------------------------
										// load a bitmap. null => failed
	public static Bitmap loadBitmap (String fileName, float scale, boolean smooth)
	{
		Bitmap bitmap = null;
		BufferedInputStream bis = null;					// establish an input stream
		try { bis = MainActivity.getBufferedInputStream(MainActivity.DATA_DIR, fileName); }
		catch (Exception e) { bis=null; }		// (errMsg = e.getMessage()

		if (bis == null) { Run.mErrorMsg="Could not open image> "+fileName;return null; }
		try
		{
//			bitmap = BitmapFactory.decodeStream(bis);	// create bitmap from the input stream
			BitmapFactory.Options opts = new BitmapFactory.Options();
			opts.inMutable = true;				// -humpty 0527 - always mutable
			bitmap = BitmapFactory.decodeStream(bis,null,opts);	// create bitmap from the input stream
			if (bitmap == null) {Run.mErrorMsg="Could not decode> "+fileName;return null;}

			if (scale != 1.0f)
			{								// scale it
				Bitmap oldbmp = bitmap;
				int w =(int) ((float)bitmap.getWidth() * scale);
				int h =(int) ((float)bitmap.getHeight() * scale);
				bitmap = Bitmap.createScaledBitmap(bitmap, w,h, smooth);
				if (oldbmp!=bitmap) oldbmp.recycle();	// sanity check
			}// else return the same bitmap
		}
		catch (OutOfMemoryError oom) { Run.mErrorMsg="Out of memory";return null; }
		finally
		{
			try { bis.close(); }
			catch (IOException e) { Run.mErrorMsg="Could not close file> "+fileName;return null; }
		}
		return bitmap;
	}//_loadBitmap
//-----------------------------------------
										// fitBitmap. null => failed
	public static Bitmap fitBitmap		// flag 0=>fill 1=>W 2=>H 3=>S 4=L
				(Bitmap bitmap, int sW, int sH, int flag, boolean smooth)
	{									// bitmap is recycled
		int pW = bitmap.getWidth();
		int pH = bitmap.getHeight();
		float scaleW = 1;
		float scaleH = 1;

		if (flag==3) flag = sW<sH?1:2;	// fit to shortest
		if (flag==4) flag = sW>sH?1:2;	// fit to longest

		scaleW = (float)sW/pW;
		scaleH = (float)sH/pH;

		int newW = sW;					// try to scale to Width
		int newH = (int) (pH * scaleW);

		if (flag!=1)				// not scale to width
		{
			if	(	(flag==2)					// if scale to height
				 ||	((newH < sH) && (flag==0))	// or height is short to fill
				)
			{
				newH = sH;					// scale to Height
				newW = (int) (pW * scaleH);
			}//_scale to height
		}//_not scale to width
										// scale it
		try {	Bitmap oldbmp = bitmap;
				bitmap = Bitmap.createScaledBitmap(bitmap, newW,newH, smooth);
				if (bitmap != oldbmp) oldbmp.recycle();
			}
		catch (OutOfMemoryError oom) {Run.mErrorMsg = oom.getMessage(); bitmap=null;}
		if (bitmap==null) return null;

		if (newW == sW && newH == sH) return bitmap;	// same size
		if (newW >= sW && newH >= sH)	// if bigger then crop the result x,y,w,h
		{
			try {	Bitmap oldbmp = bitmap;
					bitmap = Bitmap.createBitmap(bitmap, 0, 0, sW, sH);
					if (bitmap != oldbmp) oldbmp.recycle();
				}
			catch (OutOfMemoryError oom) {Run.mErrorMsg = oom.getMessage(); bitmap=null;}
		}
		else bitmap = pasteBitmap (bitmap, sW,sH);
		return bitmap;
	}//_fitBitmap
//-----------------------------------------
										// pasteBitmap. null => failed
	public static Bitmap pasteBitmap (Bitmap bitmap, int sW, int sH)
	{									// bitmap is recycled
		Bitmap destBmp = null;
		Canvas destCanvas;
		Rect src, dest;
		try
		{
			destBmp = Bitmap.createBitmap(sW, sH, bitmap.getConfig());
			destCanvas = new Canvas(destBmp); 

			src = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
			dest = new Rect(src); 
			dest.offset(0, 0);
			destCanvas.drawBitmap(bitmap, src, dest, null); 
		}
		catch (OutOfMemoryError oom) {Run.mErrorMsg = oom.getMessage();destBmp=null;}

		bitmap.recycle();
		return destBmp;
//		return bitmap;
	}//_pasteBitmap
//-----------------------------------------
											// wait for orientation
	public static void waitForOrientation (View v, int mode)
	{											// mode	-1..3
		if (v == null) return;
		int current = 1;
		int tries; int w=0; int h=0;

		if (mode < 0)							// sensor can't be matched
		{
			Run.waitForConfig = true;
			for (tries=0; tries<5; tries++)		// wait for config changed
			{
				try { Thread.sleep(100); } catch(InterruptedException e) {}
				if (!Run.waitForConfig) break;
			}
			Run.waitForConfig = false;
		}
		else
		{
			mode &= 1;
			for (tries=0; tries<5; tries++)		// give some time for update
			{
				try { Thread.sleep(100); } catch(InterruptedException e) {}	
				w = v.getWidth(); h = v.getHeight();
				current = (w > h)?0:1;
				if (current == mode) break;
			}//_for
		}//_else
	}//_waitForOrientation
//-----------------------------------------
	public static boolean onOrientChange (View v, Configuration conf, boolean ignore)
	{
		int newOrient = (conf.orientation == Configuration.ORIENTATION_LANDSCAPE)?0:1;
		int curOrient = (v.getWidth() > v.getHeight())?0:1;
		if (curOrient != newOrient)
		{
			if (!ignore)
			{
				Run.mInterpreter.triggerInterrupt(Run.Interrupt.ORIENTATION_BIT);
				Run.waitForConfig = false;
			}
			return false;
		}
		return ignore;
	}//_onOrientChange
//-----------------------------------------
								// -humpty orientation based on last config
	public static int getFixedOrient ()				// return	0=>landscape
	{												// 			1=>portrait
		Activity act = (Activity) MainActivity.mContextMgr.getContext();
		int ori = act.getResources().getConfiguration().orientation;
		return (ori == Configuration.ORIENTATION_LANDSCAPE)?0:1;
	}//_getFixedOrient
//-----------------------------------------
	public static void installOnBackPressed(Context context) {
		if (Build.VERSION.SDK_INT < 33) return;

		final Context cx = context;
		OnBackPressedCallback cb = new OnBackPressedCallback() {
			@Override
			public void handleOnBackPressed() {
				((Activity) cx).onBackPressed();
			}
		};
		OnBackPressedDispatcher.addCallback(cx, cb);
	}//_OnBackPressedCallback
}//_Interpreter
