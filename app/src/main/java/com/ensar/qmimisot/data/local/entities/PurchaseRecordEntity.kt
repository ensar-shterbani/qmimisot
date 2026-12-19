package com.ensar.qmimisot.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ensar.qmimisot.data.model.PurchaseUnit

@Entity(
    tableName = "purchase_records",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = StoreEntity::class,
            parentColumns = ["store_id"],
            childColumns = ["store_id"],
            onDelete = ForeignKey.RESTRICT,
        )
    ],
    indices = [
        Index(value = ["product_id"]),
        Index(value = ["store_id"]),
        Index(value = ["purchase_date"])
    ]
)
data class PurchaseRecordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "purchase_id")
    val purchaseId: Long = 0L,
    @ColumnInfo(name = "product_id")
    val productId: Long,
    @ColumnInfo(name = "store_id")
    val storeId: Long,
    @ColumnInfo(name = "price_minor_units")
    val priceMinorUnits: Long,
    val quantity: Double,
    @ColumnInfo(name = "purchase_unit")
    val purchaseUnit: PurchaseUnit,
    @ColumnInfo(name = "pack_multiplier")
    val packMultiplier: Long = 1L,
    @ColumnInfo(name = "purchase_date")
    val purchaseDate: Long,
    val notes: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
)
