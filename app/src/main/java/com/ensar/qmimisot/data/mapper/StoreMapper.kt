package com.ensar.qmimisot.data.mapper

import com.ensar.qmimisot.data.local.entities.StoreEntity
import com.ensar.qmimisot.data.model.Store

    fun StoreEntity.toModel(): Store =
        Store(
            storeId = storeId,
            name = name,
            locationNote = locationNote,
        )

    fun Store.toEntity(): StoreEntity =
        StoreEntity(
            storeId = storeId,
            name = name,
            locationNote = locationNote,
        )