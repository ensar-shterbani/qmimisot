package com.ensar.qmimisot.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.core.content.edit

class UserPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private val _currencySymbol = MutableStateFlow(
        prefs.getString(KEY_CURRENCY_SYMBOL, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
    )
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    fun setCurrencySymbol(symbol: String) {
        val sanitized = symbol.trim().ifEmpty { DEFAULT_CURRENCY }
        prefs.edit { putString(KEY_CURRENCY_SYMBOL, sanitized) }
        _currencySymbol.value = sanitized
    }

    companion object {
        private const val PREFS_NAME = "qmimi_sot_prefs"
        private const val KEY_CURRENCY_SYMBOL = "currency_symbol"
        const val DEFAULT_CURRENCY = "€"
    }
}