package com.example.formateapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.SafeLocationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class SafeLocationViewModel(application: Application, userId: Int) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).safeLocationDao()
    val locations: Flow<List<SafeLocationEntity>> = dao.getSafeLocations(userId)

    fun addLocation(userId: Int, name: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            dao.insert(SafeLocationEntity(userId = userId, locationName = name, latitude = latitude, longitude = longitude))
        }
    }

    fun deleteLocation(location: SafeLocationEntity) {
        viewModelScope.launch {
            dao.delete(location)
        }
    }
}
