package com.example.killbill.data.mock

data class MockReceipt(
    val items: List<Pair<String, Double>>,
    val total: Double
)