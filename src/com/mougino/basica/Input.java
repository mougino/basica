/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import android.os.Handler;

import java.util.ArrayList;

import android.content.Context;

import android.app.Activity;

import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;

import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnKeyListener;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.LayoutInflater;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.Gravity;
import android.view.WindowManager;

import android.widget.EditText;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;
import android.widget.FrameLayout;

import android.graphics.Rect;

import android.util.Log;

public class Input					// -humpty 0310 TGet overhaul
{									// use existing console instead of activity

	public static boolean in_TGET = false;		// are we in TGET input ?
	public static View group=null;				// group
	public static TextView label=null;			// label
	public static EditText et=null;				// we carry the view here

	public static String InputString;			// the result
	private static int PromptIndex;
	private static String Prompt;

	private static String undoText  = "";		// undo buffer for illegal changes
	private static int		undoCurs  = 0;		// undo cursor for illegal position
	private static int		undoChar  = ' ';	// undo char for illegal backspace
	private static boolean	undoFlag = false;

	private static TextWatcher				inputTextWatcher 	= null;
	private static OnEditorActionListener	inputActionListener = null;
	private static View.OnClickListener		inputClickListener	= null;
	private static OnKeyListener			inputKeyListener	= null;

	public static ViewGroup topLayout = null;
	public static FrameLayout.LayoutParams gParams =
					new FrameLayout.LayoutParams
						(	FrameLayout.LayoutParams.MATCH_PARENT,
							FrameLayout.LayoutParams.WRAP_CONTENT
						);
//							Gravity.BOTTOM	);

	final static Context cx = MainActivity.mContextMgr.getContext(ContextManager.ACTIVITY_APP);
	final static InputMethodManager imm = (InputMethodManager)
								cx.getSystemService(Context.INPUT_METHOD_SERVICE);

//------------------------------------------
	public static void create_Listeners ()	// create listeners
	{
											// Listen for text changes
		if (inputTextWatcher == null) inputTextWatcher =
		new TextWatcher()
		{
			public void beforeTextChanged(CharSequence s, int start, int count, int after)
			{
				if (!in_TGET) return;
				if (undoFlag) return;		// undo not finished, ignore for now
		
				undoText = s.toString();	// copy the text that was there before
				undoCurs = getCursorPos();	// also save the cursor position
			}
			public void onTextChanged(CharSequence s, int start, int before, int count)
			{
				if (!in_TGET) return;
			}
			public void afterTextChanged(Editable s)
			{
				if (!in_TGET) return;
				if (undoFlag) return;				// not finished undo, ignore

				if	(	!s.toString().startsWith(Prompt)	// if prompt was changed
					||	badCursorPos()						// or cursor before prompt
					)
				{									// then it's illegal
					undoFlag = true;
//					Basic.toaster(cx, "Undo ing");	// debug
					et.setText(undoText);			// restore to what was before
					putCursorAt(undoCurs);			// restore cursor position
					if (badCursorPos()) putCursorAtEnd();
					undoFlag = false;
				}//_if something corrupted
			}
		};//_inputTextWatcher
//-------------------------
										// Listen for Enter events
		if (inputActionListener == null) inputActionListener =
		new OnEditorActionListener()
		{
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event)
			{
				if (!in_TGET) return false;
//				Basic.toaster(null, "Action: "+actionId);	// debug
//				if (event==null)			// null events are probably from soft keyboard
//				{							// Capture all Soft-Enter in an EditText
					if	(  (actionId == EditorInfo.IME_ACTION_DONE)
						 ||(actionId == EditorInfo.IME_ACTION_NEXT)
						)
					{
						handleEOL();
						return true;
					}
//				}//_if event null
				else											 // not null events are
				if (actionId==EditorInfo.IME_ACTION_UNSPECIFIED) // other enter keys
				{
					// Capture other Soft & Hard Enters in multi-line EditTexts
					if (event.getAction() == KeyEvent.ACTION_DOWN)
					{
						return true;				// ignore when key pressed.
					}
					else
					{
						handleEOL();				// consume upon release
						return true;
					}
				}//_IME_ACTION_UNSPECIFIED

				return false;	// pass-through anything that didn't match to system
			}//_onEditorAction
		};//_OnEditorActionListener
//-------------------------
									// Listen for Taps to check cursor position
		if (inputClickListener == null) inputClickListener =
		new View.OnClickListener()
		{
			@Override
			public void onClick(View v)
			{
				if (!in_TGET) return;
//				Basic.toaster(cx, "Tapped");	// debug
				if (badCursorPos() )			// illegal position
				{
				 putCursorAtEnd();				// move cursor to end
				}
			}//_onClick
		};//_OnClickListener

//-------------------------
								// trap the back key = user cancelled
		if (inputKeyListener == null) inputKeyListener =
		new OnKeyListener()
		{
			public boolean onKey(View v, int keyCode, KeyEvent event)
			{
//				Basic.toaster(null, "onKey: "+ keyCode);		// debug
				if (!in_TGET) return false;

				// If the event is a key-up event on the "back" button
				if ((event.getAction() == KeyEvent.ACTION_UP) &&
						(keyCode == KeyEvent.KEYCODE_BACK))
				{
//					Basic.toaster(null, "TGET BackKey");		// debug
					tGet_done(String.valueOf((char)0));		// indicate by NUL
					return true;						// consumed onKey
				}
				return false;				// pass through anything else
			}//_onKey
		};//_onKeyListener
//-------------------------
	}//_create_Listeners
