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

    /**
     * Unlocks a heritage site and adds it to the user's digital passport.
     */
    suspend fun unlockSite(userEmail: String, siteId: String): Result<String> = try {
        val request = UnlockRequest(userEmail = userEmail, siteId = siteId)
        val res = api.unlockSite(request)
        if (res.isSuccessful) {
            Result.Success(res.body()?.message ?: "Site unlocked and stamp added!")
        } else {
            Result.Error("Failed to unlock site. Archives currently busy.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error. Please check your connection.")
    }

    /**
     * Fetches the full list of heritage sites from the flagship explorer database.
     */
    suspend fun getHeritageSites(): Result<List<HeritageSite>> = try {
        val res = api.getHeritageSites()
        if (res.isSuccessful) {
            Result.Success(res.body()?.sites ?: emptyList())
        } else {
            Result.Error("Could not retrieve historical database.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    /**
     * Retrieves AI-generated insights about a specific site for the Home Hub.
     */
    suspend fun getAiInsight(siteName: String): Result<String> = try {
        val res = api.getInsight(InsightRequest(siteName))
        if (res.isSuccessful) {
            Result.Success(res.body()?.insight ?: "No new insights found today.")
        } else {
            Result.Error("Historian is pondering elsewhere.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    /**
     * Fetches the collection of stamps in the user's passport.
     */
    suspend fun getStamps(userEmail: String): Result<List<PassportStamp>> = try {
        val res = api.getStamps(userEmail)
        if (res.isSuccessful) {
            Result.Success(res.body()?.stamps ?: emptyList())
        } else {
            Result.Error("Passport records unreachable.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }

    /**
     * Calculates the road-distance estimate using the backend routing engine.
     */
    suspend fun getRoadDistance(originLat: Double, originLon: Double, destLat: Double, destLon: Double): Result<Double> = try {
        val req = RouteRequest(originLat, originLon, destLat, destLon)
        val res = api.getRoadDistance(req)
        if (res.isSuccessful) {
            Result.Success(res.body()?.roadDistance ?: 0.0)
        } else {
            Result.Error("Routing engine offline.")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error.")
    }
}
