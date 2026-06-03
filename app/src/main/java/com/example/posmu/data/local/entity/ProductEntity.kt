package com.example.posmu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val sku: String,
    val price: Double,
    val stock: Int,
    val minStock: Int,
    val category: String,
    val imageUrl: String? = null
) {
    val isLowStock: Boolean get() = stock <= minStock
    val isOutOfStock: Boolean get() = stock <= 0
}
