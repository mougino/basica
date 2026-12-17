/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import static com.mougino.basica.Run.EventHolder.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

import org.apache.http.util.EncodingUtils;
import com.commonsware.cwac.document.DocumentFileCompat;

import android.app.Activity;
import android.app.Dialog;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.ParcelFileDescriptor;

import android.net.Uri;
import android.speech.RecognizerIntent;
import android.util.Log;

import android.view.View;
import android.view.ViewGroup;
import android.view.Menu;
import android.view.MenuItem;

import android.webkit.MimeTypeMap;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class Web extends Activity {
	private static final String LOGTAG = "Web";

	public static final String EXTRA_SHOW_DECORS = "decors";
	public static final String EXTRA_ORIENTATION = "orientation";
	public static final String EXTRA_WINDOWBG_COLOR = "window_bg";

	public static Context mContext = null;
	public static TheWebView aWebView = null;
	public static volatile boolean pageReady = false;	// basica
	private static WebView engine;

	private boolean showStatusBar = true;
	private boolean showNavBar = true;
	private boolean darkStaText = false;		// dark text for status bar
	private boolean darkNavText = false;		// dark text for nav bar
	private	boolean showActionBar =	false;
	private boolean immersive = false;
	private boolean webZoomCtrl = false;		// zoom control widget
	private View.OnSystemUiVisibilityChangeListener sysBarListener1 = null;
	private boolean restoringBars = false;
	public static boolean ignoreConfig = false;
	public static int web_ORIENT = -1;		// -1=sensors 0=L 1=P 2=RL 3=RP

	public static Integer WindowBGColor = null;		// window background color
	public static String  TitleText = "Html";		// title (actionbar) text
	public static Integer TitleTextColor = null;	// title text color
	public static Integer TitleBackColor = null;	// title bg color
	public static String  TitleFont = null;			// title font
	public static Integer TitleAlign = null;		// title alignment
	public static String  TitleSubText = null;		// subtitle text
	public static Integer TitleSubColor = null;		// subtitle text color
	public static String  TitleSubFont = null;		// subtitle font

	public static Handler mHandler = null;			// Web post handler

	public static void defaultVars ()	// default vars for a new run
	{
		TitleText = "Html";
		TitleTextColor = null;	TitleBackColor = null;
		TitleFont = null;		TitleAlign = null;
		TitleSubText = null;	TitleSubColor = null;
		TitleSubFont = null;
	}//_defaultVars

	public static void setTitle(String title) {TitleText=title; setStyling();}

	public static void setStyling()	// -humpty 0415 change activity styling
	{
		if (mHandler==null || Web.mContext==null) return;	// sanity check
		mHandler.post( new Runnable() { @Override public void run()
		{
			Astyle.SetStyling (Web.mContext,
				TitleText, TitleTextColor, TitleBackColor,
				TitleFont, TitleAlign,
				TitleSubText, TitleSubColor, TitleSubFont,
				WindowBGColor
			);
		}});
	}//_setStyling

	private void restoreBars()			// restore bars after a swipe
	{
		if (restoringBars)  return;		// don't overlap
		restoringBars = true;

		Handler handler = new Handler();
		Runnable r = new Runnable()
		{
			@Override
		    public void run()
			{
				Astyle.setStatusBar(Web.this, showStatusBar);	// restore statusbar to default state
				Astyle.setNavBar (Web.this, showNavBar);		// restore navbar to default state
				restoringBars = false;	// done
			}
		};
		handler.postDelayed(r, 3000);
	}//_restoreBars()

	private void install_BarListener()				// listen for bar changes
	{
		if (Build.VERSION.SDK_INT > 29) return;		// only for < Android 11
		if (sysBarListener1 != null) return;		// don't install twice

		final View decor = getWindow().getDecorView();
		sysBarListener1 = new View.OnSystemUiVisibilityChangeListener()
		{
			@Override
			public void onSystemUiVisibilityChange(int visibility)
			{
				boolean SysBarInCall =
				(!showStatusBar && ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN)==0))
				||
				(!showNavBar && ((visibility & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)==0))
				;
				if (SysBarInCall) restoreBars();
			}
		};//_sysBarListener1
		decor.setOnSystemUiVisibilityChangeListener(sysBarListener1);
	}//_install_BarListener

	private void setSystemBars ()		// set system bars to current states
	{
		Astyle.fixSysBars		(this, immersive);
		Astyle.setStatusBar		(this, showStatusBar);
		Astyle.setNavBar		(this, showNavBar);
		Astyle.setDarkStaText	(this, darkStaText);
		Astyle.setDarkNavText	(this, darkNavText);
		Astyle.setActionBar		(this);
	}//_setSystemBars

	public void openMenu()						// open menu
	{
		if (!showActionBar) return;			// do nothing if no actionbar
		Runnable r = new Runnable()
		{
			@Override
		    public void run()
			{
				openOptionsMenu ();
			}
		};
		mHandler.post(r);
	}//_openMenu

	// ************************* Class startup Method ****************************

	@Override
	protected void onCreate(Bundle savedInstanceState) {
//		Log.d(LOGTAG, "onCreate");
		super.onCreate(savedInstanceState);
		ContextManager cm = MainActivity.getContextManager();
		if (cm == null) {Log.e(LOGTAG, "Web.onCreate: Lost context."); finish(); return;}
		cm.registerContext(ContextManager.ACTIVITY_WEB, this);
		cm.setCurrent(ContextManager.ACTIVITY_WEB);
		mContext = this;									// keep a copy
		Intent intent = getIntent();
		MainActivity.installOnBackPressed(this);

		int flags = intent.getIntExtra(EXTRA_SHOW_DECORS, 1);
		showStatusBar		= (flags & 1)==1;				// -humpty 0415
		showActionBar		= (flags & 2)==2;
		showNavBar			= (flags & 4)==0;				// navbar inverts
		darkStaText			= (flags & 8)==8;
		darkNavText			= (flags & 16)==16;
		immersive			= (flags & 32)==32;
		webZoomCtrl			= (flags & 64)==64;
		WindowBGColor		= intent.getIntExtra(EXTRA_WINDOWBG_COLOR, 0xFF000000);
		web_ORIENT			= intent.getIntExtra(EXTRA_ORIENTATION, -1);

		mHandler = new Handler();
		ignoreConfig = false;

		setOrientation(web_ORIENT);

		if (immersive) setTheme (R.style.Immersive_Theme);
		else if (!showStatusBar) setTheme (R.style.Full_Theme);

		setStyling();
		if (showActionBar)					// show actionbar if wanted
		{
			getActionBar().addOnMenuVisibilityListener(Run.menu_Listener());
			getActionBar().show();
		}
		else getActionBar().hide();

		setSystemBars();
		if (!showStatusBar || !showNavBar)
			install_BarListener();			// listen for bar changes if needed

		setContentView(R.layout.web);
		View topLayout = findViewById(R.id.top_layout);
		topLayout.setFitsSystemWindows(!immersive);
		View v = findViewById(R.id.web_engine);
		engine = (WebView)  v;

		WebSettings webSettings = engine.getSettings();
		webSettings.setJavaScriptEnabled(true);
		webSettings.setSupportZoom(true);
		webSettings.setBuiltInZoomControls(true);
		webSettings.setDisplayZoomControls(webZoomCtrl);	// -humpty 0557

		webSettings.setDatabaseEnabled(true);
		webSettings.setDomStorageEnabled(true);
		webSettings.setAllowFileAccess(true);
		webSettings.setAllowContentAccess(true);		// Refs #3: Allow content:// URIs for SAF media playback
		webSettings.setGeolocationEnabled(true);
		webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
		if (Build.VERSION.SDK_INT >= 21) {				// basica
			webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
		}
		webSettings.setMediaPlaybackRequiresUserGesture(false);

		engine.addJavascriptInterface(new JavaScriptInterface(), "Android");

		engine.setWebViewClient(new MyWebViewClient());

		aWebView = new TheWebView(this);

		engine.setWebChromeClient(new WebChromeClient() {
			@Override
			public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
				//Required functionality here
				return super.onJsAlert(view, url, message, result);
			}
			// The 2 following methods allow to play fullscreen HTML5 videos:
			Dialog d;
			@Override
			public void onShowCustomView (View v, final CustomViewCallback c) {
				d = new Dialog (MainActivity.getContextManager().getContext(), 
						android.R.style.Theme_Black_NoTitleBar_Fullscreen);
				v.setBackgroundColor(getResources().getColor(android.R.color.black));
				d.setContentView(v);
				d.setOnDismissListener(new DialogInterface.OnDismissListener() {
					@Override
					public void onDismiss (DialogInterface d) {
						c.onCustomViewHidden();
						onHideCustomView();
					}
				});
				d.show();
			}
			@Override
			public void onHideCustomView () {
				d.hide();
				super.onHideCustomView();
			}
		});
	}//_onCreate

	@Override
	public void onBackPressed() {
		if (Run.runDIALOG !=null) { Run.runDIALOG.cancel(); return; }
		if (Input.in_TGET) { Input.tGet_done(String.valueOf((char)0)); return; }

		if ((engine != null) && engine.canGoBack())
		{								// if can go back then do it
			addData("BAK", "1");		// tell user the back key was hit
		} else {
			addData("BAK", "0");		// tell user the back key was hit
			stopAndDestroyEngine(false);		// basica
			finish();					// done
		}
		if (Run.Notified==-1) Run.Notified = 1;
		Run.htmlOpening = false;
	}//_onBackPressed

	@Override
	public boolean onCreateOptionsMenu(Menu menu)
	{
		super.onCreateOptionsMenu(menu);
		if (!Settings.getConsoleMenu(this)) { return false; }

		if (Run.UserMenu != null) {
			Run.menu_copy(Run.UserMenu, menu);
			return true;
		}
		if (Run.UserMenuList != null && !Run.UserMenuList.isEmpty()) {
			synchronized (Run.UserMenuList) {
				for (Run.ConsoleMenuItem mi : Run.UserMenuList) {
					if (mi.id < Run.StopID) {
						MenuItem item = menu.add(0, mi.id, mi.order, mi.title);
						item.setEnabled(mi.enabled);
					}
				}
			}
			return menu.size() > 0;
		}
		return false;
	}

	@Override
	public boolean onPrepareOptionsMenu(Menu menu)
	{
		super.onPrepareOptionsMenu(menu);
		Run.ItemSelected = false;
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item)
	{
		if (Run.mMenu != null) {
			Run.mMenu.performIdentifierAction(item.getItemId(), 0);
		} else {
			Run.MenuLabel = item.getTitle().toString();
			Run.MenuIndex = item.getOrder();
			Run.mEventList.add(new Run.EventHolder(Run.EventHolder.MENU_TAP, 0, null));
		}
		Run.ItemSelected = true;
		return true;
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig)
	{
		super.onConfigurationChanged(newConfig);
		if (web_ORIENT > -1) return;
		Run.ignoreConfig = GR.ignoreConfig = true;
		ignoreConfig= MainActivity.onOrientChange (engine, newConfig, ignoreConfig);
	}//_onConfigurationChanged

	@Override
	protected void onResume() {
		ContextManager cm = MainActivity.getContextManager();
		if (cm == null) {Log.e(LOGTAG, "Web.onResume: Lost context."); finish(); return;}
		if (mContext != this) {
			Log.d(LOGTAG, "Web.onResume> Context changed from " + mContext + " to " + this);
			mContext = this;
			cm.registerContext(ContextManager.ACTIVITY_WEB, this);
		}
		cm.onResume(ContextManager.ACTIVITY_WEB);
		Run.mEventList.add(new Run.EventHolder(WEB_STATE, ON_RESUME, null));

		Run.htmlOpening = false;
		if (Run.runDIALOG == null && !Run.setDIALOG) Run.releaseLOCK();
		super.onResume();
	}//_onResume

	@Override
	protected void onPause() {
		ContextManager cm = MainActivity.getContextManager();
		if (cm == null) {Log.e(LOGTAG, "Web.onPause: Lost context."); finish(); return;}
		cm.onPause(ContextManager.ACTIVITY_WEB);
		Run.mEventList.add(new Run.EventHolder(WEB_STATE, ON_PAUSE, null));
		mContext = null;
		super.onPause();
	}//_onPause

	private void setOrientation(int mode)
	{
		setRequestedOrientation(Settings.getOrientCode(mode));
	}//_setOrientation

	//************************** Local method to put data into the Run read data link queue

	public void addData(String type, String data) {
		String theData = type + ":" + data;
		Run.mEventList.add(new Run.EventHolder(DATALINK_ADD, theData));
	}

	//*****************************************  WebView Client Interface *****************************

	private class MyWebViewClient extends WebViewClient implements DownloadListener{
		@Override
		public boolean shouldOverrideUrlLoading(WebView view, String url) {
			if (url != null && url.startsWith("file:///basica.saf/")) {
				return false; // Refs #3: Allow in-page navigation for virtual SAF pages
			}
			addData("LNK", url);
			view.setDownloadListener(this);
			return true;
		}

		// Fix #3: Hook HTMLMediaElement.src & rewrite <video>/<audio>/<source> to native content:// URIs synchronously
		// so Android's MediaPlayer loads once without black-screen SurfaceView flashes or shouldInterceptRequest() stalls.
		private void injectSafMediaHook(WebView view, String url) {
			if (Run.saf_base != null && url != null && url.startsWith("file:///basica.saf/")) {
				String js =
					"(function(){" +
					"  if(window.__basicaSafHooked) return;" +
					"  window.__basicaSafHooked=true;" +
					"  function toSaf(u){" +
					"    if(!u) return u;" +
					"    var a=document.createElement('a'); a.href=u;" +
					"    if(a.href && a.href.indexOf('file:///basica.saf/')===0){" +
					"      var r=Android.resolveSafUri(a.href.substring(18));" +
					"      if(r) return r;" +
					"    }" +
					"    return u;" +
					"  }" +
					"  var desc=Object.getOwnPropertyDescriptor(HTMLMediaElement.prototype,'src');" +
					"  if(desc && desc.set){" +
					"    Object.defineProperty(HTMLMediaElement.prototype,'src',{" +
					"      get:desc.get," +
					"      set:function(v){ desc.set.call(this,toSaf(v)); }" +
					"    });" +
					"  }" +
					"  var origSetAttr=Element.prototype.setAttribute;" +
					"  Element.prototype.setAttribute=function(n,v){" +
					"    if((this instanceof HTMLMediaElement || this.tagName==='SOURCE') && n && n.toLowerCase()==='src'){" +
					"      v=toSaf(v);" +
					"    }" +
					"    return origSetAttr.call(this,n,v);" +
					"  };" +
					"  function rewrite(root){" +
					"    var els=root.querySelectorAll('video,audio,source');" +
					"    for(var i=0;i<els.length;i++){" +
					"      var el=els[i],s=el.getAttribute('src');" +
					"      if(s){" +
					"        var r=toSaf(s);" +
					"        if(r!==s){" +
					"          origSetAttr.call(el,'src',r);" +
					"          if(el.tagName==='SOURCE' && el.parentElement) el.parentElement.load();" +
					"          else if(el instanceof HTMLMediaElement) el.load();" + // Refs: #13
					"        }" +
					"      }" +
					"    }" +
					"  }" +
					"  if(document.documentElement) rewrite(document);" +
					"  new MutationObserver(function(ms){" +
					"    for(var i=0;i<ms.length;i++){" +
					"      var m=ms[i];" +
					"      if(m.type==='attributes') rewrite(m.target.parentElement||document);" +
					"      for(var j=0;j<m.addedNodes.length;j++){" +
					"        if(m.addedNodes[j].nodeType===1) rewrite(m.addedNodes[j]);" +
					"      }" +
					"    }" +
					"  }).observe(document.documentElement||document,{childList:true,subtree:true,attributes:true,attributeFilter:['src']});" +
					"})();";
				view.evaluateJavascript(js, null);
			}
		}

		@Override
		public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
			super.onPageStarted(view, url, favicon);
			injectSafMediaHook(view, url); // Refs #3
		}

		@Override
		public void onPageFinished(WebView view, String url) {
			super.onPageFinished(view, url);
			injectSafMediaHook(view, url); // Refs #3
			pageReady = true;	// basica
		}

		// Fix #3: Serve files from Run.saf_base when SAF is active (with O(1) seekable Range support)
		@Override
		public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
			Uri uri = request.getUrl();
			if (uri != null && "file".equalsIgnoreCase(uri.getScheme())
					&& uri.getPath() != null && uri.getPath().startsWith("/basica.saf/")
					&& Run.saf_base != null) {
				String relPath = uri.getPath().substring("/basica.saf/".length());
				if (relPath != null) {
					while (relPath.startsWith("/")) relPath = relPath.substring(1);
					relPath = Uri.decode(relPath); // Refs #3: Preserve '+' in filenames
				}
				if (relPath != null && !relPath.isEmpty()) {
					String mime = getMimeType(relPath);
					try {
						// 1. Try the active SAF directory first (using ParcelFileDescriptor for instant O(1) seeking)
						DocumentFileCompat doc = SAFtools.FindFile(relPath);
						if (doc != null && doc.isFile()) {
							ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(doc.getUri(), "r");
							if (pfd != null) {
								long len = pfd.getStatSize();
								if (len <= 0) len = doc.length();
								return buildSeekableResponse(request, mime, pfd, len);
							}
						}
						// 2. Fall back to local /sdcard/Android/data/.../basica/data/ directory
						File localFile = new File(MainActivity.getDataPath(relPath));
						if (localFile.exists() && localFile.isFile()) {
							ParcelFileDescriptor pfd = ParcelFileDescriptor.open(localFile, ParcelFileDescriptor.MODE_READ_ONLY);
							return buildSeekableResponse(request, mime, pfd, localFile.length());
						}
						// 3. Fall back to bundled APK assets or res/raw resources
						InputStream assetStream = MainActivity.getBufferedInputStream(MainActivity.DATA_DIR, relPath);
						if (assetStream != null) {
							return new WebResourceResponse(mime, "UTF-8", assetStream);
						}
					} catch (Exception e) {
						Log.w(LOGTAG, "SAF WebView read error for " + relPath + ": " + e);
					}
					Log.w(LOGTAG, "SAF WebView file not found: " + relPath);
				}
				return new WebResourceResponse(
					"text/plain", "UTF-8", 404, "Not Found", null, new ByteArrayInputStream(new byte[0])
				);
			}
			return super.shouldInterceptRequest(view, request);
		}

		// Refs #3: Uncapped O(1) FileChannel seek + HTTP 206 Partial Content
		private WebResourceResponse buildSeekableResponse(WebResourceRequest request, String mime,
		                                                  final ParcelFileDescriptor pfd, long totalLen) throws Exception {
			Map<String, String> headers = new HashMap<String, String>();
			headers.put("Accept-Ranges", "bytes");

			String rangeHeader = null;
			if (request.getRequestHeaders() != null) {
				rangeHeader = request.getRequestHeaders().get("Range");
				if (rangeHeader == null) rangeHeader = request.getRequestHeaders().get("range");
			}

			long start = 0;
			long end = (totalLen > 0) ? (totalLen - 1) : -1;
			boolean isRange = (rangeHeader != null && rangeHeader.startsWith("bytes=") && totalLen > 0);

			if (isRange) {
				String[] parts = rangeHeader.substring(6).split("-", 2);
				start = parts[0].isEmpty() ? 0 : Long.parseLong(parts[0]);
				if (parts.length > 1 && !parts[1].isEmpty()) {
					end = Long.parseLong(parts[1]);
				} else {
					end = totalLen - 1;
				}
				if (end >= totalLen) end = totalLen - 1;
				if (start > end || start >= totalLen) {
					pfd.close();
					headers.put("Content-Range", "bytes */" + totalLen);
					return new WebResourceResponse(mime, "UTF-8", 416, "Requested Range Not Satisfiable", headers, new ByteArrayInputStream(new byte[0]));
				}
			}

			final FileInputStream rawFis = new FileInputStream(pfd.getFileDescriptor());
			if (start > 0) {
				rawFis.getChannel().position(start); // Instant O(1) kernel lseek
			}

			final long bytesToRead = (totalLen > 0) ? (end - start + 1) : -1;
			InputStream stream = new InputStream() {
				long remaining = bytesToRead;
				boolean closed = false;

				private void closeResources() {
					if (!closed) {
						closed = true;
						try { rawFis.close(); } catch (Exception ignored) {}
						try { pfd.close(); } catch (Exception ignored) {}
					}
				}

				@Override
				public int read() throws java.io.IOException {
					if (remaining == 0) {
						closeResources();
						return -1;
					}
					int b = rawFis.read();
					if (b == -1) {
						closeResources();
					} else if (remaining > 0) {
						remaining--;
						if (remaining == 0) closeResources();
					}
					return b;
				}

				@Override
				public int read(byte[] b, int off, int len) throws java.io.IOException {
					if (remaining == 0) {
						closeResources();
						return -1;
					}
					int toRead = (remaining > 0) ? (int) Math.min(len, remaining) : len;
					int n = rawFis.read(b, off, toRead);
					if (n <= 0) {
						closeResources();
					} else if (remaining > 0) {
						remaining -= n;
						if (remaining == 0) closeResources();
					}
					return n;
				}

				@Override
				public void close() throws java.io.IOException {
					closeResources();
				}
			};

			if (isRange) {
				headers.put("Content-Range", "bytes " + start + "-" + end + "/" + totalLen);
				headers.put("Content-Length", String.valueOf(bytesToRead));
				return new WebResourceResponse(mime, "UTF-8", 206, "Partial Content", headers, stream);
			}

			if (totalLen > 0) {
				headers.put("Content-Length", String.valueOf(totalLen));
			}
			return new WebResourceResponse(mime, "UTF-8", 200, "OK", headers, stream);
		}

		public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
			if (failingUrl.contains("#")) { // Workaround to load a file if there is a hash appended to the file path
				Log.d("LOG", "failing url:" + failingUrl);
				String[] temp;
				temp = failingUrl.split("#");
				view.loadUrl(temp[0]); // load page without internal link

				try {
					Thread.sleep(400);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}

				view.loadUrl(failingUrl); // try again
			} else {
				int index = failingUrl.indexOf("FORM?");
				if (index == -1) { addData("ERR", errorCode + " " + description + failingUrl); }
			}
		}

		public void onLoadResource (WebView view, String url){
			int index = url.indexOf("FORM?");
			if (index != -1){
				String d = "&"+ URLDecoder.decode(url.substring(index+5));
				addData("FOR", d );
//				finish();
			}
		}

		public void onDownloadStart (String url, String agent, String disposition,
										String mimetype, long size) {
			addData("DNL", url);
		}

		private String getMimeType(String path) {
			String ext = "";
			int dot = path.lastIndexOf('.');
			if (dot >= 0 && dot < path.length() - 1) {
				ext = path.substring(dot + 1).toLowerCase(Locale.US);
			}
			switch (ext) {
				case "html":
				case "htm":  return "text/html";
				case "css":  return "text/css";
				case "js":
				case "mjs":  return "application/javascript";
				case "json": return "application/json";
				case "svg":  return "image/svg+xml";
				case "png":  return "image/png";
				case "jpg":
				case "jpeg": return "image/jpeg";
				case "gif":  return "image/gif";
				case "webp": return "image/webp";
				case "mp3":  return "audio/mpeg";
				case "wav":  return "audio/wav";
				case "ogg":  return "audio/ogg";
				case "mp4":  return "video/mp4";
				case "webm": return "video/webm";
				case "woff": return "font/woff";
				case "woff2":return "font/woff2";
				case "ttf":  return "font/ttf";
				default:
					String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
					return (mime != null) ? mime : "application/octet-stream";
			}
		}
	}

	@Override
	protected void onStop() {
		super.onStop();
	}

	@Override
	public void finish() {
		// Tell the ContextManager we're done, if it doesn't already know.
		ContextManager cm = MainActivity.getContextManager();
		if (cm != null) cm.unregisterContext(ContextManager.ACTIVITY_WEB, this);
		super.finish();
	}

	private void stopAndDestroyEngine(final boolean destroyView) {
		if (engine == null) return;
		Runnable r = new Runnable() {
			@Override
			public void run() {
				WebView wv = engine;
				if (wv == null) return;
				aWebView = null;
				pageReady = false;
				try {
					wv.evaluateJavascript(
						"document.querySelectorAll('audio,video').forEach(function(m){m.pause();m.removeAttribute('src');m.load();});",
						null
					);
				} catch (Exception ignored) {}
				try {
					wv.stopLoading();
					wv.onPause();
					wv.loadUrl("about:blank");
					if (destroyView) {
						engine = null;
						ViewGroup parent = (ViewGroup) wv.getParent();
						if (parent != null) parent.removeView(wv);
						wv.destroy();
					}
				} catch (Exception ignored) {}
			}
		};
		if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
			r.run();
		} else {
			runOnUiThread(r);
		}
	}

	@Override
	protected void onDestroy() {
		stopAndDestroyEngine(true);		// basica
		super.onDestroy();
	}

	// **************************  Methods called from Run.java ****************************

	public class TheWebView {

		public TheWebView(Context context) {
		}

		public void setOrientation(int orientation) {
			Web.this.setOrientation(orientation);
		}

		public void webLoadUrl(String URL) {
			if (engine != null)engine.loadUrl(URL);
		}

		public void webEvalJs(final String js) {
			if (engine == null) return;
			if (Build.VERSION.SDK_INT >= 19) {
				engine.evaluateJavascript(js, null);
			} else {
				engine.loadUrl("javascript:" + js);
			}
		}

		public void webLoadString(String baseURL, String data) {
			if (engine == null) return;
			engine.loadDataWithBaseURL(baseURL, data, "text/html", "UTF-8", baseURL + "*");
		}

		public void webClose() {
			stopAndDestroyEngine(false);		// basica
			finish();
		}

		public void goBack() {
			if ((engine != null) && engine.canGoBack()) { engine.goBack(); }
		}

		public void goForward(){
			if ((engine != null) && engine.canGoForward()) { engine.goForward(); }
		}

		public void clearCache() {
			if (engine != null) { engine.clearCache(true); }
		}

		public void clearHistory() {
			if (engine != null) { engine.clearHistory(); }
		}

		public void webPost(String URL, String htmlPostString) {
			if (engine != null)
				engine.postUrl(URL, EncodingUtils.getBytes(htmlPostString, "BASE64"));
		}
	}

	//******************************** Intercept dataLink calls ***********************

	public class JavaScriptInterface {

		@JavascriptInterface
		public void dataLink(String data) {
			if (data.equals("STT")) {
				Intent intent = Run.buildVoiceRecognitionIntent();
				Run.sttDone = false;
				startActivityForResult(intent, Run.VOICE_RECOGNITION_REQUEST_CODE);
				while (!Run.sttDone) Thread.yield();
			}
			addData("DAT", data);
		}

		// Fix #3: JS can ask Java for the real content:// URI of any relative media path
		// Fix #3, Refs: #13: JS can ask Java for the real content:// or local file:// URI of any relative media path
		@JavascriptInterface
		public String resolveSafUri(String relPath) {
			if (Run.saf_base == null || relPath == null) return "";
			try {
				while (relPath.startsWith("/")) relPath = relPath.substring(1);
				relPath = Uri.decode(relPath); // Refs #3: Preserve '+' in filenames
				// 1. Check active SAF directory first
				DocumentFileCompat doc = SAFtools.FindFile(relPath);
				if (doc != null && doc.isFile()) {
					return doc.getUri().toString();
				}
				// 2. Refs: #13: Fall back to local internal basica/data/ directory
				File localFile = new File(MainActivity.getDataPath(relPath));
				if (localFile.exists() && localFile.isFile()) {
					return Uri.fromFile(localFile).toString();
				}
			} catch (Exception e) {
				Log.w(LOGTAG, "resolveSafUri error: " + e);
			}
			return "";
		}
	}

	public void onActivityResult(int requestCode, int resultCode, Intent data)
	{
		switch (requestCode)
		{
			case Run.REQUEST_CONNECT_DEVICE_SECURE:
				// When DeviceListActivity returns with a device to connect
				Run.connect_BTresult (resultCode, data, true);
				break;
			case Run.REQUEST_CONNECT_DEVICE_INSECURE:
				// When DeviceListActivity returns with a device to connect
				Run.connect_BTresult (resultCode, data, false);
				break;
			case Run.REQUEST_ENABLE_BT:
				// When the request to enable Bluetooth returns
				if (resultCode == Activity.RESULT_OK) {
					// Bluetooth is now enabled, so set up a chat session
					Run.bt_enabled = 1;
				} else {
					Run.bt_enabled = -1;
				}
				break;
			case Run.VOICE_RECOGNITION_REQUEST_CODE:
				if (resultCode == RESULT_OK) {
					Run.sttResults = new ArrayList<String>();
					Run.sttResults = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
				}
				Run.sttDone = true;
		}//_switch
	}//_onActivityResult
}//-Web
