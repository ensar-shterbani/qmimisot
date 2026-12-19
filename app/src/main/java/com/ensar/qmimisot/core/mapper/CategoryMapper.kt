package com.ensar.qmimisot.core.mapper

import com.ensar.qmimisot.data.model.Category
import com.ensar.qmimisot.data.local.entities.CategoryEntity

class CategoryMapper {
    fun CategoryEntity.toModel(): Category =
        Category(
            categoryId = categoryId,
            name = name,
        )

    fun Category.toEntity(): CategoryEntity =
        CategoryEntity(
            categoryId = categoryId,
            name = name,
        )
}