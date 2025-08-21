package com.example.formateapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.formateapp.data.dao.EmergencyContactDao
import com.example.formateapp.data.entities.EmergencyContact
import com.example.formateapp.ui.screens.*

import kotlinx.coroutines.launch

@Composable
fun AppNavGraph(
    navController: NavHostController,
    emergencyContactDao: EmergencyContactDao
) {
    val coroutineScope = rememberCoroutineScope()

    NavHost(navController = navController, startDestination = "login") {

        // 🔐 Login Screen
        composable("login") {
            LoginScreen(navController)
        }

        // 📝 Signup Screen
        composable("signup") {
            SignupScreen(navController)
        }

        // 🔗 Bluetooth Pairing Screen
        composable(
            route = "bluetooth_pairing/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            BluetoothPairingScreenUI(navController = navController, userId = userId)
        }

        // 📞 Emergency Contacts Screen
        composable(
            "emergency_contacts/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val emergencyContacts = remember { mutableStateListOf<EmergencyContact>() }

            LaunchedEffect(userId) {
                val contacts = emergencyContactDao.getAllContacts(userId)
                emergencyContacts.clear()
                emergencyContacts.addAll(contacts)
            }

            EmergencyContactsScreen(
                userId = userId,
                contacts = emergencyContacts,
                onAddContact = { contact ->
                    coroutineScope.launch {
                        emergencyContactDao.insertContact(contact)
                        val updatedContacts = emergencyContactDao.getAllContacts(userId)
                        emergencyContacts.clear()
                        emergencyContacts.addAll(updatedContacts)
                    }
                },
                onDeleteContact = { contact ->
                    coroutineScope.launch {
                        emergencyContactDao.deleteContact(contact)
                        val updatedContacts = emergencyContactDao.getAllContacts(userId)
                        emergencyContacts.clear()
                        emergencyContacts.addAll(updatedContacts)
                    }
                }
            )
        }


        // 📊 Dashboard Screen
        composable(
            route = "dashboard/{userId}/{deviceInfo}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("deviceInfo") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val deviceInfo = backStackEntry.arguments?.getString("deviceInfo") ?: "Unknown"
            RealTimeDashboard(
                navController = navController,
                userId = userId,
                deviceInfo = deviceInfo
            )
        }
    }
}
