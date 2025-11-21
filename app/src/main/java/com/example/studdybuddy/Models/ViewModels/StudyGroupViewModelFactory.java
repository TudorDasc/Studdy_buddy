package com.example.studdybuddy.Models.ViewModels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class StudyGroupViewModelFactory implements ViewModelProvider.Factory {
    private final String groupID;

    public StudyGroupViewModelFactory(String groupID) {
        this.groupID = groupID;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new StudyGroupViewModel(groupID);
    }
}