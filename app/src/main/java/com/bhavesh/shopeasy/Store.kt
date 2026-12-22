package com.bhavesh.shopeasy

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Cart and order persistence using SharedPreferences + Gson. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("shop", Context.MODE_PRIVATE)
    private val gson = Gson()

    var cart: List<CartItem>
        get() = gson.fromJson(prefs.getString("cart", "[]"), object : TypeToken<List<CartItem>>() {}.type)
        private set(value) = prefs.edit().putString("cart", gson.toJson(value)).apply()

    var orders: List<Order>
        get() = gson.fromJson(prefs.getString("orders", "[]"), object : TypeToken<List<Order>>() {}.type)
        private set(value) = prefs.edit().putString("orders", gson.toJson(value)).apply()

    val total get() = cart.sumOf { it.product.price * it.quantity }

    fun changeQuantity(product: Product, delta: Int) {
        val items = cart.toMutableList()
        val index = items.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val quantity = items[index].quantity + delta
            if (quantity > 0) items[index] = items[index].copy(quantity = quantity) else items.removeAt(index)
        } else if (delta > 0) {
            items.add(CartItem(product, delta))
        }
        cart = items
    }

    fun placeOrder() {
        if (cart.isEmpty()) return
        orders = listOf(Order(System.currentTimeMillis(), cart, total)) + orders
        cart = emptyList()
    }

    fun cancelOrder(id: Long) {
        orders = orders.map { if (it.id == id) it.copy(status = "Cancelled") else it }
    }
}
