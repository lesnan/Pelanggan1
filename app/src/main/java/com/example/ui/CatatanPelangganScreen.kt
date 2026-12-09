package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerCategory
import com.example.ui.components.BackupRestoreContent
import com.example.ui.components.CategoryTabs
import com.example.ui.components.CustomerFormContent
import com.example.ui.components.CustomerItemCard
import com.example.ui.theme.LocalCategoryAccents
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanPelangganScreen(
    uiState: CustomerUiState,
    events: SharedFlow<CustomerUiEvent>,
    onSelectCategory: (CustomerCategory) -> Unit,
    onCycleThemeMode: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenAddForm: () -> Unit,
    onStartEdit: (com.example.data.CustomerRecordEntity, Boolean) -> Unit,
    onCloseForm: () -> Unit,
    onFormLabelChange: (String) -> Unit,
    onFormNumberChange: (String) -> Unit,
    onFormNoteChange: (String) -> Unit,
    onFormProviderChange: (String) -> Unit,
    onSaveRecord: () -> Unit,
    onCopyNumber: (com.example.data.CustomerRecordEntity) -> Unit,
    onDeleteClick: (String) -> Unit,
    onOpenBackupSheet: () -> Unit,
    onCloseBackupSheet: () -> Unit,
    onBackupTextChange: (String) -> Unit,
    onCopyBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(events) {
        events.collect { event ->
            when (event) {
                is CustomerUiEvent.ShowMessage -> {
                    val msg = if (event.formatArg != null) {
                        context.getString(event.messageResId, event.formatArg)
                    } else {
                        context.getString(event.messageResId)
                    }
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = msg,
                        duration = SnackbarDuration.Short,
                    )
                }
                is CustomerUiEvent.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(event.text))
                    val msg = context.getString(event.messageResId)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = msg,
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    title = {
                        Text(
                            text = stringResource(R.string.header_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    actions = {
                        if (!isExpanded) {
                            TextButton(
                                onClick = onOpenBackupSheet,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("open_backup_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Backup,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_backup),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }

                        IconButton(
                            onClick = onCycleThemeMode,
                            modifier = Modifier.testTag("theme_toggle_button"),
                        ) {
                            val themeIcon = when (uiState.themeMode) {
                                ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                                ThemeMode.LIGHT -> Icons.Outlined.LightMode
                                ThemeMode.DARK -> Icons.Outlined.DarkMode
                            }
                            Icon(
                                imageVector = themeIcon,
                                contentDescription = stringResource(R.string.action_theme_toggle),
                            )
                        }
                    },
                )
            },
            floatingActionButton = {
                if (!isExpanded) {
                    ExtendedFloatingActionButton(
                        onClick = onOpenAddForm,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.action_add),
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        modifier = Modifier.testTag("add_fab"),
                    )
                }
            },
        ) { innerPadding ->
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    CustomerListPane(
                        uiState = uiState,
                        isExpanded = true,
                        onSelectCategory = onSelectCategory,
                        onSearchQueryChange = onSearchQueryChange,
                        onOpenAddForm = onOpenAddForm,
                        onStartEdit = { record -> onStartEdit(record, false) },
                        onCopyNumber = onCopyNumber,
                        onDeleteClick = onDeleteClick,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                    )

                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            tonalElevation = 1.dp,
                        ) {
                            CustomerFormContent(
                                category = uiState.selectedCategory,
                                isEditing = uiState.editingId != null,
                                label = uiState.formLabel,
                                number = uiState.formNumber,
                                note = uiState.formNote,
                                provider = uiState.formProvider,
                                errorResId = uiState.formErrorResId,
                                showCancelButton = uiState.editingId != null,
                                onLabelChange = onFormLabelChange,
                                onNumberChange = onFormNumberChange,
                                onNoteChange = onFormNoteChange,
                                onProviderChange = onFormProviderChange,
                                onSave = onSaveRecord,
                                onCancel = onCloseForm,
                                modifier = Modifier.padding(16.dp),
                            )
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            tonalElevation = 1.dp,
                        ) {
                            BackupRestoreContent(
                                backupText = uiState.backupText,
                                onBackupTextChange = onBackupTextChange,
                                onCopyBackup = onCopyBackup,
                                onRestoreBackup = onRestoreBackup,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CustomerListPane(
                        uiState = uiState,
                        isExpanded = false,
                        onSelectCategory = onSelectCategory,
                        onSearchQueryChange = onSearchQueryChange,
                        onOpenAddForm = onOpenAddForm,
                        onStartEdit = { record -> onStartEdit(record, true) },
                        onCopyNumber = onCopyNumber,
                        onDeleteClick = onDeleteClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(horizontal = 16.dp),
                    )
                }
            }
        }

        if (!isExpanded && uiState.isFormSheetOpen) {
            val formSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onCloseForm,
                sheetState = formSheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                CustomerFormContent(
                    category = uiState.selectedCategory,
                    isEditing = uiState.editingId != null,
                    label = uiState.formLabel,
                    number = uiState.formNumber,
                    note = uiState.formNote,
                    provider = uiState.formProvider,
                    errorResId = uiState.formErrorResId,
                    showCancelButton = true,
                    onLabelChange = onFormLabelChange,
                    onNumberChange = onFormNumberChange,
                    onNoteChange = onFormNoteChange,
                    onProviderChange = onFormProviderChange,
                    onSave = onSaveRecord,
                    onCancel = onCloseForm,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                )
            }
        }

        if (!isExpanded && uiState.isBackupSheetOpen) {
            val backupSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onCloseBackupSheet,
                sheetState = backupSheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                BackupRestoreContent(
                    backupText = uiState.backupText,
                    onBackupTextChange = onBackupTextChange,
                    onCopyBackup = onCopyBackup,
                    onRestoreBackup = onRestoreBackup,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                )
            }
        }
    }
}

