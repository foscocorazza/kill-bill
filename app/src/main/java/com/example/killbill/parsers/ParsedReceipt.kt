package com.example.killbill.parsers

import kotlinx.serialization.Serializable

/**
 * A data class to hold the result of parsing a receipt's text.
 */
data class ParsedReceipt(
    val items: List<ParsedItem>,
    val total: Double?
)

/**
 * Represents a single item extracted from a receipt.
 */
@Serializable
data class ParsedItem(
    val description: String,
    val amount: Double
)
