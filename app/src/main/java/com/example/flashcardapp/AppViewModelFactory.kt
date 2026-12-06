package com.example.flashcardapp

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flashcardapp.ui.library.EditorViewModel
import com.example.flashcardapp.ui.library.SetDetailViewModel
import com.example.flashcardapp.ui.library.SetListViewModel
import com.example.flashcardapp.ui.profile.ProfileViewModel
import com.example.flashcardapp.ui.study.GradedStudyViewModel

object AppViewModelFactory {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ProfileViewModel(flashcardApplication().container.profileRepository)
        }
        initializer {
            SetListViewModel(
                createSavedStateHandle(),
                flashcardApplication().container.libraryRepository
            )
        }
        initializer {
            SetDetailViewModel(
                createSavedStateHandle(),
                flashcardApplication().container.libraryRepository
            )
        }
        initializer {
            EditorViewModel(
                createSavedStateHandle(),
                flashcardApplication().container.libraryRepository
            )
        }
        initializer {
            GradedStudyViewModel(
                savedStateHandle = createSavedStateHandle(),
                reviewRepository = flashcardApplication().container.reviewRepository
            )
        }
    }
}

internal fun CreationExtras.flashcardApplication(): FlashcardApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as FlashcardApplication