//------------------------------------------
	private static boolean badCursorPos ()			// is the cursor position illegal ?
	{
		int cursor = et.getSelectionStart();

		if (cursor < PromptIndex) return true;		// less than the prompt is not allowed
//		if (cursor != et.getSelectionEnd()) return false; // don't allow selection
//		if (cursor > et.getText().length()) return false; // greater than end (- can't happen)
		return false;
	}
//------------------------------------------
	private static int getCursorPos ()				// get the current cursor position
	{
		return (et.getSelectionStart());
	}
//------------------------------------------
	private static boolean isCursorAtEnd ()			// is the cursor at end of text ?
	{
		return (getCursorPos() == PromptIndex);
	}
//------------------------------------------
	private static void putCursorAt (int i)			// move the cursor to i
	{
		et.setSelection(i); 						// place cursor here
		et.requestFocus();
	}
//------------------------------------------
	private static void putCursorAtEnd ()			// move the cursor to the end of text
	{
		putCursorAt (et.getText().length());		// place cursor at end
	}//_putCursorAtEnd
//------------------------------------------
	private static void handleEOL()					// user pressed ENTER
	{
		String s = et.getText().toString();
		if (PromptIndex < s.length())
			s= s.substring(PromptIndex);			// strip out the prompt
		else s="";									// nothing typed
//		Basic.toaster(cx, "EOL>"+s+","+s.length());	// debug
		tGet_done(s);								// ..leaving the input text
	}//_handleEOL
//------------------------------------------
												// create TGET edittext view
	public static void initView (Activity act)
	{
		LayoutInflater inflater = (LayoutInflater) act.getLayoutInflater();
        View view = inflater.inflate (R.layout.tget, null );

		label = (TextView) view.findViewById (R.id.tget_label);
		label.setFocusable(false);
		label.setText("Label");
		label.setGravity (Gravity.CENTER_HORIZONTAL);	// always centered
		label.setVisibility(View.GONE);				// default is hidden

		et = (EditText) view.findViewById (R.id.tget_text);
		group = view.findViewById (R.id.tget_group);
		topLayout = act.findViewById(R.id.top_layout);

		FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(gParams);
		if (topLayout.getFitsSystemWindows())
			p.gravity = Gravity.BOTTOM;
		else p.gravity = Gravity.TOP;
		group.setLayoutParams(p);

	}//_initView
