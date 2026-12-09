package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CustomerCategory(val dbKey: String) {
    PLN("pln"),
    TV("tv"),
}

object TvProviders {
    val options = listOf(
        "IndiHome",
        "First Media",
        "MNC Vision",
        "Transvision",
        "Nex Parabola",
        "K-Vision",
        "Orange TV",
        "Lainnya",
    )
}

@Entity(tableName = "customer_records")
data class CustomerRecordEntity(
    @PrimaryKey val id: String,
    val category: String,
    val label: String,
    val customerNumber: String,
    val note: String = "",
    val provider: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
