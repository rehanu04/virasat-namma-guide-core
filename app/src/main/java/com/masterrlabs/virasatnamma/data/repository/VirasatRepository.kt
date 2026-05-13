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
            val remoteSites = res.body()?.sites ?: emptyList()
            // Merge with local dataset if necessary or just return remote
            Result.Success(remoteSites)
        } else {
            // Fallback to local high-fidelity dataset if API is unreachable
            Result.Success(getLocalDataset())
        }
    } catch (e: Exception) {
        Result.Success(getLocalDataset())
    }

    private fun getLocalDataset(): List<HeritageSite> = listOf(
        HeritageSite("site_001", "Bangalore Palace", "Royal residence", 12.9988, 77.5921, "BNG_PALACE_001", "", "", "Visit the Windsor of the East", null, null, null),
        HeritageSite("site_002", "Vidhana Soudha", "Legislative house", 12.9796, 77.5912, "BNG_SOUDHA_002", "", "", "The seat of power in Karnataka", null, null, null),
        HeritageSite("site_003", "Tipu Sultan Palace", "Summer residence", 12.9593, 77.5738, "BNG_TIPU_003", "", "", "Tiger of Mysore's summer retreat", null, null, null),
        HeritageSite("site_004", "Hampi", "Ancient ruins", 15.3350, 76.4600, "HMP_RUINS_004", "", "", "Vijayanagara Empire capital", null, null, null),
        HeritageSite("site_005", "Belur Chennakesava", "Hoysala masterpiece", 13.1625, 75.8596, "BLR_CHEN_005", "", "", "Intricate Hoysala architecture", null, null, null),
        HeritageSite("site_006", "Mysore Palace", "Amba Vilas", 12.3052, 76.6552, "MYS_PAL_006", "", "", "The pride of the Wadiyars", null, null, null),
        HeritageSite("site_007", "Halebidu", "Hoysaleswara Temple", 13.2119, 75.9926, "HLB_TEM_007", "", "", "Gem of Hoysala sculpture", null, null, null),
        HeritageSite("site_008", "Pattadakal", "Chalukya temples", 15.9485, 75.8166, "PAT_TEM_008", "", "", "UNESCO World Heritage site", null, null, null),
        HeritageSite("site_009", "Gol Gumbaz", "Bijapur dome", 16.8301, 75.7360, "BIJ_GOL_009", "", "", "Whispering gallery of Bijapur", null, null, null),
        HeritageSite("site_010", "Shravanabelagola", "Bahubali statue", 12.8550, 76.4850, "SHR_BAH_010", "", "", "Largest monolithic statue", null, null, null)
    )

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
