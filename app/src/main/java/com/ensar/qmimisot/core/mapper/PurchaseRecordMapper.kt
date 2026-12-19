package com.ensar.qmimisot.core.mapper

import com.ensar.qmimisot.data.local.entities.PurchaseRecordEntity
import com.ensar.qmimisot.data.model.PurchaseRecord
import com.ensar.qmimisot.data.model.Store

class PurchaseRecordMapper {
    fun PurchaseRecordEntity.toModel(store: Store): PurchaseRecord =
        PurchaseRecord(
            purchaseId = purchaseId,
            productId = productId,
            store = store,
            priceMinorUnits = priceMinorUnits,
            quantity = quantity,
            purchaseUnit = purchaseUnit,
            packMultiplier = packMultiplier,
            purchaseDate = purchaseDate,
            notes = notes,
            createdAt = createdAt,
        )

    fun PurchaseRecord.toEntity(): PurchaseRecordEntity =
        PurchaseRecordEntity(
            purchaseId = purchaseId,
            productId = productId,
            storeId = store.storeId,
            priceMinorUnits = priceMinorUnits,
            quantity = quantity,
            purchaseUnit = purchaseUnit,
            packMultiplier = packMultiplier,
            purchaseDate = purchaseDate,
            notes = notes,
            createdAt = createdAt,
        )
}