package vn.hocngoaingu.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.view.View;

public final class KanaGlyphView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect bounds = new Rect();
    private final float textSizePx;
    private final String glyph;

    public KanaGlyphView(Context context, String glyph, float textSizeSp, int color, boolean bold) {
        super(context);
        this.glyph = glyph;
        textSizePx = textSizeSp * getResources().getDisplayMetrics().scaledDensity;
        paint.setColor(color);
        paint.setTextSize(textSizePx);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        paint.setTextSize(textSizePx);
        paint.getTextBounds(glyph, 0, glyph.length(), bounds);
        float availableWidth = Math.max(1f, getWidth() - getPaddingLeft() - getPaddingRight());
        float availableHeight = Math.max(1f, getHeight() - getPaddingTop() - getPaddingBottom());
        float scale = Math.min(1f, Math.min(
                availableWidth / Math.max(1, bounds.width()),
                availableHeight / Math.max(1, bounds.height())));
        paint.setTextSize(textSizePx * scale);
        paint.getTextBounds(glyph, 0, glyph.length(), bounds);
        float x = getPaddingLeft() + availableWidth / 2f - (bounds.left + bounds.right) / 2f;
        float baseline = getPaddingTop() + availableHeight / 2f - (bounds.top + bounds.bottom) / 2f;
        canvas.drawText(glyph, x, baseline, paint);
    }
}
