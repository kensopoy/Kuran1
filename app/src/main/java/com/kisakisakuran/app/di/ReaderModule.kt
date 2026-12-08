package com.kisakisakuran.app.di

import android.content.Context
import androidx.annotation.OptIn
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.room.Room
import com.kisakisakuran.app.BuildConfig
import com.kisakisakuran.app.data.api.QuranApiService
import com.kisakisakuran.app.data.db.QuranDao
import com.kisakisakuran.app.data.db.QuranDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ReaderModule {
    private const val QURAN_API_BASE_URL = "https://api.quran.com/api/v4/"
    private const val AUDIO_CACHE_BYTES = 200L * 1024L * 1024L

    @Provides @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true }

    @Provides @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder().connectTimeout(20, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) builder.addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        return builder.build()
    }

    @Provides @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder().baseUrl(QURAN_API_BASE_URL).client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType())).build()

    @Provides @Singleton
    fun provideQuranApiService(retrofit: Retrofit): QuranApiService = retrofit.create(QuranApiService::class.java)

    @Provides @Singleton
    fun provideQuranDatabase(@ApplicationContext context: Context): QuranDatabase =
        Room.databaseBuilder(context, QuranDatabase::class.java, "kisa_kisa_kuran.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideQuranDao(database: QuranDatabase): QuranDao = database.quranDao()

    @Provides @Singleton
    fun provideReaderDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(produceFile = { context.preferencesDataStoreFile("quran_reader_prefs") })

    @OptIn(UnstableApi::class) @Provides @Singleton
    fun provideSimpleCache(@ApplicationContext context: Context): SimpleCache {
        val cacheDir = File(context.cacheDir, "quran_audio_cache")
        return SimpleCache(cacheDir, LeastRecentlyUsedCacheEvictor(AUDIO_CACHE_BYTES), StandaloneDatabaseProvider(context))
    }

    @OptIn(UnstableApi::class) @Provides @Singleton
    fun provideCacheDataSourceFactory(simpleCache: SimpleCache, okHttpClient: OkHttpClient): CacheDataSource.Factory =
        CacheDataSource.Factory().setCache(simpleCache).setUpstreamDataSourceFactory(OkHttpDataSource.Factory(okHttpClient))
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
}
