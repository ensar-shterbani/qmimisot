package com.ensar.qmimisot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ensar.qmimisot.data.local.entities.PurchaseRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseRecordDao {
    @Query("SELECT * FROM purchase_records ORDER BY purchase_date DESC")
    fun getAllPurchases(): Flow<List<PurchaseRecordEntity>>

    @Query("SELECT * FROM purchase_records WHERE purchase_id = :purchaseId")
    fun getPurchaseById(purchaseId: Long): Flow<PurchaseRecordEntity?>

    @Query("SELECT * FROM purchase_records WHERE product_id = :productId " +
            "ORDER BY purchase_date DESC, created_at DESC")
    fun getPurchasesForProduct(productId: Long): Flow<List<PurchaseRecordEntity>>

    @Query("SELECT * FROM purchase_records WHERE store_id = :storeId " +
            "ORDER BY purchase_date DESC, created_at DESC")
    fun getPurchasesForStore(storeId: Long): Flow<List<PurchaseRecordEntity>>

    @Query("UPDATE purchase_records SET store_id = :newStoreId " +
            "WHERE store_id = :oldStoreId")
    suspend fun reassignStore(oldStoreId: Long, newStoreId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(purchase: PurchaseRecordEntity): Long

    @Update
    suspend fun update(purchase: PurchaseRecordEntity)

    @Query("DELETE FROM purchase_records WHERE purchase_id = :purchaseId")
    suspend fun deleteById(purchaseId: Long)
}