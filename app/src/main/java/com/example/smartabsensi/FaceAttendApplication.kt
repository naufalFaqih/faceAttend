package com.example.smartabsensi

import android.app.Application
import com.example.smartabsensi.data.local.AppDatabase

/**
 * Application class untuk FaceAttend
 * Digunakan untuk inisialisasi komponen global seperti Database
 */
class FaceAttendApplication : Application() {
    
    // Lazy initialization untuk database
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
    
    companion object {
        lateinit var instance: FaceAttendApplication
            private set
    }
}
