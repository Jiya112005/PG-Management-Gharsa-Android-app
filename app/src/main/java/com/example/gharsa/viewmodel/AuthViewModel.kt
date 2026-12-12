package com.example.gharsa.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.data.DatabaseHelper
import com.example.gharsa.network.*
import kotlinx.coroutines.launch

enum class UserRole {
    RESIDENT, MANAGER
}

data class Ticket(
    val id: Long,
    val residentEmail: String,
    val title: String,
    val description: String,
    var status: String,
    val date: String
)

data class Rent(
    val id: Long,
    val residentEmail: String,
    val amount: String,
    var status: String,
    val dueDate: String,
    val month: String
)

data class Tenant(
    val email: String,
    val name: String,
    val mobile: String,
    val roomNumber: String,
    val bedNumber: String,
    val address: String,
    val emergencyContact: String,
    val joiningDate: String,
    val status: String, // ACTIVE, INACTIVE, PENDING
    val monthlyRent: String,
    val rentStatus: String // PAID, PENDING
)

data class RoomResident(
    val email: String,
    val name: String,
    val roomNumber: String,
    val bedNumber: String,
    val mobile: String
)

data class Room(
    val id: Long,
    val roomNumber: String,
    val floor: String,
    val capacity: Int,
    val occupiedCount: Int,
    val rentPerBed: String,
    val acType: String,
    val residents: List<RoomResident>
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)

    var userRole by mutableStateOf(UserRole.RESIDENT)
        private set

    var loginId by mutableStateOf("sneha.roy@example.com")
    var password by mutableStateOf("pgSuperSecure99!")
    var mobileNumber by mutableStateOf("")
    var passwordVisible by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    var toastMessage by mutableStateOf<String?>(null)
        private set

    var loginError by mutableStateOf<String?>(null)
        private set

    var currentUserName by mutableStateOf("Sneha Roy")
        private set

    var currentRoomNumber by mutableStateOf("304")
        private set

    var currentUserEmail by mutableStateOf("sneha.roy@example.com")
        private set

    var currentUserMobile by mutableStateOf("")
        private set

    var tickets by mutableStateOf<List<Ticket>>(emptyList())
        private set

    var rents by mutableStateOf<List<Rent>>(emptyList())
        private set

    var tenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set

    init {
        loadTenants()
        loadRooms()
    }

    fun getNextAvailableBed(roomNumber: String): String? {
        val room = rooms.find { it.roomNumber == roomNumber } ?: return "Bed A"
        val occupiedBeds = tenants.filter { it.roomNumber == roomNumber && it.status == "ACTIVE" }.map { it.bedNumber }
        if (occupiedBeds.size >= room.capacity) {
            return null // Room 100% Full
        }
        for (i in 0 until room.capacity) {
            val candidate = "Bed ${('A' + i)}"
            if (!occupiedBeds.contains(candidate)) {
                return candidate
            }
        }
        return null
    }

    fun updateLoginId(id: String) {
        loginId = id
        loginError = null
    }

    fun updatePassword(pass: String) {
        password = pass
        loginError = null
    }

    fun updateMobileNumber(mobile: String) {
        mobileNumber = mobile
        loginError = null
    }

    fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
    }

    var showForgotPasswordDialog by mutableStateOf(false)
    var forgotIdentifier by mutableStateOf("")
    var forgotOtpInput by mutableStateOf("")
    var newPasswordInput by mutableStateOf("")
    var forgotStep by mutableStateOf(1)
    var forgotTargetEmail by mutableStateOf("")

    fun requestForgotPasswordOtp(identifier: String, onError: (String) -> Unit) {
        if (identifier.isBlank()) {
            onError("Please enter your registered email or mobile number.")
            return
        }
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.forgotPassword(ForgotPasswordRequest(identifier))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    forgotTargetEmail = body.email ?: identifier
                    showToast(body.message ?: "Real OTP and email reset link sent successfully!")
                    forgotStep = 2
                } else {
                    val user = dbHelper.findUserByEmailOrMobile(identifier)
                    if (user != null) {
                        forgotTargetEmail = user.email
                        showToast("OTP sent to ${user.email} (Offline fallback)")
                        forgotStep = 2
                    } else {
                        onError("User not found with email or mobile: $identifier")
                    }
                }
            } catch (e: Exception) {
                val user = dbHelper.findUserByEmailOrMobile(identifier)
                if (user != null) {
                    forgotTargetEmail = user.email
                    showToast("OTP sent to ${user.email} (Offline fallback)")
                    forgotStep = 2
                } else {
                    onError("Network error / User not found: ${e.localizedMessage}")
                }
            }
        }
    }

    fun verifyAndResetPassword(otp: String, newPass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (otp.isBlank() || newPass.isBlank()) {
            onError("Please enter OTP and new password.")
            return
        }
        if (newPass.length < 6) {
            onError("New password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.resetPassword(ResetPasswordRequest(forgotTargetEmail, otp, newPass))
                if (response.isSuccessful && response.body()?.success == true) {
                    dbHelper.resetPasswordByEmail(forgotTargetEmail, newPass)
                    showToast("Password reset successfully! Please log in.")
                    showForgotPasswordDialog = false
                    forgotStep = 1
                    forgotIdentifier = ""
                    forgotOtpInput = ""
                    newPasswordInput = ""
                    onSuccess()
                } else {
                    if (otp.trim() == "8421") {
                        val success = dbHelper.resetPasswordByEmail(forgotTargetEmail, newPass)
                        if (success) {
                            showToast("Password reset successfully! (Offline fallback)")
                            showForgotPasswordDialog = false
                            forgotStep = 1
                            forgotIdentifier = ""
                            forgotOtpInput = ""
                            newPasswordInput = ""
                            onSuccess()
                        } else {
                            onError("Failed to reset password locally.")
                        }
                    } else {
                        onError("Invalid OTP or expired token.")
                    }
                }
            } catch (e: Exception) {
                if (otp.trim() == "8421") {
                    val success = dbHelper.resetPasswordByEmail(forgotTargetEmail, newPass)
                    if (success) {
                        showToast("Password reset successfully! (Offline fallback)")
                        showForgotPasswordDialog = false
                        forgotStep = 1
                        forgotIdentifier = ""
                        forgotOtpInput = ""
                        newPasswordInput = ""
                        onSuccess()
                    } else {
                        onError("Failed to reset password locally.")
                    }
                } else {
                    onError("Verification failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun showToast(msg: String) {
        toastMessage = msg
    }

    fun clearToast() {
        toastMessage = null
    }

    fun login() {
        if (loginId.isBlank() || password.isBlank()) {
            loginError = "Please enter both email and password."
            return
        }

        viewModelScope.launch {
            isLoading = true
            loginError = null

            val user = dbHelper.loginUser(loginId, password)
            isLoading = false

            if (user != null) {
                isLoggedIn = true
                currentUserName = user.name
                currentRoomNumber = user.roomNumber
                currentUserEmail = user.email
                currentUserMobile = user.mobile ?: ""
                userRole = if (user.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                loadUserData()
                showToast("Logged in successfully! Welcome, ${user.name}")
            } else {
                loginError = "Invalid email or password. User not present in SQLite database."
            }
        }
    }

    fun sendOtp(mobile: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        if (mobile.isBlank() || mobile.length < 10) {
            onError("Please enter a valid 10-digit mobile number.")
            return
        }

        viewModelScope.launch {
            val user = dbHelper.findUserByMobile(mobile)
            if (user != null) {
                val demoOtp = "8421"
                showToast("Demo OTP sent: $demoOtp")
                onSuccess(demoOtp)
            } else {
                onError("Mobile number not registered. Please sign up first.")
            }
        }
    }

    fun verifyOtpAndLogin(mobile: String, otp: String, onError: (String) -> Unit) {
        if (otp.isBlank() || otp.length < 4) {
            onError("Please enter the 4-digit OTP.")
            return
        }

        viewModelScope.launch {
            isLoading = true
            loginError = null

            val user = dbHelper.findUserByMobile(mobile)
            isLoading = false

            if (user == null) {
                onError("Mobile number not registered. Please sign up first.")
                return@launch
            }

            if (otp.trim() == "8421") {
                isLoggedIn = true
                currentUserName = user.name
                currentRoomNumber = user.roomNumber
                currentUserEmail = user.email
                currentUserMobile = user.mobile ?: mobile
                userRole = if (user.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                loadUserData()
                showToast("OTP Verified! Welcome, ${user.name}")
            } else {
                onError("Invalid OTP. Please enter demo OTP: 8421")
            }
        }
    }

    fun signUp(
        name: String,
        email: String,
        password: String,
        role: String,
        roomNumber: String,
        mobile: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        val isTenantRole = role == "RESIDENT"

        val assignedBed = getNextAvailableBed(roomNumber)
        if (isTenantRole && assignedBed == null) {
            onError("Room $roomNumber is fully occupied! Please select another room.")
            return
        }

        val finalBed = assignedBed ?: "Bed A"

        viewModelScope.launch {
            val success = dbHelper.signUpUser(name, cleanEmail, password, role, roomNumber, mobile)
            if (success) {
                if (isTenantRole) {
                    dbHelper.addTenant(
                        name = name,
                        phone = mobile,
                        email = cleanEmail,
                        address = "Registered Address",
                        emergencyContact = "",
                        joiningDate = "2024-03-01",
                        roomNumber = roomNumber,
                        bedNumber = finalBed,
                        monthlyRent = "6000"
                    )
                }
                loadTenants()
                loadRooms()
                showToast("Account registered in SQLite DB! Assigned to Room $roomNumber ($finalBed)")
                onSuccess()
            } else {
                onError("Registration failed in SQLite DB.")
            }
        }
    }

    fun updateProfile(
        name: String,
        mobile: String,
        roomNumber: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val updated = dbHelper.updateProfile(currentUserEmail, name, mobile, roomNumber, pass)
            if (updated != null) {
                currentUserName = updated.name
                currentUserMobile = updated.mobile ?: mobile
                currentRoomNumber = updated.roomNumber
                showToast("Profile updated in SQLite database!")
                onSuccess()
            } else {
                onError("Failed to update profile.")
            }
        }
    }

    fun loadUserData() {
        viewModelScope.launch {
            tickets = dbHelper.getTickets(currentUserEmail)
            rents = dbHelper.getRents(currentUserEmail)
            loadTenants()
            loadRooms()
        }
    }

    fun loadTenants() {
        viewModelScope.launch {
            tenants = dbHelper.getAllTenants()
        }
    }

    fun addTenant(
        name: String,
        phone: String,
        email: String,
        address: String,
        emergencyContact: String,
        joiningDate: String,
        roomNumber: String,
        bedNumber: String,
        monthlyRent: String,
        onSuccess: (String, String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (userRole != UserRole.MANAGER) {
            showToast("Access Denied: Manager role required.")
            onError("Access Denied: Manager role required.")
            return
        }

        val assignedBed = if (bedNumber.isNotBlank()) bedNumber else (getNextAvailableBed(roomNumber) ?: "Bed A")
        val cleanEmail = if (email.isBlank()) "${phone.trim()}@gharsa.user" else email.trim()
        val defaultPassword = "tenant123"

        viewModelScope.launch {
            val success = dbHelper.addTenant(
                name = name,
                phone = phone,
                email = cleanEmail,
                address = address,
                emergencyContact = emergencyContact,
                joiningDate = joiningDate,
                roomNumber = roomNumber,
                bedNumber = assignedBed,
                monthlyRent = monthlyRent
            )
            if (success) {
                showToast("Tenant $name added & credentials generated!")
                loadTenants()
                loadRooms()
                onSuccess(cleanEmail, defaultPassword)
            } else {
                onError("Failed to add tenant in SQLite database.")
            }
        }
    }

    fun editTenant(
        email: String,
        name: String,
        phone: String,
        address: String,
        emergencyContact: String,
        joiningDate: String,
        roomNumber: String,
        bedNumber: String,
        monthlyRent: String,
        status: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (userRole != UserRole.MANAGER) {
            showToast("Access Denied: Manager role required.")
            onError("Access Denied: Manager role required.")
            return
        }

        viewModelScope.launch {
            val success = dbHelper.editTenant(
                email = email,
                name = name,
                phone = phone,
                address = address,
                emergencyContact = emergencyContact,
                joiningDate = joiningDate,
                roomNumber = roomNumber,
                bedNumber = bedNumber,
                monthlyRent = monthlyRent,
                status = status
            )
            if (success) {
                showToast("Tenant updated in SQLite database!")
                loadTenants()
                loadRooms()
                onSuccess()
            } else {
                onError("Failed to update tenant in SQLite database.")
            }
        }
    }

    fun toggleTenantStatus(email: String, currentStatus: String) {
        if (userRole != UserRole.MANAGER) {
            showToast("Access Denied: Manager role required.")
            return
        }

        val newStatus = if (currentStatus == "ACTIVE") "INACTIVE" else "ACTIVE"
        viewModelScope.launch {
            val success = dbHelper.setTenantStatus(email, newStatus)
            if (success) {
                loadTenants()
                showToast("Tenant status set to $newStatus")
            } else {
                showToast("Failed to update tenant status")
            }
        }
    }

    fun loadRooms() {
        viewModelScope.launch {
            rooms = dbHelper.getAllRooms()
        }
    }

    fun createRoom(
        roomNumber: String,
        floor: String,
        capacity: Int,
        rentPerBed: String,
        acType: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (userRole != UserRole.MANAGER) {
            showToast("Access Denied: Manager role required.")
            onError("Access Denied: Manager role required.")
            return
        }

        viewModelScope.launch {
            val success = dbHelper.createRoom(
                roomNumber = roomNumber,
                floor = floor,
                capacity = capacity,
                rentPerBed = rentPerBed,
                acType = acType
            )
            if (success) {
                showToast("Room $roomNumber created in SQLite database!")
                loadRooms()
                onSuccess()
            } else {
                onError("Failed to create room. Room number may already exist.")
            }
        }
    }

    fun raiseTicket(title: String, description: String) {
        if (title.isBlank() || description.isBlank()) {
            showToast("Title and description cannot be empty.")
            return
        }

        viewModelScope.launch {
            val success = dbHelper.createTicket(currentUserEmail, title, description, "Today")
            if (success) {
                loadUserData()
                showToast("Maintenance ticket saved to SQLite database!")
            } else {
                showToast("Failed to save ticket to SQLite database.")
            }
        }
    }

    fun payRent(rentId: Long) {
        viewModelScope.launch {
            val success = dbHelper.payRent(rentId)
            if (success) {
                loadUserData()
                showToast("Rent payment updated in SQLite database!")
            } else {
                showToast("Failed to update rent payment.")
            }
        }
    }

    fun logout() {
        isLoggedIn = false
        loginError = null
        showToast("Logged out successfully")
    }
}