//------------------------------------------
												// init TGET edittext
	public static void initTGET (String inPrompt, boolean append, int kbType)
	{
		MainActivity.TextStyle style = Run.mConsole.mTextStyle;
		if (!append)							// for sub-commands
		{
			int color = Astyle.titleFG==null?0xFFDEDEDE:Astyle.titleFG;
												// alt 0xFFE1E1E2
			label.setTextColor(color);
			et.setTextColor(color);

			color = Astyle.titleBG==null?0xFF000000:Astyle.titleBG;
												// black (not transparent)
			label.setBackgroundColor(color);
			et.setBackgroundColor(color);
		}
		else									// else console colors
			MainActivity.style_Line (Input.et, style);
//------
		if (InputString==null) InputString="";	// sanity check
		if (!append)							// if not append mode
		{
			et.setGravity (Gravity.CENTER_HORIZONTAL);		// input at center
			label.setText(inPrompt);			// label is prompt
			if (inPrompt.equals(""))
				label.setVisibility(View.GONE);	// no prompt
			else
				label.setVisibility(View.VISIBLE);	// prompt at top
			Prompt = "";
			et.setText (InputString);			// default value
		}
		else									// append mode (regular TGET)
		{
			et.setGravity (Gravity.LEFT);		// input at left
			Prompt = inPrompt;					// Leftside Prompt
			et.setText (Prompt);				// is part of the text
		}
		PromptIndex = Prompt.length();			// points just after the prompt
		undoText = Prompt;						// our undo buffer
		undoCurs = PromptIndex;
//		Basic.toaster(cx, "InitTGET:"+Prompt);	// debug

		create_Listeners ();					// if neccessary, create listeners
		et.setImeOptions(EditorInfo.IME_ACTION_DONE);
//		et.setRawInputType(InputType.TYPE_CLASS_TEXT);
		et.setInputType(kbType);				// keyboard type
												// add listeners
		et.addTextChangedListener (inputTextWatcher);
		et.setOnEditorActionListener (inputActionListener);
		et.setOnClickListener (inputClickListener);
		et.setOnKeyListener (inputKeyListener);

		et.setEnabled (true);				// make sure widget is enabled
		et.setFocusable (true);
		et.setFocusableInTouchMode (true);
		et.setCursorVisible (true);
		et.setVisibility(View.VISIBLE);

		putCursorAtEnd();					// request focus

		et.postDelayed(new Runnable()		// bring up the software keyboard
		{
			@Override
			public void run()
			{
				if (et==null) return;
				imm.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT);
			}
		}, 100);//_postDelayed
	}//_initTGET
//------------------------------------------
	public static void tGet_done (String text)	// tidyup, return text
	{									// text | null=>Stop | "\0"=>backKey

		if (imm!=null)					// bring down keyboard
			imm.hideSoftInputFromWindow(et.getWindowToken(), 0);

		close();						// close widgets
		if (!in_TGET) return;

		in_TGET = false;				// out of TGET
		synchronized (Run.LOCK)
		{
			InputString = text;			// return result
			Run.mWaitForLock = false;	// release the lock that Run is waiting for
			Run.LOCK.notify();
		}
//	Basic.toaster(cx, "Shutdown");		// debug
	}//_tGet_done
//------------------------------------------
	public static void close ()			// close widgets
	{
		if (et==null) return;
										// remove listeners
		et.removeTextChangedListener(inputTextWatcher);
		et.setOnEditorActionListener (null);
		et.setOnClickListener (null);
		et.setOnKeyListener (null);

		et.clearFocus();
		et.setFocusable(false);
		et.setVisibility(View.GONE);
		et.setEnabled(false);

		if (label==null) return;
		label.setVisibility(View.GONE);
	}//_close
//------------------------------------------
	public static void clean ()
	{
		topLayout = null;
		group = null;
		label = null;
		et = null;
		inputTextWatcher 	= null;
		inputActionListener = null;
		inputClickListener	= null;
		inputKeyListener	= null;
	}//_tGet_clean
}//_TGet
