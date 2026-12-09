package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerRecordDao {

    @Query("SELECT * FROM customer_records WHERE category = :category ORDER BY createdAt DESC, rowid ASC")
    fun observeByCategory(category: String): Flow<List<CustomerRecordEntity>>

    @Query("SELECT * FROM customer_records ORDER BY createdAt DESC, rowid ASC")
    fun observeAll(): Flow<List<CustomerRecordEntity>>

    @Query("SELECT * FROM customer_records ORDER BY createdAt DESC, rowid ASC")
    suspend fun getAllOnce(): List<CustomerRecordEntity>

    @Query("SELECT * FROM customer_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CustomerRecordEntity?

    @Query(
        "SELECT EXISTS(SELECT 1 FROM customer_records WHERE category = :category AND customerNumber = :number AND id != :excludeId)"
    )
    suspend fun existsDuplicate(category: String, number: String, excludeId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: CustomerRecordEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(records: List<CustomerRecordEntity>)

    @Query("DELETE FROM customer_records WHERE id = :id")
    suspend fun deleteById(id: String)
}
