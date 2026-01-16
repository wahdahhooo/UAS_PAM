package com.example.uas_wahdah.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @Multipart
    @POST("api_wahdah/add_incident.php")
    fun addIncident(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("category") category: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("date") date: RequestBody,
        @Part image: MultipartBody.Part?
    ): Call<ResponseBody>

    @Multipart
    @POST("api_wahdah/update_incident.php")
    fun updateIncident(
        @Part("id") id: RequestBody,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("category") category: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("date") date: RequestBody,
        @Part image: MultipartBody.Part?
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("api_wahdah/delete_incident.php")
    fun deleteIncident(
        @Field("id") id: String
    ): Call<ResponseBody>


    @GET("api_wahdah/get_incidents.php")
    fun getIncidents(): Call<IncidentResponse>
}
