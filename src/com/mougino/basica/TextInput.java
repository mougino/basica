/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;

import android.text.Spanned;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.app.ActionBar;

public class TextInput extends Activity
{
//	private boolean lockReleased;			// safety valve so interpreter doesn't get hung if this
											// instance is destroyed without first releasing the LOCK
	private Button okButton;				// finished button
	private EditText et;					// The EditText TextView
	public static String Str = "";			// the result
	public static String Title = "";
	public static boolean Updated = false;

	public static void initVars()
	{
		Str = "";
		Title = "Text Input";
		Updated = false;
	}//_initVars

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		MainActivity.installOnBackPressed(this);

//		lockReleased = false;

		setContentView(R.layout.text_input);
		getActionBar().hide();
		Astyle.setSystemBars(this);
		Astyle.setStyling (this, Title);

		okButton = (Button) findViewById(R.id.ok_button);	// The buttons

		et = (EditText) findViewById(R.id.the_text);	// The text display area
		et.setText (Str);								// The Editor's display text
		et.setTypeface (Typeface.MONOSPACE);
		et.setSelection (Str.length());
		et.setTextSize(1, Settings.getFont(this));
		Astyle.styleEditText (et);						// apply global theme

		okButton.setOnClickListener(new OnClickListener()	// **** Done Button ****
		{
			public void onClick(View v) {
				Str = et.getText().toString();	// Grab the text that the user is seeing
				Updated = true;
				releaseLock();
				return;
			}
		});
	}//_onCreate

	@Override
	public void onBackPressed()
	{
		releaseLock();
	}//_onBackPressed

	@Override
	protected void onResume()
	{
		Run.setDIALOG = false;
		super.onResume();
	}//_onResume

	public void releaseLock() {
//		if (lockReleased) return;

//		synchronized (Run.LOCK) {
//			Run.mWaitForLock = false;
//			lockReleased = true;
//			Run.LOCK.notify();								// release the lock that Run is waiting for
//		}
		finish();
	}//_releaseLock
}//_TextInput
