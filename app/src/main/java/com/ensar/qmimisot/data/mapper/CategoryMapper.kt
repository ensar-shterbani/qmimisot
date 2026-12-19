package com.ensar.qmimisot.data.mapper

import com.ensar.qmimisot.data.model.Category
import com.ensar.qmimisot.data.local.entities.CategoryEntity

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