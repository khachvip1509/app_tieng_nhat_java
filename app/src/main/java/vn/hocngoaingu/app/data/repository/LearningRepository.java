package vn.hocngoaingu.app.data.repository;

import java.util.List;
import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;
import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.model.VocabularyItem;

public interface LearningRepository {
    List<LanguageOption> getLanguages();
    List<StudyUnit> getStudyUnits(String languageCode);
    List<KanaEntry> getKanaTable(KanaScript script, boolean includeAdvancedSounds);
    List<VocabularyItem> getCompoundVocabulary(String languageCode);
    EnglishLearningCatalog getEnglishLearningCatalog();
    int getCompletedCount(String languageCode);
    boolean isStudyUnitCompleted(String languageCode, String unitId);
    boolean isStudyUnitUnlocked(String languageCode, String unitId);
    void markUnitCompleted(String languageCode, String unitId);
}
