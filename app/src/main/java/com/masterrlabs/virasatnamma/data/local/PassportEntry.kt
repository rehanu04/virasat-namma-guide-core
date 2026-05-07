package com.masterrlabs.virasatnamma.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * ─── Digital Passport Room (Golden Stack Implementation) ──────────────────
 */
@Entity(tableName = "passport_stamps")
data class PassportStamp(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val siteName: String,
    val checkInDate: String,
    val siteDescription: String
)

@Dao
interface PassportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStamp(stamp: PassportStamp)

    @Query("SELECT * FROM passport_stamps ORDER BY id DESC")
    fun getAllStamps(): Flow<List<PassportStamp>>
}

@Database(entities = [PassportStamp::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun passportDao(): PassportDao
}
