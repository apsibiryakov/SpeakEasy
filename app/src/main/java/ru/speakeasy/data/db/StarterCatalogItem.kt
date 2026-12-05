package ru.speakeasy.data.db
import android.speech.tts.TextToSpeech
import kotlinx.serialization.Serializable

@Serializable
data class StarterCatalogItem (
    val code: String,
    val title: String,
    val speech: String,
    val image: String? = null,
    val isActive: Boolean = true,
    val children: List<StarterCatalogItem> = emptyList()
)