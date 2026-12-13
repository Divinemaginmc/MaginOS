package io.github.divinemaginmc.maginos.data.db

import android.content.Context
import androidx.room.Room

/**
 * Single, lazily-created database instance. Room's own connection pool is used;
 * no third-party caching layer is introduced.
 */
object DatabaseProvider {
    @Volatile
    private var instance: MaginDatabase? = null

    fun get(context: Context): MaginDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MaginDatabase::class.java,
                MaginDatabase.NAME,
            )
                // Phase One schema is additive-only. Destructive migration is acceptable
                // for a brand-new local cache of launch history; prefs are unaffected.
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
}
