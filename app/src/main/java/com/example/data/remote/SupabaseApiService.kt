package com.example.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    @GET("rest/v1/properties")
    suspend fun getPublishedProperties(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*,tours(id,property_id,name,r2_base_url,kuula_url,tour_source,scenes)",
        @Query("status") statusFilter: String = "eq.published",
        @Query("order") order: String = "featured.desc,created_at.desc",
    ): List<PropertyRowDto>

    @POST("rest/v1/enquiries")
    suspend fun submitEnquiry(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=minimal",
        @Body payload: EnquiryInsertDto,
    ): Response<Unit>

    @POST("rest/v1/rpc/increment_property_views")
    suspend fun incrementPropertyViews(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body payload: IncrementViewsRpcDto,
    ): Response<Unit>
}
