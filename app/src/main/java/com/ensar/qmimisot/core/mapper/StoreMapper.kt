package com.ensar.qmimisot.core.mapper

import com.ensar.qmimisot.data.local.entities.StoreEntity
import com.ensar.qmimisot.data.model.Store

class StoreMapper {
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
}