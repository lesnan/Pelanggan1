package com.example.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.UUID

sealed interface BackupParseResult {
    data object Empty : BackupParseResult
    data object InvalidJson : BackupParseResult
    data object InvalidFormat : BackupParseResult
    data class Success(val recordsToInsert: List<CustomerRecordEntity>) : BackupParseResult
}

object BackupJsonCodec {

    fun exportToJson(records: List<CustomerRecordEntity>): String {
        val plnArray = JSONArray()
        val tvArray = JSONArray()

        records.forEach { record ->
            val obj = JSONObject().apply {
                put("id", record.id)
                put("label", record.label)
                put("no", record.customerNumber)
                put("note", record.note)
                put("prov", record.provider)
            }
            if (record.category == CustomerCategory.TV.dbKey) {
                tvArray.put(obj)
            } else {
                plnArray.put(obj)
            }
        }

        return JSONObject().apply {
            put("pln", plnArray)
            put("tv", tvArray)
        }.toString()
    }

    fun parseAndFilterRestore(
        rawJson: String,
        existingRecords: List<CustomerRecordEntity>,
    ): BackupParseResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return BackupParseResult.Empty

        val root = try {
            JSONObject(trimmed)
        } catch (_: JSONException) {
            return BackupParseResult.InvalidJson
        }

        val plnArray = root.optJSONArray("pln")
        val tvArray = root.optJSONArray("tv")
        if (plnArray == null || tvArray == null) {
            return BackupParseResult.InvalidFormat
        }

        val existingPlnNumbers = existingRecords
            .filter { it.category == CustomerCategory.PLN.dbKey }
            .map { it.customerNumber }
            .toMutableSet()
        val existingTvNumbers = existingRecords
            .filter { it.category == CustomerCategory.TV.dbKey }
            .map { it.customerNumber }
            .toMutableSet()

        val result = mutableListOf<CustomerRecordEntity>()
        val baseTime = System.currentTimeMillis()
        var offset = 0L

        fun collectFromArray(
            array: JSONArray,
            category: CustomerCategory,
            seenNumbers: MutableSet<String>,
        ) {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val no = obj.optString("no", "").replace("\\s+".toRegex(), "")
                val label = obj.optString("label", "").trim()
                if (no.isEmpty() || label.isEmpty()) continue
                if (!seenNumbers.add(no)) continue

                val note = obj.optString("note", "").trim()
                val prov = if (category == CustomerCategory.TV) {
                    obj.optString("prov", "").trim()
                } else {
                    ""
                }

                offset++
                result.add(
                    CustomerRecordEntity(
                        id = "${baseTime}_${UUID.randomUUID().toString().take(6)}",
                        category = category.dbKey,
                        label = label.take(60),
                        customerNumber = no.take(30),
                        note = note.take(120),
                        provider = prov,
                        createdAt = baseTime - offset,
                    )
                )
            }
        }

        collectFromArray(plnArray, CustomerCategory.PLN, existingPlnNumbers)
        collectFromArray(tvArray, CustomerCategory.TV, existingTvNumbers)

        return BackupParseResult.Success(result)
    }
}
