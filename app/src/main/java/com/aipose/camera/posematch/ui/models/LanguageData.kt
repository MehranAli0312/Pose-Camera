package com.aipose.camera.posematch.ui.models

import androidx.annotation.DrawableRes
import com.aipose.camera.posematch.R
import java.util.Locale

data class LanguageItem(
    val name: String,
    val code: String,
    @param:DrawableRes @get:DrawableRes val flag: Int
)

private const val DEFAULT_LANGUAGE_CODE = "en"

val allLanguageItems = listOf(
    LanguageItem("English", "en", R.drawable.ic_lang_english),
    LanguageItem("Arabic", "ar", R.drawable.ic_lang_arabic),
    LanguageItem("Chinese", "zh-CN", R.drawable.ic_lang_chinese_s),
    LanguageItem("French", "fr", R.drawable.ic_lang_french),
    LanguageItem("Danish", "da", R.drawable.ic_lang_danish),
    LanguageItem("German", "de", R.drawable.ic_lang_german),
    LanguageItem("Hindi", "hi", R.drawable.ic_lang_hindi),
    LanguageItem("Indonesian", "in", R.drawable.ic_lang_indonesian),
    LanguageItem("Italian", "it", R.drawable.ic_lang_italian),
    LanguageItem("Japanese", "ja", R.drawable.ic_lang_japanese),
    LanguageItem("Korean", "ko", R.drawable.ic_lang_korean),
    LanguageItem("Dutch", "nl", R.drawable.ic_lang_dutch),
    LanguageItem("Greek", "el", R.drawable.ic_lang_greek),
    LanguageItem("Polish", "pl", R.drawable.ic_lang_polish),
    LanguageItem("Portuguese", "pt", R.drawable.ic_lang_portuguese),
    LanguageItem("Russian", "ru", R.drawable.ic_lang_russian),
    LanguageItem("Spanish", "es", R.drawable.ic_lang_spanish),
    LanguageItem("Swedish", "sv", R.drawable.ic_lang_swedish),
    LanguageItem("Thai", "th", R.drawable.ic_lang_thai),
    LanguageItem("Turkish", "tr", R.drawable.ic_lang_turkish),
    LanguageItem("Ukrainian", "uk", R.drawable.ic_lang_ukrainian),
    LanguageItem("Vietnamese", "vi", R.drawable.ic_lang_vietnamese)
)

fun resolveDefaultLanguageCode(locale: Locale = Locale.getDefault()): String {
    val languageCode = locale.language.lowercase(Locale.ROOT)
    return allLanguageItems.find { it.code.equals(languageCode, ignoreCase = true) }?.code
        ?: DEFAULT_LANGUAGE_CODE
}