@Composable
private fun CustomerListPane(
    uiState: CustomerUiState,
    isExpanded: Boolean,
    onSelectCategory: (CustomerCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenAddForm: () -> Unit,
    onStartEdit: (com.example.data.CustomerRecordEntity) -> Unit,
    onCopyNumber: (com.example.data.CustomerRecordEntity) -> Unit,
    onDeleteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        CategoryTabs(
            selectedCategory = uiState.selectedCategory,
            plnCount = uiState.plnRecords.size,
            tvCount = uiState.tvRecords.size,
            onSelectCategory = onSelectCategory,
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.testTag("clear_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.search_clear),
                        )
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (uiState.selectedCategory == CustomerCategory.PLN) {
                    stringResource(R.string.list_title_pln)
                } else {
                    stringResource(R.string.list_title_tv)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.count_recorded, uiState.activeCategoryRecords.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val filtered = uiState.filteredRecords
        if (filtered.isEmpty()) {
            EmptyRecordsState(
                category = uiState.selectedCategory,
                hasAnyRecordsInCategory = uiState.activeCategoryRecords.isNotEmpty(),
                showAddButton = !isExpanded && uiState.activeCategoryRecords.isEmpty(),
                onAddClick = onOpenAddForm,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("customer_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = if (isExpanded) 16.dp else 96.dp),
            ) {
                items(
                    items = filtered,
                    key = { it.id },
                ) { item ->
                    CustomerItemCard(
                        record = item,
                        isConfirmingDelete = uiState.confirmDeleteId == item.id,
                        isBeingEdited = uiState.editingId == item.id,
                        onCopy = { onCopyNumber(item) },
                        onEdit = { onStartEdit(item) },
                        onDeleteClick = { onDeleteClick(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyRecordsState(
    category: CustomerCategory,
    hasAnyRecordsInCategory: Boolean,
    showAddButton: Boolean,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalCategoryAccents.current
    val isPln = category == CustomerCategory.PLN
    val accentBg = if (isPln) accents.plnContainer else accents.tvContainer
    val accentFg = if (isPln) accents.plnOnContainer else accents.tvOnContainer

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (hasAnyRecordsInCategory) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    accentBg
                },
                modifier = Modifier.size(56.dp),
            ) {
                Icon(
                    imageVector = when {
                        hasAnyRecordsInCategory -> Icons.Outlined.SearchOff
                        isPln -> Icons.Outlined.ElectricBolt
                        else -> Icons.Outlined.Tv
                    },
                    contentDescription = null,
                    tint = if (hasAnyRecordsInCategory) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        accentFg
                    },
                    modifier = Modifier.padding(14.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (hasAnyRecordsInCategory) {
                    stringResource(R.string.empty_search_title)
                } else {
                    stringResource(R.string.empty_list_title)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    hasAnyRecordsInCategory -> stringResource(R.string.empty_search_subtitle)
                    isPln -> stringResource(R.string.empty_list_subtitle_pln)
                    else -> stringResource(R.string.empty_list_subtitle_tv)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (showAddButton) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAddClick,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("empty_add_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_add_first),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
