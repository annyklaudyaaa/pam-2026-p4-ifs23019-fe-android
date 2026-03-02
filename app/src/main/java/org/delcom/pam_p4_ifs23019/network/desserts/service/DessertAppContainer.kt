package org.delcom.pam_p4_ifs23019.network.desserts.service

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.delcom.pam_p4_ifs23019.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class DessertAppContainer : IDessertAppContainer {

    // Konfigurasi Logging Interceptor untuk debugging API
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // Konfigurasi OkHttpClient dengan Timeout yang cukup panjang (2 Menit)
    private val okHttpClient = OkHttpClient.Builder().apply {
        if (BuildConfig.DEBUG) {
            addInterceptor(loggingInterceptor)
        }
        connectTimeout(2, TimeUnit.MINUTES)
        readTimeout(2, TimeUnit.MINUTES)
        writeTimeout(2, TimeUnit.MINUTES)
    }.build()

    // Inisialisasi Retrofit
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL_PANTS_API) // Tetap menggunakan Base URL yang sama
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()

    // Inisialisasi ApiService secara Lazy
    private val retrofitService: DessertApiService by lazy {
        retrofit.create(DessertApiService::class.java)
    }

    // Menyediakan akses ke DessertRepository secara Lazy
    override val dessertRepository: IDessertRepository by lazy {
        DessertRepository(retrofitService)
    }
}