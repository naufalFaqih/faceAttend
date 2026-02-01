package com.example.smartabsensi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room Database untuk FaceAttend
 * Menyimpan face embeddings, events, dan attendance records
 */
@Database(
    entities = [
        FaceEmbeddingEntity::class,
        EventEntity::class,
        AttendanceRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun faceEmbeddingDao(): FaceEmbeddingDao
    abstract fun eventDao(): EventDao
    abstract fun attendanceRecordDao(): AttendanceRecordDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        // Migration from version 1 to 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create events table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS events (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT,
                        event_date INTEGER NOT NULL,
                        start_time TEXT NOT NULL,
                        end_time TEXT NOT NULL,
                        late_threshold_minutes INTEGER NOT NULL DEFAULT 15,
                        location TEXT,
                        event_type TEXT NOT NULL DEFAULT 'CLASS',
                        is_active INTEGER NOT NULL DEFAULT 1,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                """)
                
                // Create attendance_records table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS attendance_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        event_id INTEGER NOT NULL,
                        user_name TEXT NOT NULL,
                        event_title TEXT NOT NULL,
                        check_in_time INTEGER NOT NULL,
                        status TEXT NOT NULL DEFAULT 'PRESENT',
                        similarity_score REAL NOT NULL,
                        notes TEXT,
                        created_at INTEGER NOT NULL,
                        FOREIGN KEY (user_id) REFERENCES face_embeddings(id) ON DELETE CASCADE,
                        FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
                    )
                """)
                
                // Create indices
                database.execSQL("CREATE INDEX IF NOT EXISTS index_attendance_records_user_id ON attendance_records(user_id)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_attendance_records_event_id ON attendance_records(event_id)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_attendance_records_check_in_time ON attendance_records(check_in_time)")
            }
        }
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "faceattend_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
