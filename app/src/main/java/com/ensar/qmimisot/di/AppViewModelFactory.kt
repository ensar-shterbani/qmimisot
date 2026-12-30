package com.ensar.qmimisot.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ensar.qmimisot.QmimiSotApplication
import com.ensar.qmimisot.core.ui.feature.products.edit.AddEditProductViewModel

object AppViewModelFactory {
    val Factory = viewModelFactory {
        initializer {
            val container = appContainer()

            AddEditProductViewModel(
                savedStateHandle = createSavedStateHandle(),
                productRepository = container.productRepository,
                categoryRepository = container.categoryRepository,
                purchaseRecordRepository = container.purchaseRecordRepository,
            )
        }
    }

    private fun CreationExtras.appContainer(): AppContainer {
        val application = this[APPLICATION_KEY] as QmimiSotApplication
        return application.container
    }
}