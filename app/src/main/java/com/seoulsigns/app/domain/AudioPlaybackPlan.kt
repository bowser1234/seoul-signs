package com.seoulsigns.app.domain

sealed interface AudioPlaybackPlan {
    data class Recording(val assetPath: String, val fallbackUsed: Boolean) : AudioPlaybackPlan
    data object DeviceSpeech : AudioPlaybackPlan
}

fun resolveAudioPlaybackPlan(cardId: String, voice: Voice, assetExists: (String) -> Boolean): AudioPlaybackPlan {
    val preferred = if (voice == Voice.TYPECAST) "audio/typecast/$cardId.mp3" else "audio/gemini/$cardId.wav"
    if (assetExists(preferred)) return AudioPlaybackPlan.Recording(preferred, fallbackUsed = false)
    if (voice == Voice.GEMINI) {
        val typecastFallback = "audio/typecast/$cardId.mp3"
        if (assetExists(typecastFallback)) return AudioPlaybackPlan.Recording(typecastFallback, fallbackUsed = true)
    }
    return AudioPlaybackPlan.DeviceSpeech
}
