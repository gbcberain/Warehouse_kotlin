package gbc.sa.warehouse.restAPI

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ServiceGenerator {

    fun createService(
        username: String,
        password: String
    ): ApiInterface {

        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.MINUTES)
            .readTimeout(20, TimeUnit.MINUTES)
            .writeTimeout(20, TimeUnit.MINUTES)
            .retryOnConnectionFailure(true)
            .followSslRedirects(true)
            .addInterceptor(
                BasicAuthInterceptor(username, password)
            )
            .build()

        return Retrofit.Builder()
            .baseUrl(App.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)
    }
}

//object ServiceGenerator {
//
//    fun createService(
//        username: String,
//        password: String
//    ): ApiInterface {
//
//        val client = OkHttpClient.Builder()
//            .addInterceptor(
//                BasicAuthInterceptor(
//                    username,
//                    password
//                )
//            )
//            .build()
//
//        return Retrofit.Builder()
//            .baseUrl(App.BASE_URL)
//            .client(client)
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//            .create(ApiInterface::class.java)
//    }
//
//
//}
