package com.example.formateapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.room.Room
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.EmergencyContact
import com.example.formateapp.data.entities.EmergencyContactEntity
import com.example.formateapp.data.entities.toDomain
import com.example.formateapp.data.entities.toDomainList
import com.example.formateapp.ui.screens.*
import com.example.formateapp.ui.theme.FormateappTheme
import kotlinx.coroutines.launch

private val EmergencyContact.phoneNumber: String

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FormateappTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()

                // Initialize the Room database and DAO
                val database = remember {
                    Room.databaseBuilder(
                        context,
                        AppDatabase::class.java,
                        "formate_app_db"
                    ).build()
                }
                val emergencyContactDao = database.emergencyContactDao()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    composable("login") { LoginScreen(navController) }
                    composable("signup") { SignupScreen(navController) }

                    // Bluetooth Pairing Screen
                    composable(
                        route = "bluetooth_pairing/{userId}",
                        arguments = listOf(navArgument("userId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val userId = backStackEntry.arguments?.getInt("userId") ?: -1
                        BluetoothPairingScreenUI(navController, userId)
                    }

                    // Emergency Contacts Screen
                    composable(
                        route = "emergency_contacts/{userId}",
                        arguments = listOf(navArgument("userId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val userId = backStackEntry.arguments?.getInt("userId") ?: -1
                        val ctx = LocalContext.current
                        val db = remember { AppDatabase.getDatabase(ctx) }
                        val emergencyContactDao = db.emergencyContactDao()
                        var emergency_contact by remember { mutableStateOf(listOf<EmergencyContact>()) }
                        val coroutineScope = rememberCoroutineScope()

                        // Load contacts from Room
                        LaunchedEffect(Unit) {
                            emergency_contact = emergencyContactDao.getAllContacts(userId).toDomainList()
                        }

                        EmergencyContactsScreen(
                            userId = userId,
                            contacts = emergency_contact,
                            onAddContact = { contact ->
                                coroutineScope.launch {
                                    emergencyContactDao.insertContact(
                                        EmergencyContactEntity(
                                            id = contact.id,
                                            userId = contact.userId,
                                            contactName = contact.name,     // ✅ FIXED
                                            phoneNumber = contact.phoneNumber // ✅ FIXED
                                        )
                                    )
                                    emergency_contact = emergencyContactDao.getAllContacts(userId).toDomainList()
                                }
                            },
                            onDeleteContact = { contact ->
                                coroutineScope.launch {
                                    emergencyContactDao.deleteContact(
                                        EmergencyContactEntity(
                                            id = contact.id,
                                            userId = contact.userId,
                                            contactName = contact.name,     // ✅ FIXED
                                            phoneNumber = contact.phoneNumber // ✅ FIXED
                                        )
                                    )
                                    emergency_contact = emergencyContactDao.getAllContacts(userId).toDomainList()
                                }
                            }
                        )
                    }

                    // Dashboard Screen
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
        }
    }
}
