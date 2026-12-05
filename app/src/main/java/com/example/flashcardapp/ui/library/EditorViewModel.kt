package com.example.flashcardapp.ui.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.LibraryRepository
import com.example.flashcardapp.domain.isValidCardFace
import com.example.flashcardapp.domain.isValidDescription
import com.example.flashcardapp.domain.isValidSetName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal const val CARD_SET_ID_ARG = "cardSetId"
internal const val CARD_ID_ARG = "cardId"

class EditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val libraryRepository: LibraryRepository
) : ViewModel() {
    private val profileId: Long = checkNotNull(savedStateHandle[PROFILE_ID_ARG])
    private val editingSetId: Long? = savedStateHandle[SET_ID_ARG]
    private val cardSetId: Long? = savedStateHandle[CARD_SET_ID_ARG]
    private val cardId: Long? = savedStateHandle[CARD_ID_ARG]
    private val _uiState = MutableStateFlow<EditorUiState>(EditorUiState.Loading)
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    init {
        loadForm()
    }

    fun retry() {
        if (_uiState.value == EditorUiState.Error) {
            loadForm()
        }
    }

    private fun loadForm() {
        _uiState.value = EditorUiState.Loading
        viewModelScope.launch {
            observeInitialForm().catch {
                if (_uiState.value == EditorUiState.Loading) {
                    _uiState.value = EditorUiState.Error
                }
            }.collect { form ->
                when (val state = _uiState.value) {
                    EditorUiState.Loading -> {
                        if (form == null) {
                            _uiState.value = EditorUiState.Unavailable
                        } else {
                            _uiState.value = EditorUiState.Ready(form)
                        }
                    }
                    is EditorUiState.Ready -> {
                        if (form == null && state.writeStatus != EditorWriteStatus.Busy) {
                            _uiState.value = EditorUiState.Unavailable
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun observeInitialForm(): Flow<EditorForm?> {
        return when {
            editingSetId != null -> {
                libraryRepository.observeSet(profileId, editingSetId).map { set ->
                    if (set == null) {
                        null
                    } else {
                        EditorForm.Set(
                            name = set.name,
                            description = set.description.orEmpty(),
                            id = set.id
                        )
                    }
                }
            }
            cardSetId != null && cardId != null -> {
                libraryRepository.observeCard(profileId, cardSetId, cardId).map { card ->
                    if (card == null) {
                        null
                    } else {
                        EditorForm.Card(
                            front = card.front,
                            back = card.back,
                            id = card.id
                        )
                    }
                }
            }
            cardSetId != null -> {
                libraryRepository.observeSet(profileId, cardSetId).map { set ->
                    if (set == null) {
                        null
                    } else {
                        EditorForm.Card()
                    }
                }
            }
            else -> {
                flowOf(EditorForm.Set())
            }
        }
    }

    fun save(draft: EditorForm) {
        val state = _uiState.value
        if (state !is EditorUiState.Ready) return
        if (state.writeStatus == EditorWriteStatus.Busy) return
        if (!isValidForm(draft, state.initialForm)) return

        _uiState.value = state.copy(writeStatus = EditorWriteStatus.Busy)
        viewModelScope.launch {
            try {
                if (saveDraft(draft)) {
                    _uiState.value = EditorUiState.Finished
                } else {
                    _uiState.value = EditorUiState.Unavailable
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = state.copy(writeStatus = EditorWriteStatus.Failed)
            }
        }
    }

    fun deleteCard() {
        val state = _uiState.value
        if (state !is EditorUiState.Ready) return
        if (state.writeStatus == EditorWriteStatus.Busy || cardSetId == null || cardId == null) {
            return
        }
        _uiState.value = state.copy(writeStatus = EditorWriteStatus.Busy)
        viewModelScope.launch {
            try {
                if (libraryRepository.deleteCard(profileId, cardSetId, cardId)) {
                    _uiState.value = EditorUiState.Finished
                } else {
                    _uiState.value = EditorUiState.Unavailable
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = state.copy(writeStatus = EditorWriteStatus.Failed)
            }
        }
    }

    private fun isValidForm(draft: EditorForm, initialForm: EditorForm): Boolean {
        return when (draft) {
            is EditorForm.Set -> {
                initialForm is EditorForm.Set &&
                    isValidSetName(draft.name) && isValidDescription(draft.description)
            }
            is EditorForm.Card -> {
                initialForm is EditorForm.Card &&
                    isValidCardFace(draft.front) && isValidCardFace(draft.back)
            }
        }
    }

    private suspend fun saveDraft(draft: EditorForm): Boolean {
        return when (draft) {
            is EditorForm.Set -> {
                if (editingSetId == null) {
                    libraryRepository.createSet(profileId, draft.name, draft.description) > 0
                } else {
                    libraryRepository.updateSet(profileId, editingSetId, draft.name, draft.description)
                }
            }
            is EditorForm.Card -> {
                val parentId = checkNotNull(cardSetId)
                if (cardId == null) {
                    libraryRepository.createCard(profileId, parentId, draft.front, draft.back) > 0
                } else {
                    libraryRepository.updateCardText(profileId, parentId, cardId, draft.front, draft.back)
                }
            }
        }
    }
}
