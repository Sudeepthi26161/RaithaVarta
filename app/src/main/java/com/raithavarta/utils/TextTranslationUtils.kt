package com.raithavarta.utils

import android.content.Context
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH
import com.google.mlkit.nl.translate.TranslateLanguage.KANNADA
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.Locale

object TextTranslationUtils {
    private val kannadaRegex = Regex("[\u0C80-\u0CFF]")
    private val latinRegex = Regex("[A-Za-z]")
    private val displayCache = ConcurrentHashMap<String, String>()

    fun detectLanguage(text: String): String = when {
        text.contains(kannadaRegex) -> KANNADA
        text.contains(latinRegex) -> ENGLISH
        else -> ENGLISH
    }

    fun oppositeLanguage(language: String): String = if (language == KANNADA) ENGLISH else KANNADA

    suspend fun autoTranslate(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return trimmed

        val source = detectLanguage(trimmed)
        val target = oppositeLanguage(source)
        return if (source == target) {
            trimmed
        } else {
            translate(trimmed, source, target)
        }
    }

    suspend fun translateForDisplay(context: Context, text: String): String {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return trimmed

        val target = if (LocaleHelper.getLanguage(context) == KANNADA) KANNADA else ENGLISH
        val source = detectLanguage(trimmed)
        if (source == target) return trimmed

        val cacheKey = "$source->$target:$trimmed"
        return displayCache[cacheKey] ?: translate(trimmed, source, target).also { displayCache[cacheKey] = it }
    }

    suspend fun normalizeCropType(input: String): String {
        val translated = autoTranslate(input)
        val normalized = translated.trim().replace(Regex("\\s+"), " ")
        return normalized.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(Locale.ENGLISH) else char.toString()
        }
    }

    private suspend fun translate(text: String, source: String, target: String): String = withContext(Dispatchers.IO) {
        val translator: Translator = Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(source)
                .setTargetLanguage(target)
                .build()
        )

        try {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
            translator.translate(text).await()
        } catch (_: Exception) {
            text
        } finally {
            translator.close()
        }
    }
}


