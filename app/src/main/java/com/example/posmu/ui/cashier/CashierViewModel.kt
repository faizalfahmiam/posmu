package com.example.posmu.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posmu.data.local.entity.ProductEntity
import com.example.posmu.data.repository.PosMuRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CashierViewModel(private val repository: PosMuRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    private var lastCartItems: List<CartItem>? = null

    val products: StateFlow<List<ProductEntity>> = combine(_searchQuery, _selectedCategory) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        if (query.isNotEmpty()) {
            repository.searchProducts(query)
        } else if (category != "Semua") {
            repository.getProductsByCategory(category)
        } else {
            repository.allProducts
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subtotal = _cartItems.map { items ->
        items.sumOf { it.subtotal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val tax = subtotal.map { it * 0.11 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val total = combine(subtotal, tax) { s, t -> s + t }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Payment States
    private val _cashReceived = MutableStateFlow(0.0)
    val cashReceived = _cashReceived.asStateFlow()

    val changeDue = combine(total, _cashReceived) { t, r ->
        if (r >= t) r - t else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun addToCart(product: ProductEntity) {
        _cartItems.update { currentItems ->
            val existingItem = currentItems.find { it.product.id == product.id }
            if (existingItem != null) {
                currentItems.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                currentItems + CartItem(product)
            }
        }
    }

    fun removeFromCart(product: ProductEntity) {
        lastCartItems = _cartItems.value
        _cartItems.update { currentItems ->
            currentItems.filterNot { it.product.id == product.id }
        }
    }

    fun undoCartAction() {
        lastCartItems?.let { items ->
            _cartItems.value = items
            lastCartItems = null
        }
    }

    fun clearCart() {
        lastCartItems = _cartItems.value
        _cartItems.value = emptyList()
    }

    fun updateQuantity(product: ProductEntity, quantity: Int) {
        _cartItems.update { currentItems ->
            currentItems.map {
                if (it.product.id == product.id) it.copy(quantity = quantity) else it
            }
        }
    }

    fun onCashReceivedChanged(amount: Double) {
        _cashReceived.value = amount
    }

    fun resetPayment() {
        _cashReceived.value = 0.0
    }
}
