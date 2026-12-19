package com.ensar.qmimisot.core.mapper

import com.ensar.qmimisot.data.local.entities.ProductEntity
import com.ensar.qmimisot.data.model.Category
import com.ensar.qmimisot.data.model.Product

class ProductMapper {
    fun ProductEntity.toModel(category: Category?): Product =
        Product(
            productId = productId,
            name = name,
            brand = brand,
            category = category,
            unitFamily = unitFamily,
            description = description,
            imageUri = imageUri,
            createdAt = createdAt,
        )

    fun Product.toEntity(): ProductEntity =
        ProductEntity(
            productId = productId,
            name = name,
            brand = brand,
            categoryId = category?.categoryId,
            unitFamily = unitFamily,
            description = description,
            imageUri = imageUri,
            createdAt = createdAt,
        )
}