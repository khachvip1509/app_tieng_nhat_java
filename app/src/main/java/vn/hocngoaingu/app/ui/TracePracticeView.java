package vn.hocngoaingu.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public final class TracePracticeView extends View {
    private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint samplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path userPath = new Path();
    private String sample = "あ";

    public TracePracticeView(Context context) {
        super(context);
        init();
    }

    public TracePracticeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        guidePaint.setColor(Color.rgb(226, 225, 238));
        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(2f);
        guidePaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{8f, 8f}, 0f));
        samplePaint.setColor(Color.rgb(214, 211, 235));
        samplePaint.setTextSize(170f);
        samplePaint.setTextAlign(Paint.Align.CENTER);
        strokePaint.setColor(Color.rgb(98, 87, 201));
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(12f);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        setBackgroundColor(Color.rgb(255, 255, 255));
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setClickable(true);
    }

    public void setSample(String sample) {
        this.sample = sample;
        invalidate();
    }

    public void clear() {
        userPath.reset();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float size = Math.min(getWidth(), getHeight()) * 0.72f;
        canvas.drawCircle(cx, cy, size / 2f, guidePaint);
        canvas.drawLine(cx - size / 2f, cy, cx + size / 2f, cy, guidePaint);
        canvas.drawLine(cx, cy - size / 2f, cx, cy + size / 2f, guidePaint);
        canvas.drawText(sample, cx, cy - (samplePaint.ascent() + samplePaint.descent()) / 2f, samplePaint);
        canvas.drawPath(userPath, strokePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            userPath.moveTo(x, y);
            invalidate();
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            userPath.lineTo(x, y);
            invalidate();
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            performClick();
            return true;
        }
        return false;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
