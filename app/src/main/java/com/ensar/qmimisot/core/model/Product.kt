package com.ensar.qmimisot.core.model

data class Product(
    val productId: Long = 0L,
    val name: String,
    val brand: String? = null,
    val category: Category? = null,
    val unitFamily: UnitFamily,
    val description: String? = null,
    val imageUri: String? = null,
    val createdAt: Long,
)
