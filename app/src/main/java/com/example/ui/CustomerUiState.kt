package com.example.ui

import androidx.annotation.StringRes
import com.example.data.CustomerCategory
import com.example.data.CustomerRecordEntity
import com.example.data.TvProviders

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class CustomerUiState(
    val selectedCategory: CustomerCategory = CustomerCategory.PLN,
    val plnRecords: List<CustomerRecordEntity> = emptyList(),
    val tvRecords: List<CustomerRecordEntity> = emptyList(),
    val searchQuery: String = "",
    val isFormSheetOpen: Boolean = false,
    val isBackupSheetOpen: Boolean = false,
    val editingId: String? = null,
    val formLabel: String = "",
    val formNumber: String = "",
    val formNote: String = "",
    val formProvider: String = TvProviders.options.first(),
    @param:StringRes val formErrorResId: Int? = null,
    val confirmDeleteId: String? = null,
    val backupText: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    val activeCategoryRecords: List<CustomerRecordEntity>
        get() = if (selectedCategory == CustomerCategory.PLN) plnRecords else tvRecords

    val filteredRecords: List<CustomerRecordEntity>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return activeCategoryRecords
            return activeCategoryRecords.filter { item ->
                item.label.lowercase().contains(q) ||
                    item.customerNumber.lowercase().contains(q) ||
                    item.note.lowercase().contains(q) ||
                    item.provider.lowercase().contains(q)
            }
        }
}

sealed interface CustomerUiEvent {
    data class ShowMessage(
        @param:StringRes val messageResId: Int,
        val formatArg: Int? = null,
    ) : CustomerUiEvent

    data class CopyToClipboard(
        val text: String,
        @param:StringRes val messageResId: Int,
    ) : CustomerUiEvent
}
