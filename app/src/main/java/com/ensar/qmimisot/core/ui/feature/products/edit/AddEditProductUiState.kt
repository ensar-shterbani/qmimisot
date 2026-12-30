package com.ensar.qmimisot.core.ui.feature.products.edit

import com.ensar.qmimisot.core.utils.ValidationError
import com.ensar.qmimisot.data.model.Category
import com.ensar.qmimisot.data.model.UnitFamily

data class AddEditProductUiState(
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val name: String = "",
    val brand: String = "",
    val selectedCategory: Category? = null,
    val availableCategories: List<Category> = emptyList(),
    val unitFamily: UnitFamily? = null,
    val isUnitFamilyLocked: Boolean = false,
    val description: String = "",
    val imageUri: String? = null,
    val nameError: ValidationError? = null,
    val unitFamilyError: ValidationError? = null,
    val showDuplicateWarning: Boolean = false,
)

sealed class AddEditProductEvent {
    data object NavigateBack: AddEditProductEvent()
    data class ShowError(val message: String): AddEditProductEvent()
}