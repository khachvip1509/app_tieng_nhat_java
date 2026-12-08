package vn.hocngoaingu.app.domain.usecase;

import java.util.List;
import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class GetLanguagesUseCase {
    private final LearningRepository repository;

    public GetLanguagesUseCase(LearningRepository repository) {
        this.repository = repository;
    }

    public List<LanguageOption> execute() {
        return repository.getLanguages();
    }
}
