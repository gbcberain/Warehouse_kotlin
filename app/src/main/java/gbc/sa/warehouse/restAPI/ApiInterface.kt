package gbc.sa.warehouse.restAPI

import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Url


interface ApiInterface {

    @Headers(
        "Accept: application/json",
        "Content-Type: application/json"
    )
    @GET
    fun getAPICall(@Url url: String): Call<JsonObject>

    @Headers("Accept: application/json", "Content-Type: application/json; charset=utf-8", "X-Requested-With: application/json")
    @POST
    fun postInvoice(@Url url: String, @Body data: JsonObject): Call<JsonObject>

    @Headers("Accept: application/json", "Content-Type: application/json; charset=utf-8", "X-Requested-With: application/json")
    @POST
    fun postOdometer(@Url url: String, @Body data: JsonObject): Call<JsonObject>

    @Headers("Accept: application/json", "Content-Type: application/json; charset=utf-8", "X-Requested-With: application/json")
    @POST
    fun postForkliftIssuance(@Url url: String, @Body data: JsonObject): Call<JsonObject>
}