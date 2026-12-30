package com.ensar.qmimisot.core.ui.feature.products.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensar.qmimisot.core.utils.InputValidator
import com.ensar.qmimisot.data.model.Category
import com.ensar.qmimisot.data.model.Product
import com.ensar.qmimisot.data.model.UnitFamily
import com.ensar.qmimisot.data.repository.CategoryRepository
import com.ensar.qmimisot.data.repository.DataError
import com.ensar.qmimisot.data.repository.DataResult
import com.ensar.qmimisot.data.repository.ProductRepository
import com.ensar.qmimisot.data.repository.PurchaseRecordRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddEditProductViewModel(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val purchaseRecordRepository: PurchaseRecordRepository,
): ViewModel() {
    private val productId: Long? = savedStateHandle.get<Long>(ARG_PRODUCT_ID)?.takeIf { it > 0L }
    private var existingCreatedAt: Long = 0L

    private val _uiState = MutableStateFlow(
        AddEditProductUiState(
            isEditMode = productId != null,
            isLoading = productId != null,
        )
    )
    val uiState: StateFlow<AddEditProductUiState> = _uiState.asStateFlow()

    private val _events = Channel<AddEditProductEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        observeCategories()
        if(productId != null) {
            loadProduct(productId)
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(availableCategories = categories) }
            }
        }
    }

    private fun loadProduct(id: Long) {
        viewModelScope.launch {
            val product = productRepository.getProductById(id).first()
            if(product == null) {
                _uiState.update { it.copy(isLoading = false) }
                _events.send(AddEditProductEvent.ShowError("Product not found"))
                _events.send(AddEditProductEvent.NavigateBack)
                return@launch
            }
            val hasPurchases = purchaseRecordRepository.getPurchasesForProduct(id).first().isNotEmpty()
            existingCreatedAt = product.createdAt
            _uiState.update {
                it.copy(
                    isLoading = false,
                    name = product.name,
                    brand = product.brand.orEmpty(),
                    selectedCategory = product.category,
                    unitFamily = product.unitFamily,
                    isUnitFamilyLocked = hasPurchases,
                    description = product.description.orEmpty(),
                    imageUri = product.imageUri,
                )
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun onBrandChanged(brand: String) {
        _uiState.update { it.copy(brand = brand) }
    }

    fun onCategorySelected(category: Category?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onUnitFamilySelected(unitFamily: UnitFamily) {
        if(_uiState.value.isUnitFamilyLocked) return
        _uiState.update { it.copy(unitFamily = unitFamily, unitFamilyError = null) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onImageSelected(uri: String?) {
        _uiState.update { it.copy(imageUri = uri) }
    }

    fun onCreateCategory(name: String) {
        if(InputValidator.validateCategoryName(name) != null) return
        viewModelScope.launch {
            when(val result = categoryRepository.createCategory(name)) {
                is DataResult.Success -> {
                    val created = _uiState.value.availableCategories.firstOrNull {
                        it.categoryId == result.data
                    } ?: Category(categoryId = result.data, name = name.trim())
                    _uiState.update { it.copy(selectedCategory = created) }
                }
                is DataResult.Error -> {
                    val message = if(result.error is DataError.DuplicateName) {
                        "Category already exists"
                    } else {
                        "Could not create category"
                    }
                    _events.send(AddEditProductEvent.ShowError(message))
                }
            }
        }
    }

    fun onSaveClick() {
        saveProduct(allowDuplicate = false)
    }

    fun onConfirmDuplicateSave() {
        _uiState.update { it.copy(showDuplicateWarning = false) }
        saveProduct(allowDuplicate = true)
    }

    fun onDismissDuplicateWarning() {
        _uiState.update { it.copy(showDuplicateWarning = false) }
    }

    private fun saveProduct(allowDuplicate: Boolean) {
        val state = _uiState.value
        if(state.isSaving) return

        val validation = InputValidator.validateProduct(state.name, state.unitFamily)
        if(!validation.isValid) {
            _uiState.update {
                it.copy(
                    nameError = validation.nameError,
                    unitFamilyError = validation.unitFamilyError,
                )
            }
            return
        }

        val product = Product(
            productId = productId ?: 0L,
            name = state.name,
            brand = state.brand.takeIf { it.isNotBlank() },
            category = state.selectedCategory,
            unitFamily = state.unitFamily ?: return,
            description = state.description.takeIf { it.isNotBlank() },
            imageUri = state.imageUri,
            createdAt = existingCreatedAt,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = if(productId == null) {
                productRepository.createProduct(product, allowDuplicate = allowDuplicate)
            } else {
                productRepository.updateProduct(product)
            }
            when(result) {
                is DataResult.Success -> _events.send(AddEditProductEvent.NavigateBack)
                is DataResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    if(result.error is DataError.DuplicateName) {
                        _uiState.update { it.copy(showDuplicateWarning = true) }
                    } else {
                        _events.send(AddEditProductEvent.ShowError("Failed to save product"))
                    }
                }
            }
        }
    }

    companion object {
        const val ARG_PRODUCT_ID = "productId"
    }
}