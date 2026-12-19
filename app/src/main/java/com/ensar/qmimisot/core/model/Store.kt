package com.ensar.qmimisot.core.model

data class Store(
    val storeId: Long = 0L,
    val name: String,
    val locationNote: String? = null,
)
