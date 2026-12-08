package vn.hocngoaingu.app.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import vn.hocngoaingu.app.data.repository.LearningRepository;

public final class LearningViewModelFactory implements ViewModelProvider.Factory {
    private final LearningRepository repository;

    public LearningViewModelFactory(LearningRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LearningViewModel.class)) {
            return (T) new LearningViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
