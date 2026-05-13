package com.masterrlabs.virasatnamma.di

import com.masterrlabs.virasatnamma.data.remote.VirasatApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt module providing all network-layer dependencies.
 * The base URL points to the local dev server by default;
 * replace with the Render deployment URL for production.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Change to your Render.com deployed URL for production.
    private const val BASE_URL = "https://virasat-namma-guide-backend.onrender.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideVirasatApiService(retrofit: Retrofit): VirasatApiService =
        retrofit.create(VirasatApiService::class.java)
}
