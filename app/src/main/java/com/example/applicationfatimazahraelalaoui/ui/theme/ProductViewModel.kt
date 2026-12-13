package com.example.applicationfatimazahraelalaoui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class ProductViewModel : ViewModel() {

    private val _products = mutableStateListOf<Product>().apply {
        repeat(40) { add(Product("Produit $it", 10.0 + it)) }
    }

    var search by mutableStateOf("")
        private set

    val filteredProducts: List<Product>
        get() = _products.filter { it.name.contains(search.trim(), ignoreCase = true) }

    val productCount: Int
        get() = _products.size

    fun onSearchChange(value: String) {
        search = value
    }

    fun addProduct(name: String, price: Double) {
        _products.add(Product(name.trim(), price))
    }

    fun removeProduct(product: Product) {
        _products.remove(product)
    }

    fun updatePrice(name: String, newPrice: Double): Boolean {
        val index = _products.indexOfFirst { it.name == name }
        if (index == -1) return false
        _products[index] = _products[index].copy(price = newPrice)
        return true
    }

    fun findByName(name: String?): Product? = _products.find { it.name == name }
}