package com.ensar.qmimisot.core.model

data class PurchaseRecord(
    val purchaseId: Long = 0L,
    val productId: Long,
    val store: Store,
    val priceMinorUnits: Long,
    val quantity: Double,
    val purchaseUnit: PurchaseUnit,
    val packMultiplier: Long = 1L,
    val purchaseDate: Long,
    val notes: String? = null,
    val createdAt: Long,
)
