package com.ensar.qmimisot.data.repository

import com.ensar.qmimisot.data.local.dao.StoreDao
import com.ensar.qmimisot.data.mapper.toEntity
import com.ensar.qmimisot.data.mapper.toModel
import com.ensar.qmimisot.data.model.Store
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StoreRepository(private val storeDao: StoreDao) {
    fun getAllStores(): Flow<List<Store>> = storeDao.getAllStores().map {
        entities -> entities.map { it.toModel() }
    }

    fun getStoreById(storeId: Long): Flow<Store?> =
        storeDao.getStoreById(storeId).map {
            it?.toModel()
        }

    suspend fun createStore(store: Store): DataResult<Long> = safeWrite(
        onConstraintViolation = { DataError.DuplicateName }
    ) {
        val entity = store.copy(
            name = store.name.trim(),
            locationNote = store.locationNote?.trim()?.takeIf { it.isNotEmpty() },
        ).toEntity()
        storeDao.insert(entity)
    }

    suspend fun updateStore(store: Store): DataResult<Unit> = safeWrite(
        onConstraintViolation = { DataError.DuplicateName }
    ) {
        val entity = store.copy(
            name = store.name.trim(),
            locationNote = store.locationNote?.trim()?.takeIf { it.isNotEmpty() }
        ).toEntity()
        storeDao.update(entity)
    }

    suspend fun deleteStore(store: Store): DataResult<Unit> {
        val storeId = store.storeId
        val count = storeDao.countPurchasesForStore(storeId)
        if (count > 0) {
            return DataResult.Error(DataError.StoreHasPurchases(count))
        }
        return safeWrite {
            storeDao.deleteById(storeId)
        }
    }
}