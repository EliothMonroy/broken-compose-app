package com.interviewprep.brokencalc

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel

data class PriceItem(val id: Int, val name: String, val price: Double)

class PriceListViewModel : ViewModel() {

    val items = mutableStateListOf<PriceItem>()

    // item id -> how many
    val quantities = mutableStateMapOf<Int, Int>()

    private var nextId = 1

    init {
        // starter list so it isn't empty the first time
        items.addAll(
            listOf(
                PriceItem(nextId++, "Milk", 1.20),
                PriceItem(nextId++, "Eggs", 2.80),
                PriceItem(nextId++, "Bread", 1.50),
                PriceItem(nextId++, "Butter", 2.40),
                PriceItem(nextId++, "Cheese", 4.75),
                PriceItem(nextId++, "Apples", 2.10),
                PriceItem(nextId++, "Bananas", 1.10),
                PriceItem(nextId++, "Tomatoes", 2.60),
                PriceItem(nextId++, "Potatoes", 1.90),
                PriceItem(nextId++, "Onions", 0.90),
                PriceItem(nextId++, "Carrots", 0.80),
                PriceItem(nextId++, "Rice", 1.75),
                PriceItem(nextId++, "Pasta", 0.95),
                PriceItem(nextId++, "Beans", 0.70),
                PriceItem(nextId++, "Chicken", 6.50),
                PriceItem(nextId++, "Tuna", 1.65),
                PriceItem(nextId++, "Coffee", 5.20),
                PriceItem(nextId++, "Tea", 2.30),
                PriceItem(nextId++, "Sugar", 1.15),
                PriceItem(nextId++, "Salt", 0.50),
                PriceItem(nextId++, "Olive oil", 7.90),
                PriceItem(nextId++, "Honey", 4.20),
                PriceItem(nextId++, "Yogurt", 0.65),
                PriceItem(nextId++, "Cereal", 3.40),
                PriceItem(nextId++, "Juice", 2.25),
                PriceItem(nextId++, "Water", 0.45),
                PriceItem(nextId++, "Soap", 1.35),
                PriceItem(nextId++, "Shampoo", 3.95),
                PriceItem(nextId++, "Napkins", 1.45),
                PriceItem(nextId++, "Chocolate", 1.85)
            )
        )
    }

    // newest first
    fun add(name: String, price: String) {
        if (name.trim() == "") return
        items.add(0, PriceItem(nextId++, name.trim(), price.toDoubleOrNull() ?: 0.0))
    }

    fun delete(item: PriceItem) {
        items.remove(item)
        quantities.remove(item.id)
    }

    fun total(): Double {
        var sum = 0.0
        for (item in items) {
            sum = sum + item.price * (quantities[item.id] ?: 0)
        }
        return Math.round(sum * 100) / 100.0
    }
}
