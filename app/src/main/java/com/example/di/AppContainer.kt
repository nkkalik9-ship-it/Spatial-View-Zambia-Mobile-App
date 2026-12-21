package com.example.di

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.BookmarksStore
import com.example.data.remote.SupabaseApiService
import com.example.data.repository.ListingRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val bookmarksStore: BookmarksStore by lazy {
        BookmarksStore(appContext)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val supabaseApi: SupabaseApiService? by lazy {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        if (!baseUrl.startsWith("https://") || baseUrl.contains("your-project-id")) {
            null
        } else {
            Retrofit.Builder()
                .baseUrl("$baseUrl/")
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SupabaseApiService::class.java)
        }
    }

    val listingRepository: ListingRepository by lazy {
        ListingRepository(api = supabaseApi)
    }
}
