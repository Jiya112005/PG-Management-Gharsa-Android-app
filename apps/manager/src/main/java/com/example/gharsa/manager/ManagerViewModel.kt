package com.example.gharsa.manager

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.model.Notice
import com.example.gharsa.model.Room
import com.example.gharsa.model.Tenant
import com.example.gharsa.model.Ticket
import com.example.gharsa.model.UserResponse as ModelUserResponse
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)

    var currentUser by mutableStateOf<ModelUserResponse?>(null)
        private set

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    var isSignUpMode by mutableStateOf(false)
    var signUpName by mutableStateOf("")
    var signUpEmail by mutableStateOf("")
    var signUpMobile by mutableStateOf("")
    var signUpPassword by mutableStateOf("")

    var tenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set

    var notices by mutableStateOf<List<Notice>>(emptyList())
        private set

    var tickets by mutableStateOf<List<Ticket>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
    var toastMessage by mutableStateOf<String?>(null)

    init {
        // Ready for login
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            try {
                val user = dbHelper.loginUser(email, pass)
                if (user != null) {
                    if (user.role == "MANAGER") {
                        currentUser = user
                        errorMessage = null
                        loadData()
                        toastMessage = "Welcome, ${user.name}!"
                    } else {
                        errorMessage = "Access Denied: Manager role required."
                    }
                } else {
                    errorMessage = "Invalid email or password."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun signUpManager() {
        if (signUpName.isBlank() || signUpEmail.isBlank() || signUpPassword.isBlank() || signUpMobile.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            try {
                val success = dbHelper.signUpUser(signUpName, signUpEmail.trim().lowercase(), signUpPassword, "MANAGER", "Office", signUpMobile.trim())
                if (success) {
                    toastMessage = "Manager account created successfully! Please log in."
                    isSignUpMode = false
                    emailInput = signUpEmail.trim().lowercase()
                    passwordInput = signUpPassword
                    errorMessage = null
                } else {
                    errorMessage = "Registration failed. Email might already exist."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun logout() {
        currentUser = null
        emailInput = ""
        passwordInput = ""
        isSignUpMode = false
        toastMessage = "Logged out successfully."
    }

    fun loadData() {
        viewModelScope.launch {
            try {
                tenants = dbHelper.getAllTenants()
                rooms = dbHelper.getAllRooms()
                notices = dbHelper.getAllNotices()
                tickets = dbHelper.getAllTickets()
            } catch (e: Exception) {
                errorMessage = "Error loading data: ${e.localizedMessage}"
            }
        }
    }

    fun updateTicketStatus(ticketId: Long, newStatus: String) {
        viewModelScope.launch {
            val success = dbHelper.updateTicketStatus(ticketId, newStatus)
            if (success) {
                tickets = dbHelper.getAllTickets()
                toastMessage = "Ticket status updated to $newStatus"
            } else {
                toastMessage = "Failed to update ticket status."
            }
        }
    }

    fun addTenant(
        name: String,
        phone: String,
        email: String,
        address: String,
        emergency: String,
        joinDate: String,
        room: String,
        bed: String,
        rent: String
    ): Boolean {
        val trimmedRoom = room.trim()
        val trimmedBed = bed.trim()
        if (dbHelper.isBedOccupied(trimmedRoom, trimmedBed, null)) {
            val occupantName = tenants.firstOrNull {
                it.status == "ACTIVE" &&
                    it.roomNumber.trim().equals(trimmedRoom, ignoreCase = true) &&
                    it.bedNumber.trim().equals(trimmedBed, ignoreCase = true)
            }?.name
            val msg = if (occupantName != null) {
                "Warning: Room $trimmedRoom ($trimmedBed) is already allocated to $occupantName!"
            } else {
                "Warning: Room $trimmedRoom ($trimmedBed) is already allocated to another active tenant!"
            }
            errorMessage = msg
            toastMessage = msg
            return false
        }
        errorMessage = null
        viewModelScope.launch {
            try {
                val success = dbHelper.addTenant(name, phone, email, address, emergency, joinDate, trimmedRoom, trimmedBed, rent)
                if (success) {
                    loadData()
                    toastMessage = "Tenant added successfully!"
                } else {
                    errorMessage = "Failed to add tenant."
                    toastMessage = errorMessage
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
                toastMessage = errorMessage
            }
        }
        return true
    }

    fun updateTenantStatus(email: String, status: String) {
        viewModelScope.launch {
            try {
                val success = dbHelper.setTenantStatus(email, status)
                if (success) {
                    loadData()
                    toastMessage = "Tenant status updated to $status"
                } else {
                    errorMessage = "Failed to update status."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun addRoom(roomNumber: String, floor: String, capacity: Int, rentPerBed: String, acType: String): Boolean {
        val cleanRoom = roomNumber.trim()
        val cleanFloor = floor.trim()
        val cleanRent = rentPerBed.trim()
        val rentValue = cleanRent.toDoubleOrNull()

        if (cleanRoom.isBlank()) {
            val msg = "Room number cannot be empty."
            errorMessage = msg
            toastMessage = msg
            return false
        }
        if (capacity !in 1..10) {
            val msg = "Capacity must be between 1 and 10."
            errorMessage = msg
            toastMessage = msg
            return false
        }
        if (rentValue == null || rentValue <= 0) {
            val msg = "Rent per bed must be greater than 0."
            errorMessage = msg
            toastMessage = msg
            return false
        }

        errorMessage = null
        viewModelScope.launch {
            try {
                val success = dbHelper.createRoom(
                    cleanRoom,
                    if (cleanFloor.isBlank()) "1st Floor" else cleanFloor,
                    capacity,
                    cleanRent,
                    acType
                )
                if (success) {
                    loadData()
                    toastMessage = "Room $cleanRoom created successfully!"
                    errorMessage = null
                } else {
                    val msg = "Room $cleanRoom already exists"
                    errorMessage = msg
                    toastMessage = msg
                }
            } catch (e: android.database.sqlite.SQLiteConstraintException) {
                val msg = "Room $cleanRoom already exists"
                errorMessage = msg
                toastMessage = msg
            } catch (e: Exception) {
                val msg = "Error: ${e.localizedMessage}"
                errorMessage = msg
                toastMessage = msg
            }
        }
        return true
    }

    fun createNotice(title: String, message: String, priority: String): Boolean {
        if (title.isBlank() || message.isBlank()) {
            errorMessage = "Please enter both notice title and message."
            return false
        }
        val author = currentUser?.name ?: "Manager"
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        errorMessage = null
        viewModelScope.launch {
            try {
                val success = dbHelper.createNotice(title, message, priority, author, dateStr)
                if (success) {
                    loadData()
                    toastMessage = "Notice posted to Notice Board!"
                } else {
                    errorMessage = "Failed to post notice."
                    toastMessage = errorMessage
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
                toastMessage = errorMessage
            }
        }
        return true
    }

    fun deleteNotice(noticeId: Long) {
        viewModelScope.launch {
            try {
                val success = dbHelper.deleteNotice(noticeId)
                if (success) {
                    loadData()
                    toastMessage = "Notice deleted."
                } else {
                    errorMessage = "Failed to delete notice."
                    toastMessage = errorMessage
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
                toastMessage = errorMessage
            }
        }
    }

    fun clearToast() {
        toastMessage = null
    }

    fun clearError() {
        errorMessage = null
    }
}
