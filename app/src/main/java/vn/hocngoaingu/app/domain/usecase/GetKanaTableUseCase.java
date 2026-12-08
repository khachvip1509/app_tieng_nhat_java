package vn.hocngoaingu.app.domain.usecase;

import java.util.List;
import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class GetKanaTableUseCase {
    private final LearningRepository repository;

    public GetKanaTableUseCase(LearningRepository repository) {
        this.repository = repository;
    }

    public List<KanaEntry> execute(KanaScript script, boolean advancedOnly) {
        return repository.getKanaTable(script, advancedOnly);
    }
}
