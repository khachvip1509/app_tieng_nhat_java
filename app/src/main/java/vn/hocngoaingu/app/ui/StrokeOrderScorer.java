package vn.hocngoaingu.app.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StrokeOrderScorer {
    private static final int SAMPLE_COUNT = 24;
    private static final double SHAPE_SENSITIVITY = 4.5;
    private static final double ORDER_MATCH_THRESHOLD = 0.55;

    private StrokeOrderScorer() {
    }

    public static Result evaluate(List<List<Point>> expected, List<List<Point>> written) {
        if (expected.isEmpty()) return new Result(0, 0, 0, 0);

        int comparedCount = Math.min(expected.size(), written.size());
        double shapeTotal = 0;
        int inOrderCount = 0;
        for (int index = 0; index < comparedCount; index++) {
            double similarity = strokeSimilarity(expected.get(index), written.get(index));
            shapeTotal += similarity;
            if (similarity >= ORDER_MATCH_THRESHOLD) inOrderCount++;
        }

        double shapeScore = shapeTotal / expected.size();
        double countScore = Math.max(0d, 1d
                - Math.abs(expected.size() - written.size()) / (double) expected.size());
        int accuracy = (int) Math.round((shapeScore * 0.8d + countScore * 0.2d) * 100d);
        return new Result(accuracy, written.size(), expected.size(), inOrderCount);
    }

    private static double strokeSimilarity(List<Point> expected, List<Point> written) {
        List<Point> expectedSamples = resample(expected, SAMPLE_COUNT);
        List<Point> writtenSamples = resample(written, SAMPLE_COUNT);
        double distance = 0d;
        for (int index = 0; index < SAMPLE_COUNT; index++) {
            Point first = expectedSamples.get(index);
            Point second = writtenSamples.get(index);
            distance += Math.hypot(first.x - second.x, first.y - second.y);
        }
        double averageDistance = distance / SAMPLE_COUNT / 109d;
        return Math.exp(-SHAPE_SENSITIVITY * averageDistance);
    }

    private static List<Point> resample(List<Point> points, int count) {
        if (points.isEmpty()) {
            List<Point> emptySamples = new ArrayList<>(count);
            for (int index = 0; index < count; index++) emptySamples.add(new Point(0f, 0f));
            return emptySamples;
        }
        if (points.size() == 1) {
            return new ArrayList<>(Collections.nCopies(count, points.get(0)));
        }

        double totalLength = 0d;
        for (int index = 1; index < points.size(); index++) {
            totalLength += distance(points.get(index - 1), points.get(index));
        }
        if (totalLength == 0d) {
            return new ArrayList<>(Collections.nCopies(count, points.get(0)));
        }

        List<Point> result = new ArrayList<>(count);
        int segment = 1;
        double segmentStart = 0d;
        double segmentLength = distance(points.get(0), points.get(1));
        for (int sample = 0; sample < count; sample++) {
            double target = totalLength * sample / (count - 1);
            while (segment < points.size() - 1
                    && segmentStart + segmentLength < target) {
                segmentStart += segmentLength;
                segment++;
                segmentLength = distance(points.get(segment - 1), points.get(segment));
            }
            Point start = points.get(segment - 1);
            Point end = points.get(segment);
            double fraction = segmentLength == 0d ? 0d
                    : Math.min(1d, Math.max(0d, (target - segmentStart) / segmentLength));
            result.add(new Point(
                    (float) (start.x + (end.x - start.x) * fraction),
                    (float) (start.y + (end.y - start.y) * fraction)));
        }
        return result;
    }

    private static double distance(Point first, Point second) {
        return Math.hypot(first.x - second.x, first.y - second.y);
    }

    public static final class Point {
        public final float x;
        public final float y;

        public Point(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    public static final class Result {
        private final int accuracyPercent;
        private final int writtenStrokeCount;
        private final int expectedStrokeCount;
        private final int correctInOrderCount;

        private Result(int accuracyPercent, int writtenStrokeCount,
                       int expectedStrokeCount, int correctInOrderCount) {
            this.accuracyPercent = accuracyPercent;
            this.writtenStrokeCount = writtenStrokeCount;
            this.expectedStrokeCount = expectedStrokeCount;
            this.correctInOrderCount = correctInOrderCount;
        }

        public int getAccuracyPercent() { return accuracyPercent; }
        public int getWrittenStrokeCount() { return writtenStrokeCount; }
        public int getExpectedStrokeCount() { return expectedStrokeCount; }
        public int getCorrectInOrderCount() { return correctInOrderCount; }
    }
}
