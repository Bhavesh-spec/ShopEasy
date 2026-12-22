package com.bhavesh.shopeasy

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bhavesh.shopeasy.databinding.ActivityMainBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private enum class Tab { SHOP, CART, ORDERS }

    private lateinit var binding: ActivityMainBinding
    private lateinit var store: Store
    private val adapter = RowAdapter(::onRowClick)
    private var products = emptyList<Product>()
    private var category = ALL
    private var tab = Tab.SHOP

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        store = Store(this)

        binding.list.layoutManager = LinearLayoutManager(this)
        binding.list.adapter = adapter
        binding.shop.setOnClickListener { show(Tab.SHOP) }
        binding.cart.setOnClickListener { show(Tab.CART) }
        binding.orders.setOnClickListener { show(Tab.ORDERS) }
        binding.retry.setOnClickListener { loadProducts() }
        binding.checkout.setOnClickListener {
            store.placeOrder()
            show(Tab.ORDERS)
        }
        binding.categories.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                category = parent.getItemAtPosition(position) as String
                show(tab)
            }
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        loadProducts()
    }

    private fun loadProducts() {
        binding.retry.isVisible = false
        binding.progress.isVisible = true
        lifecycleScope.launch {
            try {
                products = ShopApi.instance.products()
                val names = listOf(ALL) + products.map { it.category }.distinct()
                binding.categories.adapter = ArrayAdapter(
                    this@MainActivity, android.R.layout.simple_spinner_dropdown_item, names
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Could not load products", Toast.LENGTH_SHORT).show()
            }
            binding.progress.isVisible = false
            show(tab)
        }
    }

    private fun show(selected: Tab) {
        tab = selected
        binding.categories.isVisible = tab == Tab.SHOP
        binding.retry.isVisible = tab == Tab.SHOP && products.isEmpty() && !binding.progress.isVisible
        binding.checkout.isVisible = tab == Tab.CART && store.cart.isNotEmpty()
        binding.checkout.text = "Place order • ${money(store.total)}"

        val rows = when (tab) {
            Tab.SHOP -> products.filter { category == ALL || it.category == category }.map {
                Row(it.id.toLong(), it.title, money(it.price), it.image, "Add to cart")
            }
            Tab.CART -> store.cart.map {
                Row(it.product.id.toLong(), it.product.title,
                    "${money(it.product.price)} × ${it.quantity}", it.product.image, "+", "−")
            }
            Tab.ORDERS -> store.orders.map { order ->
                val date = DateFormat.getDateTimeInstance().format(Date(order.id))
                val items = order.items.joinToString("\n") { "${it.quantity} × ${it.product.title}" }
                Row(order.id, "${order.status} • ${money(order.total)}", "$date\n$items",
                    secondary = if (order.status == "Placed") "Cancel" else null)
            }
        }
        adapter.submitList(rows)
    }

    private fun onRowClick(row: Row, isPrimary: Boolean) {
        when (tab) {
            Tab.SHOP -> products.find { it.id.toLong() == row.id }?.let {
                store.changeQuantity(it, 1)
                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show()
            }
            Tab.CART -> store.cart.find { it.product.id.toLong() == row.id }?.let {
                store.changeQuantity(it.product, if (isPrimary) 1 else -1)
            }
            Tab.ORDERS -> store.cancelOrder(row.id)
        }
        show(tab)
    }

    private fun money(value: Double) = "$%.2f".format(value)

    private companion object { const val ALL = "All" }
}
