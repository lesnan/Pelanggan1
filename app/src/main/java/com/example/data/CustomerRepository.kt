package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed interface SaveRecordResult {
    data object Created : SaveRecordResult
    data object Updated : SaveRecordResult
    data object DuplicateNumber : SaveRecordResult
}

class CustomerRepository(private val dao: CustomerRecordDao) {

    fun observePlnRecords(): Flow<List<CustomerRecordEntity>> =
        dao.observeByCategory(CustomerCategory.PLN.dbKey)

    fun observeTvRecords(): Flow<List<CustomerRecordEntity>> =
        dao.observeByCategory(CustomerCategory.TV.dbKey)

    suspend fun saveRecord(
        editingId: String?,
        category: CustomerCategory,
        label: String,
        customerNumber: String,
        note: String,
        provider: String,
    ): SaveRecordResult {
        val excludeId = editingId ?: ""
        if (dao.existsDuplicate(category.dbKey, customerNumber, excludeId)) {
            return SaveRecordResult.DuplicateNumber
        }

        val now = System.currentTimeMillis()
        val record = CustomerRecordEntity(
            id = editingId ?: "${now}_${UUID.randomUUID().toString().take(6)}",
            category = category.dbKey,
            label = label,
            customerNumber = customerNumber,
            note = note,
            provider = if (category == CustomerCategory.TV) provider else "",
            createdAt = if (editingId != null) {
                dao.getById(editingId)?.createdAt ?: now
            } else {
                now
            },
        )
        dao.upsert(record)
        return if (editingId != null) SaveRecordResult.Updated else SaveRecordResult.Created
    }

    suspend fun deleteRecord(id: String) {
        dao.deleteById(id)
    }

    suspend fun exportBackupJson(): String {
        val all = dao.getAllOnce()
        return BackupJsonCodec.exportToJson(all)
    }

    suspend fun restoreBackupJson(rawJson: String): BackupParseResult {
        val existing = dao.getAllOnce()
        val parsed = BackupJsonCodec.parseAndFilterRestore(rawJson, existing)
        if (parsed is BackupParseResult.Success && parsed.recordsToInsert.isNotEmpty()) {
            dao.insertAll(parsed.recordsToInsert)
        }
        return parsed
    }
}
