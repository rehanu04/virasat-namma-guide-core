package com.masterrlabs.virasatnamma.data.remote

import com.masterrlabs.virasatnamma.data.model.*
import com.masterrlabs.virasatnamma.ui.screens.agent.ChatRequest
import com.masterrlabs.virasatnamma.ui.screens.agent.ChatResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface VirasatApiService {

    @GET("api/heritage")
    suspend fun getHeritageSites(): Response<HeritageResponse>

    @POST("api/unlock")
    suspend fun unlockSite(@Body request: UnlockRequest): Response<UnlockResponse>

    @GET("api/stamps/{user_email}")
    suspend fun getStamps(@Path("user_email") userEmail: String): Response<StampsResponse>

    @POST("api/insights")
    suspend fun getInsight(@Body request: InsightRequest): Response<InsightResponse>

    @GET("api/heritage/{site_id}")
    suspend fun getSiteHistory(@Path("site_id") siteId: String): Response<SiteHistoryResponse>

    @POST("api/route/distance")
    suspend fun getRoadDistance(@Body request: RouteRequest): Response<RouteResponse>

    @GET("api/heritage/hidden")
    suspend fun getHiddenSites(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("radius") radius: Double = 30.0
    ): Response<HiddenSitesResponse>

    @GET("api/heritage/scan")
    suspend fun getScanFact(
        @Query("site_id") siteId: String
    ): Response<Map<String, String>>

    /** Heritage Agent Chat Endpoint */
    @POST("api/chat")
    suspend fun getAiChat(@Body request: ChatRequest): Response<ChatResponse>
}
