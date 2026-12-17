package com.ensar.qmimisot.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "stores",
)
data class StoreEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "store_id")
    val storeId: Long = 0L,
    val name: String,
    @ColumnInfo(name = "location_note")
    val locationNote: String? = null,
)
