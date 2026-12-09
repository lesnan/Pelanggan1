package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.BackupJsonCodec
import com.example.data.BackupParseResult
import com.example.data.CustomerCategory
import com.example.data.CustomerRecordEntity
import com.example.data.CustomerRepository
import com.example.data.SaveRecordResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: CustomerRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CustomerRepository(db.customerRecordDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Catatan Pelanggan", appName)
    }

    @Test
    fun `save update delete and duplicate prevention work`() = runTest {
        val first = repository.saveRecord(
            editingId = null,
            category = CustomerCategory.PLN,
            label = "Rumah",
            customerNumber = "123456789012",
            note = "Token 1300 VA",
            provider = "",
        )
        assertEquals(SaveRecordResult.Created, first)

        val dup = repository.saveRecord(
            editingId = null,
            category = CustomerCategory.PLN,
            label = "Rumah 2",
            customerNumber = "123456789012",
            note = "",
            provider = "",
        )
        assertEquals(SaveRecordResult.DuplicateNumber, dup)

        val plnList = repository.observePlnRecords().first()
        assertEquals(1, plnList.size)
        val savedId = plnList.first().id

        val updated = repository.saveRecord(
            editingId = savedId,
            category = CustomerCategory.PLN,
            label = "Rumah Utama",
            customerNumber = "123456789012",
            note = "Token 2200 VA",
            provider = "",
        )
        assertEquals(SaveRecordResult.Updated, updated)

        repository.deleteRecord(savedId)
        assertTrue(repository.observePlnRecords().first().isEmpty())
    }

    @Test
    fun `backup json export and restore matches html format and skips duplicates`() = runTest {
        val htmlBackupJson = """
            {
              "pln": [
                {"id":"17000001","label":"Kontrakan","no":"512345678901","note":"Meteran depan","prov":""}
              ],
              "tv": [
                {"id":"17000002","label":"Ruang Tamu","no":"9988776655","note":"Paket Family","prov":"IndiHome"}
              ]
            }
        """.trimIndent()

        val firstRestore = repository.restoreBackupJson(htmlBackupJson)
        assertTrue(firstRestore is BackupParseResult.Success)
        assertEquals(2, (firstRestore as BackupParseResult.Success).recordsToInsert.size)

        val secondRestore = repository.restoreBackupJson(htmlBackupJson)
        assertTrue(secondRestore is BackupParseResult.Success)
        assertEquals(0, (secondRestore as BackupParseResult.Success).recordsToInsert.size)

        val exported = repository.exportBackupJson()
        val reParsed = BackupJsonCodec.parseAndFilterRestore(
            exported,
            emptyList<CustomerRecordEntity>(),
        )
        assertTrue(reParsed is BackupParseResult.Success)
        assertEquals(2, (reParsed as BackupParseResult.Success).recordsToInsert.size)
    }
}
