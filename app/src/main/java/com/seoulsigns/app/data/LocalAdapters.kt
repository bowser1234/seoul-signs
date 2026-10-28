package com.seoulsigns.app.data

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.seoulsigns.app.domain.AudioPlayer
import com.seoulsigns.app.domain.AudioPlaybackPlan
import com.seoulsigns.app.domain.BookmarkStore
import com.seoulsigns.app.domain.LearningSessionStore
import com.seoulsigns.app.domain.GameScoreHistoryStore
import com.seoulsigns.app.domain.SavedLearningSession
import com.seoulsigns.app.domain.Voice
import com.seoulsigns.app.domain.VoicePreference
import com.seoulsigns.app.domain.resolveAudioPlaybackPlan
import java.util.Locale

class VoiceSettings(context: Context) : VoicePreference {
    private val preferences = context.getSharedPreferences("signswipe-settings", Context.MODE_PRIVATE)
    override fun get() = runCatching { Voice.valueOf(preferences.getString("voice", Voice.TYPECAST.name)!!) }.getOrDefault(Voice.TYPECAST)
    override fun set(voice: Voice) { preferences.edit().putString("voice", voice.name).apply() }
}

class BookmarkSettings(context: Context) : BookmarkStore {
    private val preferences = context.getSharedPreferences("signswipe-settings", Context.MODE_PRIVATE)
    override fun all(): Set<String> = preferences.getStringSet("bookmarks", emptySet())?.toSet().orEmpty()
    override fun toggle(cardId: String): Boolean {
        val updated = all().toMutableSet()
        val saved = if (updated.remove(cardId)) false else { updated.add(cardId); true }
        preferences.edit().putStringSet("bookmarks", updated).apply()
        return saved
    }
}

class LearningSessionSettings(context: Context) : LearningSessionStore {
    private val preferences = context.getSharedPreferences("signswipe-session", Context.MODE_PRIVATE)

    override fun load(): SavedLearningSession? = runCatching {
        val json = org.json.JSONObject(preferences.getString("session", null) ?: return null)
        fun stringSet(key: String): Set<String> = buildSet {
            val values = json.getJSONArray(key)
            for (index in 0 until values.length()) add(values.getString(index))
        }
        val ids = buildList {
            val values = json.getJSONArray("cardIds")
            for (index in 0 until values.length()) add(values.getString(index))
        }
        SavedLearningSession(
            deckId = json.getString("deckId"),
            cardIds = ids,
            index = json.getInt("index"),
            answerVisible = json.getBoolean("answerVisible"),
            knownIds = stringSet("knownIds"),
            reviewIds = stringSet("reviewIds"),
            savedAtMillis = json.getLong("savedAtMillis"),
        )
    }.getOrNull()

    override fun save(session: SavedLearningSession) {
        val json = org.json.JSONObject()
            .put("deckId", session.deckId)
            .put("cardIds", org.json.JSONArray(session.cardIds))
            .put("index", session.index)
            .put("answerVisible", session.answerVisible)
            .put("knownIds", org.json.JSONArray(session.knownIds))
            .put("reviewIds", org.json.JSONArray(session.reviewIds))
            .put("savedAtMillis", session.savedAtMillis)
        preferences.edit().putString("session", json.toString()).apply()
    }

    override fun clear() { preferences.edit().remove("session").apply() }
}

class GameScoreHistorySettings(context: Context) : GameScoreHistoryStore {
    private val preferences = context.getSharedPreferences("signswipe-game-history", Context.MODE_PRIVATE)
    override fun all(): List<Int> = runCatching {
        val values = org.json.JSONArray(preferences.getString("scores", "[]"))
        buildList { for (index in 0 until values.length()) add(values.getInt(index)) }
    }.getOrDefault(emptyList())

    override fun add(score: Int) {
        val updated = all() + score
        preferences.edit().putString("scores", org.json.JSONArray(updated).toString()).apply()
    }
}

class AssetAudioPlayer(private val context: Context) : AudioPlayer {
    private var player: MediaPlayer? = null
    private var speechEngine: TextToSpeech? = null
    private var speechInitialized = false
    private var speechReady = false
    private var pendingSpeech: PendingSpeech? = null

    private data class PendingSpeech(val text: String, val onFeedback: (String) -> Unit)

    init {
        speechEngine = TextToSpeech(context.applicationContext) { status ->
            speechInitialized = true
            if (status == TextToSpeech.SUCCESS) {
                val languageStatus = speechEngine?.setLanguage(Locale.KOREAN)
                speechReady = languageStatus != null && languageStatus >= TextToSpeech.LANG_AVAILABLE
            }
            pendingSpeech?.also { pendingSpeech = null }?.let(::speakWithDevice)
        }
    }

    override fun play(cardId: String, voice: Voice, onError: (String) -> Unit) {
        stop()
        val plan = resolveAudioPlaybackPlan(cardId, voice) { path ->
            runCatching { context.assets.openFd(path).use { } }.isSuccess
        }
        if (plan is AudioPlaybackPlan.DeviceSpeech) {
            val korean = (CardCatalog.cards + GameSignCatalog.cards).firstOrNull { it.id == cardId }?.korean
            if (korean == null) {
                onError("No recording is available for this sign.")
                return
            }
            val request = PendingSpeech(korean, onError)
            if (!speechInitialized) pendingSpeech = request else speakWithDevice(request)
            return
        }
        plan as AudioPlaybackPlan.Recording
        val nextPlayer = MediaPlayer()
        try {
            context.assets.openFd(plan.assetPath).use { source ->
                nextPlayer.setDataSource(source.fileDescriptor, source.startOffset, source.length)
            }
            nextPlayer.apply {
                setOnCompletionListener { it.release(); if (player === it) player = null }
                setOnErrorListener { media, _, _ -> media.release(); if (player === media) player = null; onError("Audio could not be played."); true }
                prepare()
                start()
            }
            player = nextPlayer
            if (plan.fallbackUsed) onError("Gemini recording unavailable. Playing Typecast instead.")
        } catch (_: Exception) {
            nextPlayer.release()
            onError("Audio could not be played.")
        }
    }

    private fun speakWithDevice(request: PendingSpeech) {
        val engine = speechEngine
        if (!speechReady || engine == null) {
            request.onFeedback("Your device's Korean voice is unavailable.")
            return
        }
        val result = engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, Bundle(), "sign-${System.nanoTime()}")
        if (result == TextToSpeech.ERROR) request.onFeedback("Your device's Korean voice is unavailable.")
        else request.onFeedback("Voice clip unavailable; using your device's Korean voice.")
    }

    override fun stop() {
        player?.release()
        player = null
        pendingSpeech = null
        speechEngine?.stop()
    }
}
