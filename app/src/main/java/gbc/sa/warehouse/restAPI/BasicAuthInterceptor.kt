package gbc.sa.warehouse.restAPI


import android.util.Log
import gbc.sa.warehouse.utils.Settings
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okhttp3.ResponseBody
import java.io.IOException


class BasicAuthInterceptor(
    user: String?,
    password: String?
) : Interceptor {

    private val credentials: String =
        Credentials.basic(user ?: "", password ?: "")

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {

        val request = chain.request()

        Log.d("API_REQUEST", "================================")
        Log.d("API_REQUEST", "URL      : ${request.url()}")
        Log.d("API_REQUEST", "METHOD   : ${request.method()}")

        Log.d("AUTH_CHECK", "USER     : ${Settings.getString(App.USERNAME)}")
        Log.d("AUTH_CHECK", "PASS     : ${Settings.getString(App.PASSWORD)}")
        Log.d("AUTH_CHECK", "HEADER   : $credentials")

        for (key in request.url().queryParameterNames()) {
            Log.d("API_REQUEST", "PARAM    : $key = ${request.url().queryParameter(key)}")
        }

        val authenticatedRequest = request.newBuilder()
            .header("Authorization", credentials)
            .build()

        val response = chain.proceed(authenticatedRequest)

        // ✅ Save contentType BEFORE consuming body
        val contentType: MediaType? = response.body()?.contentType()

        // ✅ Now read body string (this consumes the stream)
        val responseBodyString = response.body()?.string() ?: "null"

        Log.d("API_RESPONSE", "CODE     : ${response.code()}")
        Log.d("API_RESPONSE", "MESSAGE  : ${response.message()}")
        Log.d("API_RESPONSE", "RESPONSE : $responseBodyString")

        // ✅ Rebuild response using saved contentType
        val rebuiltBody: ResponseBody = ResponseBody.create(contentType, responseBodyString)

        return response.newBuilder()
            .body(rebuiltBody)
            .build()
    }
}

//class BasicAuthInterceptor(
//    user: String?,
//    password: String?
//) : Interceptor {
//
//    private val credentials: String =
//        Credentials.basic(user ?: "", password ?: "")
//
//
//    @Throws(IOException::class)
//    override fun intercept(chain: Interceptor.Chain): Response {
//
//        val request = chain.request()
//
//        Log.d("API_REQUEST", "================================")
//        Log.d("API_REQUEST", "URL      : ${request.url()}")
//        Log.d("API_REQUEST", "METHOD   : ${request.method()}")
//
//        Log.d("AUTH_CHECK", "USER     : ${Settings.getString(App.USERNAME)}")
//        Log.d("AUTH_CHECK", "PASS     : ${Settings.getString(App.PASSWORD)}")
//        Log.d("AUTH_CHECK", "HEADER   : $credentials")
//
//        for (key in request.url().queryParameterNames()) {
//            Log.d(
//                "API_REQUEST",
//                "PARAM    : $key = ${request.url().queryParameter(key)}"
//            )
//        }
//
//        val authenticatedRequest = request.newBuilder()
//            .header("Authorization", credentials)
//            .build()
//
//        val response = chain.proceed(authenticatedRequest)
//
//        // ✅ FIX: Read body once, log it, then rebuild the response so Retrofit can still read it
//        val responseBodyString = response.body()?.string() ?: "null"
//
//        Log.d("API_RESPONSE", "CODE     : ${response.code()}")
//        Log.d("API_RESPONSE", "MESSAGE  : ${response.message()}")
//        Log.d("API_RESPONSE", "RESPONSE : $responseBodyString")
//
//        // ✅ Rebuild response with the same body content so Retrofit receives it properly
//        val contentType: MediaType? = response.body()?.contentType()
//        val rebuiltBody: ResponseBody = ResponseBody.create(contentType, responseBodyString)
//
//        return response.newBuilder()
//            .body(rebuiltBody)
//            .build()
//    }
//}




//import android.util.Log
//import gbc.sa.warehouse.utils.Settings
//import okhttp3.Credentials
//import okhttp3.Interceptor
//import okhttp3.Response
//import java.io.IOException
//
//class BasicAuthInterceptor(
//    user: String?,
//    password: String?
//) : Interceptor {
//
//    private val credentials: String =
//        Credentials.basic(user ?: "", password ?: "")
//
//    @Throws(IOException::class)
//    override fun intercept(chain: Interceptor.Chain): Response {
//
//        val request = chain.request()
//
//        Log.d("API_REQUEST", "================================")
//        Log.d("API_REQUEST", "URL      : ${request.url()}")
//        Log.d("API_REQUEST", "METHOD   : ${request.method()}")
//
//        Log.d("AUTH_CHECK", "USER     : ${Settings.getString(App.USERNAME)}")
//        Log.d("AUTH_CHECK", "PASS     : ${Settings.getString(App.PASSWORD)}")
//        Log.d("AUTH_CHECK", "HEADER   : $credentials")
//
//        for (key in request.url().queryParameterNames()) {
//            Log.d(
//                "API_REQUEST",
//                "PARAM    : $key = ${request.url().queryParameter(key)}"
//            )
//        }
//
//        val authenticatedRequest = request.newBuilder()
//            .header("Authorization", credentials)
//            .build()
//        val response = chain.proceed(authenticatedRequest)
//
//        Log.d("API_RESPONSE", "CODE     : ${response.code()}")
//        Log.d("API_RESPONSE", "MESSAGE  : ${response.message()}")
//
//        val responseBody = response.peekBody(Long.MAX_VALUE)
//        Log.d("API_RESPONSE", "BODY     : ${responseBody.string()}")
//
//        return response
//    }
//}
//
////
////class BasicAuthInterceptor(user: String?, password: String?) : Interceptor {
////
////    private val credentials: String =
////        Credentials.basic(user ?: "", password ?: "")
////
////    @Throws(IOException::class)
////    override fun intercept(chain: Interceptor.Chain): Response {
////
////        val request = chain.request()
////
////        Log.d("API_REQUEST", "URL      : ${request.url()}")
////        Log.d("API_REQUEST", "METHOD   : ${request.method()}")
////
////        Log.d("AUTH_CHECK", "USER = ${Settings.getString(App.USERNAME)}")
////        Log.d("AUTH_CHECK", "PASS = ${Settings.getString(App.PASSWORD)}")
////        Log.d("AUTH_CHECK", "HEADER = $credentials")
////
////        request.url().queryParameterNames().forEach { key ->
////            Log.d("API_REQUEST", "PARAM    : $key = ${request.url().queryParameter(key)}")
////        }
////
////        val authenticatedRequest = request
////            .newBuilder()
////            .header("Authorization", credentials)
////            .build()
////
////
////        val response = chain.proceed(authenticatedRequest)
////
////        val responseBody = response.body()
////        val responseString = responseBody?.string()
////        Log.d("API_RESPONSE", "BODY : $responseString")
////
////
////        return chain.proceed(authenticatedRequest)
////    }
////}