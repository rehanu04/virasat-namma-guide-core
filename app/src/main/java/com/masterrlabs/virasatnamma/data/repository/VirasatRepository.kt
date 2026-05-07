package com.masterrlabs.virasatnamma.data.repository

import com.masterrlabs.virasatnamma.data.local.PassportStamp
import com.masterrlabs.virasatnamma.data.model.*
import com.masterrlabs.virasatnamma.data.remote.VirasatApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VirasatRepository @Inject constructor(private val api: VirasatApiService) {

    sealed class Result<out T> {
        data class Success<T>(val data: T) : Result<T>()
        data class Error(val message: String) : Result<Nothing>()
    }

    suspend fun unlockSite(userEmail: String, siteId: String): Result<String> = try {
        val request = UnlockRequest(userEmail = userEmail, siteId = siteId)
        val res = api.unlockSite(request)
        if (res.isSuccessful) {
            Result.Success(res.body()?.message ?: "Site unlocked!")
        } else {
            Result.Error("Failed to unlock site.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    suspend fun getHeritageSites(): Result<List<HeritageSite>> = try {
        val res = api.getHeritageSites()
        if (res.isSuccessful) {
            Result.Success(res.body()?.sites ?: emptyList())
        } else {
            Result.Error("Failed to fetch sites.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    suspend fun getAiInsight(siteName: String): Result<String> = try {
        val res = api.getInsight(InsightRequest(siteName))
        if (res.isSuccessful) {
            Result.Success(res.body()?.insight ?: "No insight available.")
        } else {
            Result.Error("Failed to fetch insight.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    suspend fun getStamps(userEmail: String): Result<List<PassportStamp>> = try {
        val res = api.getStamps(userEmail)
        if (res.isSuccessful) {
            Result.Success(res.body()?.stamps ?: emptyList())
        } else {
            Result.Error("Failed to fetch stamps.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    suspend fun getRoadDistance(originLat: Double, originLon: Double, destLat: Double, destLon: Double): Result<Double> = try {
        val req = RouteRequest(originLat, originLon, destLat, destLon)
        val res = api.getRoadDistance(req)
        if (res.isSuccessful) {
            Result.Success(res.body()?.roadDistance ?: 0.0)
        } else {
            Result.Error("Routing failed.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    suspend fun getHiddenSites(lat: Double, lon: Double): Result<List<HeritageSite>> = try {
        val res = api.getHiddenSites(lat, lon)
        if (res.isSuccessful) {
            Result.Success(res.body()?.sites ?: emptyList())
        } else {
            Result.Error("Discovery failed.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }
}
