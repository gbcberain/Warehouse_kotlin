package gbc.sa.warehouse.helper

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.AsyncHttpResponseHandler
import com.loopj.android.http.MySSLSocketFactory
import com.loopj.android.http.RequestParams
import cz.msebera.android.httpclient.Header
//import gbc.sa.warehouse.SplashActivity
import org.greenrobot.eventbus.EventBus
import java.security.KeyStore
import java.util.Objects
import kotlin.jvm.java

//
//class WebApiHelper
//{
//    fun callPostApi(activity: Activity, url: String, params: RequestParams?, isLoading: Boolean, callback: CallBack)
//    {
//        val client = AsyncHttpClient()
//        client.addHeader(
//            "Authorization",
//            "Bearer " + SecurePreferences.getStringPreference(activity, AppConstants.API_TOKEN)
//        )
//        client.addHeader("Accept", "application/json")
//        client.setTimeout(600000)
//        try {
//            val trustStore = KeyStore.getInstance(KeyStore.getDefaultType())
//            trustStore.load(null, null)
//            val sf = MySSLSocketFactory(trustStore)
//            sf.setHostnameVerifier(MySSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER)
//            client.setSSLSocketFactory(sf)
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//        client.post(AppConstant.BASE_URL + url,  params,object : AsyncHttpResponseHandler() {
//            override fun onStart() {
//                super.onStart()
//                if (isLoading) {
//                    AppConstant.showProgressDialog(activity)
//                }
//            }
//
//            override fun onSuccess(statusCode: Int, headers: Array<Header?>?, responseBody: ByteArray?) {
//                if (isLoading) AppConstant.hideProgressDialog()
//                callback.onResponse(String(responseBody!!))
//            }
//
//            override fun onFailure(statusCode: Int, headers: Array<Header?>?, responseBody: ByteArray?, error: Throwable) {
//                if (isLoading) AppConstant.hideProgressDialog()
//                if (responseBody != null) {
//                    Log.e("srk_fail", String(responseBody))
//                    EventBus.getDefault().post(ResponseFailEvent(String(responseBody)))
//                }
//                if (!Objects.requireNonNull(error.localizedMessage)
//                        .equals("Unauthorized", ignoreCase = true)
//                ) {
//                    Toast.makeText(
//                        activity,
//                        Objects.requireNonNull(error.localizedMessage),
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//                if (statusCode == 401) {
//                    SecurePreferences.clearSecurepreference(activity)
//                    SecurePreferences.savePreferences(activity, AppConstant.IS_SHOW, true)
//                    SecurePreferences.savePreferences(activity, AppConstant.IS_SET_LANGUAGE, true)
//                    activity.finish()
//                    activity.startActivity(Intent(activity, SplashActivity::class.java))
//                }
//            }
//        })
//    }
//
//
//    fun callGetApi(activity: Activity, url: String, isLoading: Boolean, callBack: CallBack) {
//        var url = url
//        url = url.replace(" ", "%20")
//        val client = AsyncHttpClient()
//        client.addHeader("Authorization", "Bearer " + SecurePreferences.getStringPreference(activity, AppConstant.API_TOKEN))
//        client.addHeader("Accept", "application/json")
//        client.setTimeout(60000)
//        try {
//            val trustStore = KeyStore.getInstance(KeyStore.getDefaultType())
//            trustStore.load(null, null)
//            val sf = MySSLSocketFactory(trustStore)
//            sf.setHostnameVerifier(MySSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER)
//            client.setSSLSocketFactory(sf)
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//        client.get(AppConstant.BASE_URL + url, object : AsyncHttpResponseHandler() {
//            override fun onStart() {
//                super.onStart()
//                if (isLoading) {
//                    AppConstant.showProgressDialog(activity)
//                }
//            }
//
//            override fun onSuccess(statusCode: Int, headers: Array<Header?>?, responseBody: ByteArray?) {
//                if (isLoading) AppConstant.hideProgressDialog()
//                callBack.onResponse(String(responseBody!!))
//            }
//
//            override fun onFailure(
//                statusCode: Int,
//                headers: Array<Header?>?,
//                responseBody: ByteArray?,
//                error: Throwable
//            ) {
//                if (isLoading) AppConstant.hideProgressDialog()
//                if (responseBody != null) {
//                    Log.e("srk_fail", String(responseBody))
//                    EventBus.getDefault().post(ResponseFailEvent(String(responseBody)))
//                }
//                if (!Objects.requireNonNull(error.localizedMessage)
//                        .equals("Unauthorized", ignoreCase = true)
//                ) {
//                    Toast.makeText(
//                        activity,
//                        Objects.requireNonNull(error.localizedMessage),
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//                if (statusCode == 401) {
//                    SecurePreferences.clearSecurepreference(activity)
//                    SecurePreferences.savePreferences(activity, AppConstant.IS_SHOW, true)
//                    SecurePreferences.savePreferences(activity, AppConstant.IS_SET_LANGUAGE, true)
//                    activity.finish()
//                    activity.startActivity(Intent(activity, SplashActivity::class.java))
//                }
//            }
//        })
//    }
//}