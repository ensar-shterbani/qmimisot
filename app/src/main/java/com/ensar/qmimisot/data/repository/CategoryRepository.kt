package com.ensar.qmimisot.data.repository

import com.ensar.qmimisot.data.local.dao.CategoryDao
import com.ensar.qmimisot.data.mapper.toEntity
import com.ensar.qmimisot.data.mapper.toModel
import com.ensar.qmimisot.data.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepository(private val categoryDao: CategoryDao) {
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories().map {
        entities ->  entities.map { it.toModel() }
    }

    fun getCategoryById(categoryId: Long): Flow<Category?> =
         categoryDao.getCategoryById(categoryId).map {
            it?.toModel()
        }


    suspend fun createCategory(name: String): DataResult<Long> = safeWrite(
        onConstraintViolation = { DataError.DuplicateName }
    ) {
        val trimmed = name.trim()
        val entity = Category(name = trimmed).toEntity()
        categoryDao.insert(entity)
    }

    suspend fun updateCategory(category: Category): DataResult<Unit> = safeWrite(
        onConstraintViolation = { DataError.DuplicateName }
    ) {
        val entity = category.copy(name = category.name.trim()).toEntity()
        categoryDao.update(entity)
    }

    suspend fun deleteCategory(category: Category): DataResult<Unit> = safeWrite {
        val categoryId = category.categoryId
        categoryDao.deleteById(categoryId)
    }
}