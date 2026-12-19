package com.ensar.qmimisot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ensar.qmimisot.data.local.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY created_at DESC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE product_id = :productId")
    fun getProductById(productId: Long): Flow<ProductEntity?>

    @Query(
        """
        SELECT * FROM products
        WHERE name LIKE '%' || :query || '%'
           OR brand LIKE '%' || :query || '%'
        ORDER BY name ASC
        """
    )
    fun searchByNameOrBrand(query: String): Flow<List<ProductEntity>>

    @Query(
        """
        SELECT * FROM products
        WHERE LOWER(name) = LOWER(:name)
          AND (
              (:brand IS NULL AND brand IS NULL)
              OR LOWER(brand) = LOWER(:brand)
          )
        LIMIT 1
        """
    )
    suspend fun findByNameAndBrand(name: String, brand: String?): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Query("DELETE FROM products WHERE product_id = :productId")
    suspend fun deleteById(productId: Long)
}