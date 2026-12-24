package com.ensar.qmimisot.data.repository

import com.ensar.qmimisot.data.local.dao.CategoryDao
import com.ensar.qmimisot.data.local.dao.ProductDao
import com.ensar.qmimisot.data.mapper.toEntity
import com.ensar.qmimisot.data.mapper.toModel
import com.ensar.qmimisot.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ProductRepository(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    ) {
    fun getAllProducts(): Flow<List<Product>> = combine(
        productDao.getAllProducts(),
        categoryDao.getAllCategories(),
    ) {
        productEntities, categoryEntities ->
        val categoryMap = categoryEntities.associate { it.categoryId to it.toModel() }
        productEntities.map { entity ->
            val category = entity.categoryId?.let { categoryMap[it] }
            entity.toModel(category)
        }
    }

    fun getProductById(productId: Long): Flow<Product?> = combine(
        productDao.getProductById(productId),
        categoryDao.getAllCategories(),
    ) {
        productEntity, categoryEntities ->
        productEntity?.let { entity ->
            val category = entity.categoryId?.let { id ->
                categoryEntities.firstOrNull { it.categoryId == id }?.toModel()
            }
            entity.toModel(category)
        }
    }

    fun searchProducts(query: String): Flow<List<Product>> {
        val trimmed = query.trim()
        if(trimmed.isEmpty()) return getAllProducts()

        return combine(
            productDao.searchByNameOrBrand(trimmed),
            categoryDao.getAllCategories(),
        ) {
            productEntities, categoryEntities ->
            val categoryMap = categoryEntities.associate { it.categoryId to it.toModel() }
            productEntities.map { entity ->
                val category = entity.categoryId?.let { categoryMap[it] }
                entity.toModel(category)
            }
        }
    }

    suspend fun createProduct(
        product: Product,
        allowDuplicate: Boolean = false,
        ): DataResult<Long> {
            val normalized = product.copy(
                name = product.name.trim(),
                brand = product.brand?.trim()?.takeIf { it.isNotEmpty() },
                description = product.description?.trim()?.takeIf { it.isNotEmpty() },
                createdAt = if(product.createdAt == 0L) System.currentTimeMillis() else product.createdAt
            )
            if(!allowDuplicate) {
                val existing = productDao.findByNameAndBrand(normalized.name, normalized.brand)
                if(existing != null) {
                    return DataResult.Error(DataError.DuplicateName)
                }
            }
            return safeWrite {
                val entity = normalized.toEntity()
                productDao.insert(entity)
            }
    }

    suspend fun updateProduct(product: Product): DataResult<Unit> = safeWrite {
        val entity = product.copy(
            name = product.name.trim(),
            brand = product.brand?.trim()?.takeIf { it.isNotEmpty() },
            description = product.description?.trim()?.takeIf { it.isNotEmpty() }
        ).toEntity()
        productDao.update(entity)
    }

    suspend fun deleteProduct(product: Product): DataResult<Unit> = safeWrite {
        val productId = product.productId
        productDao.deleteById(productId)
    }
}