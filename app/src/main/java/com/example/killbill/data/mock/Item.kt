package com.example.killbill.data.mock

import kotlinx.serialization.Serializable

@Serializable
data class Item(val description: String, val amount: Double)
