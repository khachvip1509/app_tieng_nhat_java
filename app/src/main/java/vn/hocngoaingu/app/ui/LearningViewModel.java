package vn.hocngoaingu.app.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;
import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.model.VocabularyItem;
import vn.hocngoaingu.app.data.repository.LearningRepository;
import vn.hocngoaingu.app.domain.usecase.CompleteStudyUnitUseCase;
import vn.hocngoaingu.app.domain.usecase.GetCompoundVocabularyUseCase;
import vn.hocngoaingu.app.domain.usecase.GetEnglishLearningCatalogUseCase;
import vn.hocngoaingu.app.domain.usecase.GetKanaTableUseCase;
import vn.hocngoaingu.app.domain.usecase.GetLanguagesUseCase;
import vn.hocngoaingu.app.domain.usecase.GetStudyUnitsUseCase;

public final class LearningViewModel extends ViewModel {
    private final LearningRepository repository;
    private final GetLanguagesUseCase getLanguages;
    private final GetStudyUnitsUseCase getStudyUnits;
    private final CompleteStudyUnitUseCase completeStudyUnit;
    private final GetKanaTableUseCase getKanaTable;
    private final GetCompoundVocabularyUseCase getCompoundVocabulary;
    private final GetEnglishLearningCatalogUseCase getEnglishLearningCatalog;
    private final MutableLiveData<String> languageCode = new MutableLiveData<>("ja");
    private final MutableLiveData<List<StudyUnit>> studyUnits = new MutableLiveData<>();
    private final MutableLiveData<Integer> completedCount = new MutableLiveData<>(0);

    public LearningViewModel(LearningRepository repository) {
        this.repository = repository;
        getLanguages = new GetLanguagesUseCase(repository);
        getStudyUnits = new GetStudyUnitsUseCase(repository);
        completeStudyUnit = new CompleteStudyUnitUseCase(repository);
        getKanaTable = new GetKanaTableUseCase(repository);
        getCompoundVocabulary = new GetCompoundVocabularyUseCase(repository);
        getEnglishLearningCatalog = new GetEnglishLearningCatalogUseCase(repository);
        refresh();
    }

    public LiveData<String> getLanguageCode() { return languageCode; }
    public LiveData<List<StudyUnit>> getStudyUnits() { return studyUnits; }
    public LiveData<Integer> getCompletedCount() { return completedCount; }
    public List<LanguageOption> getLanguages() { return getLanguages.execute(); }
    public LanguageOption getCurrentLanguage() {
        String code = languageCode.getValue();
        for (LanguageOption language : getLanguages.execute()) {
            if (language.getCode().equals(code)) return language;
        }
        return getLanguages.execute().get(0);
    }

    public List<KanaEntry> getKanaTable(KanaScript script, boolean advancedOnly) {
        return getKanaTable.execute(script, advancedOnly);
    }

    public List<VocabularyItem> getCompoundVocabulary() {
        String code = languageCode.getValue();
        return getCompoundVocabulary.execute(code == null ? "ja" : code);
    }

    public EnglishLearningCatalog getEnglishLearningCatalog() {
        return getEnglishLearningCatalog.execute();
    }

    public boolean isStudyUnitCompleted(String unitId) {
        String code = languageCode.getValue();
        return code != null && repository.isStudyUnitCompleted(code, unitId);
    }

    public boolean isStudyUnitUnlocked(String unitId) {
        String code = languageCode.getValue();
        return code != null && repository.isStudyUnitUnlocked(code, unitId);
    }

    public void selectLanguage(String code) {
        languageCode.setValue(code);
        refresh();
    }

    public void completeUnit(String unitId) {
        String code = languageCode.getValue();
        if (code == null || !repository.isStudyUnitUnlocked(code, unitId)) return;
        completeStudyUnit.execute(code, unitId);
        completedCount.setValue(repository.getCompletedCount(code));
    }

    private void refresh() {
        String code = languageCode.getValue();
        if (code == null) return;
        studyUnits.setValue(getStudyUnits.execute(code));
        completedCount.setValue(repository.getCompletedCount(code));
    }
}
