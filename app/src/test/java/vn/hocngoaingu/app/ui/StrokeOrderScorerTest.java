package vn.hocngoaingu.app.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class StrokeOrderScorerTest {
    @Test
    public void matchingStrokesReceiveFullCredit() {
        List<List<StrokeOrderScorer.Point>> strokes = twoStrokes();

        StrokeOrderScorer.Result result = StrokeOrderScorer.evaluate(strokes, strokes);

        assertEquals(100, result.getAccuracyPercent());
        assertEquals(2, result.getCorrectInOrderCount());
    }

    @Test
    public void reversedStrokeOrderLowersAccuracyAndOrderCount() {
        List<List<StrokeOrderScorer.Point>> expected = twoStrokes();
        List<List<StrokeOrderScorer.Point>> written = Arrays.asList(
                expected.get(1), expected.get(0));

        StrokeOrderScorer.Result result = StrokeOrderScorer.evaluate(expected, written);

        assertTrue(result.getAccuracyPercent() < 50);
        assertEquals(0, result.getCorrectInOrderCount());
    }

    @Test
    public void missingStrokesCannotReceiveFullCredit() {
        List<List<StrokeOrderScorer.Point>> expected = twoStrokes();

        StrokeOrderScorer.Result result = StrokeOrderScorer.evaluate(
                expected, Collections.singletonList(expected.get(0)));

        assertEquals(50, result.getAccuracyPercent());
        assertEquals(1, result.getWrittenStrokeCount());
    }

    private List<List<StrokeOrderScorer.Point>> twoStrokes() {
        List<StrokeOrderScorer.Point> horizontal = Arrays.asList(
                new StrokeOrderScorer.Point(0f, 0f),
                new StrokeOrderScorer.Point(90f, 0f));
        List<StrokeOrderScorer.Point> vertical = Arrays.asList(
                new StrokeOrderScorer.Point(90f, 0f),
                new StrokeOrderScorer.Point(90f, 90f));
        return Arrays.asList(horizontal, vertical);
    }
}
