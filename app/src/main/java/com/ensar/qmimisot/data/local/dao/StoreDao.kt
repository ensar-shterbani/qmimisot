package com.ensar.qmimisot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ensar.qmimisot.data.local.entities.StoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores ORDER BY name ASC")
    fun getAllStores(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores WHERE store_id = :storeId")
    fun getStoreById(storeId: Long): Flow<StoreEntity?>

    @Query("SELECT COUNT(*) from purchase_records WHERE store_id = :storeId")
    suspend fun countPurchasesForStore(storeId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(store: StoreEntity): Long

    @Update
    suspend fun update(store: StoreEntity)

    @Query("DELETE FROM stores WHERE store_id = :storeId")
    suspend fun deleteById(storeId: Long)
}