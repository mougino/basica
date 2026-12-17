/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.view.animation.LinearInterpolator;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ScrollView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import java.util.Random;

public class About extends Activity {
	private static final String LOGTAG = "About";
    private int logoTapCount = 0;
    private long lastLogoTapTime = 0;
    private ValueAnimator bounceAnimator;
    private float velX, velY;
    private final Random rnd = new Random();


	private void applyThemeColors() {
		boolean dark = Settings.isDarkMode(this);
		int barBg        = dark ? 0xFF000000 : 0xFFEDF2F7;
		int bodyBg       = dark ? 0xFF161B22 : 0xFFF8FAFC;
		int btnBg        = dark ? 0xFF2B3340 : 0xFFDCE5EF;
		int titleColor   = dark ? 0xFFE6EDF3 : 0xFF1A2230;
		int subTextColor = dark ? 0xFF94A3B8 : 0xFF475569;
		int accentColor  = dark ? 0xFF38BDF8 : 0xFF0E8A9E;
		int dividerColor = dark ? 0xFF2D3139 : 0xFFCBD5E1;

		findViewById(R.id.aboutRoot).setBackgroundColor(barBg);
		findViewById(R.id.aboutHeader).setBackgroundColor(barBg);
		findViewById(R.id.aboutFooter).setBackgroundColor(barBg);
		findViewById(R.id.aboutBodyScroll).setBackgroundColor(bodyBg);
		findViewById(R.id.aboutDivider).setBackgroundColor(dividerColor);
		findViewById(R.id.aboutFooterDivider).setBackgroundColor(dividerColor);

		MainActivity.styleRoundIconButton(this, (android.widget.ImageButton) findViewById(R.id.btnAboutBack));

		((TextView) findViewById(R.id.tvAboutTitle)).setTextColor(titleColor);
		((TextView) findViewById(R.id.tvAboutSubtitle)).setTextColor(accentColor);
		((TextView) findViewById(R.id.about_tv1)).setTextColor(subTextColor);
		((TextView) findViewById(R.id.about_tv2)).setTextColor(subTextColor);
		((TextView) findViewById(R.id.about_privacy)).setTextColor(subTextColor);

		int[] btnIds = {
			R.id.about_btn_license,
			R.id.about_btn_homepage,
			R.id.about_btn_forum,
			R.id.about_btn_source
		};
		for (int id : btnIds) {
			Button b = (Button) findViewById(id);
			b.setBackgroundColor(btnBg);
			b.setTextColor(titleColor);
		}
	}

    @Override
	@SuppressWarnings("deprecation")
    public void onBackPressed() {
        FrameLayout overlay = (FrameLayout) findViewById(R.id.easterEggOverlay);
        if (overlay != null && overlay.getVisibility() == View.VISIBLE) {
            stopEasterEgg(overlay);
            return;
        }
        super.onBackPressed();
    }

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setRequestedOrientation(Settings.getScreenOrientation(this));
		MainActivity.installOnBackPressed(this);

		setContentView(R.layout.about);

