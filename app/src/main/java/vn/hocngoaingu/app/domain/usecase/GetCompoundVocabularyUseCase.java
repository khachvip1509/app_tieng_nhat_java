package vn.hocngoaingu.app.domain.usecase;

import java.util.List;
import vn.hocngoaingu.app.data.model.VocabularyItem;
import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class GetCompoundVocabularyUseCase {
    private final LearningRepository repository;

    public GetCompoundVocabularyUseCase(LearningRepository repository) {
        this.repository = repository;
    }

    public List<VocabularyItem> execute(String languageCode) {
        return repository.getCompoundVocabulary(languageCode);
    }
}
