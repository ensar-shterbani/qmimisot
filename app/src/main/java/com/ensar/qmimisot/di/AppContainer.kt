package com.ensar.qmimisot.di

import android.content.Context
import com.ensar.qmimisot.data.local.QmimiSotDatabase
import com.ensar.qmimisot.data.preferences.UserPreferences
import com.ensar.qmimisot.data.repository.CategoryRepository
import com.ensar.qmimisot.data.repository.ProductRepository
import com.ensar.qmimisot.data.repository.PurchaseRecordRepository
import com.ensar.qmimisot.data.repository.StoreRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: QmimiSotDatabase by lazy {
        QmimiSotDatabase.getInstance(appContext)
    }

    val userPreferences: UserPreferences by lazy {
        UserPreferences(appContext)
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }

    val storeRepository: StoreRepository by lazy {
        StoreRepository(database.storeDao())
    }

    val productRepository: ProductRepository by lazy {
        ProductRepository(
            database.productDao(),
            database.categoryDao(),
        )
    }

    val purchaseRecordRepository: PurchaseRecordRepository by lazy {
        PurchaseRecordRepository(
            database.purchaseRecordDao(),
            database.storeDao(),
            )
    }
}