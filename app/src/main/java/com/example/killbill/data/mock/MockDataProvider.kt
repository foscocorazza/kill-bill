package com.example.killbill.data.mock

object MockDataProvider {

    fun getMockReceipt(): MockReceipt {
        val items = listOf(
            "Milk" to 12.50,
            "Bread" to 20.00,
            "Cheese" to 35.75,
            "Apples" to 15.00,
            "Chicken" to 55.25
        )
        val total = items.sumOf { it.second }
        return MockReceipt(items, total)
    }
}