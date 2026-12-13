package com.example.gharsa.resident

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.core.model.Notice
import com.example.gharsa.core.model.Rent
import com.example.gharsa.core.model.Ticket
import com.example.gharsa.core.model.UserResponse as ModelUserResponse
import kotlinx.coroutines.launch

class ResidentViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)

    var currentUser by mutableStateOf<ModelUserResponse?>(null)
        private set

    var emailInput by mutableStateOf("sneha.roy@example.com")
    var passwordInput by mutableStateOf("pgSuperSecure99!")

    var isSignUpMode by mutableStateOf(false)
    var signUpName by mutableStateOf("")
    var signUpEmail by mutableStateOf("")
    var signUpMobile by mutableStateOf("")
    var signUpRoom by mutableStateOf("304")
    var signUpPassword by mutableStateOf("")

    var tickets by mutableStateOf<List<Ticket>>(emptyList())
        private set

    var rents by mutableStateOf<List<Rent>>(emptyList())
        private set

    var notices by mutableStateOf<List<Notice>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
    var toastMessage by mutableStateOf<String?>(null)

    var showAddTicketDialog by mutableStateOf(false)
    var ticketTitle by mutableStateOf("")
    var ticketDescription by mutableStateOf("")

    init {
        login(emailInput, passwordInput)
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            try {
                val user = dbHelper.loginUser(email, pass)
                if (user != null) {
                    if (user.role == "RESIDENT") {
                        currentUser = user
                        errorMessage = null
                        loadUserData(user.email)
                        toastMessage = "Welcome, ${user.name}!"
                    } else {
                        errorMessage = "This app is for Tenants. Please use the Manager app."
                    }
                } else {
                    errorMessage = "Invalid email or password."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun signUpResident() {
        if (signUpName.isBlank() || signUpEmail.isBlank() || signUpPassword.isBlank() || signUpMobile.isBlank() || signUpRoom.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            try {
                val success = dbHelper.signUpUser(
                    signUpName,
                    signUpEmail.trim().lowercase(),
                    signUpPassword,
                    "RESIDENT",
                    signUpRoom.trim(),
                    signUpMobile.trim()
                )
                if (success) {
                    toastMessage = "Account created! Logging in..."
                    isSignUpMode = false
                    emailInput = signUpEmail.trim().lowercase()
                    passwordInput = signUpPassword
                    login(emailInput, passwordInput)
                    errorMessage = null
                } else {
                    errorMessage = "Registration failed. Email might already exist."
                }
            } catch (e: Exception) {
                errorMessage = "Registration error: ${e.localizedMessage}"
            }
        }
    }

    fun loadUserData(email: String) {
        viewModelScope.launch {
            tickets = dbHelper.getTickets(email)
            rents = dbHelper.getRents(email)
            notices = dbHelper.getAllNotices()
        }
    }

    fun refreshData() {
        val email = currentUser?.email ?: return
        loadUserData(email)
        toastMessage = "Data refreshed"
    }

    fun createTicket() {
        if (ticketTitle.isBlank() || ticketDescription.isBlank()) {
            errorMessage = "Please fill title and description"
            return
        }
        val email = currentUser?.email ?: return
        viewModelScope.launch {
            val success = dbHelper.createTicket(email, ticketTitle.trim(), ticketDescription.trim(), "Today")
            if (success) {
                toastMessage = "Maintenance ticket submitted!"
                showAddTicketDialog = false
                ticketTitle = ""
                ticketDescription = ""
                tickets = dbHelper.getTickets(email)
            } else {
                errorMessage = "Failed to create ticket."
            }
        }
    }

    fun payRent(rentId: Long) {
        val email = currentUser?.email ?: return
        viewModelScope.launch {
            val success = dbHelper.payRent(rentId)
            if (success) {
                toastMessage = "Rent payment completed!"
                rents = dbHelper.getRents(email)
            } else {
                errorMessage = "Failed to pay rent."
            }
        }
    }

    fun logout() {
        currentUser = null
        errorMessage = null
        toastMessage = "Logged out"
    }

    fun clearToast() {
        toastMessage = null
    }
}
