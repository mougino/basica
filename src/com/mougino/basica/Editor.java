/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Layout;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Scroller;
import android.widget.TextView;
import android.widget.Toast;

public class Editor extends Activity {
	private static final String LOGTAG = "Editor";

	// Things to save and restore if the system kills us.
	private static final String STATE_PROGRAM_PATH = "programPath";
	private static final String STATE_PROGRAM_FILE_NAME = "programFileName";
	private static final String STATE_INITIAL_SIZE = "initialSize";
	private static final String STATE_SAVED = "isSaved";
	private static final String STATE_ERROR_DISPLACEMENT = "errorDisplacement";
	private static final String STATE_MTEXT_DATA = "theText";
	public static final String EXTRA_RESTART = "com.mougino.basica.doRestart";
	public static final String EXTRA_LOADPATH = "com.mougino.basica.initLoadPath";

	// Since Android 4.2, "external storage" may be emulated and the path may included the user id.
	// There is another path that uses "legacy" instead of the user id.
	// E.g., getExternalStorageDirectory() may return /storage/emulated/0",
	// but then the "/sdcard link would resolve to "/storage/emulated/legacy".
	// The default basePath and filePath come from getExternalStorageDirectory().
						// -humpty : NOT anymore, they come from getExternalFilesDir
	// For comparisons with other canonical paths we need the "legacy" version.
	// mAltHomePath and mAltBasePath, if non-null, use the "legacy" paths.

	private static String mBasePathAndSep;				// canonical base path (WITH trailing separator)
	private static String mAltBasePathAndSep;			// if non-null, this is mBasePath with "legacy"
	private static String mHomePath;					// canonical base path + app path (NO trailing separator)
	private static String mAltHomePath;					// if non-null, this is mHomePath with "legacy"
	public static String ProgramPath;					// canonical path to ProgramFileName used by LOAD/SAVE
	public static String ProgramFileName;				// set when program loaded or saved
	public static final String SEPARATOR = "" + File.separatorChar; // '/' in a String
	public static final String DIR_MARK = "(d)";		// marker that indicates a file name refers to a directory
	public static final String GO_UP = "..";			// "file name" that means move up the directory tree (toward root)
	private static final int MENU_CODE_SUBMENU  = -100;
	private static final int MENU_INSERT_APP    = -101;
	private static final int MENU_RES_PICKER    = -102;
	private static final int MENU_COMPILE       = -103;

	private static final int LOAD_FILE_INTENT   = 1;
	private static final int HELP_INTENT        = 2;	// Command list to insert selected command into editor
	private static final int RES_PICKER_INTENT  = 3;

	public static LinedEditText mText;					// The Editors display text buffers
	public static String DisplayText;
	public static int SyntaxErrorDisplacement = -1;
	private AutoComplete mAutoComplete;

	private MinimapView mMinimap;
	void notifyEditorScrolled() {
		if (mMinimap != null) {
			mMinimap.notifyEditorScrolled();
		}
	}

	public static int selectionStart;
	public static int selectionEnd;
	public static int InitialProgramSize;				// Used to determine if program has changed
	public static boolean Saved = true;
	private boolean mIsDarkTheme = false;

	private TextView mTvTitle;
	private TextView mTvSubtitle;
	private LinearLayout mPinnedActions;
	private TextView mBtnMore;
	private enum Action { NONE, CLEAR, LOAD, RUN, LOAD_RUN, EXIT }

	private Bundle mSavedInstanceState = null;			// carry saved state across callbacks

	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int subColor     = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		findViewById(R.id.editorRoot).setBackgroundColor(barBg);
		findViewById(R.id.editorHeader).setBackgroundColor(barBg);
		findViewById(R.id.editorDivider).setBackgroundColor(dividerColor);

		mTvTitle.setTextColor(titleColor);
		mTvSubtitle.setTextColor(subColor);
		mBtnMore.setTextColor(titleColor);

