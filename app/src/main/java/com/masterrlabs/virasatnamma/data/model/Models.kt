package com.masterrlabs.virasatnamma.data.model

import com.google.gson.annotations.SerializedName
import com.masterrlabs.virasatnamma.data.local.PassportStamp

/**
 * ─── Flagship Heritage Models ──────────────────────────────────────────────
 */
data class HeritageSite(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("qr_code_value") val qrCodeValue: String,
    @SerializedName("audio_url") val audioUrl: String,
    @SerializedName("image_hint") val imageHint: String,
    @SerializedName("hint") val hint: String? = null,
    @SerializedName("road_distance") val roadDistance: Double? = null,
    @SerializedName("history_en") val historyEn: String? = null,
    @SerializedName("history_kn") val historyKn: String? = null
)

data class HeritageResponse(
    @SerializedName("sites") val sites: List<HeritageSite>
)

data class UnlockRequest(
    @SerializedName("user_email") val userEmail: String,
    @SerializedName("site_id") val siteId: String,
)

data class UnlockResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

data class InsightRequest(
    @SerializedName("site_name") val siteName: String
)

data class InsightResponse(
    @SerializedName("insight") val insight: String
)

data class StampsResponse(
    @SerializedName("stamps") val stamps: List<PassportStamp>
)

data class SiteHistoryResponse(
    @SerializedName("site_id") val siteId: String,
    @SerializedName("site_name") val siteName: String,
    @SerializedName("history_en") val historyEn: String,
    @SerializedName("history_kn") val historyKn: String
)

data class RouteRequest(
    @SerializedName("origin_lat") val originLat: Double,
    @SerializedName("origin_lon") val originLon: Double,
    @SerializedName("dest_lat") val destLat: Double,
    @SerializedName("dest_lon") val destLon: Double
)

data class RouteResponse(
    @SerializedName("road_distance") val roadDistance: Double
)

data class HiddenSitesResponse(
    @SerializedName("sites") val sites: List<HeritageSite>
)

data class ChatRequest(
    @SerializedName("message") val message: String
)

data class ChatResponse(
    @SerializedName("response") val response: String
)
