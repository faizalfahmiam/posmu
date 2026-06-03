package com.example.posmu.core.util

import com.example.posmu.data.local.entity.ProductEntity

object DummyData {
    val products = listOf(
        ProductEntity(
            id = 1,
            name = "Classic Beef Burger",
            sku = "BRG-001",
            price = 45000.0,
            stock = 25,
            minStock = 5,
            category = "Makanan",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500"
        ),
        ProductEntity(
            id = 2,
            name = "Caramel Macchiato",
            sku = "COF-001",
            price = 32000.0,
            stock = 3,
            minStock = 5,
            category = "Minuman",
            imageUrl = "https://images.unsplash.com/photo-1485808191679-5f86510681a2?w=500"
        ),
        ProductEntity(
            id = 3,
            name = "Pizza Margherita",
            sku = "PZ-001",
            price = 85000.0,
            stock = 12,
            minStock = 5,
            category = "Makanan",
            imageUrl = "https://images.unsplash.com/photo-1574071318508-1cdbad80ad38?w=500"
        ),
        ProductEntity(
            id = 4,
            name = "Greek Salad Bowl",
            sku = "SLD-001",
            price = 38000.0,
            stock = 15,
            minStock = 5,
            category = "Makanan",
            imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500"
        ),
        ProductEntity(
            id = 5,
            name = "Chocolate Lava",
            sku = "DS-001",
            price = 28000.0,
            stock = 4,
            minStock = 5,
            category = "Snack",
            imageUrl = "https://images.unsplash.com/photo-1624353365286-3f8d62daad51?w=500"
        ),
        ProductEntity(
            id = 6,
            name = "Glazed Donuts",
            sku = "DS-002",
            price = 15000.0,
            stock = 50,
            minStock = 10,
            category = "Snack",
            imageUrl = "https://images.unsplash.com/photo-1527515637462-cff94eecc1ac?w=500"
        )
    )
}
