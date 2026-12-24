package com.ensar.qmimisot.data.repository

import com.ensar.qmimisot.data.local.dao.PurchaseRecordDao
import com.ensar.qmimisot.data.local.dao.StoreDao
import com.ensar.qmimisot.data.mapper.toEntity
import com.ensar.qmimisot.data.mapper.toModel
import com.ensar.qmimisot.data.model.PurchaseRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class PurchaseRecordRepository(
    private val purchaseRecordDao: PurchaseRecordDao,
    private val storeDao: StoreDao,
) {
    fun getAllPurchases(): Flow<List<PurchaseRecord>> = combine(
        purchaseRecordDao.getAllPurchases(),
        storeDao.getAllStores(),
    ) {
        purchaseRecordEntities, storeEntities ->
        val storeMap = storeEntities.associate { it.storeId to it.toModel() }
        purchaseRecordEntities.mapNotNull { entity ->
            val store = storeMap[entity.storeId] ?: return@mapNotNull null
            entity.toModel(store)
        }
    }

    fun getPurchaseById(purchaseId: Long): Flow<PurchaseRecord?> = combine(
        purchaseRecordDao.getPurchaseById(purchaseId),
        storeDao.getAllStores(),
    ) {
        purchaseRecordEntity, storeEntities ->
        purchaseRecordEntity?.let { entity ->
            val store = storeEntities.firstOrNull {
                it.storeId == entity.storeId
            }?.toModel()
            store?.let { entity.toModel(it) }
        }
    }

    fun getPurchasesForProduct(productId: Long): Flow<List<PurchaseRecord>> = combine(
        purchaseRecordDao.getPurchasesForProduct(productId),
        storeDao.getAllStores(),
    ) {
        purchaseRecordEntities, storeEntities ->
        val storeMap = storeEntities.associate { it.storeId to it.toModel() }
        purchaseRecordEntities.mapNotNull { entity ->
            val store = storeMap[entity.storeId] ?: return@mapNotNull null
            entity.toModel(store)
        }
    }

    fun getPurchasesForStore(storeId: Long): Flow<List<PurchaseRecord>> = combine(
        purchaseRecordDao.getPurchasesForStore(storeId),
        storeDao.getStoreById(storeId),
    ) {
        purchaseRecordEntities, storeEntity ->
        val store = storeEntity?.toModel() ?: return@combine emptyList()
        purchaseRecordEntities.map { it.toModel(store) }
    }

    suspend fun reassignStore(oldStoreId: Long, newStoreId: Long): DataResult<Unit> {
        if(oldStoreId == newStoreId) return DataResult.Success(Unit)
        return safeWrite {
            purchaseRecordDao.reassignStore(oldStoreId, newStoreId)
        }
    }

    suspend fun createPurchase(purchase: PurchaseRecord): DataResult<Long> {
        val normalized = purchase.copy(
            productId = purchase.productId,
            store = purchase.store,
            priceMinorUnits = purchase.priceMinorUnits,
            quantity = purchase.quantity,
            purchaseUnit = purchase.purchaseUnit,
            purchaseDate = purchase.purchaseDate,
            notes = purchase.notes?.trim()?.takeIf { it.isNotEmpty() },
            createdAt = if(purchase.createdAt == 0L) System.currentTimeMillis() else purchase.createdAt,
        )
        return safeWrite {
            val entity = normalized.toEntity()
            purchaseRecordDao.insert(entity)
        }
    }

    suspend fun updatePurchase(purchase: PurchaseRecord): DataResult<Unit> = safeWrite {
        val entity = purchase.copy(
            store = purchase.store,
            priceMinorUnits = purchase.priceMinorUnits,
            quantity = purchase.quantity,
            purchaseUnit = purchase.purchaseUnit,
            purchaseDate = purchase.purchaseDate,
            notes = purchase.notes?.trim()?.takeIf { it.isNotEmpty() },
        ).toEntity()
        purchaseRecordDao.update(entity)
    }

    suspend fun deletePurchase(purchase: PurchaseRecord): DataResult<Unit> = safeWrite {
        val purchaseId = purchase.purchaseId
        purchaseRecordDao.deleteById(purchaseId)
    }
}