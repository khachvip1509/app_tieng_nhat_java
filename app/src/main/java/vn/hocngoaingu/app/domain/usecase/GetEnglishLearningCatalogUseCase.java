package vn.hocngoaingu.app.domain.usecase;

import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;
import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class GetEnglishLearningCatalogUseCase {
    private final LearningRepository repository;

    public GetEnglishLearningCatalogUseCase(LearningRepository repository) {
        this.repository = repository;
    }

    public EnglishLearningCatalog execute() {
        return repository.getEnglishLearningCatalog();
    }
}
