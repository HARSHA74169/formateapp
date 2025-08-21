package com.example.formateapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.formateapp.data.dao.*
import com.example.formateapp.data.entities.*
import com.example.formateapp.data.dao.SafeLocationDao
import com.example.formateapp.data.entities.SafeLocation

@Database(
    entities = [
        User::class,
        HealthReading::class,
        EmergencyContactEntity::class,   // ✅ fixed
        SafeLocation::class,
        BluetoothDeviceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun healthReadingDao(): HealthReadingDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun safeLocationDao(): SafeLocationDao
    abstract fun bluetoothDeviceDao(): BluetoothDeviceDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "formate_app_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
