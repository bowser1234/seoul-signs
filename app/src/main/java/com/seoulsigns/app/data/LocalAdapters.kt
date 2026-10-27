package com.seoulsigns.app.data

import android.content.Context
import android.media.MediaPlayer
import com.seoulsigns.app.domain.AudioPlayer
import com.seoulsigns.app.domain.BookmarkStore
import com.seoulsigns.app.domain.LearningSessionStore
import com.seoulsigns.app.domain.SavedLearningSession
import com.seoulsigns.app.domain.Voice
import com.seoulsigns.app.domain.VoicePreference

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

class AssetAudioPlayer(private val context: Context) : AudioPlayer {
    private var player: MediaPlayer? = null

    override fun play(cardId: String, voice: Voice, onError: (String) -> Unit) {
        stop()
        val primaryPath = if (voice == Voice.TYPECAST) "audio/typecast/$cardId.mp3" else "audio/gemini/$cardId.wav"
        val primaryDescriptor = runCatching { context.assets.openFd(primaryPath) }.getOrNull()
        val (descriptor, fallbackUsed) = if (primaryDescriptor != null) {
            primaryDescriptor to false
        } else if (voice == Voice.GEMINI) {
            val typecast = runCatching { context.assets.openFd("audio/typecast/$cardId.mp3") }.getOrNull()
            if (typecast != null) typecast to true else {
                onError("No recording is available for this sign.")
                return
            }
        } else {
            onError("No typecast recording is available for this sign.")
            return
        }
        val nextPlayer = MediaPlayer()
        try {
            descriptor.use { source ->
                nextPlayer.setDataSource(source.fileDescriptor, source.startOffset, source.length)
            }
            nextPlayer.apply {
                setOnCompletionListener { it.release(); if (player === it) player = null }
                setOnErrorListener { media, _, _ -> media.release(); if (player === media) player = null; onError("Audio could not be played."); true }
                prepare()
                start()
            }
            player = nextPlayer
            if (fallbackUsed) onError("Gemini recording unavailable. Playing Typecast instead.")
        } catch (_: Exception) {
            nextPlayer.release()
            onError("Audio could not be played.")
        }
    }

    override fun stop() { player?.release(); player = null }
}
