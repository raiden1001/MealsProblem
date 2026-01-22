package com.example.mealo.features.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealo.network.model.Category
import com.example.mealo.repository.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private val _selectedCategoryIndex = MutableStateFlow(0)
    val selectedCategoryIndex: StateFlow<Int> = _selectedCategoryIndex.asStateFlow()

    init {
        loadMenu()
    }

    fun loadMenu() {
        viewModelScope.launch {
            _uiState.value = MenuUiState.Loading
            menuRepository.getMenu()
                .onSuccess { categories ->
                    _uiState.value = MenuUiState.Success(categories)
                }
                .onFailure { error ->
                    _uiState.value = MenuUiState.Error(error.message ?: "Failed to load menu")
                }
        }
    }

    fun selectCategory(index: Int) {
        _selectedCategoryIndex.value = index
    }
}

sealed class MenuUiState {
    object Loading : MenuUiState()
    data class Success(val categories: List<Category>) : MenuUiState()
    data class Error(val message: String) : MenuUiState()
}

