package com.example.gharsa.manager

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.core.model.UserResponse as ModelUserResponse
import com.example.gharsa.core.model.Tenant
import com.example.gharsa.core.model.Room
import kotlinx.coroutines.launch

class ManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)

    var currentUser by mutableStateOf<ModelUserResponse?>(null)
        private set

    var emailInput by mutableStateOf("manager.rajesh@gharsa.in")
    var passwordInput by mutableStateOf("admin123")

    var isSignUpMode by mutableStateOf(false)
    var signUpName by mutableStateOf("")
    var signUpEmail by mutableStateOf("")
    var signUpMobile by mutableStateOf("")
    var signUpPassword by mutableStateOf("")

    var tenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
    var toastMessage by mutableStateOf<String?>(null)

    init {
        login(emailInput, passwordInput)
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
        emailInput = "manager.rajesh@gharsa.in"
        passwordInput = "admin123"
        isSignUpMode = false
        toastMessage = "Logged out successfully."
    }

    fun loadData() {
        viewModelScope.launch {
            try {
                tenants = dbHelper.getAllTenants()
                rooms = dbHelper.getAllRooms()
            } catch (e: Exception) {
                errorMessage = "Error loading data: ${e.localizedMessage}"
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
        viewModelScope.launch {
            try {
                val success = dbHelper.addTenant(name, phone, email, address, emergency, joinDate, room, bed, rent)
                if (success) {
                    loadData()
                    toastMessage = "Tenant added successfully!"
                } else {
                    errorMessage = "Failed to add tenant."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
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
        viewModelScope.launch {
            try {
                val success = dbHelper.createRoom(roomNumber, floor, capacity, rentPerBed, acType)
                if (success) {
                    loadData()
                    toastMessage = "Room $roomNumber created successfully!"
                } else {
                    errorMessage = "Failed to create room (Room number might already exist)."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
        return true
    }

    fun clearToast() {
        toastMessage = null
    }

    fun clearError() {
        errorMessage = null
    }
}
