package vn.hocngoaingu.app.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import vn.hocngoaingu.app.data.model.KanaEntry;

public final class KanaPhaseQuizSupport {
    private KanaPhaseQuizSupport() {
    }

    public static List<KanaEntry> questionPool(List<KanaEntry> entries, boolean romajiToKana) {
        if (!romajiToKana) return new ArrayList<>(entries);
        List<KanaEntry> uniqueReadings = new ArrayList<>();
        Set<String> seenReadings = new HashSet<>();
        for (KanaEntry entry : entries) {
            if (seenReadings.add(entry.getRomaji())) uniqueReadings.add(entry);
        }
        return uniqueReadings;
    }

    public static String correctAnswer(KanaEntry entry, boolean romajiToKana) {
        return romajiToKana ? entry.getCharacter() : entry.getRomaji();
    }

    public static List<String> createChoices(List<KanaEntry> entries, int targetIndex,
                                             boolean romajiToKana, int rotation) {
        if (entries.size() < 4 || targetIndex < 0 || targetIndex >= entries.size()) {
            throw new IllegalArgumentException("A phase quiz needs at least four valid choices");
        }
        List<String> choices = new ArrayList<>(4);
        choices.add(correctAnswer(entries.get(targetIndex), romajiToKana));
        for (int offset = 1; choices.size() < 4 && offset < entries.size(); offset++) {
            KanaEntry candidate = entries.get((targetIndex + offset) % entries.size());
            String answer = correctAnswer(candidate, romajiToKana);
            if (!choices.contains(answer)) choices.add(answer);
        }
        if (choices.size() != 4) {
            throw new IllegalArgumentException("Could not build four unique quiz choices");
        }
        Collections.rotate(choices, Math.floorMod(rotation, choices.size()));
        return choices;
    }
}
