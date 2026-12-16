package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "round_history")
data class RoundHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val levelId: String,
    val modeId: String = "level",
    val countryFilter: String?,
    val correctCount: Int,
    val totalCount: Int,
    val pointsEarned: Int,
    val isPerfect: Boolean,
    val playedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface RoundHistoryDao {
    @Query("SELECT * FROM round_history ORDER BY playedAtMillis DESC LIMIT 20")
    fun observeRecentRounds(): Flow<List<RoundHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRound(round: RoundHistoryEntity)
}

@Database(entities = [RoundHistoryEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun roundHistoryDao(): RoundHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gulf_dialects.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
