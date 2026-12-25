package com.ensar.qmimisot.core.utils

import com.ensar.qmimisot.data.model.UnitFamily
import kotlin.math.roundToLong

enum class ValidationError {
    REQUIRED,
    TOO_LONG,
    MUST_BE_POSITIVE,
    INVALID_NUMBER,
    MIN_ONE_PACK,
    FUTURE_DATE_NOT_ALLOWED,
}

data class ProductValidationResult(
    val nameError: ValidationError? = null,
    val unitFamilyError: ValidationError? = null,
) {
    val isValid: Boolean
        get() = nameError == null && unitFamilyError == null
}

data class PurchaseValidationResult(
    val productError: ValidationError? = null,
    val storeError: ValidationError? = null,
    val priceError: ValidationError? = null,
    val quantityError: ValidationError? = null,
    val packError: ValidationError? = null,
    val dateError: ValidationError? = null,
    val parsedPriceMinorUnits: Long? = null,
    val parsedQuantity: Double? = null,
    val parsedPackMultiplier: Long? = null,
) {
    val isValid: Boolean
        get() = productError == null &&
                storeError == null &&
                priceError == null &&
                quantityError == null &&
                packError == null &&
                dateError == null
}

object InputValidator {
    private const val MAX_PRODUCT_NAME_LENGTH = 100
    private const val MAX_STORE_NAME_LENGTH = 80
    private const val MAX_CATEGORY_NAME_LENGTH = 50

    fun validateProduct(name: String, unitFamily: UnitFamily?): ProductValidationResult {
        val trimmed = name.trim()
        val nameError = when {
            trimmed.isBlank() -> ValidationError.REQUIRED
            trimmed.length > MAX_PRODUCT_NAME_LENGTH -> ValidationError.TOO_LONG
            else -> null
        }
        val unitFamilyError = if(unitFamily == null) ValidationError.REQUIRED else null
        return ProductValidationResult(
            nameError = nameError,
            unitFamilyError = unitFamilyError,
        )
    }

    private fun validateShortName(name: String, maxLength: Int): ValidationError? {
        val trimmed = name.trim()
        return when {
            trimmed.isBlank() -> ValidationError.REQUIRED
            trimmed.length > maxLength -> ValidationError.TOO_LONG
            else -> null
        }
    }

    fun validateStoreName(name: String): ValidationError? =
        validateShortName(name, MAX_STORE_NAME_LENGTH)

    fun validateCategoryName(name: String): ValidationError? =
        validateShortName(name, MAX_CATEGORY_NAME_LENGTH)

    fun validatePurchase(
        productSelected: Boolean,
        storeSelected: Boolean,
        priceInput: String,
        quantityInput: String,
        packInput: String,
        purchaseDateEpochDay: Long,
        todayEpochDay: Long,
    ): PurchaseValidationResult {
        val productError = if(!productSelected) ValidationError.REQUIRED else null
        val storeError = if(!storeSelected) ValidationError.REQUIRED else null

        val price = parseDecimal(priceInput)
        val priceError = when {
            priceInput.isBlank() -> ValidationError.REQUIRED
            price == null -> ValidationError.INVALID_NUMBER
            price <= 0.0 -> ValidationError.MUST_BE_POSITIVE
            else -> null
        }
        val priceMinorUnits = if(priceError == null && price != null) {
            (price * 100.0).roundToLong().takeIf { it > 0L }
        } else null

        val finalPriceError = if(priceError == null && priceMinorUnits == null) {
            ValidationError.MUST_BE_POSITIVE
        } else priceError

        val quantity = parseDecimal(quantityInput)
        val quantityError = when {
            quantityInput.isBlank() -> ValidationError.REQUIRED
            quantity == null -> ValidationError.INVALID_NUMBER
            quantity <= 0.0 -> ValidationError.MUST_BE_POSITIVE
            else -> null
        }
        val parsedQuantity = quantity?.takeIf { quantityError == null }

        val pack = if(packInput.isBlank()) 1L else packInput.trim().toLongOrNull()
        val packError = when {
            pack == null -> ValidationError.INVALID_NUMBER
            pack < 1L -> ValidationError.MIN_ONE_PACK
            else -> null
        }
        val parsedPackMultiplier = pack?.takeIf { packError == null }

        val dateError = if(purchaseDateEpochDay > todayEpochDay) {
            ValidationError.FUTURE_DATE_NOT_ALLOWED
        } else null

        return PurchaseValidationResult(
            productError = productError,
            storeError = storeError,
            priceError = finalPriceError,
            quantityError = quantityError,
            packError = packError,
            dateError = dateError,
            parsedPriceMinorUnits = priceMinorUnits,
            parsedQuantity = parsedQuantity,
            parsedPackMultiplier = parsedPackMultiplier,
        )
    }

    /** Accepts both '.' and ',' as decimal separators **/
    fun parseDecimal(input: String): Double? {
        val normalized = input.trim().replace(",", ".")
        if(normalized.isBlank()) return null
        return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
    }

}