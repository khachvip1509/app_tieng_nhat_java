package vn.hocngoaingu.app.domain.usecase;

import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class CompleteStudyUnitUseCase {
    private final LearningRepository repository;

    public CompleteStudyUnitUseCase(LearningRepository repository) {
        this.repository = repository;
    }

    public void execute(String languageCode, String unitId) {
        repository.markUnitCompleted(languageCode, unitId);
    }
}
