package com.example.killbill.parsers

import android.util.Log
import com.example.killbill.data.dao.SplitDao
import com.example.killbill.data.model.ItemSynonym
import com.example.killbill.data.model.SavedItem
import java.util.regex.Pattern

class LidlReceiptParser(private val splitDao: SplitDao) {

    private val TAG = "LidlReceiptParser"

    private val TOTAL_KEYWORDS_SYNONYMS = mapOf("SUR" to "TOTAL", "SUM" to "TOTAL", "SUH" to "TOTAL")
    private val DISCOUNT_KEYWORDS_SYNONYMS = setOf("RABAT", "RAIIAT", "RALAT", "RALBAT")
    private val IGNORED_LINE_KEYWORDS = setOf("DKK")
    private val IGNORED_LABEL_KEYWORDS = setOf("KORT")
    private val USELESS_WORDS = setOf("kg", "x")

    private val PRICE_REGEX = Pattern.compile("-?\\d+[,.]\\d+")

    suspend fun parse(text: String): ParsedReceipt {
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

            if (IGNORED_LINE_KEYWORDS.contains(trimmedLine.uppercase())) {
                Log.d(TAG, "Ignoring standalone keyword line: '$trimmedLine'")
                continue
            }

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

            val rawLabel = trimmedLine.substring(0, priceStartIndex).trim()
            val (finalLabel, savedItemId) = getFinalLabelAndId(rawLabel)

            if (finalLabel.isBlank()) {
                Log.d(TAG, "Line resulted in a blank label, skipping: '$trimmedLine'")
                continue
            }

            if (IGNORED_LABEL_KEYWORDS.any { finalLabel.uppercase().startsWith(it) }) {
                Log.d(TAG, "Ignoring line with ignored label '$finalLabel' from line: '$trimmedLine'")
                continue
            }

            var isTotal = false
            for ((synonym, _) in TOTAL_KEYWORDS_SYNONYMS) {
                if (finalLabel.uppercase().startsWith(synonym)) {
                    total = price
                    isTotal = true
                    Log.d(TAG, "Found total: $total from line: '$trimmedLine'")
                    break
                }
            }

            var isDiscount = false
            for (synonym in DISCOUNT_KEYWORDS_SYNONYMS) {
                if (finalLabel.uppercase().startsWith(synonym)) {
                    isDiscount = true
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
                val item = ParsedItem(description = finalLabel, amount = price, savedItemId = savedItemId)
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
        return priceString.replace(',', '.')
            .filter { it.isDigit() || it == '.' || it == '-' }
            .toDoubleOrNull() ?: 0.0
    }

    private suspend fun getFinalLabelAndId(rawLabel: String): Pair<String, Long?> {
        val cleanedLabel = cleanLabel(rawLabel)
        val synonym = splitDao.getSynonym(cleanedLabel)
        return if (synonym != null) {
            var savedItem = splitDao.getAllSavedItems().find { it.id == synonym.savedItemId }
            if(savedItem == null) {
                savedItem = SavedItem(canonicalName = cleanedLabel)
                splitDao.insertSynonym(ItemSynonym(cleanedLabel, savedItem.id))
                splitDao.insertSavedItem(savedItem)
            }
            Pair(savedItem.canonicalName, savedItem.id)
        } else {
            val savedItem = splitDao.getSavedItemByName(cleanedLabel)
            if (savedItem != null) {
                Pair(savedItem.canonicalName, savedItem.id)
            } else {
                val newItem = SavedItem(canonicalName = cleanedLabel)
                val newId = splitDao.insertSavedItem(newItem)
                splitDao.insertSynonym(ItemSynonym(cleanedLabel, newId))
                Pair(cleanedLabel, newId)
            }
        }
    }

    private fun cleanLabel(rawLabel: String): String {
        var cleaned = rawLabel.lowercase()
        USELESS_WORDS.forEach { cleaned = cleaned.replace(it, "") }
        return cleaned.replace(Regex("[0-9,.]"), "")
            .replace(Regex("\\s+"), "")
            .trim()
    }
}
