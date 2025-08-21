package com.example.formateapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.User
import com.example.formateapp.ui.components.CustomButton
import com.example.formateapp.ui.components.InputField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SignupScreen(navController: NavController) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val userDao = db.userDao()
    val coroutineScope = rememberCoroutineScope()

    var username by remember { mutableStateOf(TextFieldValue("")) }
    var email by remember { mutableStateOf(TextFieldValue("")) }
    var password by remember { mutableStateOf(TextFieldValue("")) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Sign Up", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        InputField(label = "Username", value = username, onValueChange = { username = it })
        InputField(label = "Email", value = email, onValueChange = { email = it })
        InputField(label = "Password", value = password, onValueChange = { password = it })

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(vertical = 8.dp))
        }

        CustomButton(text = "Sign Up") {
            errorMessage = ""

            when {
                username.text.length < 6 -> {
                    errorMessage = "Username must be at least 6 characters"
                }
                !email.text.endsWith("@gmail.com") -> {
                    errorMessage = "Email must end with @gmail.com"
                }
                !isValidPassword(password.text) -> {
                    errorMessage = "Password must have uppercase, special char & number"
                }
                else -> {
                    coroutineScope.launch(Dispatchers.IO) {
                        val existingUser = userDao.getUserByUsername(username.text)
                        if (existingUser != null) {
                            errorMessage = "Username already exists"
                        } else {
                            val insertedId: Long = userDao.insertUser(
                                User(
                                    username = username.text,
                                    email = email.text,
                                    password = password.text
                                )
                            )
                            val userId = insertedId.toInt()

                            launch(Dispatchers.Main) {
                                Toast.makeText(context, "Signup successful", Toast.LENGTH_SHORT).show()
                                navController.navigate("bluetooth_pairing/$userId") {
                                    popUpTo("signup") { inclusive = true }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        CustomButton(text = "Already have an account? Login") {
            navController.navigate("login")
        }
    }
}

fun isValidPassword(password: String): Boolean {
    val specialChar = Regex("[^A-Za-z0-9]")
    val uppercase = Regex("[A-Z]")
    val number = Regex("[0-9]")

    return specialChar.containsMatchIn(password)
            && uppercase.containsMatchIn(password)
            && number.containsMatchIn(password)
}
