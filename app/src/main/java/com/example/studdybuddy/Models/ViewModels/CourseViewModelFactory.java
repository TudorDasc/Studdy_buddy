package com.example.studdybuddy.Models.ViewModels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class CourseViewModelFactory implements ViewModelProvider.Factory{

    private final String courseId;

    public CourseViewModelFactory(String courseId) {
        this.courseId = courseId;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new CourseViewModel(courseId);
    }
}
