package com.example.gharsa.resident

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.core.database.FirestoreSyncManager
import com.example.gharsa.model.Notice
import com.example.gharsa.model.Rent
import com.example.gharsa.model.Ticket
import com.example.gharsa.model.UserResponse as ModelUserResponse
import kotlinx.coroutines.launch

class ResidentViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)
    private val firestoreSync = FirestoreSyncManager(application)

    var currentUser by mutableStateOf<ModelUserResponse?>(null)
        private set

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    var isSignUpMode by mutableStateOf(false)
    var signUpName by mutableStateOf("")
    var signUpEmail by mutableStateOf("")
    var signUpMobile by mutableStateOf("")
    var signUpRoom by mutableStateOf("")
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
        viewModelScope.launch {
            try {
                val tenants = dbHelper.getAllTenants()
                val residentEmail = tenants.firstOrNull { it.status == "ACTIVE" }?.email ?: ""
                if (residentEmail.isNotBlank()) {
                    val user = dbHelper.getUserByEmail(residentEmail)
                    if (user != null && user.role == "RESIDENT") {
                        currentUser = user
                        loadUserData(user.email)
                    }
                }
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            try {
                val user = dbHelper.loginUser(email, pass)
                if (user != null) {
                    if (user.role == "RESIDENT") {
                        if (user.status == "DEACTIVATED") {
                            errorMessage = "Account deactivated. Please contact your property manager."
                        } else {
                            currentUser = user
                            errorMessage = null
                            loadUserData(user.email)
                            toastMessage = "Welcome, ${user.name}!"
                        }
                    } else {
                        errorMessage = "Access Denied: Resident accounts must use the GharSa Resident App."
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
        val userName = currentUser?.name ?: ""
        val roomNum = currentUser?.roomNumber ?: ""

        val ticket = Ticket(
            ticketId = "TKT_${System.currentTimeMillis()}",
            residentEmail = email,
            residentName = userName,
            roomNumber = roomNum,
            title = ticketTitle.trim(),
            description = ticketDescription.trim(),
            status = "OPEN",
            date = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
        )

        viewModelScope.launch {
            dbHelper.createTicket(ticket)
            firestoreSync.saveTicket(ticket) { _, _ -> }
            toastMessage = "Maintenance ticket submitted!"
            showAddTicketDialog = false
            ticketTitle = ""
            ticketDescription = ""
            tickets = dbHelper.getTickets(email)
        }
    }

    fun payRent(rentId: Long) {
        val email = currentUser?.email ?: return
        viewModelScope.launch {
            firestoreSync.payRent(rentId) { _ ->
                rents = dbHelper.getRents(email)
                toastMessage = "Rent payment updated!"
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
