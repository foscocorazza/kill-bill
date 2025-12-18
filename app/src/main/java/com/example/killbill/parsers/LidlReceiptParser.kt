package com.example.killbill.parsers

import java.util.regex.Pattern

object LidlReceiptParser {

    // A simple regex to find anything that looks like a price (e.g., 12,34)
    private val PRICE_REGEX = Pattern.compile("\\b(\\d+,\\d{2})\\b")

    // Keywords that are often found in the footer and can be ignored.
    private val FOOTER_KEYWORDS = setOf("SUM", "Kort", "ink.moms", "CVR.nr", "Kortholders", "KBB", "TOTAL")

    fun parse(text: String): ParsedReceipt {
        val lines = text.lines()

        val potentialItems = mutableListOf<String>()
        val prices = mutableListOf<Double>()
        var total: Double? = null

        // --- First Pass: Classify Lines ---
        for (line in lines) {
            val trimmedLine = line.trim()
            if (trimmedLine.isEmpty() || FOOTER_KEYWORDS.any { trimmedLine.startsWith(it, ignoreCase = true) }) {
                if (trimmedLine.startsWith("TOTAL", ignoreCase = true)) {
                    val matcher = PRICE_REGEX.matcher(trimmedLine)
                    if (matcher.find()) {
                        total = matcher.group(1).replace(",", ".").toDouble()
                    }
                }
                continue // Ignore footer lines, but check for total
            }

            val matcher = PRICE_REGEX.matcher(trimmedLine)
            if (matcher.find()) {
                // This line contains a price.
                val price = matcher.group(1).replace(",", ".").toDouble()
                prices.add(price)

                // The rest of the line is a potential item description
                val description = matcher.replaceAll("").trim()
                if (description.isNotEmpty()) {
                    potentialItems.add(description)
                }
            } else {
                // This line does not contain a price. Treat as a description.
                potentialItems.add(trimmedLine)
            }
        }

        // --- Second Pass: Match Descriptions to Prices ---
        val items = mutableListOf<ParsedItem>()
        var priceIndex = 0
        for (i in potentialItems.indices) {
            if (priceIndex < prices.size) {
                // A simple heuristic: if a line has no numbers, it's probably a description
                // that corresponds to the next available price.
                if (!potentialItems[i].any { it.isDigit() }) {
                    items.add(ParsedItem(potentialItems[i], prices[priceIndex++]))
                }
            }
        }

        // Handle the case where the description and price are on the same line
        if (items.isEmpty() && potentialItems.isNotEmpty() && prices.isNotEmpty()) {
             val combinedItems = potentialItems.zip(prices).map { (desc, price) -> ParsedItem(desc, price) }
             items.addAll(combinedItems)
        }


        return ParsedReceipt(items, total)
    }
}
