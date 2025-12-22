package com.example.killbill.data

import android.content.Context
import android.content.SharedPreferences

object ImageSourceManager {

    private const val PREFS_NAME = "image_source_prefs"
    private const val KEY_IMAGE_SOURCE = "image_source"

    // Default to "choose" to show both options initially
    const val SOURCE_CHOOSE = "choose"
    const val SOURCE_CAMERA = "camera"
    const val SOURCE_GALLERY = "gallery"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getImageSource(context: Context): String {
        return getPreferences(context).getString(KEY_IMAGE_SOURCE, SOURCE_CHOOSE) ?: SOURCE_CHOOSE
    }

    fun setImageSource(context: Context, source: String) {
        getPreferences(context).edit().putString(KEY_IMAGE_SOURCE, source).apply()
    }
}
