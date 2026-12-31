package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val ZENOPAY_BASE_URL = "https://zenoapi.com/"

    val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    // No header/body logger attached to avoid leaking Authorization, apikey, or x-api-key tokens.
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedSupabaseUrl: String? = null

    @Volatile
    private var cachedSupabaseApi: SupabaseApi? = null

    fun supabaseApi(): SupabaseApi? {
        if (!AppConfig.isSupabaseConfigured) return null
        val baseUrl = AppConfig.supabaseBaseUrlWithSlash()
        val existing = cachedSupabaseApi
        if (existing != null && cachedSupabaseUrl == baseUrl) return existing

        val created = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApi::class.java)
        cachedSupabaseUrl = baseUrl
        cachedSupabaseApi = created
        return created
    }

    val zenoPayApi: ZenoPayApi by lazy {
        Retrofit.Builder()
            .baseUrl(ZENOPAY_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ZenoPayApi::class.java)
    }
}
