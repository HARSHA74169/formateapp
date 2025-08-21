package com.example.formateapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.EmergencyContactEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class EmergencyContactViewModel(application: Application, userId: Int) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).emergencyContactDao()
    val contacts: Flow<List<EmergencyContactEntity>> = dao.getContacts(userId)

    fun addContact(userId: Int, name: String, number: String) {
        viewModelScope.launch {
            dao.insert(EmergencyContactEntity(userId = userId, contactName = name, contactNumber = number))
        }
    }

    fun deleteContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            dao.delete(contact)
        }
    }
}