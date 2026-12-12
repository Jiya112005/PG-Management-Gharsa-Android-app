package com.example.gharsa.manager

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.network.RetrofitClient
import com.example.gharsa.core.database.network.LoginRequest
import com.example.gharsa.core.database.network.SignUpRequest
import com.example.gharsa.core.database.network.AddTenantRequest
import com.example.gharsa.core.database.network.TenantStatusRequest
import com.example.gharsa.core.database.network.CreateRoomRequest
import com.example.gharsa.core.model.UserResponse as ModelUserResponse
import com.example.gharsa.core.model.Tenant
import com.example.gharsa.core.model.Room
import com.example.gharsa.core.model.RoomResident
import kotlinx.coroutines.launch

class ManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val api = RetrofitClient.apiService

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
                val response = api.login(LoginRequest(email.trim(), pass))
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    if (user.role == "MANAGER") {
                        currentUser = ModelUserResponse(user.email, user.name, user.role, user.roomNumber, user.mobile)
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
                errorMessage = "Network error: ${e.localizedMessage}"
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
                val response = api.signUp(SignUpRequest(signUpName, signUpEmail.trim().lowercase(), signUpPassword, "MANAGER", "Office", signUpMobile.trim()))
                if (response.isSuccessful && response.body() != null) {
                    toastMessage = "Manager account created successfully! Please log in."
                    isSignUpMode = false
                    emailInput = signUpEmail.trim().lowercase()
                    passwordInput = signUpPassword
                    errorMessage = null
                } else {
                    errorMessage = "Registration failed. Email might already exist."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.localizedMessage}"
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
                val tenantRes = api.getTenants()
                if (tenantRes.isSuccessful && tenantRes.body() != null) {
                    tenants = tenantRes.body()!!.map { dto ->
                        Tenant(
                            email = dto.email,
                            name = dto.name,
                            mobile = dto.mobile ?: "",
                            roomNumber = dto.roomNumber,
                            bedNumber = dto.bedNumber ?: "Bed A",
                            address = dto.address ?: "",
                            emergencyContact = dto.emergencyContact ?: "",
                            joiningDate = dto.joiningDate ?: "",
                            status = dto.status ?: "ACTIVE",
                            monthlyRent = dto.monthlyRent ?: "6000",
                            rentStatus = dto.rentStatus ?: "PENDING"
                        )
                    }
                }

                val roomRes = api.getRooms()
                if (roomRes.isSuccessful && roomRes.body() != null) {
                    rooms = roomRes.body()!!.map { rDto ->
                        Room(
                            id = rDto.id,
                            roomNumber = rDto.roomNumber,
                            floor = rDto.floor,
                            capacity = rDto.capacity,
                            occupiedCount = rDto.occupiedCount,
                            rentPerBed = rDto.rentPerBed,
                            acType = rDto.acType,
                            residents = rDto.residents?.map { res ->
                                RoomResident(res.email, res.name, res.roomNumber, res.bedNumber ?: "Bed A", res.mobile ?: "")
                            } ?: emptyList()
                        )
                    }
                }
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
                val cleanEmail = if (email.isBlank()) "$phone@gharsa.user" else email.trim().lowercase()
                val response = api.addTenant(AddTenantRequest(name, phone, cleanEmail, address, emergency, joinDate, room, bed, rent))
                if (response.isSuccessful) {
                    loadData()
                    toastMessage = "Tenant added successfully!"
                } else {
                    errorMessage = "Failed to add tenant."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.localizedMessage}"
            }
        }
        return true
    }

    fun updateTenantStatus(email: String, status: String) {
        viewModelScope.launch {
            try {
                val response = api.setTenantStatus(TenantStatusRequest(email, status))
                if (response.isSuccessful) {
                    loadData()
                    toastMessage = "Tenant status updated to $status"
                } else {
                    errorMessage = "Failed to update status."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.localizedMessage}"
            }
        }
    }

    fun addRoom(roomNumber: String, floor: String, capacity: Int, rentPerBed: String, acType: String): Boolean {
        viewModelScope.launch {
            try {
                val response = api.createRoom(CreateRoomRequest(roomNumber, floor, capacity, rentPerBed, acType))
                if (response.isSuccessful) {
                    loadData()
                    toastMessage = "Room $roomNumber created successfully!"
                } else {
                    errorMessage = "Failed to create room (Room number might already exist)."
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.localizedMessage}"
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