		rebuildActionButtons(titleColor, subColor);
	}

	private void rebuildActionButtons(int textColor, int accentColor) {
		if (mPinnedActions == null) return;
		mPinnedActions.removeAllViews();

		PopupMenu temp = new PopupMenu(this, mBtnMore);
		Menu menu = temp.getMenu();
		temp.getMenuInflater().inflate(R.menu.editor, menu);
		menu.removeItem(R.id.ftpserver);

		Resources res = getResources();
		int padH = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, res.getDisplayMetrics());
		TypedValue outValue = new TypedValue();
		getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);

		for (int i = 0; i < menu.size(); i++) {
			MenuItem mi = menu.getItem(i);
			final int itemId = mi.getItemId();
			if (!isPinnedMenuItem(itemId)) continue;

			TextView tv = new TextView(this);
			tv.setText(mi.getTitle().toString().toUpperCase(java.util.Locale.US));
			tv.setTextColor(itemId == R.id.run ? accentColor : textColor);
			tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
			tv.setTypeface(Typeface.DEFAULT_BOLD);
			tv.setPadding(padH, 0, padH, 0);
			tv.setGravity(Gravity.CENTER);
			tv.setBackgroundResource(outValue.resourceId);
			tv.setLayoutParams(new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

			tv.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					handleMenuCommand(itemId);
				}
			});
			mPinnedActions.addView(tv);
		}
	}

	private int getMenuIconRes(int itemId) {
		switch (itemId) {
			case MENU_CODE_SUBMENU: return R.drawable.ic_menu_code;
			case MENU_INSERT_APP:   return R.drawable.ic_menu_app;
			case MENU_RES_PICKER:   return R.drawable.ic_menu_res;
			case MENU_COMPILE:      return R.drawable.ic_menu_compile;
			case R.id.run:
			case R.id.load_run:
			case R.id.save_run: return R.drawable.ic_menu_run;
			case R.id.load:     return R.drawable.ic_menu_load;
			case R.id.save:     return R.drawable.ic_menu_save;
			case R.id.clear:    return R.drawable.ic_menu_new;
			case R.id.search:   return R.drawable.ic_menu_search;
			case R.id.format:   return R.drawable.ic_menu_format;
			case R.id.fileman:  return R.drawable.ic_folder;
			case R.id.settings: return R.drawable.ic_menu_settings;
			case R.id.help:     return R.drawable.ic_menu_help;
			case R.id.about:    return R.drawable.ic_menu_about;
			case R.id.exit:     return R.drawable.ic_menu_exit;
			default:            return R.drawable.ic_menu_new;
		}
	}

	private void showOverflowMenu(View anchor) {
		InputMethodManager imm = (InputMethodManager)
			getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (imm != null && mText != null) {
			imm.hideSoftInputFromWindow(mText.getWindowToken(), 0);
		}

		PopupMenu temp = new PopupMenu(this, anchor);
		Menu menu = temp.getMenu();
		temp.getMenuInflater().inflate(R.menu.editor, menu);
		menu.removeItem(R.id.ftpserver);

		final ArrayList<Integer> ids = new ArrayList<Integer>();
		final ArrayList<String> titles = new ArrayList<String>();
		boolean addedCodeMenu = false;

		for (int i = 0; i < menu.size(); i++) {
			MenuItem mi = menu.getItem(i);
			int id = mi.getItemId();
			if (id == R.id.format || id == R.id.help) {
				if (!addedCodeMenu) {
					ids.add(MENU_CODE_SUBMENU);
					titles.add("Code  ▸");
					addedCodeMenu = true;
				}
				continue;
			}
			if (!isPinnedMenuItem(id)) {
				ids.add(id);
				titles.add(mi.getTitle().toString());
			}
		}

		final boolean dark = Settings.isDarkMode(this);
		final int bgColor   = dark ? 0xFF1E242D : 0xFFFFFFFF;
		final int borderCol = dark ? 0xFF334155 : 0xFFCBD5E1;
		final int textColor = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		final int iconTint  = dark ? 0xFF38BDF8 : 0xFF0E8A9E;

		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
		bg.setColor(bgColor);
		bg.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()));
		bg.setStroke((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()), borderCol);

		final android.widget.ListPopupWindow popup = new android.widget.ListPopupWindow(this);
		popup.setAnchorView(anchor);
		popup.setModal(true);
		popup.setBackgroundDrawable(bg);
		popup.setWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 200, getResources().getDisplayMetrics()));

		// Clamp height to 75% of screen so it never clips at the bottom!
		int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.75f);
		int itemH = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 44, getResources().getDisplayMetrics());
		popup.setHeight(Math.min(maxH, itemH * ids.size() + 8));

		popup.setAdapter(new android.widget.BaseAdapter() {
			@Override public int getCount() { return ids.size(); }
			@Override public Object getItem(int pos) { return titles.get(pos); }
			@Override public long getItemId(int pos) { return ids.get(pos); }

			@Override
			public View getView(int pos, View convertView, ViewGroup parent) {
				if (convertView == null) {
					convertView = getLayoutInflater().inflate(R.layout.editor_menu_item, parent, false);
				}
				android.widget.ImageView iv = (android.widget.ImageView) convertView.findViewById(R.id.ivMenuIcon);
				TextView tv = (TextView) convertView.findViewById(R.id.tvMenuTitle);

				int id = ids.get(pos);
				iv.setImageResource(getMenuIconRes(id));
				if (id != R.id.fileman) {
					iv.setColorFilter(iconTint);
				} else {
					iv.clearColorFilter();
				}
				tv.setText(titles.get(pos));
				tv.setTextColor(textColor);
				return convertView;
			}
		});

		popup.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(android.widget.AdapterView<?> parent, View view, int pos, long id) {
				int clickedId = ids.get(pos);
				if (clickedId == MENU_CODE_SUBMENU) {
					showCodeSubMenu(popup, view); // keep main menu open underneath!
				} else {
					popup.dismiss();
					handleMenuCommand(clickedId);
				}
			}
		});
		popup.show();
	}

	private void showCodeSubMenu(final android.widget.ListPopupWindow parentPopup, View rowAnchor) {
		final int[] subIds = {
			R.id.format,
			R.id.help,
			MENU_INSERT_APP,
			MENU_RES_PICKER,
			MENU_COMPILE
		};
		final String[] subTitles = {
			getString(R.string.format_name),
			getString(R.string.help_name),
			getString(R.string.insertapp_name),
			getString(R.string.respicker_name),
			getString(R.string.compile_name)
		};

		final boolean dark = Settings.isDarkMode(this);
		final int bgColor       = dark ? 0xFF252D38 : 0xFFFFFFFF;
		final int borderCol     = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		final int textColor     = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		final int disabledColor = dark ? 0xFF64748B : 0xFF94A3B8;
		final int iconTint      = dark ? 0xFF38BDF8 : 0xFF0E8A9E;

		float density = getResources().getDisplayMetrics().density;
		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
		bg.setColor(bgColor);
		bg.setCornerRadius(8 * density);
		bg.setStroke((int) (1 * density), borderCol);

		final android.widget.ListPopupWindow subPopup = new android.widget.ListPopupWindow(this);
		subPopup.setAnchorView(rowAnchor);
		subPopup.setModal(true);
		subPopup.setBackgroundDrawable(bg);
		subPopup.setWidth((int) (200 * density));
		subPopup.setHorizontalOffset((int) (-40 * density));
		subPopup.setVerticalOffset((int) (-4 * density));

		int itemH = (int) (44 * density);
		subPopup.setHeight(itemH * subIds.length + 8);

		subPopup.setAdapter(new android.widget.BaseAdapter() {
			@Override public int getCount() { return subIds.length; }
			@Override public Object getItem(int pos) { return subTitles[pos]; }
			@Override public long getItemId(int pos) { return subIds[pos]; }

			@Override
			public boolean isEnabled(int pos) {
				return subIds[pos] != MENU_COMPILE;
			}

			@Override
			public View getView(int pos, View convertView, ViewGroup parent) {
				if (convertView == null) {
					convertView = getLayoutInflater().inflate(R.layout.editor_menu_item, parent, false);
				}
				android.widget.ImageView iv = (android.widget.ImageView) convertView.findViewById(R.id.ivMenuIcon);
				TextView tv = (TextView) convertView.findViewById(R.id.tvMenuTitle);

				boolean enabled = isEnabled(pos);
				iv.setImageResource(getMenuIconRes(subIds[pos]));
				iv.setColorFilter(enabled ? iconTint : disabledColor);
				tv.setText(subTitles[pos]);
				tv.setTextColor(enabled ? textColor : disabledColor);
				return convertView;
			}
		});

		subPopup.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(android.widget.AdapterView<?> parent, View view, int pos, long id) {
				int clickedId = subIds[pos];
				if (clickedId == MENU_COMPILE) return; // keep grayed out / non-interactive
				subPopup.dismiss();
				parentPopup.dismiss();
				handleMenuCommand(clickedId);
			}
		});
		subPopup.show();
	}

	private boolean isPinnedMenuItem(int itemId) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
		Resources res = getResources();
		switch (itemId) {
			case R.id.run:    return prefs.getBoolean(res.getString(R.string.pref_MAB_run_key), true);
			case R.id.load:   return prefs.getBoolean(res.getString(R.string.pref_MAB_load_key), false);
			case R.id.save:   return prefs.getBoolean(res.getString(R.string.pref_MAB_save_key), false);
			case R.id.clear:  return prefs.getBoolean(res.getString(R.string.pref_MAB_clear_key), false);
			case R.id.search: return prefs.getBoolean(res.getString(R.string.pref_MAB_search_key), false);
			case R.id.exit:   return prefs.getBoolean(res.getString(R.string.pref_MAB_exit_key), true);
			default:          return false;
		}
	}

	// ****************** Class for drawing Lined Edit Text *******************

	public static class LinedEditText extends EditText {	// Part of the edit screen setup
		private Rect mRect;
		private Paint mPaint;
		private boolean mLinesSetting;						// Lines preference setting for onDraw
		private boolean mLineWrapSetting;					// Line-wrap preference setting
		private boolean mLineNumbersSetting;
		private Paint mGutterBgPaint;
		private Paint mGutterLinePaint;
		private Paint mLineNumPaint;
		private int mGutterWidth = 0;
		private int mBaseLeftPadding = -1;

		private Scroller mScroller;							// The scroller object
		private VelocityTracker mVelocityTracker;			// The velocity tracker
		private int mScrollY = 0;							// The current scroll location
		private float mLastMotionY;							// Start of last movement
		private int mMinScroll;								// Minimum scroll distance
		private int mFlingV;								// Minimum velocity for fling
		public static int sHeight;							// Screen height minus the crap at top
		public static boolean didMove;						// Determines if super called on UP

		public LinedEditText(Context context, AttributeSet attrs) {
			super(context, attrs);

			mRect = new Rect();
			mPaint = new Paint();
			mPaint.setStyle(Paint.Style.STROKE);
			mPaint.setColor(0x800000FF);
			mGutterBgPaint = new Paint();
			mGutterLinePaint = new Paint();
			mGutterLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density);
			mLineNumPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
			mLineNumPaint.setTypeface(Typeface.MONOSPACE);
			mLineNumPaint.setTextAlign(Paint.Align.RIGHT);
			InitScroller(context);
		}

		@Override
		protected void onTextChanged(CharSequence  text, int start, int before, int after) {

			// Here we auto-grow gutter width for 1,000+ line files
			if (mLineNumbersSetting && mGutterWidth > 0) {
				int digits = Math.max(3, String.valueOf(Math.max(1, getLineCount())).length());
				float pad = 8f * getResources().getDisplayMetrics().density;
				int needed = (int) (mLineNumPaint.measureText("0") * digits + pad * 2);
				if (needed != mGutterWidth) {
					getPreferences(getContext());
				}
			}

			// Here we are monitoring for text changes so that we can set Saved properly
			int i = text.length();							// When the text is changed
			if (i > 0 && i != InitialProgramSize) {			// Make sure it is a real change
				Saved = false;								// then indicate not saved
			}

			super.onTextChanged(text, start, before, after);
		}

		@Override
		protected void onDraw(Canvas canvas) {
			sHeight = getHeight();
			Layout layout = getLayout();
			int scrollX = getScrollX();
			int scrollY = getScrollY();

			int firstVisLine = 0;
			int lastVisLine = getLineCount() - 1;
			if (layout != null && lastVisLine >= 0) {
				firstVisLine = Math.max(0, layout.getLineForVertical(scrollY));
				lastVisLine = Math.min(lastVisLine, layout.getLineForVertical(scrollY + sHeight));
			}

			// 1. Draw pinned left gutter background & vertical separator
			if (mLineNumbersSetting && mGutterWidth > 0) {
				float gLeft = scrollX;
				float gRight = scrollX + mGutterWidth;
				float gTop = scrollY;
				float gBottom = scrollY + sHeight;
				canvas.drawRect(gLeft, gTop, gRight, gBottom, mGutterBgPaint);
				canvas.drawLine(gRight, gTop, gRight, gBottom, mGutterLinePaint);
			}

			// 2. Draw horizontal line guides & logical line numbers for visible lines only
			CharSequence text = getText();
			int logicalLine = 1;
			if (mLineNumbersSetting && layout != null && firstVisLine > 0 && text != null) {
				int startOffset = layout.getLineStart(firstVisLine);
				for (int idx = 0; idx < startOffset; idx++) {
					if (text.charAt(idx) == '\n') logicalLine++;
				}
			}

			float numRightX = scrollX + mGutterWidth - (6f * getResources().getDisplayMetrics().density);

			for (int i = firstVisLine; i <= lastVisLine; i++) {
				int baseline = getLineBounds(i, mRect);
				if (mLinesSetting) {
					canvas.drawLine(scrollX + mGutterWidth, baseline + 1,
							scrollX + getWidth(), baseline + 1, mPaint);
				}
				if (mLineNumbersSetting && layout != null && text != null) {
					int lineStart = layout.getLineStart(i);
					// Draw number only on the first visual row of each logical line (handles line-wrap)
					if (lineStart == 0 || text.charAt(lineStart - 1) == '\n') {
						canvas.drawText(String.valueOf(logicalLine), numRightX, baseline, mLineNumPaint);
					}
					int lineEnd = layout.getLineEnd(i);
					if (lineEnd > lineStart && text.charAt(lineEnd - 1) == '\n') {
						logicalLine++;
					}
				}
			}

			super.onDraw(canvas);
		}

		// ********************** Methods for scrolling ***********************

		public void InitScroller(Context context) {
			mScroller = new Scroller(context);					// Get a scroller object
			mScrollY = 0;										// Set beginning of program as top of screen.
//			mMinScroll = getLineHeight ()/2;					// Set minimum scroll distance
			mMinScroll = 1;										// Set minimum scroll distance

			mFlingV = 750;										// Minimum fling velocity
//			mScroller.setFriction((float) 10);
		}

		@Override
		public boolean onTouchEvent(MotionEvent event) {
			super.onTouchEvent(event);

			if (mVelocityTracker == null) {						// If we do not have velocity tracker
				mVelocityTracker = VelocityTracker.obtain();	// then get one
			}
			mVelocityTracker.addMovement(event);				// add this movement to it

			final int action = event.getAction();				// Get action type
			final float y = event.getY();						// Get the displacement for the action

			switch (action) {

				case MotionEvent.ACTION_DOWN:					// User has touched screen
					if (!mScroller.isFinished()) {				// If scrolling, then stop now
						mScroller.abortAnimation();
					}
					mLastMotionY = y;							// Save start (or end) of motion
					mScrollY = this.getScrollY();				// Save where we ended up
					setCursorVisible(true);
					didMove = false;

					break;

				case MotionEvent.ACTION_MOVE:					// The user finger is on the move
					didMove = true;
					final int deltaY = (int) (mLastMotionY - y);	// Calculate distance moved since last report
					mLastMotionY = y;								// Save the start of this motion

					if (deltaY < 0) {							// If user is moving finger up screen
						if (mScrollY > 0) {						// and we are not at top of text
							int m = mScrollY - mMinScroll;		// Do not go beyond top of text
							if (m < 0) {
								m = mScrollY;
							} else m = mMinScroll;

							scrollBy(0, -m);					// Scroll the text up
						}
					} else
					if (deltaY > 0) {							// The user finger is moving up
						int max = getLineCount() * getLineHeight() - sHeight;	// Set max up value
						if (mScrollY < max - mMinScroll) {
							scrollBy(0, mMinScroll);			// Scroll up
						}
					}
//					postInvalidate();
					break;

				case MotionEvent.ACTION_UP:						// User finger lifted up
					final VelocityTracker velocityTracker = mVelocityTracker;		// Find out how fast the finger was moving
					velocityTracker.computeCurrentVelocity(mFlingV);
					int velocityY = (int) velocityTracker.getYVelocity();

					if (Math.abs(velocityY) > mFlingV) {							// if the velocity exceeds threshold
						int maxY = getLineCount() * getLineHeight() - sHeight;		// calculate maximum Y movement
						mScroller.fling(0, mScrollY, 0, -velocityY, 0, 0, 0, maxY);	// Do the filng
					} else {
						if (mVelocityTracker != null) {								// If the velocity less than threshold
							mVelocityTracker.recycle();								// recycle the tracker
							mVelocityTracker = null;
						}
					}
					break;
			}

			mScrollY = this.getScrollY();						// Save where we ended up

			return true ;										// Tell caller we handled the move event
		}

		@Override
		public void computeScroll() {					// Called while flinging to execute a fling step
			if (mScroller.computeScrollOffset()) {
				mScrollY = mScroller.getCurrY();		// Get where we should scroll to
				scrollTo(0, mScrollY);					// and do it
				postInvalidate();						// the redraw the sreem
			}
		}

		@Override
		protected void onScrollChanged(int horiz, int vert, int oldHoriz, int oldVert) {
			super.onScrollChanged(horiz, vert, oldHoriz, oldVert);
			SyntaxHighlighter.highlightVisible(this, Settings.isDarkMode(getContext()));
			if (getContext() instanceof Editor) {
				Editor ed = (Editor) getContext();
				ed.dismissAutoComplete();
				ed.notifyEditorScrolled();
			}
		}

		public void getPreferences(Context context) {
			MainActivity.TextStyle style = MainActivity.defaultTextStyle;
			setTextColor(style.mTextColor);
			setBackgroundColor(style.mBackgroundColor);
			setHighlightColor(style.mHighlightColor);
			mPaint.setColor(style.mLineColor);
			float fontSize = Settings.getFont(context);
			setTextSize(1, fontSize);
			mLinesSetting = Settings.getLinedEditor(context);
			mLineWrapSetting = Settings.getEditorLineWrap(context);
			mLineNumbersSetting = Settings.getEditorLineNumbers(context);

			if (mBaseLeftPadding < 0) {
				mBaseLeftPadding = getPaddingLeft();
			}

			boolean dark = Settings.isDarkMode(context);
			mGutterBgPaint.setColor(dark ? 0xFF0D1117 : 0xFFF1F5F9);
			mGutterLinePaint.setColor(dark ? 0xFF2D3139 : 0xFFCBD5E1);
			mLineNumPaint.setColor(dark ? 0xFF6E7681 : 0xFF64748B);
			mLineNumPaint.setTextSize(getTextSize() * 0.85f);

			if (mLineNumbersSetting) {
				int digits = Math.max(3, String.valueOf(Math.max(1, getLineCount())).length());
				float pad = 8f * getResources().getDisplayMetrics().density;
				mGutterWidth = (int) (mLineNumPaint.measureText("0") * digits + pad * 2);
				setPadding(mBaseLeftPadding + mGutterWidth, getPaddingTop(), getPaddingRight(), getPaddingBottom());
			} else {
				mGutterWidth = 0;
				setPadding(mBaseLeftPadding, getPaddingTop(), getPaddingRight(), getPaddingBottom());
			}
		}
	}

	// ************************ End of LinedEdit Class ************************

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		mIsDarkTheme = Settings.isDarkMode(this);
		setTheme(mIsDarkTheme ? R.style.Dark_App_Theme : R.style.App_Theme);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		super.onCreate(savedInstanceState);						// Setup and the display the text to be edited

		DisplayText = getString(R.string.subsequent_load_text); // by default
		mSavedInstanceState = savedInstanceState;				// preserve for onResume
		Intent intent = getIntent();
		if (savedInstanceState == null) {						// if no state from system
			mSavedInstanceState = intent.getBundleExtra(EXTRA_RESTART); // look for state from Basic Activity
		}
		Run.Exit = false; 										// Clear this in case it was set last time BASIC! exited.
		MainActivity.installOnBackPressed(this);

		/*
		 * Open up the view.
		 * 
		 * The LinedEdit Class code will get control at this point and draw the blank screen.
		 * 
		 * When that is done, the rest of the code here will be executed.
		 */
		setContentView(R.layout.editor);

		mHomePath = MainActivity.getFilePath();
		mBasePathAndSep = new File(mHomePath).getParent() + SEPARATOR;
		mAltHomePath = mAltBasePathAndSep = null;

		File base = new File(mBasePathAndSep);
		File sdBase = new File(SEPARATOR + "sdcard");
		try { sdBase = sdBase.getCanonicalFile(); }
		catch (IOException ex) { }
		if (sdBase.getName().equals("legacy")) {				// if /sdcard points to legacy
			base = new File(base.getParent(), "legacy");		// replace base leaf with "legacy"
			if (sdBase.getPath().equals(base.getPath()) &&
					base.exists() && sdBase.exists()) {
				// We're as sure as we can be that base and sdBase are the same.
				mAltBasePathAndSep = sdBase.getPath() + SEPARATOR;
				mAltHomePath = new File(sdBase, MainActivity.AppPath).getPath();
			}
		}

		String initLoadPath = intent.getStringExtra(EXTRA_LOADPATH);
		if (initLoadPath == null) { initLoadPath = ""; }
		// These two fields may be overwritten from mSavedInstanceState in onResume().
		ProgramPath = MainActivity.getSourcePath(initLoadPath);
		ProgramFileName = "";

		mTvTitle       = (TextView) findViewById(R.id.tvEditorTitle);
		mTvSubtitle    = (TextView) findViewById(R.id.tvEditorSubtitle);
		mPinnedActions = (LinearLayout) findViewById(R.id.editorPinnedActions);
		mBtnMore       = (TextView) findViewById(R.id.btnEditorMore);

		mTvSubtitle.setText("basica v" + getString(R.string.version));
		mBtnMore.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				showOverflowMenu(v);
			}
		});

		mText = (LinedEditText)findViewById(R.id.basic_text);	// mText is the TextView Object
		mText.setTypeface(Typeface.MONOSPACE);

		mAutoComplete = new AutoComplete(
			this, mText, mTvSubtitle, "basica v" + getString(R.string.version));

			InputFilter[] filters = mText.getFilters();				// some devices (Samsung) have a filter that limits EditText size
		if (filters.length != 0) {
			mText.setFilters(new InputFilter[0]);				// if there are any filters, remove them
		}

		mMinimap = (MinimapView) findViewById(R.id.codeMinimap);
		if (mMinimap != null) {
			mMinimap.attachEditor(mText);
		}

		mText.setMinLines(4096);
		mText.setCursorVisible(true);
		mText.setText(DisplayText);								// Put the text lines into Object
		InitialProgramSize = DisplayText.length();
		Saved = true;

		// Add a 120ms debounced TextWatcher so fast typing never stutters (refs new syntax coloring)
		final Handler highlightHandler = new Handler();
		final Runnable highlightRunnable = new Runnable() {
			@Override
			public void run() {
				SyntaxHighlighter.highlightVisible(mText, Settings.isDarkMode(Editor.this));
			}
		};

		mText.addTextChangedListener(new android.text.TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int after) {}

			@Override
			public void afterTextChanged(Editable s) {
				highlightHandler.removeCallbacks(highlightRunnable);
				highlightHandler.postDelayed(highlightRunnable, 120);
				if (mAutoComplete != null) {
					if (Settings.getAutoComplete(Editor.this)) {
						mAutoComplete.update(Settings.isDarkMode(Editor.this));
					} else {
						mAutoComplete.dismiss();
					}
				}
			}
		});

		// Autostart FTP server or show startup notification per user preferences (basica Editor only)
		if (mSavedInstanceState == null && !MainActivity.DoAutoRun && "com.mougino.basica".equals(MainActivity.mBasicPackage)) {
			if (Settings.getFtpAutostart(this)) {
				ftpServer.FtpController.startServer(this);
			} else if (Settings.getFtpShowNotif(this)) {
				ftpServer.FtpController.showStoppedNotification(this);
			}
		}
	}//_onCreate

	@Override
	public void onBackPressed()
	{
		// do nothing					// Do not allow backing out of Editor
	}//_onBackPressed

	@Override
	public boolean onKeyUp(int keyCode, KeyEvent event)  {
		// Do on the fly formatting upon ENTER
        if (keyCode == KeyEvent.KEYCODE_ENTER && event.getRepeatCount() == 0)
		{
			if (!Settings.getAutoIndent(this)) return false;	// Don't do the formatting if the user does not want it

            int selection = mText.getSelectionEnd();								// Split the text into two parts
            String theText = mText.getText().toString();							// The text before the ENTER
            String fText = "";														// and the Text after the ENTER
            if (selection > 1)
            	fText = theText.substring(0, selection - 1);
            String eText = "";
            eText = theText.substring(selection);

            int lineStart = 0;														// Backtrack over the before text
            if (selection - 2 > 0) {												// to find the start of the last
            	for (lineStart = selection - 2; lineStart > 0 ; --lineStart) {		// before ENTER line
            		char c = theText.charAt(lineStart);
            		if (c == '\n') break;
            	}
            	if (lineStart > 0) ++lineStart;
            } else lineStart = 0;


            String blanks = "";														// Now, count the leading blanks
            for (int i = lineStart; i < selection - 1; ++i) {						// in the last before ENTER line
            	char c = fText.charAt(i);
            	if (c != ' ')
            		if (c != '\t') break;
            	blanks = blanks + " ";
            }

            int replaceStart = lineStart;
            String inserted = fText.substring(lineStart) + "\n" + blanks;
            mText.getText().replace(replaceStart, selection, inserted);
            int newCursor = replaceStart + inserted.length();
            mText.setSelection(newCursor, newCursor);
        	return true;
        }//_if autoindent

		return super.onKeyUp(keyCode, event);
	}//_onKeyUp

	@Override
	protected void onResume() {
		super.onResume();

		if (MainActivity.getContextManager() == null) {				// if we have lost context then restart Basic Activity
			Log.e(LOGTAG, "onCreate: lost Context. Restarting BASIC!.");
			Intent intent = new Intent(getApplicationContext(), MainActivity.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			if (mSavedInstanceState != null) {					// send saved state so Basic can send it back
				mSavedInstanceState.putString(STATE_MTEXT_DATA, mText.getText().toString());
				intent.putExtra(EXTRA_RESTART, mSavedInstanceState);
			}
			if (mMinimap != null) {
				mMinimap.setDarkMode(Settings.isDarkMode(this));
			}
			startActivity(intent);
			finish();
			return;
		}

		if (mSavedInstanceState != null) {
//			Log.d(LOGTAG, "onResume: found savedInstanceState");
			ProgramPath = mSavedInstanceState.getString(STATE_PROGRAM_PATH);
			Run.running_bas = MainActivity.getRelativePath(ProgramPath, MainActivity.getSourcePath(null));
			ProgramFileName = mSavedInstanceState.getString(STATE_PROGRAM_FILE_NAME);
			String text = mSavedInstanceState.getString(STATE_MTEXT_DATA);
			if (text != null) { mText.setText(text); }
			InitialProgramSize = mSavedInstanceState.getInt(STATE_INITIAL_SIZE);
			SyntaxErrorDisplacement = mSavedInstanceState.getInt(STATE_ERROR_DISPLACEMENT);
			Saved = mSavedInstanceState.getBoolean(STATE_SAVED);
			mSavedInstanceState = null;
		}

		if (Run.Exit) {		// Somebody told Run to exit, so exit Editor, too.
			finish();		// Do not clear Exit here; it might still be seen by another Activity
			return;			// Instead, clear it in onCreate() the next time the Editor starts
		}

		if (MainActivity.DoAutoRun) {
//			Log.e(LOGTAG, "onResume: AutoRun is set. Shutting down.");
			finish();
		} else {
			if (Settings.isDarkMode(this) != mIsDarkTheme) {
				recreate();
				return;
			}
			setTitle(ProgramFileName);
			mText.getPreferences(this);
			applyThemeColors();
			MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));

			setRequestedOrientation(Settings.getScreenOrientation(this));
			mText.setHorizontallyScrolling(!mText.mLineWrapSetting);		// set scrolling per Preferences
			SyntaxHighlighter.highlightVisible(mText, Settings.isDarkMode(this));
			if (mAutoComplete != null && !Settings.getAutoComplete(this)) {
				mAutoComplete.dismiss();
			}

			if (SyntaxErrorDisplacement >= 0 &&
				SyntaxErrorDisplacement < AddProgramLine.lineCharCounts.size()) {	// If run ended in error, select error line

				int end = AddProgramLine.lineCharCounts.get(SyntaxErrorDisplacement);  // Get selection end
				if (end >= DisplayText.length()) end = DisplayText.length();
				int start = end - 1;										// back up over the new line

				for (start = end - 1; start > 0 ; --start) {				// Scan for previous nl or start
					char c = DisplayText.charAt(start);
					if (c == '\n') {
						start = start + 1;
						break;
					}
				}

				if (start >= 0 && end >= 0 && start <= end &&				// make sure values are not crash bait
					end <= mText.length()) {								// Note: if RUN command, DisplayText does not match mText. TODO: FIX THIS?
					mText.setSelection(start, end);							// Set the selection

					Layout layout = mText.getLayout();	// -humpty show error line#
					if (layout!=null)
					{
						int line = layout.getLineForOffset(start)+1;
						if (line > 0)
						{
							subMessage (0,0,"Error Line: " + String.valueOf(line));
							subMessage (1,5,"");
						}
					}
				}
				mText.setCursorVisible(true);
				SyntaxErrorDisplacement = -1;								// Reset the value
				mText.requestFocus();
			}
		}
	}//_onResume

	@Override
	public void setTitle(CharSequence programName) {
		CharSequence title = ((programName != null) && !programName.equals("")) ? programName : "unnamed program";
		super.setTitle(title);
		if (mTvTitle != null) {
			mTvTitle.setText(title);
		}
	}

	@Override
	public void onSaveInstanceState(Bundle savedInstanceState) {
		savedInstanceState.putString(STATE_PROGRAM_PATH, ProgramPath);
		savedInstanceState.putString(STATE_PROGRAM_FILE_NAME, ProgramFileName);
		savedInstanceState.putInt(STATE_INITIAL_SIZE, InitialProgramSize);
		savedInstanceState.putBoolean(STATE_SAVED, Saved);
		savedInstanceState.putInt(STATE_ERROR_DISPLACEMENT, SyntaxErrorDisplacement);

		super.onSaveInstanceState(savedInstanceState);
	}

	public void onActivityResult(int requestCode, int resultCode, Intent data) {
		// Returning from LoadFile Activity for LOAD_RUN menu selection.
		if (requestCode == LOAD_FILE_INTENT) {
			if (resultCode == RESULT_OK) { Run(); }		// user loaded a program; run it
		}
		// resource picker for basica compiler
		if (requestCode == RES_PICKER_INTENT) {
			if (resultCode == RESULT_OK && data != null) {
				ArrayList<String> resList = data.getStringArrayListExtra(ResourcePicker.EXTRA_RESOURCES);
				if (resList != null && !resList.isEmpty()) {
					insertResourceMetastatement(resList);
				}
			}
		}
		// Insert selected command directly into Editor at cursor/selection
		if (requestCode == HELP_INTENT) {
			if (resultCode == RESULT_OK && data != null) {
				String command = data.getStringExtra(CommandList.EXTRA_COMMAND);
				String hint    = data.getStringExtra(CommandList.EXTRA_HINT);
				if (command != null && mText != null) {
					int start = Math.max(mText.getSelectionStart(), 0);
					int end = Math.max(mText.getSelectionEnd(), 0);
					int min = Math.min(start, end);
					int max = Math.max(start, end);

					if (mAutoComplete != null) {
						mAutoComplete.applyExternalHint(hint);
					} else if (hint != null && !hint.isEmpty() && mTvSubtitle != null) {
						mTvSubtitle.setText(hint);
					}
					Editable editable = mText.getText();
					editable.replace(min, max, command);
					mText.setSelection(min + command.length());
					mText.setCursorVisible(true);
					mText.requestFocus();
				}
			}
		}
	}

	@Override
	protected void onPause() {
		dismissAutoComplete();
		super.onPause();
	}

	@Override
	protected void onDestroy()
	{														// Refs #2: Close FTP server & clear notification if editor finishes
		if (isFinishing())									// isFinishing() ensures the FTP server stays running when user runs a .bas program
			ftpServer.FtpController.shutdown(this);			// or rotate the screen, and only shuts down when Editor actually exits

		super.onDestroy();
		Log.v(LOGTAG, "onDestroy");
	}


	@Override
	public boolean onOptionsItemSelected(MenuItem item) {	// Hardware menu key fallback
		return handleMenuCommand(item.getItemId());
	}

	private boolean handleMenuCommand(int itemId) {			// Shared handler for header buttons & popup menu
		switch (itemId) {

			case R.id.run:									// RUN
				if (Saved) {								// If current program has been saved
					Run();									// then run the program
				} else {
					doSaveDialog(Action.RUN);				// Ask if the user wants to save before running
				}
				return true;

			case R.id.load:									// LOAD
				if (Saved) {								// If current program has been saved
					loadFile(false);						// then load the program, but don't run it
				} else {
					doSaveDialog(Action.LOAD);				// Ask if the user wants to save before loading
				}
				return true;

			case R.id.save:									// SAVE
				askNameSaveFile(Action.NONE);				// Just do it; no action needed after Save
				return true;

			case R.id.clear:								// CLEAR
				if (Saved) {								// If program has been saved
					clearProgram();							// then clear the Editor
				} else {
					doSaveDialog(Action.CLEAR);				// Ask if the user wants to save before clearing
				}
				return(true);

			case R.id.search:								// SEARCH
				if (mText == null) {
					throw new RuntimeException("Editor: attempt to Search with null mText");
				}
				DisplayText = mText.getText().toString();
				selectionStart = mText.getSelectionStart();
				selectionEnd = mText.getSelectionEnd();
				startActivity(new Intent(this, Search.class));	// Start the search activity
				return true;

			case R.id.load_run:								// LOAD and RUN
				if (Saved) {								// If program has been saved
					loadFile(true);							// then load the program, and run it
				} else {
					doSaveDialog(Action.LOAD_RUN);			// Ask if the user wants to save before clearing
				}
				return true;

			case R.id.save_run:								// SAVE and RUN
				if (Saved) {
					Run();									// no change, just run the program
				} else if (ProgramFileName.equals("")) {	// if no file name...
					askNameSaveFile(Action.RUN);			// ... get a name, save the program and run it
				} else {									// else have a file name
					writeTheFile(ProgramFileName);			// save the program, overwriting existing file
					Run();									// run the program
				}
				return true;

			case R.id.format:								// FORMAT
				if (mText == null) {
					throw new RuntimeException("Editor: attempt to Format with null mText");
				}
				doFormatDialog();
				return true;

			case MENU_INSERT_APP:
				insertAppMetastatements();
				return true;

			case MENU_RES_PICKER:
				if (!MainActivity.checkSDCARD('r')) {
					MainActivity.toaster(this, "External storage not available.");
					return true;
				}
				startActivityForResult(new Intent(this, ResourcePicker.class), RES_PICKER_INTENT);
				return true;

			case R.id.fileman:								// FILE MANAGER
				DisplayText = mText.getText().toString();	// get the text being displayed

				// First make sure that the SD Card is present and can be written to

				// if the SD Card is not available or writable pop some toast and do
				// not call the file manager

				if (!MainActivity.checkSDCARD('w')) {
					MainActivity.toaster(this,"External storage not available or not writable.");
					return true;
				}

				startActivity(new Intent(this, FileManager.class));	// Go to File Manager Activity
				return true;

			case R.id.settings:								// SETTINGS
				startActivity(new Intent(this, Settings.class));// Start the Setting activity
				return true;

			case R.id.help:									// COMMAND LIST
				// Show command list to directly insert selected command in Editor
				startActivityForResult(new Intent(this, CommandList.class), HELP_INTENT);
				return true;

			case R.id.about:								// ABOUT
				startActivity(new Intent(this, About.class));	// Start the About activity
				return true;

			case R.id.exit:									// EXIT
				if (Saved) {								// If program has been saved
					ftpServer.FtpController.shutdown(this);	// Refs #2: Stop FTP server & clear notification on exit
					finish();								// exit immediately
				} else {
					doSaveDialog(Action.EXIT);				// Ask if the user wants to save before exiting
				}
				return true;

			default:
				return true;
		}
	}

	private void doSaveDialog(final Action afterSave) {
		AlertDialog.Builder alert = new AlertDialog.Builder(this);
		alert.setMessage("Current Program Not Saved!")
			.setCancelable(true)										// Allow user to BACK key out of the dialog

			.setPositiveButton("Save", new DialogInterface.OnClickListener() {		// User says to save first
				public void onClick(DialogInterface dialog, int id) {
					askNameSaveFile(afterSave);							// Tell the saver what to do after the save is done
				}
			})

			.setNegativeButton("Continue", new DialogInterface.OnClickListener() {	// User says Do not save
				public void onClick(DialogInterface dialog, int id) {
					doAfterSave(afterSave);								// Finish what the Save dialog interrupted
				}
			})

			.setOnCancelListener(new DialogInterface.OnCancelListener() {
				public void onCancel(DialogInterface arg0) {			// User has canceled save
					return;												// done
				}
			});

		alert.show();
 	}

	private void doFormatDialog() {
		AlertDialog.Builder alert = new AlertDialog.Builder(this);
		alert.setMessage("Format your program?")
			.setCancelable(true)

			.setPositiveButton("Format", new DialogInterface.OnClickListener() {	// User says to do the format
				public void onClick(DialogInterface dialog, int id) {
					DisplayText = mText.getText().toString();
					startActivity(new Intent(Editor.this, Format.class));			// Start the format activity
					Saved = false;
				}
			})

			.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {	// User says to cancel
				public void onClick(DialogInterface dialog, int id) {
					return;
				}
			})

			.setOnCancelListener(new DialogInterface.OnCancelListener() {
				public void onCancel(DialogInterface arg0) {			// User has canceled format
					return;												// done
				}
			});

		alert.show();
	}

	private void Run() {

		/* Run a program
		 * Create a new Basic.lines object and then copy
		 * the display text buffer to it.
		 * 
		 * The display buffer is one big string. We need
		 * to step through it looking for \n (newline) characters.
		 * Each \n marks a new line for Basic.lines.
		 */

		DisplayText = mText.getText().toString();
		MainActivity.loadProgramFromString(DisplayText, null);			// build program in Basic.lines

		if (MainActivity.lines.size() == 0) {							// If the program is empty
			MainActivity.lines.add(new Run.ProgramLine("end\n"));	// end it cleanly
		}

		SyntaxErrorDisplacement = -1;
		startActivity(new Intent(this, Run.class));				// now go run the program
	}

	private void loadFile(boolean doRun) {
		if (!MainActivity.checkSDCARD('r')) {							// Make sure SD card is present. If not, popup
			CharSequence text = "External storage not available.";	// some toast and do not go to LoadFile
			Toast.makeText(this, text, Toast.LENGTH_LONG).show();
		} else {												// If the SD Card can be read
			Intent intent = new  Intent(this, LoadFile.class);
			// Go to the LoadFile Activity. If doRun, catch returned intent and run the loaded program.
			startActivityForResult(intent, doRun ? LOAD_FILE_INTENT : -1);
		}
	}

	private void clearProgram() {
		MainActivity.clearProgram();									// then do the clear
		ProgramFileName = "";
		setTitle(ProgramFileName);
		Saved = true;
		InitialProgramSize = DisplayText.length();
		mText.setText(DisplayText);
	}

	private void askNameSaveFile(final Action afterSave) {
		final AlertDialog.Builder alert = new AlertDialog.Builder(this);	// get the filename from user
		final EditText input = new EditText(this);
		input.setText(ProgramFileName);										// if the program has a name put it in the dialog box
		input.setInputType(InputType.TYPE_CLASS_TEXT);

		alert.setView(input);
		alert.setCancelable(true);											// allow the dialog to be canceled

		String path = ProgramPath;										// -humpty 0300 start with complete path
																		// otherwise goUp doesn't work
		if (path.endsWith(MainActivity.SAMPLES_DIR)) { path = goUp(path); }	// don't offer to save in sample programs directory

		path = getDisplayPath(path);							// this is only for display. writeTheFile will handle it.
		alert.setTitle("Save to " + path);
		alert.setOnCancelListener(new DialogInterface.OnCancelListener() {
			public void onCancel(DialogInterface arg0) {					// user has canceled save
				return;														// done
			}
		});

		alert.setPositiveButton("OK", new DialogInterface.OnClickListener() {// have a filename
			public void onClick(DialogInterface dialog, int whichButton) {
				String theFilename = input.getText().toString().trim();
				writeTheFile(theFilename);									// write the program to a file
				doAfterSave(afterSave);										// and finish what was interrupted by Save dialog
			}});

		alert.show();
	}

	private int findHeaderInsertPos(String src, boolean includeExistingMetas) {
		int len = src.length();
		int pos = 0;
		int insertPos = 0;
		boolean inLeadingBlock = false;

		while (pos < len) {
			int lineEnd = src.indexOf('\n', pos);
			if (lineEnd < 0) lineEnd = len;
			String trimmed = src.substring(pos, lineEnd).trim();

			if (trimmed.isEmpty()) {
				// Include blank lines inside/after the leading header block
				if (inLeadingBlock) {
					insertPos = (lineEnd < len) ? lineEnd + 1 : len;
				}
			} else if (isCommentLine(trimmed)) {
				inLeadingBlock = true;
				insertPos = (lineEnd < len) ? lineEnd + 1 : len;
			} else if (includeExistingMetas && trimmed.startsWith("#")) {
				inLeadingBlock = true;
				insertPos = (lineEnd < len) ? lineEnd + 1 : len;
			} else {
				break;
			}
			pos = (lineEnd < len) ? lineEnd + 1 : len;
		}
		return insertPos;
	}

	private static boolean isCommentLine(String trimmedLine) {
		if (trimmedLine.startsWith("'")) return true;
		if (trimmedLine.length() >= 3
				&& trimmedLine.substring(0, 3).equalsIgnoreCase("REM")) {
			return trimmedLine.length() == 3 || Character.isWhitespace(trimmedLine.charAt(3));
		}
		return false;
	}

	private boolean hasCompilerMetastatements(String src) {
		int len = src.length();
		int pos = 0;
		while (pos < len) {
			int lineEnd = src.indexOf('\n', pos);
			if (lineEnd < 0) lineEnd = len;
			String upper = src.substring(pos, lineEnd).trim().toUpperCase(java.util.Locale.US);
			if (upper.startsWith("#APP")
					|| upper.startsWith("#PKG")
					|| upper.startsWith("#VER")
					|| upper.startsWith("#ICO")
					|| upper.startsWith("#PERM")) {
				return true;
			}
			pos = (lineEnd < len) ? lineEnd + 1 : len;
		}
		return false;
	}

	private void insertAppMetastatements() {
		if (mText == null) return;

		Editable editable = mText.getText();
		String src = editable.toString();

		if (hasCompilerMetastatements(src)) {
			new AlertDialog.Builder(this)
				.setTitle("Metastatements already exist")
				.setMessage("This program already contains compiler metastatements (#APP, #PKG, etc.). Please remove them before inserting new ones.")
				.setPositiveButton("OK", null)
				.show();
			return;
		}

		String rawName = (ProgramFileName != null && !ProgramFileName.isEmpty())
				? ProgramFileName.replaceAll("(?i)\\.bas$", "")
				: "MyApp";
		String pkgSuffix = rawName.toLowerCase(java.util.Locale.US)
				.replaceAll("[^a-z0-9_]", "");
		if (pkgSuffix.isEmpty() || Character.isDigit(pkgSuffix.charAt(0))) {
			pkgSuffix = "pgm" + pkgSuffix;
		}

		int insertPos = findHeaderInsertPos(src, false);

		String prefix = (insertPos > 0 && insertPos >= 2
				&& src.charAt(insertPos - 1) == '\n'
				&& src.charAt(insertPos - 2) != '\n') ? "\n" : "";

		String block = prefix +
			"#APP " + quote(rawName) + "\n" +
			"#PKG " + quote("com.basica." + pkgSuffix) + "\n" +
			"#VER NUM 100\n" +
			"#VER STR \"01.00\"\n" +
			"#ICO \"icon.png\"\n" +
			"#PERM \"write external storage\", \"read external storage\"\n" +
			"#PERM \"camera\", \"record audio\", \"modify audio settings\"\n" +
			"#PERM \"access fine location\", \"access coarse location\", \"body sensors\"\n" +
			"#PERM \"internet\", \"access network state\", \"access wifi state\", \"change wifi state\"\n" +
			"#PERM \"bluetooth\", \"bluetooth admin\"\n" +
			"#PERM \"call phone\", \"read phone state\"\n" +
			"#PERM \"vibrate\", \"wake lock\", \"system alert window\"\n\n";

		editable.insert(insertPos, block);
		mText.setSelection(insertPos + prefix.length());
		mText.setCursorVisible(true);
		mText.requestFocus();
	}

	private void insertResourceMetastatement(ArrayList<String> resources) {
		if (mText == null || resources == null || resources.isEmpty()) return;

		StringBuilder resLine = new StringBuilder("#RES ");
		for (int i = 0; i < resources.size(); i++) {
			if (i > 0) resLine.append(", ");
			resLine.append(quote(resources.get(i)));
		}
		resLine.append("\n");

		Editable editable = mText.getText();
		String src = editable.toString();
		int insertPos = findHeaderInsertPos(src, true);

		// If the previous block ended with a blank line, insert #RES right before that blank line
		if (insertPos >= 2 && src.charAt(insertPos - 1) == '\n' && src.charAt(insertPos - 2) == '\n') {
			insertPos--;
		} else if (insertPos < src.length() && src.charAt(insertPos) != '\n') {
			resLine.append("\n");
		}

		editable.insert(insertPos, resLine.toString());
		mText.setSelection(insertPos + resLine.length());
		mText.setCursorVisible(true);
		mText.requestFocus();
	}

	private ArrayList<String> captureProgram() {
		ArrayList<String> lines = new ArrayList<String>();
		DisplayText = mText.getText().toString();				// get the text being displayed
		String line = "";
		boolean LineAdded = false;
		for (int k = 0; k < DisplayText.length(); ++k) {		// move the display text to a String array
			if (DisplayText.charAt(k) == '\n') {
				lines.add(line);
				line = "";
				LineAdded = true;
			} else {
				line += DisplayText.charAt(k);
				LineAdded = false;
			}
		}
		if (!LineAdded) {										// Special case for line
			lines.add(line);									// without \n
		}
		return lines;
	}

	private void writeTheFile(String fileName) {
		// First ensure the SD Card is available and writable
		if (!MainActivity.checkSDCARD('w')) {								// If can't use SD card, pop up some
			MainActivity.toaster(this,"External Storage not available or not writeable.");	// toast
			return;
		}

		String seps = "^" + File.separatorChar + "+";				// regex for leading slashes
		fileName = fileName.replaceFirst(seps, "");		// remove leading slashes
		String path = "";
		int k = fileName.lastIndexOf(File.separatorChar);			// does name contain a path separator?
		if (k > 0) {												// form is "path/file"
			path = fileName.substring(0, k);						// path is part before last separator
			fileName = fileName.substring(k + 1);					// the filename is the part after the last separator
		}
		fileName = fileName.replaceAll("(?i)(\\.bas)+$", "");		// strip any existing .bas (case-insensitive)
		if (fileName.length() == 0) {								// if no file name
			fileName = "default.bas";								// use the default
		} else {
			fileName += ".bas";										// append single .bas extension
		}

		File dir;
		if (path.length() == 0) {									// not changing directory
			path = ProgramPath;										// get absolute path
		} else {													// directory change
			dir = new File(ProgramPath, path);						// add new path element(s) to absolute path
			try { path = dir.getCanonicalPath(); }					// resolve new path
			catch (IOException e) { path = dir.getAbsolutePath(); }	// if error just fix slashes
		}
		dir = new File(path);

		if (path.endsWith(MainActivity.SAMPLES_DIR)) {						// don't save in sample programs directory
			path = dir.getParent();
			dir = new File(path);
		}
		if (!dir.exists()) { dir.mkdirs(); }						// make the dirs if needed

		File file = new File(path, fileName);

		// Now dir and file are File objects
		// for Strings path and path/fileName.

		boolean success = false;
		IOException ex = null;
		if (dir.exists() && dir.canWrite()) {						// good to go
			ArrayList<String> lines = captureProgram();				// copy the program to a String array

			FileWriter writer = null;
			try {
				file.createNewFile();
				writer = new FileWriter(file);						// write the program to the file
				for (String line : lines) {
					writer.write(line + '\n');
				}
				success = true;
			} catch (IOException e) {
				ex = e;
			} finally {
				if (writer != null) {
					try { writer.flush(); } catch (IOException e) { ex = e; }
					try { writer.close(); } catch (IOException e) { ex = e; }
				}
			}
		}

		if (success) {
			// Save bas path after making it relative to basica/source
			Run.running_bas = MainActivity.getRelativePath(file.getPath(), MainActivity.getSourcePath(null));

			ProgramPath = path;									// record new path
			ProgramFileName = fileName;							// and file name

			String display = getDisplayPath(file.getPath());
			MainActivity.toaster(this,"Saved " + display);			// notify the user

			setTitle(ProgramFileName);
			InitialProgramSize = mText.length();				// reset initial program size
			Saved = true;										// indicate the program has been saved
		} else {
			String msg = "File not saved: " + ((ex == null) ? path : ex.getMessage());
			MainActivity.toaster(this,msg);
		}
	} // writeTheFile

	private void doAfterSave(Action afterSave) {
		switch (afterSave) {
		case NONE:											// No action needed
			break;
		case LOAD:											// if diverted from Doing Load
			loadFile(false);								// then go do load, but don't run
			break;
		case RUN:											// if diverted from Doing Run
			Run();											// then go do run
			break;
		case LOAD_RUN:										// if diverted from Doing LOAD_RUN
			loadFile(true);									// then go do load, then run
			break;
		case CLEAR:											// if diverted from Doing Clear
			clearProgram();									// then go do clear
			break;
		case EXIT:											// if diverted from Doing Exit
			ftpServer.FtpController.shutdown(this);			// Refs #2: Stop FTP server & clear notification on exit
			finish();										// then exit
			break;
		}
	}

	private void waitMessage(String title, String msg)						// -humpty: msg is now generic
	{
		AlertDialog.Builder alt_bld = new AlertDialog.Builder(this);		// using a dialog box.

		alt_bld.setMessage(msg)
		.setCancelable(false)												// Do not allow user BACK key out of dialog

		// The click listeners ****************************

		.setPositiveButton("OK", new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int id) {
				dialog.cancel();
				return;
			}
		});

		// End of click listeners ****************************************

		AlertDialog alert = alt_bld.create();								// Display the dialog
		alert.setTitle(title);
		alert.show();
	}//_waitMessage

	void subMessage (int action, int delay, String msg)
	{
		if (action==1) msg = "basica v" + getString(R.string.version);
		final String text = msg;
		new Handler().postDelayed (new Runnable(){
			@Override
			public void run()
			{
				if (mTvSubtitle != null) mTvSubtitle.setText(text);
			}
		}, delay*1000);
	}//_subMessage

	void dismissAutoComplete() {
		if (mAutoComplete != null) {
			mAutoComplete.dismiss();
		}
	}

	// *************************** Static utilities for LOAD/SAVE/DELETE **************************

	public static String getDisplayPath(String path) {
		File pathFile = new File(path);
		try { path = pathFile.getCanonicalPath(); }
		catch (IOException ex) { path = pathFile.getAbsolutePath(); }
		// mHomePath is absolute path to "rfo-basic",
		// mAltHomePath is absolute path through "legacy" (if applicable)
		// mBasePathAndSep is its parent plus a trailing "/".
		if (path.startsWith(mHomePath)) {					// if starts with home path
			path = path.substring(mBasePathAndSep.length());	// clip off base path and "/"
		} else if ((mAltHomePath != null) && path.startsWith(mAltHomePath)) {
			path = path.substring(mAltBasePathAndSep.length());	// ditto alt path
		}														// else leave absolute path
		return path;
	}

	public static boolean isMarkedDir(String name) {
		return name.endsWith(DIR_MARK);
	}

	public static String addDirMark(String name) {
		return name + DIR_MARK;
	}

	public static String stripDirMark(String name) {
		int k = name.length() - DIR_MARK.length();
		return name.substring(0, k);
	}

	public static String goUp(String path) {			// change path to go up the directory tree
//		String path = new File(path).getParent();
//		if (path == null) { path = SEPARATOR; }			// no parent: assume absolute path and set to root
//		return path;

//		File parent = new File(path, "..");				// -humpty 0300 more tests for failures
		try												// on failure, return the same path, DON'T MOVE !
		{
		 File parent = new File(path).getParentFile();	// -humpty 0300 more tests for failures
		 if (parent==null) return path;					// cannot go there
		 if (!parent.isDirectory()) return path;		// not a directory
		 if (parent.list() == null) return path;		// is a directory but I/O error or no permissions
		 return parent.getPath();						// else success
		}
		catch (SecurityException ex) {};
		return path;									// failed
	}

	public static String quote(String str) {
		return '\"' + str + '\"';
	}

	// *************************** Misc Static utilities **************************
//	private static void hideKeyboard()
//	{
//		InputMethodManager imm = (InputMethodManager) cx.getSystemService(Context.INPUT_METHOD_SERVICE);
//		InputMethodManager imm = (InputMethodManager) getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
//		imm.hideSoftInputFromWindow(mText.getWindowToken(), 0);
//	}//_hideKeyboard

}//_Editor class
