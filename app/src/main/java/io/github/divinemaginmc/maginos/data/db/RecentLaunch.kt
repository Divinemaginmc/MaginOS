package io.github.divinemaginmc.maginos.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * A launch the user actually performed from Magin OS.
 *
 * This is the ONLY behavioral data the launcher records, and it is recorded
 * locally so the drawer can offer a truthful "Recent" row. It is never uploaded,
 * never shared, and is outside backup entirely: the app declares
 * allowBackup="false" and an empty extraction-rules document.
 */
@Entity(tableName = "recent_launches")
data class RecentLaunch(
    @PrimaryKey val appKey: String,
    val labelSnapshot: String,
    val launchedAt: Long,
    val count: Int = 1,
)

@Dao
interface RecentLaunchDao {
    @Query("SELECT * FROM recent_launches ORDER BY launchedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 8): Flow<List<RecentLaunch>>

    @Query("SELECT * FROM recent_launches WHERE appKey = :appKey LIMIT 1")
    suspend fun find(appKey: String): RecentLaunch?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: RecentLaunch)

    @Query("DELETE FROM recent_launches")
    suspend fun clear()

    @Query("DELETE FROM recent_launches WHERE launchedAt < :cutoff")
    suspend fun pruneOlderThan(cutoff: Long)
}

@Database(
    entities = [RecentLaunch::class],
    version = 1,
    exportSchema = true,
)
abstract class MaginDatabase : RoomDatabase() {
    abstract fun recentLaunches(): RecentLaunchDao

    companion object {
        const val NAME = "maginos.db"
    }
}
