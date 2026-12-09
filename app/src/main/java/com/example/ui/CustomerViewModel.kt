package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.BackupParseResult
import com.example.data.CustomerCategory
import com.example.data.CustomerRecordEntity
import com.example.data.CustomerRepository
import com.example.data.SaveRecordResult
import com.example.data.TvProviders
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CustomerViewModel(
    private val repository: CustomerRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerUiState())
    val uiState: StateFlow<CustomerUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CustomerUiEvent>()
    val events: SharedFlow<CustomerUiEvent> = _events.asSharedFlow()

    private var confirmDeleteResetJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                repository.observePlnRecords(),
                repository.observeTvRecords(),
            ) { pln, tv -> pln to tv }
                .collect { (pln, tv) ->
                    _uiState.update { state ->
                        state.copy(plnRecords = pln, tvRecords = tv)
                    }
                }
        }
    }

    fun selectCategory(category: CustomerCategory) {
        confirmDeleteResetJob?.cancel()
        _uiState.update {
            it.copy(
                selectedCategory = category,
                editingId = null,
                formLabel = "",
                formNumber = "",
                formNote = "",
                formProvider = TvProviders.options.first(),
                formErrorResId = null,
                confirmDeleteId = null,
            )
        }
    }

    fun cycleThemeMode() {
        _uiState.update { state ->
            val next = when (state.themeMode) {
                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.SYSTEM
            }
            state.copy(themeMode = next)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openAddForm() {
        _uiState.update {
            it.copy(
                isFormSheetOpen = true,
                editingId = null,
                formLabel = "",
                formNumber = "",
                formNote = "",
                formProvider = TvProviders.options.first(),
                formErrorResId = null,
                confirmDeleteId = null,
            )
        }
    }

    fun startEdit(record: CustomerRecordEntity, openSheet: Boolean = true) {
        confirmDeleteResetJob?.cancel()
        _uiState.update {
            it.copy(
                isFormSheetOpen = openSheet,
                editingId = record.id,
                formLabel = record.label,
                formNumber = record.customerNumber,
                formNote = record.note,
                formProvider = record.provider.ifBlank { TvProviders.options.first() },
                formErrorResId = null,
                confirmDeleteId = null,
            )
        }
    }

    fun closeForm() {
        _uiState.update {
            it.copy(
                isFormSheetOpen = false,
                editingId = null,
                formLabel = "",
                formNumber = "",
                formNote = "",
                formProvider = TvProviders.options.first(),
                formErrorResId = null,
            )
        }
    }

    fun updateFormLabel(value: String) {
        _uiState.update {
            it.copy(formLabel = value.take(60), formErrorResId = null)
        }
    }

    fun updateFormNumber(value: String) {
        _uiState.update {
            it.copy(formNumber = value.take(30), formErrorResId = null)
        }
    }

    fun updateFormNote(value: String) {
        _uiState.update {
            it.copy(formNote = value.take(120), formErrorResId = null)
        }
    }

    fun updateFormProvider(provider: String) {
        _uiState.update {
            it.copy(formProvider = provider, formErrorResId = null)
        }
    }

    fun saveRecord() {
        val state = _uiState.value
        val label = state.formLabel.trim()
        val number = state.formNumber.replace("\\s+".toRegex(), "")
        val note = state.formNote.trim()

        if (label.isEmpty()) {
            _uiState.update { it.copy(formErrorResId = R.string.err_label_required) }
            return
        }
        if (number.isEmpty()) {
            _uiState.update { it.copy(formErrorResId = R.string.err_no_required) }
            return
        }
        if (state.selectedCategory == CustomerCategory.PLN && !number.all { it.isDigit() }) {
            _uiState.update { it.copy(formErrorResId = R.string.err_pln_digits_only) }
            return
        }

        viewModelScope.launch {
            val result = repository.saveRecord(
                editingId = state.editingId,
                category = state.selectedCategory,
                label = label,
                customerNumber = number,
                note = note,
                provider = state.formProvider,
            )
            when (result) {
                SaveRecordResult.DuplicateNumber -> {
                    _uiState.update { it.copy(formErrorResId = R.string.err_duplicate_no) }
                }
                SaveRecordResult.Created -> {
                    closeForm()
                    _events.emit(CustomerUiEvent.ShowMessage(R.string.toast_saved))
                }
                SaveRecordResult.Updated -> {
                    closeForm()
                    _events.emit(CustomerUiEvent.ShowMessage(R.string.toast_updated))
                }
            }
        }
    }

    fun copyNumber(record: CustomerRecordEntity) {
        viewModelScope.launch {
            _events.emit(
                CustomerUiEvent.CopyToClipboard(
                    text = record.customerNumber,
                    messageResId = R.string.toast_copied,
                )
            )
        }
    }

    fun onDeleteClicked(recordId: String) {
        val currentConfirm = _uiState.value.confirmDeleteId
        if (currentConfirm == recordId) {
            confirmDeleteResetJob?.cancel()
            _uiState.update { it.copy(confirmDeleteId = null) }
            viewModelScope.launch {
                repository.deleteRecord(recordId)
                _events.emit(CustomerUiEvent.ShowMessage(R.string.toast_deleted))
            }
        } else {
            _uiState.update { it.copy(confirmDeleteId = recordId) }
            confirmDeleteResetJob?.cancel()
            confirmDeleteResetJob = viewModelScope.launch {
                delay(3000L)
                _uiState.update { state ->
                    if (state.confirmDeleteId == recordId) {
                        state.copy(confirmDeleteId = null)
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun openBackupSheet() {
        _uiState.update { it.copy(isBackupSheetOpen = true) }
    }

    fun closeBackupSheet() {
        _uiState.update { it.copy(isBackupSheetOpen = false) }
    }

    fun updateBackupText(text: String) {
        _uiState.update { it.copy(backupText = text) }
    }

    fun copyBackup() {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            _uiState.update { it.copy(backupText = json) }
            _events.emit(
                CustomerUiEvent.CopyToClipboard(
                    text = json,
                    messageResId = R.string.toast_backup_copied,
                )
            )
        }
    }

    fun restoreBackup() {
        val raw = _uiState.value.backupText
        viewModelScope.launch {
            when (val result = repository.restoreBackupJson(raw)) {
                BackupParseResult.Empty -> {
                    _events.emit(CustomerUiEvent.ShowMessage(R.string.toast_backup_empty))
                }
                BackupParseResult.InvalidJson -> {
                    _events.emit(CustomerUiEvent.ShowMessage(R.string.toast_backup_invalid))
                }
                BackupParseResult.InvalidFormat -> {
                    _events.emit(CustomerUiEvent.ShowMessage(R.string.toast_backup_bad_format))
                }
                is BackupParseResult.Success -> {
                    _uiState.update { it.copy(backupText = "") }
                    _events.emit(
                        CustomerUiEvent.ShowMessage(
                            messageResId = R.string.toast_backup_restored,
                            formatArg = result.recordsToInsert.size,
                        )
                    )
                }
            }
        }
    }

    class Factory(private val repository: CustomerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CustomerViewModel(repository) as T
        }
    }
}
