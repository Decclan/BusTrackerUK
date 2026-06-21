package com.decclan.bustrackeruk.di

import com.decclan.bustrackeruk.data.api.PostcodesApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton
import com.decclan.bustrackeruk.data.api.TransportApiService
import androidx.room.Room
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.decclan.bustrackeruk.data.local.AppDatabase
import com.decclan.bustrackeruk.data.local.SavedStopDao
import com.decclan.bustrackeruk.data.api.BodsApiService

// instead of manually creating Retrofit instances everywhere, you define them once here and Hilt
// injects them wherever needed.

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Shared OkHttp client — logs all network requests in Logcat while developing
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    // Postcodes.io Retrofit instance
    @Provides
    @Singleton
    @Named("postcodes")
    fun providePostcodesRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.postcodes.io/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun providePostcodesApiService(@Named("postcodes") retrofit: Retrofit): PostcodesApiService =
        retrofit.create(PostcodesApiService::class.java)


    // Add separate client for Overpass, removes Accept header restriction
    @Provides
    @Singleton
    @Named("overpassClient")
    fun provideOverpassOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "*/*")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    @Named("transportapi")
    fun provideTransportApiRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://transportapi.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideTransportApiService(@Named("transportapi") retrofit: Retrofit): TransportApiService =
        retrofit.create(TransportApiService::class.java)


    // Database Room

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "bustrackeruk.db")
            .build()

    @Provides
    @Singleton
    fun provideSavedStopDao(database: AppDatabase): SavedStopDao =
        database.savedStopDao()

    @Provides
    @Singleton
    @Named("bods")
    fun provideBodsRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://data.bus-data.dft.gov.uk/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideBodsApiService(@Named("bods") retrofit: Retrofit): BodsApiService =
        retrofit.create(BodsApiService::class.java)

}