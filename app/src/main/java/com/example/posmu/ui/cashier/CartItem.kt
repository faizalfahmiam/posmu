package com.example.posmu.ui.cashier

import com.example.posmu.data.local.entity.ProductEntity

data class CartItem(
    val product: ProductEntity,
    val quantity: Int = 1,
    val discount: Double = 0.0
) {
    val subtotal: Double get() = (product.price - discount) * quantity
}
