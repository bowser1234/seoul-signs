package com.seoulsigns.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioPlaybackPlanTest {
    @Test
    fun `available selected recording is preferred`() {
        val plan = resolveAudioPlaybackPlan("exit", Voice.GEMINI) { it == "audio/gemini/exit.wav" }
        assertEquals(AudioPlaybackPlan.Recording("audio/gemini/exit.wav", false), plan)
    }

    @Test
    fun `Gemini falls back to Typecast recording when available`() {
        val plan = resolveAudioPlaybackPlan("exit", Voice.GEMINI) { it == "audio/typecast/exit.mp3" }
        assertEquals(AudioPlaybackPlan.Recording("audio/typecast/exit.mp3", true), plan)
    }

    @Test
    fun `missing recordings use device Korean speech instead of failing silently`() {
        assertEquals(AudioPlaybackPlan.DeviceSpeech, resolveAudioPlaybackPlan("specialprice", Voice.TYPECAST) { false })
        assertEquals(AudioPlaybackPlan.DeviceSpeech, resolveAudioPlaybackPlan("specialprice", Voice.GEMINI) { false })
    }
}