		findViewById(R.id.btnAboutBack).setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});

		final String version = "v" + getString(R.string.version);
		TextView tv1 = (TextView) findViewById(R.id.about_tv1);
		tv1.setText(version);

		setupLicenseButton(R.id.about_btn_license, version);
		setupButton(R.id.about_btn_homepage, "https://mougino.pages-perso.free.fr/basica/");
		setupButton(R.id.about_btn_forum,    "https://mougino.pages-perso.free.fr/basica/forum/");
		setupButton(R.id.about_btn_source,   "https://github.com/mougino/basica");

		applyThemeColors();
		MainActivity.applySystemBarTheme(this, !Settings.isDarkMode(this));
        setupEasterEgg();
	}

    @Override
    protected void onPause() {
        super.onPause();
        // Clean up animation if user leaves the activity
        FrameLayout overlay = (FrameLayout) findViewById(R.id.easterEggOverlay);
        if (overlay != null && overlay.getVisibility() == View.VISIBLE) {
            stopEasterEgg(overlay);
        }
    }

	private void setupEasterEgg() {
        ImageView logoLabel = (ImageView) findViewById(R.id.about_logo_label);
        final FrameLayout overlay = (FrameLayout) findViewById(R.id.easterEggOverlay);
        final ImageView bouncingLogo = (ImageView) findViewById(R.id.bouncingLogo);

        logoLabel.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                // Reset counter if more than 1.5 seconds pass between taps
                if (now - lastLogoTapTime > 1500) {
                    logoTapCount = 0;
                }
                lastLogoTapTime = now;
                logoTapCount++;

                if (logoTapCount >= 6) {
                    logoTapCount = 0;
                    startEasterEgg(overlay, bouncingLogo);
                }
            }
        });

        // Tap anywhere on the screensaver to close it
        overlay.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                stopEasterEgg(overlay);
            }
        });
    }

    private void startEasterEgg(final FrameLayout overlay, final ImageView logo) {
        Toast.makeText(this, R.string.hello, Toast.LENGTH_SHORT).show();

        boolean dark = Settings.isDarkMode(this);
        overlay.setBackgroundColor(dark ? 0xFF000000 : 0xFFFFFFFF);
        overlay.setVisibility(View.VISIBLE);

        // Start with the original un-tinted logo
        logo.clearColorFilter();

        overlay.post(new Runnable() {
            @Override
            public void run() {
                int containerW = overlay.getWidth();
                int containerH = overlay.getHeight();
                int logoW = logo.getWidth();
                int logoH = logo.getHeight();

                if (containerW <= logoW || containerH <= logoH) return;

                logo.setX(rnd.nextInt(containerW - logoW));
                logo.setY(rnd.nextInt(containerH - logoH));

                // 3x slower speed (~1.33dp per frame)
                float speed = (4f / 3f) * getResources().getDisplayMetrics().density;
                velX = rnd.nextBoolean() ? speed : -speed;
                velY = rnd.nextBoolean() ? speed : -speed;

                if (bounceAnimator != null) {
                    bounceAnimator.cancel();
                }

                bounceAnimator = ValueAnimator.ofFloat(0f, 1f);
                bounceAnimator.setRepeatCount(ValueAnimator.INFINITE);
                bounceAnimator.setDuration(1000L);
                bounceAnimator.setInterpolator(new LinearInterpolator());
                bounceAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        float nextX = logo.getX() + velX;
                        float nextY = logo.getY() + velY;

                        int maxX = overlay.getWidth() - logo.getWidth();
                        int maxY = overlay.getHeight() - logo.getHeight();
                        boolean hitWall = false;

                        if (nextX <= 0) {
                            nextX = 0;
                            velX = Math.abs(velX);
                            hitWall = true;
                        } else if (nextX >= maxX) {
                            nextX = maxX;
                            velX = -Math.abs(velX);
                            hitWall = true;
                        }

                        if (nextY <= 0) {
                            nextY = 0;
                            velY = Math.abs(velY);
                            hitWall = true;
                        } else if (nextY >= maxY) {
                            nextY = maxY;
                            velY = -Math.abs(velY);
                            hitWall = true;
                        }

                        if (hitWall) {
                            applyRandomTint(logo, Settings.isDarkMode(About.this));
                        }

                        logo.setX(nextX);
                        logo.setY(nextY);
                    }
                });
                bounceAnimator.start();
            }
        });
    }

    private void applyRandomTint(ImageView logo, boolean darkMode) {
        float hue = rnd.nextFloat() * 360f;
        float saturation = 0.75f;
        // MULTIPLY darkens underlying pixels, so keep value high (0.85 - 1.0)
        float value = darkMode ? 1.0f : 0.85f;
        int color = Color.HSVToColor(new float[]{hue, saturation, value});
        logo.setColorFilter(color, PorterDuff.Mode.MULTIPLY);
    }

    private void stopEasterEgg(FrameLayout overlay) {
        if (bounceAnimator != null) {
            bounceAnimator.cancel();
            bounceAnimator = null;
        }
        ImageView logo = (ImageView) findViewById(R.id.bouncingLogo);
        if (logo != null) {
            logo.clearColorFilter();
        }
        overlay.setVisibility(View.GONE);
    }

	private void setupLicenseButton(int id, final String version) {
		Button btn = (Button) findViewById(id);
		btnSetText(btn);
		btn.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				showLicenseDialog(version);
			}
		});
	}

	private void showLicenseDialog(String version) {
		String assetPath = "basica/source/sample programs/00_" + version + " readme.bas";
		StringBuilder sb = new StringBuilder();
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new InputStreamReader(getAssets().open(assetPath), "UTF-8"));
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.replaceFirst("^\\s*['\"]*\\s*", "");
				sb.append(line).append('\n');
			}
		} catch (IOException e) {
			sb.append("GNU General Public License v3 (http://gnu.org)\n\n")
			  .append("Could not load ").append(assetPath);
		} finally {
			if (reader != null) {
				try { reader.close(); } catch (IOException ignored) {}
			}
		}

		boolean dark = Settings.isDarkMode(this);
		int pad = (int) (16 * getResources().getDisplayMetrics().density);

		ScrollView scroll = new ScrollView(this);
		scroll.setBackgroundColor(dark ? 0xFF161B22 : 0xFFF8FAFC);

		TextView tv = new TextView(this);
		tv.setText(sb.toString());
		tv.setTypeface(Typeface.MONOSPACE);
		tv.setTextSize(12f);
		tv.setTextColor(dark ? 0xFFE6EDF3 : 0xFF1A2230);
		tv.setPadding(pad, pad, pad, pad);
		tv.setTextIsSelectable(true);
		scroll.addView(tv);

		new AlertDialog.Builder(this, dark ? AlertDialog.THEME_HOLO_DARK : AlertDialog.THEME_HOLO_LIGHT)
			.setTitle(getString(R.string.about_text_btn_license) + " (" + version + ")")
			.setView(scroll)
			.setPositiveButton(android.R.string.ok, null)
			.show();
	}

    private void setupButton(int id, final String url) {
		Button btn = (Button) findViewById(id);
		btnSetText(btn);
		btn.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				Intent i = new Intent(Intent.ACTION_VIEW);
				i.setData(Uri.parse(url));
				startActivity(i);
			}
		});
	}

	private void btnSetText(Button btn) {
		String btnText = btn.getText().toString();
		int pos = btnText.indexOf('\n');
		if (pos > 0) {
			int len = btnText.length();
			Spannable span = new SpannableString(btnText);
			span.setSpan(new RelativeSizeSpan(1.0f), 0, pos, 0);
			span.setSpan(new RelativeSizeSpan(0.8f), pos, len, 0);
			btn.setText(span);
		}
	}
}
