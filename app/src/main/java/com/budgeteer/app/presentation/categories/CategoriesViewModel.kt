package com.budgeteer.app.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgeteer.app.domain.model.Category
import com.budgeteer.app.domain.model.CategoryType
import com.budgeteer.app.domain.repository.CategoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _selectedType = MutableStateFlow(CategoryType.EXPENSE)
    private val _isAddCategoryDialogOpen = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        observeCategories()
    }

    private fun observeCategories() {
        viewModelScope.launch {
            combine(
                _selectedType.flatMapLatest { type ->
                    categoryRepository.observeActiveCategoriesByType(type).map { categories -> Pair(type, categories) }
                },
                _isAddCategoryDialogOpen
            ) { (type, categories), isAddOpen ->
                CategoriesUiState(
                    isLoading = false,
                    selectedType = type,
                    categories = categories,
                    isAddCategoryDialogOpen = isAddOpen
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun onTypeSelected(type: CategoryType) {
        _selectedType.value = type
    }

    fun onOpenAddCategoryDialog() {
        _isAddCategoryDialogOpen.value = true
    }

    fun onDismissAddCategoryDialog() {
        _isAddCategoryDialogOpen.value = false
    }

    fun onAddCategory(name: String, iconIdentifier: String, colorHex: String) {
        viewModelScope.launch {
            val category = Category(
                name = name,
                type = _selectedType.value,
                iconIdentifier = iconIdentifier,
                colorHex = colorHex,
                isActive = true
            )
            categoryRepository.insertCategory(category)
            onDismissAddCategoryDialog()
        }
    }

    fun onArchiveCategory(id: Long) {
        viewModelScope.launch {
            categoryRepository.archiveCategory(id)
        }
    }
}
