package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        PaymentEntity::class,
        GradeEntity::class,
        SentFileEntity::class,
        ComplaintEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val appDao: AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sos_life_rescue_db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed database with pre-configured Admin via raw SQL to avoid deadlocks
                        try {
                            val time = System.currentTimeMillis()
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (email, firstName, lastName, authorizedId, password, role, isApproved, createdAt) " +
                                "VALUES ('s.o.sliferescue1@gmail.com', 'Admin', 'Life Rescue', 'SOS-ADMIN-911', 'V31259658', 'ADMIN', 1, $time)"
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
