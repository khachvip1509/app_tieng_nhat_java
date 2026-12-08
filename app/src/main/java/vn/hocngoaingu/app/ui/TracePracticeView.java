package vn.hocngoaingu.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Rect;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.graphics.PathParser;

import java.util.ArrayList;
import java.util.List;

public final class TracePracticeView extends View {
    private static final long STROKE_ANIMATION_DURATION_MS = 700L;
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint samplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokeNumberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokeNumberBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect sampleBounds = new Rect();
    private final List<Path> guidePaths = new ArrayList<>();
    private final List<List<StrokeOrderScorer.Point>> guidePoints = new ArrayList<>();
    private final List<Path> userPaths = new ArrayList<>();
    private final List<List<StrokeOrderScorer.Point>> userStrokes = new ArrayList<>();
    private String sample = "あ";
    private Path activePath;
    private List<StrokeOrderScorer.Point> activeStroke;
    private boolean guideVisible;
    private boolean guidePlaying;
    private long guideStartedAt;
    private AssessmentListener assessmentListener;

    public TracePracticeView(Context context) {
        super(context);
        init();
    }

    public TracePracticeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        guidePaint.setColor(Color.rgb(98, 87, 201));
        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(3.2f);
        guidePaint.setStrokeCap(Paint.Cap.ROUND);
        guidePaint.setStrokeJoin(Paint.Join.ROUND);
        gridPaint.setColor(Color.rgb(226, 225, 238));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2f);
        gridPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{8f, 8f}, 0f));
        samplePaint.setColor(Color.rgb(214, 211, 235));
        samplePaint.setTextAlign(Paint.Align.LEFT);
        strokePaint.setColor(Color.rgb(98, 87, 201));
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(12f);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokeNumberPaint.setColor(Color.WHITE);
        strokeNumberPaint.setTextAlign(Paint.Align.CENTER);
        strokeNumberPaint.setTextSize(11f);
        strokeNumberBackgroundPaint.setColor(Color.rgb(98, 87, 201));
        strokeNumberBackgroundPaint.setStyle(Paint.Style.FILL);
        setBackgroundColor(Color.WHITE);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setClickable(true);
    }

    public void setSample(String sample) {
        this.sample = sample;
        invalidate();
    }

    public void setStrokeData(List<String> pathData) {
        guidePaths.clear();
        guidePoints.clear();
        for (String data : pathData) {
            Path path = PathParser.createPathFromPathData(data);
            if (path == null) {
                throw new IllegalArgumentException("Invalid kana stroke path: " + data);
            }
            List<StrokeOrderScorer.Point> points = samplePath(path);
            if (points.isEmpty()) {
                throw new IllegalArgumentException("Kana stroke path has no drawable points");
            }
            guidePaths.add(path);
            guidePoints.add(points);
        }
        clear();
    }

    public void setOnAssessmentListener(AssessmentListener listener) {
        assessmentListener = listener;
    }

    public void clear() {
        userPaths.clear();
        userStrokes.clear();
        activePath = null;
        activeStroke = null;
        guideVisible = false;
        guidePlaying = false;
        notifyAssessmentChanged();
        invalidate();
    }

    public void playStrokeOrder() {
        if (guidePaths.isEmpty()) return;
        guideVisible = true;
        guidePlaying = true;
        guideStartedAt = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float size = Math.min(getWidth(), getHeight()) * 0.72f;
        canvas.drawCircle(cx, cy, size / 2f, gridPaint);
        canvas.drawLine(cx - size / 2f, cy, cx + size / 2f, cy, gridPaint);
        canvas.drawLine(cx, cy - size / 2f, cx, cy + size / 2f, gridPaint);
        drawSample(canvas, cx, cy);

        for (Path path : userPaths) canvas.drawPath(path, strokePaint);
        if (activePath != null) canvas.drawPath(activePath, strokePaint);
        if (guideVisible) drawStrokeGuide(canvas, size);
    }

    private void drawSample(Canvas canvas, float cx, float cy) {
        float maximumSize = Math.min(getWidth(), getHeight()) * 0.52f;
        samplePaint.setTextSize(maximumSize);
        samplePaint.getTextBounds(sample, 0, sample.length(), sampleBounds);
        float fit = Math.min(
                getWidth() * 0.64f / Math.max(1, sampleBounds.width()),
                getHeight() * 0.64f / Math.max(1, sampleBounds.height()));
        samplePaint.setTextSize(maximumSize * Math.min(1f, fit));
        samplePaint.getTextBounds(sample, 0, sample.length(), sampleBounds);
        float x = cx - (sampleBounds.left + sampleBounds.right) / 2f;
        float baseline = cy - (sampleBounds.top + sampleBounds.bottom) / 2f;
        canvas.drawText(sample, x, baseline, samplePaint);
    }

    private void drawStrokeGuide(Canvas canvas, float size) {
        long elapsed = SystemClock.uptimeMillis() - guideStartedAt;
        int activeIndex = (int) (elapsed / STROKE_ANIMATION_DURATION_MS);
        float progress = (elapsed % STROKE_ANIMATION_DURATION_MS)
                / (float) STROKE_ANIMATION_DURATION_MS;
        if (activeIndex >= guidePaths.size()) {
            guidePlaying = false;
            activeIndex = guidePaths.size() - 1;
            progress = 1f;
        }

        float scale = size / 109f;
        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        canvas.save();
        canvas.translate(left, top);
        canvas.scale(scale, scale);
        for (int index = 0; index < guidePaths.size(); index++) {
            if (!guidePlaying || index < activeIndex) {
                canvas.drawPath(guidePaths.get(index), guidePaint);
            } else if (index == activeIndex) {
                PathMeasure measure = new PathMeasure(guidePaths.get(index), false);
                Path visiblePath = new Path();
                measure.getSegment(0, measure.getLength() * progress, visiblePath, true);
                canvas.drawPath(visiblePath, guidePaint);
            }
            drawStrokeNumber(canvas, guidePaths.get(index), index + 1,
                    guidePlaying && index == activeIndex);
        }
        canvas.restore();
        if (guidePlaying) postInvalidateOnAnimation();
    }

    private void drawStrokeNumber(Canvas canvas, Path path, int number, boolean active) {
        PathMeasure measure = new PathMeasure(path, false);
        float[] position = new float[2];
        if (!measure.getPosTan(0f, position, null)) return;
        float radius = 6.5f;
        strokeNumberBackgroundPaint.setColor(active
                ? Color.rgb(98, 87, 201) : Color.rgb(145, 137, 206));
        canvas.drawCircle(position[0], position[1], radius, strokeNumberBackgroundPaint);
        Paint.FontMetrics metrics = strokeNumberPaint.getFontMetrics();
        float baseline = position[1] - (metrics.ascent + metrics.descent) / 2f;
        canvas.drawText(String.valueOf(number), position[0], baseline, strokeNumberPaint);
    }

    private List<StrokeOrderScorer.Point> samplePath(Path path) {
        List<StrokeOrderScorer.Point> points = new ArrayList<>();
        PathMeasure measure = new PathMeasure(path, false);
        float length = measure.getLength();
        if (length <= 0f) return points;
        int count = 40;
        float[] position = new float[2];
        for (int index = 0; index < count; index++) {
            float distance = length * index / (count - 1);
            if (measure.getPosTan(distance, position, null)) {
                points.add(new StrokeOrderScorer.Point(position[0], position[1]));
            }
        }
        return points;
    }

    private void notifyAssessmentChanged() {
        if (assessmentListener == null || guidePoints.isEmpty()) return;
        assessmentListener.onAssessmentChanged(
                StrokeOrderScorer.evaluate(guidePoints, userStrokes));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            guideVisible = false;
            guidePlaying = false;
            activePath = new Path();
            activePath.moveTo(x, y);
            activeStroke = new ArrayList<>();
            addPoint(x, y);
            userPaths.add(activePath);
            userStrokes.add(activeStroke);
            invalidate();
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_MOVE && activePath != null) {
            for (int historyIndex = 0; historyIndex < event.getHistorySize(); historyIndex++) {
                addPoint(event.getHistoricalX(historyIndex), event.getHistoricalY(historyIndex));
            }
            addPoint(x, y);
            invalidate();
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP && activePath != null) {
            addPoint(x, y);
            activePath = null;
            activeStroke = null;
            notifyAssessmentChanged();
            invalidate();
            performClick();
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_CANCEL && activePath != null) {
            userPaths.remove(activePath);
            userStrokes.remove(activeStroke);
            activePath = null;
            activeStroke = null;
            notifyAssessmentChanged();
            invalidate();
            return true;
        }
        return false;
    }

    private void addPoint(float x, float y) {
        if (activeStroke == null || activePath == null) return;
        if (!activeStroke.isEmpty()) {
            StrokeOrderScorer.Point last = activeStroke.get(activeStroke.size() - 1);
            if (Math.hypot(last.x - x, last.y - y) < 2f) return;
        }
        activePath.lineTo(x, y);
        float size = Math.min(getWidth(), getHeight()) * 0.72f;
        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        activeStroke.add(new StrokeOrderScorer.Point(
                (x - left) * 109f / size,
                (y - top) * 109f / size));
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    public interface AssessmentListener {
        void onAssessmentChanged(StrokeOrderScorer.Result result);
    }
}
