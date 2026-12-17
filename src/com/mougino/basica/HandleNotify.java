/*
 * Copyright (C) 2009 The Android Open Source Project
 * Licensed under the Apache License, Version 2.0 (the "License");
 *      http://www.apache.org/licenses/LICENSE-2.0
 */

package com.mougino.basica;

import android.app.Activity;
import android.os.Bundle;

public class HandleNotify extends Activity
{
	protected void onCreate(Bundle savedInstanceState)
	{
	    super.onCreate(savedInstanceState);

		Bundle extras = getIntent().getExtras();
		if (extras != null && Run.Notified==-1)
		{
			Run.Notified = extras.getInt("requestCode", -1);
		}
		finish();
	}//_onCreate

}//_HandleNotify
