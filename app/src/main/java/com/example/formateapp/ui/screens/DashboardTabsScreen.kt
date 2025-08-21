package com.example.formateapp.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.formateapp.data.entities.EmergencyContact
import com.example.formateapp.data.dao.EmergencyContactDao
import kotlinx.coroutines.launch

@Composable
fun DashboardTabsScreen(
    navController: NavController,
    userId: Int,
    emergencyContactDao: EmergencyContactDao
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Emergency Contacts", "Safe Locations")

    val scope = rememberCoroutineScope()
    var contacts by remember { mutableStateOf(listOf<EmergencyContact>()) }

    // Load contacts from Room when userId changes
    LaunchedEffect(userId) {
        contacts = emergencyContactDao.getAllContacts(userId)
    }

    Scaffold(
        topBar = {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
        }
    ) { paddingValues ->
        when (selectedTab) {
            0 -> EmergencyContactsScreen(
                userId = userId,
                contacts = contacts,
                onAddContact = { contact ->
                    scope.launch {
                        emergencyContactDao.insertContact(contact)
                        contacts = emergencyContactDao.getAllContacts(userId)
                    }
                },
                onDeleteContact = { contact ->
                    scope.launch {
                        emergencyContactDao.deleteContact(contact)
                        contacts = emergencyContactDao.getAllContacts(userId)
                    }
                },
                modifier = Modifier.padding(paddingValues)
            )
            1 -> SafeLocationScreen(userId = userId)
        }
    }
}
