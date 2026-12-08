package vn.hocngoaingu.app.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;
import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.model.VocabularyItem;

public final class SharedPreferencesLearningRepository implements LearningRepository {
    private static final String PREFERENCES_NAME = "kotoba_learning_progress";
    private static final String COMPLETED_UNITS_KEY = "completed_units";

    private final LearningRepository contentRepository;
    private final SharedPreferences preferences;

    public SharedPreferencesLearningRepository(Context context, LearningRepository contentRepository) {
        this.contentRepository = contentRepository;
        preferences = context.getApplicationContext().getSharedPreferences(
                PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public List<LanguageOption> getLanguages() {
        return contentRepository.getLanguages();
    }

    @Override
    public List<StudyUnit> getStudyUnits(String languageCode) {
        return contentRepository.getStudyUnits(languageCode);
    }

    @Override
    public List<KanaEntry> getKanaTable(KanaScript script, boolean advancedOnly) {
        return contentRepository.getKanaTable(script, advancedOnly);
    }

    @Override
    public List<VocabularyItem> getCompoundVocabulary(String languageCode) {
        return contentRepository.getCompoundVocabulary(languageCode);
    }

    @Override
    public EnglishLearningCatalog getEnglishLearningCatalog() {
        return contentRepository.getEnglishLearningCatalog();
    }

    @Override
    public int getCompletedCount(String languageCode) {
        int count = 0;
        for (String id : completedUnits()) {
            if (id.endsWith("-" + languageCode)) count++;
        }
        return count;
    }

    @Override
    public boolean isStudyUnitCompleted(String languageCode, String unitId) {
        return completedUnits().contains(unitId);
    }

    @Override
    public boolean isStudyUnitUnlocked(String languageCode, String unitId) {
        if (!"ja".equals(languageCode)) return true;
        Set<String> completed = completedUnits();
        for (StudyUnit unit : contentRepository.getStudyUnits(languageCode)) {
            if (unit.getId().equals(unitId)) return true;
            if (!completed.contains(unit.getId())) return false;
        }
        return false;
    }

    @Override
    public void markUnitCompleted(String languageCode, String unitId) {
        if (!isStudyUnitUnlocked(languageCode, unitId)) return;
        Set<String> completed = completedUnits();
        completed.add(unitId);
        preferences.edit().putStringSet(COMPLETED_UNITS_KEY, completed).apply();
    }

    private Set<String> completedUnits() {
        Set<String> stored = preferences.getStringSet(COMPLETED_UNITS_KEY, Collections.emptySet());
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }
}
