package com.freetime.mp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.freetime.mp.data.datasource.local.LocalMusicDataSource
import com.freetime.mp.data.datasource.remote.SpotifyDataSource
import com.freetime.mp.data.datasource.remote.YouTubeMusicDataSource
import com.freetime.mp.data.repository.AuthRepositoryImpl
import com.freetime.mp.data.repository.MusicRepositoryImpl
import com.freetime.mp.data.repository.SettingsRepositoryImpl
import com.freetime.mp.domain.repository.AuthRepository
import com.freetime.mp.domain.repository.MusicRepository
import com.freetime.mp.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
    
    @Binds
    @Singleton
    abstract fun bindMusicRepository(
        musicRepositoryImpl: MusicRepositoryImpl
    ): MusicRepository
    
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: SettingsRepositoryImpl
    ): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {
    
    @Provides
    @Singleton
    fun provideLocalMusicDataSource(
        @ApplicationContext context: Context
    ): LocalMusicDataSource {
        return LocalMusicDataSource(context)
    }
    
    @Provides
    @Singleton
    fun provideSpotifyDataSource(): SpotifyDataSource {
        return SpotifyDataSource()
    }
    
    @Provides
    @Singleton
    fun provideYouTubeMusicDataSource(): YouTubeMusicDataSource {
        return YouTubeMusicDataSource()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    
    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.dataStore
    }
}
