package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.CustomerCategory
import com.example.data.CustomerRepository
import com.example.ui.CatatanPelangganScreen
import com.example.ui.CustomerViewModel
import com.example.ui.ThemeMode
import com.example.ui.theme.CatatanPelangganTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = CustomerRepository(database.customerRecordDao())
        val viewModelFactory = CustomerViewModel.Factory(repository)

        setContent {
            val viewModel: CustomerViewModel = viewModel(factory = viewModelFactory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CatatanPelangganTheme(
                isPlnActive = uiState.selectedCategory == CustomerCategory.PLN,
                darkTheme = useDarkTheme,
            ) {
                CatatanPelangganScreen(
                    uiState = uiState,
                    events = viewModel.events,
                    onSelectCategory = viewModel::selectCategory,
                    onCycleThemeMode = viewModel::cycleThemeMode,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onOpenAddForm = viewModel::openAddForm,
                    onStartEdit = viewModel::startEdit,
                    onCloseForm = viewModel::closeForm,
                    onFormLabelChange = viewModel::updateFormLabel,
                    onFormNumberChange = viewModel::updateFormNumber,
                    onFormNoteChange = viewModel::updateFormNote,
                    onFormProviderChange = viewModel::updateFormProvider,
                    onSaveRecord = viewModel::saveRecord,
                    onCopyNumber = viewModel::copyNumber,
                    onDeleteClick = viewModel::onDeleteClicked,
                    onOpenBackupSheet = viewModel::openBackupSheet,
                    onCloseBackupSheet = viewModel::closeBackupSheet,
                    onBackupTextChange = viewModel::updateBackupText,
                    onCopyBackup = viewModel::copyBackup,
                    onRestoreBackup = viewModel::restoreBackup,
                )
            }
        }
    }
}
