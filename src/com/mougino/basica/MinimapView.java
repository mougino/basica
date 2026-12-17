/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.util.Locale;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.text.Layout;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;

public class MinimapView extends View {

    private EditText mEditor;
    private boolean mDarkMode = false;
    private boolean mIsVisible = false;
    private boolean mIsDragging = false;
    private long mScrollStartMs = 0;

    private final Paint mBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mLensPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mLinePaint = new Paint();
    private final Paint mBadgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mBadgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();
    private final RectF mBadgeRect = new RectF();

    private int[] mLineColors = new int[0];
    private float[] mLineWidths = new float[0];
    private int mTotalLines = 1;
    private int mCurrentDragLine = 1;

    private final Handler mHandler = new Handler();
    private final Runnable mHideRunnable = new Runnable() {
        @Override
        public void run() {
            if (!mIsDragging) {
                hideMinimap();
            }
        }
    };

    public MinimapView(Context context) {
        this(context, null);
    }

    public MinimapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setAlpha(0f);
        mBorderPaint.setStyle(Paint.Style.STROKE);
        mBorderPaint.setStrokeWidth(getResources().getDisplayMetrics().density);
        mBadgeTextPaint.setTextSize(12f * getResources().getDisplayMetrics().scaledDensity);
        mBadgeTextPaint.setFakeBoldText(true);
    }

    public void attachEditor(EditText editor) {
        mEditor = editor;
    }

    public void setDarkMode(boolean dark) {
        mDarkMode = dark;
        invalidate();
    }

    public void notifyEditorScrolled() {
        if (mEditor == null || mEditor.getLayout() == null) return;
        // Only activate bird-view when document is taller than ~2 screens
        int maxScroll = Math.max(0, mEditor.getLayout().getHeight() - mEditor.getHeight());
        if (maxScroll < mEditor.getHeight()) return;

        long now = System.currentTimeMillis();
        if (mScrollStartMs == 0) {
            mScrollStartMs = now;
        } else if (!mIsVisible && (now - mScrollStartMs) >= 1500) {
            showMinimap();
        }

        if (mIsVisible) {
            invalidate();
            scheduleHide(1500);
        }
    }

    private void showMinimap() {
        if (mIsVisible) return;
        mIsVisible = true;
        rebuildMapData();
        animate().alpha(1f).setDuration(180).start();
        invalidate();
    }

    private void hideMinimap() {
        mIsVisible = false;
        mScrollStartMs = 0;
        animate().alpha(0f).setDuration(250).start();
    }

    private void scheduleHide(long delayMs) {
        mHandler.removeCallbacks(mHideRunnable);
        mHandler.postDelayed(mHideRunnable, delayMs);
    }

    public void rebuildMapData() {
        if (mEditor == null || mEditor.getText() == null) return;
        String src = mEditor.getText().toString();
        String[] lines = src.split("\n", -1);
        mTotalLines = Math.max(1, lines.length);

        int maxSamples = 320;
        int count = Math.min(mTotalLines, maxSamples);
        mLineColors = new int[count];
        mLineWidths = new float[count];

        int colComment = mDarkMode ? 0xFF6E7681 : 0xFF94A3B8;
        int colLabel   = mDarkMode ? 0xFFFBBF24 : 0xFFD97706;
        int colKeyword = mDarkMode ? 0xFF38BDF8 : 0xFF0284C7;
        int colCode    = mDarkMode ? 0xFF8B949E : 0xFF475569;

        for (int i = 0; i < count; i++) {
            int srcIdx = (int) ((long) i * mTotalLines / count);
            String line = lines[srcIdx];
            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                mLineWidths[i] = 0f;
                continue;
            }
            mLineWidths[i] = Math.min(1f, line.length() / 60f);

            String upper = trimmed.toUpperCase(Locale.US);
            if (trimmed.startsWith("'") || upper.startsWith("REM")) {
                mLineColors[i] = colComment;
            } else if (trimmed.indexOf(':') > 0 && !trimmed.contains(" ")
                    && !trimmed.contains("=")) {
                mLineColors[i] = colLabel;
            } else if (upper.startsWith("FN.") || upper.startsWith("GR.")
                    || upper.startsWith("IF ") || upper.startsWith("FOR ")
                    || upper.startsWith("DO") || upper.startsWith("WHILE ")) {
                mLineColors[i] = colKeyword;
            } else {
                mLineColors[i] = colCode;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mEditor == null || mEditor.getLayout() == null) return false;

        int action = event.getActionMasked();
        // Ignore touches when invisible unless user explicitly touches the far-right 20dp edge
        float d = getResources().getDisplayMetrics().density;
        if (!mIsVisible && action == MotionEvent.ACTION_DOWN) {
            if (event.getX() < getWidth() - (20 * d)) return false;
            showMinimap();
        }
        if (!mIsVisible) return false;

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                mIsDragging = true;
                mHandler.removeCallbacks(mHideRunnable);
                scrubToY(event.getY());
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mIsDragging = false;
                scheduleHide(1500);
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void scrubToY(float touchY) {
        Layout layout = mEditor.getLayout();
        if (layout == null) return;

        float ratio = Math.max(0f, Math.min(1f, touchY / Math.max(1f, getHeight())));
        int totalH = layout.getHeight();
        int viewH = mEditor.getHeight();
        int maxScroll = Math.max(0, totalH - viewH);

        int targetScrollY = (int) (ratio * maxScroll);
        mEditor.scrollTo(mEditor.getScrollX(), targetScrollY);

        int lineIdx = layout.getLineForVertical(targetScrollY + viewH / 2);
        mCurrentDragLine = Math.min(mTotalLines, lineIdx + 1);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!mIsVisible || mEditor == null || mEditor.getLayout() == null) return;

        float d = getResources().getDisplayMetrics().density;
        float stripW = 44 * d;
        float left = getWidth() - stripW;
        float top = 0f;
        float right = getWidth();
        float bottom = getHeight();

        // 1. Minimap background & left border
        mBgPaint.setColor(mDarkMode ? 0xE6161B22 : 0xE6F1F5F9);
        canvas.drawRect(left, top, right, bottom, mBgPaint);

        mBorderPaint.setColor(mDarkMode ? 0xFF30363D : 0xFFCBD5E1);
        canvas.drawLine(left, top, left, bottom, mBorderPaint);

        // 2. Miniature code lines
        int count = mLineColors.length;
        if (count > 0) {
            float stepY = bottom / count;
            float barH = Math.max(1.2f * d, stepY * 0.7f);
            float padX = 5 * d;
            float maxBarW = stripW - (padX * 2);

            for (int i = 0; i < count; i++) {
                if (mLineWidths[i] <= 0f) continue;
                mLinePaint.setColor(mLineColors[i]);
                float y = i * stepY;
                canvas.drawRect(left + padX, y,
                        left + padX + (maxBarW * mLineWidths[i]), y + barH, mLinePaint);
            }
        }

        // 3. Viewport lens rectangle
        Layout layout = mEditor.getLayout();
        float totalH = Math.max(1f, layout.getHeight());
        float viewH = mEditor.getHeight();
        float scrollY = mEditor.getScrollY();

        float lensTop = (scrollY / totalH) * bottom;
        float lensH = Math.max(24 * d, (viewH / totalH) * bottom);
        if (lensTop + lensH > bottom) lensTop = bottom - lensH;

        mLensPaint.setColor(mDarkMode ? 0x3338BDF8 : 0x260284C7);
        mRect.set(left + 2 * d, lensTop, right - 2 * d, lensTop + lensH);
        canvas.drawRoundRect(mRect, 4 * d, 4 * d, mLensPaint);

        // 4. Floating line badge while dragging
        if (mIsDragging) {
            String label = "Line " + mCurrentDragLine + " / " + mTotalLines;
            float textW = mBadgeTextPaint.measureText(label);
            float padH = 10 * d;
            float badgeW = textW + padH * 2;
            float badgeH = 28 * d;
            float badgeRight = left - 8 * d;
            float badgeLeft = badgeRight - badgeW;
            float badgeTop = Math.max(8 * d,
                    Math.min(lensTop + (lensH - badgeH) / 2f, bottom - badgeH - 8 * d));

            mBadgeRect.set(badgeLeft, badgeTop, badgeRight, badgeTop + badgeH);
            mBadgeBgPaint.setColor(mDarkMode ? 0xFF1E293B : 0xFF0F172A);
            canvas.drawRoundRect(mBadgeRect, 6 * d, 6 * d, mBadgeBgPaint);

            mBadgeTextPaint.setColor(0xFFFFFFFF);
            float textY = badgeTop + (badgeH / 2f)
                    - ((mBadgeTextPaint.descent() + mBadgeTextPaint.ascent()) / 2f);
            canvas.drawText(label, badgeLeft + padH, textY, mBadgeTextPaint);
        }
    }
}
