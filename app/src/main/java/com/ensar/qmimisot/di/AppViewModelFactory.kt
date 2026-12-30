package com.ensar.qmimisot.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ensar.qmimisot.QmimiSotApplication

object AppViewModelFactory {
    val Factory = viewModelFactory {
        // TODO: Will initialize ViewModels here when they are created.
    }

    private fun CreationExtras.appContainer(): AppContainer {
        val application = this[APPLICATION_KEY] as QmimiSotApplication
        return application.container
    }
}