package com.bhavesh.shopeasy

data class Product(val id: Int, val title: String, val price: Double, val category: String, val image: String)
data class CartItem(val product: Product, val quantity: Int)
data class Order(val id: Long, val items: List<CartItem>, val total: Double, val status: String = "Placed")
