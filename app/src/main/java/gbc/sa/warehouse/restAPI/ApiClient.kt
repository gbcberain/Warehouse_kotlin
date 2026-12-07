package gbc.sa.warehouse.restAPI

import android.util.Log
import gbc.sa.warehouse.utils.Settings
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // ✅ NOT lazy — always uses current credentials from Settings
    fun getService(): ApiInterface {

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.MINUTES)
            .readTimeout(20, TimeUnit.MINUTES)
            .writeTimeout(20, TimeUnit.MINUTES)
            .retryOnConnectionFailure(true)
            .followSslRedirects(true)
            .addInterceptor(
                BasicAuthInterceptor(
                    Settings.getString(App.USERNAME),  // ✅ fresh every call
                    Settings.getString(App.PASSWORD)   // ✅ fresh every call
                )
            )
            .build()

        return Retrofit.Builder()
            .baseUrl(App.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)
    }
}



//object ApiClient {
//
//    private val urlEndpoint = App.BASE_URL
//
//    private val okHttpClient: OkHttpClient by lazy {
//        OkHttpClient.Builder()
//            .connectTimeout(20, TimeUnit.MINUTES)
//            .readTimeout(20, TimeUnit.MINUTES)
//            .writeTimeout(20, TimeUnit.MINUTES)
//            .retryOnConnectionFailure(true)
//            .followSslRedirects(true)
//            .addInterceptor(
//                BasicAuthInterceptor(
//                    Settings.getString(App.USERNAME),
//                    Settings.getString(App.PASSWORD)
//                )
//            )
//            .build()
//    }
//
//    private val retrofit: Retrofit by lazy {
//        Retrofit.Builder()
//            .baseUrl(urlEndpoint)
//            .client(okHttpClient)
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//    }
//
//    val service: ApiInterface by lazy {
//        retrofit.create(ApiInterface::class.java)
//    }
//
//
//}

