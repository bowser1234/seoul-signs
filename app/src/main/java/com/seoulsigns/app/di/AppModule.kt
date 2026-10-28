package com.seoulsigns.app.di

import android.content.Context
import com.seoulsigns.app.data.AssetAudioPlayer
import com.seoulsigns.app.data.BookmarkSettings
import com.seoulsigns.app.data.CardCatalog
import com.seoulsigns.app.data.LearningSessionSettings
import com.seoulsigns.app.data.GameScoreHistorySettings
import com.seoulsigns.app.data.VoiceSettings
import com.seoulsigns.app.domain.AudioPlayer
import com.seoulsigns.app.domain.BookmarkStore
import com.seoulsigns.app.domain.Catalog
import com.seoulsigns.app.domain.LearningSessionStore
import com.seoulsigns.app.domain.GameScoreHistoryStore
import com.seoulsigns.app.domain.VoicePreference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun catalog(): Catalog = CardCatalog
    @Provides @Singleton fun voicePreference(@ApplicationContext context: Context): VoicePreference = VoiceSettings(context)
    @Provides @Singleton fun bookmarkStore(@ApplicationContext context: Context): BookmarkStore = BookmarkSettings(context)
    @Provides @Singleton fun learningSessionStore(@ApplicationContext context: Context): LearningSessionStore = LearningSessionSettings(context)
    @Provides @Singleton fun gameScoreHistoryStore(@ApplicationContext context: Context): GameScoreHistoryStore = GameScoreHistorySettings(context)
    @Provides @Singleton fun audioPlayer(@ApplicationContext context: Context): AudioPlayer = AssetAudioPlayer(context)
}
