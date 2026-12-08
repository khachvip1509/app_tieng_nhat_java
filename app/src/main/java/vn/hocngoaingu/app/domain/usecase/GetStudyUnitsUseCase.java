package vn.hocngoaingu.app.domain.usecase;

import java.util.List;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class GetStudyUnitsUseCase {
    private final LearningRepository repository;

    public GetStudyUnitsUseCase(LearningRepository repository) {
        this.repository = repository;
    }

    public List<StudyUnit> execute(String languageCode) {
        return repository.getStudyUnits(languageCode);
    }
}
