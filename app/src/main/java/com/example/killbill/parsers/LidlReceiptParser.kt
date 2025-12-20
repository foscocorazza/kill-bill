package com.example.killbill.parsers

import android.util.Log
import java.util.regex.Pattern

object LidlReceiptParser {

    private const val TAG = "LidlReceiptParser"
    
    private val TOTAL_KEYWORDS_SYNONYMS = mapOf("SUR" to "TOTAL", "SUM" to "TOTAL", "SUH" to "TOTAL")
    private val DISCOUNT_KEYWORDS_SYNONYMS = setOf("RABAT", "RAIIAT", "RALAT")
    private val IGNORED_LINE_KEYWORDS = setOf("DKK")
    private val IGNORED_LABEL_KEYWORDS = setOf("KORT")

    // A regex to find all price-like occurrences in a line.
    private val PRICE_REGEX = Pattern.compile("-?\\d+[,.]\\d+")

    fun parse(text: String): ParsedReceipt {
        Log.d(TAG, "--- Starting new parsing logic ---")
        Log.d(TAG, "--- Raw text lines ---")
        text.lines().forEach { Log.d(TAG, "| $it") }
        Log.d(TAG, "----------------------")

        val items = mutableListOf<ParsedItem>()
        var total: Double? = null

        for (line in text.lines()) {
            val trimmedLine = line.trim()
            if (trimmedLine.isBlank()) {
                continue
            }

            // Rule 1: Ignore lines that are standalone keywords (e.g., "DKK")
            if (IGNORED_LINE_KEYWORDS.contains(trimmedLine.uppercase())) {
                Log.d(TAG, "Ignoring standalone keyword line: '$trimmedLine'")
                continue
            }

            // Rule 2: Find the rightmost number to be the price.
            val matcher = PRICE_REGEX.matcher(trimmedLine)
            var lastMatch: java.util.regex.MatchResult? = null
            while (matcher.find()) {
                lastMatch = matcher.toMatchResult()
            }

            if (lastMatch == null) {
                Log.d(TAG, "No price found on line, skipping: '$trimmedLine'")
                continue
            }
            
            val priceString = lastMatch.group()
            val price = parsePrice(priceString)
            val priceStartIndex = lastMatch.start()

            // The label is everything to the left of the rightmost price.
            val rawLabel = trimmedLine.substring(0, priceStartIndex).trim()
            val label = cleanLabel(rawLabel)

            if (label.isBlank()) {
                Log.d(TAG, "Line resulted in a blank label, skipping: '$trimmedLine'")
                continue
            }

            // Rule 3: Ignore lines where the label is an ignored keyword (e.g., "Kort")
            if (IGNORED_LABEL_KEYWORDS.any { label.uppercase().startsWith(it) }) {
                Log.d(TAG, "Ignoring line with ignored label '$label' from line: '$trimmedLine'")
                continue
            }

            // Check if the label is a synonym for TOTAL
            var isTotal = false
            for ((synonym, _) in TOTAL_KEYWORDS_SYNONYMS) {
                if (label.uppercase().startsWith(synonym)) {
                    total = price
                    isTotal = true
                    Log.d(TAG, "Found total: $total from line: '$trimmedLine'")
                    break
                }
            }

            var isDiscount = false
            for (synonym in DISCOUNT_KEYWORDS_SYNONYMS) {
                if (label.uppercase().startsWith(synonym)) {
                    isDiscount = true
                    // Apply discount to the last item
                    val lastItem = items.lastOrNull()
                    if (lastItem != null) {
                        items[items.size - 1] = lastItem.copy(discount = (lastItem.discount ?: 0.0) + price)
                        Log.d(TAG, "Applied discount of $price to item ${lastItem.description}")
                    } else {
                        Log.d(TAG, "Found discount but no previous item to apply it to.")
                    }
                    break
                }
            }

            if (!isTotal && !isDiscount) {
                val item = ParsedItem(label, price)
                items.add(item)
                Log.d(TAG, "Parsed item: $item")
            }
        }

        Log.d(TAG, "--- Parsing finished ---")
        Log.d(TAG, "Items: ${items.joinToString()}")
        Log.d(TAG, "Total: $total")
        Log.d(TAG, "------------------------")
        return ParsedReceipt(items, total)
    }

    private fun parsePrice(priceString: String): Double {
        // Keep only digits, the decimal separator, and the negative sign.
        return priceString.replace(',', '.')
            .filter { it.isDigit() || it == '.' || it == '-' }
            .toDoubleOrNull() ?: 0.0
    }

    private fun cleanLabel(rawLabel: String): String {
        // "everything else, minus numbers, is the label"
        return rawLabel
            .replace(Regex("[0-9,.]"), "") // Remove all digits, commas, and dots.
            .replace(Regex("\\s+"), " ")   // Collapse consecutive whitespace into a single space.
            .trim()
            .lowercase()
    }
}
