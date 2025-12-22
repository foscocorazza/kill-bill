package com.example.killbill.parsers

import kotlinx.serialization.Serializable

@Serializable
data class ParsedReceipt(
    val items: List<ParsedItem>,
    val total: Double?
)

@Serializable
data class ParsedItem(
    val description: String,
    val amount: Double,
    val discount: Double? = null,
    val savedItemId: Long? = null
) {
    val discountedAmount: Double = amount + (discount ?: 0.0)
}
