package com.masterrlabs.virasatnamma.domain.repository

data class Monument(
    val id: String,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double
)

class HeritageRepository {
    // Real Coordinates for Bangalore Heritage Sites
    private val monuments = listOf(
        Monument("1", "Bangalore Palace", "Tudor-style architecture", 12.9988, 77.5921),
        Monument("2", "Vidhana Soudha", "Neo-Dravidian legislative seat", 12.9797, 77.5912),
        Monument("3", "Tipu Sultan's Palace", "Indo-Islamic summer residence", 12.9593, 77.5737)
    )

    fun getMonuments(): List<Monument> = monuments
}