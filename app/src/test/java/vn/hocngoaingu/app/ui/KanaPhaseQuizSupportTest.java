package vn.hocngoaingu.app.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import vn.hocngoaingu.app.data.model.KanaEntry;

public class KanaPhaseQuizSupportTest {
    private final List<KanaEntry> entries = Arrays.asList(
            new KanaEntry("Âm đục", "z", 1, "じ", "ji"),
            new KanaEntry("Âm đục", "d", 1, "ぢ", "ji"),
            new KanaEntry("Âm đục", "z", 2, "ず", "zu"),
            new KanaEntry("Âm đục", "d", 2, "づ", "zu"),
            new KanaEntry("Âm ghép", "k", 0, "きゃ", "kya"),
            new KanaEntry("Âm ghép", "sh", 0, "しゃ", "sha"));

    @Test
    public void romajiToKanaQuestionsExcludeAmbiguousReadings() {
        List<KanaEntry> pool = KanaPhaseQuizSupport.questionPool(entries, true);

        assertEquals(4, pool.size());
        assertEquals(4, new HashSet<>(pool.stream()
                .map(KanaEntry::getRomaji).collect(java.util.stream.Collectors.toList())).size());
        assertEquals("じ", KanaPhaseQuizSupport.correctAnswer(pool.get(0), true));
    }

    @Test
    public void bothDirectionsProduceFourUniqueChoicesContainingTheAnswer() {
        List<KanaEntry> kanaToRomajiPool = KanaPhaseQuizSupport.questionPool(entries, false);
        List<String> romajiChoices = KanaPhaseQuizSupport.createChoices(
                kanaToRomajiPool, 1, false, 0);
        assertEquals(4, new HashSet<>(romajiChoices).size());
        assertTrue(romajiChoices.contains("ji"));

        List<KanaEntry> romajiToKanaPool = KanaPhaseQuizSupport.questionPool(entries, true);
        List<String> kanaChoices = KanaPhaseQuizSupport.createChoices(
                romajiToKanaPool, 1, true, 1);
        assertEquals(4, new HashSet<>(kanaChoices).size());
        assertTrue(kanaChoices.contains("ず"));
    }
}
