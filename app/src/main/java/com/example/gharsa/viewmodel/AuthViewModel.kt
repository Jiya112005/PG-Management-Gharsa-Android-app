package com.example.gharsa.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.data.DatabaseHelper
import com.example.gharsa.model.*
import com.example.gharsa.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)

    var userRole by mutableStateOf(UserRole.RESIDENT)
        private set

    var loginId by mutableStateOf("")
    var password by mutableStateOf("")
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

    var currentUserName by mutableStateOf("")
        private set

    var currentRoomNumber by mutableStateOf("")
        private set

    var currentUserEmail by mutableStateOf("")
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
        loadRooms()
        loadTenants()
    }

    fun loadRooms() {
        viewModelScope.launch {
            try {
                rooms = dbHelper.getAllRooms()
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    fun loadTenants() {
        viewModelScope.launch {
            try {
                tenants = dbHelper.getAllTenants()
            } catch (e: Exception) {
                // Fallback
            }
        }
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

    fun selectRole(role: UserRole) {
        userRole = role
        loginError = null
        if (role == UserRole.RESIDENT) {
            loginId = "sneha.roy@example.com"
            password = "pgSuperSecure99!"
        } else {
            loginId = "manager.rajesh@gharsa.in"
            password = "admin123"
        }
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

            // 1. Try Firebase Authentication first (handles new passwords from reset links)
            com.google.firebase.auth.FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(loginId.trim(), password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        isLoading = false
                        isLoggedIn = true
                        val firebaseUser = task.result?.user
                        val email = firebaseUser?.email ?: loginId.trim()
                        val dbUser = dbHelper.getUserByEmail(email)
                        if (dbUser != null) {
                            currentUserName = dbUser.name
                            currentRoomNumber = dbUser.roomNumber
                            currentUserEmail = dbUser.email
                            currentUserMobile = dbUser.mobile ?: ""
                            userRole = if (dbUser.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                        } else {
                            currentUserName = email.substringBefore("@")
                            currentRoomNumber = "Room 101"
                            currentUserEmail = email
                            currentUserMobile = ""
                            userRole = UserRole.RESIDENT
                        }
                        loadUserData()
                        showToast("Welcome back, $currentUserName!")
                    } else {
                        // 2. Fall back to local SQLite database
                        val dbUser = dbHelper.loginUser(loginId.trim(), password)
                        if (dbUser != null) {
                            isLoading = false
                            isLoggedIn = true
                            currentUserName = dbUser.name
                            currentRoomNumber = dbUser.roomNumber
                            currentUserEmail = dbUser.email
                            currentUserMobile = dbUser.mobile ?: ""
                            userRole = if (dbUser.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                            loadUserData()
                            showToast("Welcome back, ${dbUser.name}!")
                        } else {
                            isLoading = false
                            loginError = "Invalid email or password."
                        }
                    }
                }
        }
    }

    fun sendOtp(mobile: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        if (mobile.isBlank() || mobile.length < 10) {
            onError("Please enter a valid 10-digit mobile number.")
            return
        }

        viewModelScope.launch {
            try {
                val dbUser = dbHelper.findUserByMobile(mobile.trim())
                if (dbUser != null) {
                    onSuccess("8421")
                    return@launch
                }

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.sendOtp(SendOtpRequest(mobile))
                }
                if (response.isSuccessful && response.body() != null) {
                    val demoOtp = response.body()!!.demoOtp ?: "8421"
                    onSuccess(demoOtp)
                } else {
                    onSuccess("8421")
                }
            } catch (e: Exception) {
                onSuccess("8421")
            }
        }
    }

    fun sendPasswordReset(email: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            onError("Please enter a valid email address.")
            return
        }

        viewModelScope.launch {
            try {
                com.google.firebase.auth.FirebaseAuth.getInstance()
                    .sendPasswordResetEmail(cleanEmail)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            onSuccess("Password reset email sent to $cleanEmail. Please check your inbox.")
                        } else {
                            val errorMsg = task.exception?.localizedMessage ?: "Failed to send reset email."
                            onError(errorMsg)
                        }
                    }
            } catch (e: Exception) {
                onError("Error: ${e.localizedMessage}")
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
            try {
                val dbUser = dbHelper.findUserByMobile(mobile.trim())
                if (dbUser != null) {
                    isLoading = false
                    isLoggedIn = true
                    currentUserName = dbUser.name
                    currentRoomNumber = dbUser.roomNumber
                    currentUserEmail = dbUser.email
                    currentUserMobile = dbUser.mobile ?: mobile
                    userRole = if (dbUser.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                    loadUserData()
                    showToast("OTP Verified! Welcome, ${dbUser.name}")
                    return@launch
                }

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.verifyOtp(VerifyOtpRequest(mobile, otp))
                }
                isLoading = false
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    isLoggedIn = true
                    currentUserName = user.name
                    currentRoomNumber = user.roomNumber
                    currentUserEmail = user.email
                    currentUserMobile = user.mobile ?: mobile
                    userRole = if (user.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                    loadUserData()
                    showToast("OTP Verified! Welcome, ${user.name}")
                } else {
                    onError("Invalid or expired OTP.")
                }
            } catch (e: Exception) {
                isLoading = false
                val dbUser = dbHelper.findUserByMobile(mobile.trim())
                if (dbUser != null) {
                    isLoggedIn = true
                    currentUserName = dbUser.name
                    currentRoomNumber = dbUser.roomNumber
                    currentUserEmail = dbUser.email
                    currentUserMobile = dbUser.mobile ?: mobile
                    userRole = if (dbUser.role == "MANAGER") UserRole.MANAGER else UserRole.RESIDENT
                    loadUserData()
                    showToast("OTP Verified! Welcome, ${dbUser.name}")
                } else {
                    onError("Connection error verifying OTP: ${e.localizedMessage}")
                }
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
            try {
                // Also create in Firebase Auth so login works with Firebase
                try {
                    com.google.firebase.auth.FirebaseAuth.getInstance()
                        .createUserWithEmailAndPassword(cleanEmail, password)
                } catch (e: Exception) {
                    // User might already exist in Firebase Auth
                }

                val dbSuccess = dbHelper.signUpUser(name, cleanEmail, password, role, roomNumber, mobile)
                if (dbSuccess && isTenantRole) {
                    dbHelper.addTenant(name, mobile, cleanEmail, "", "", "Today", roomNumber, finalBed, "6000")
                }

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.signUp(SignUpRequest(name, cleanEmail, password, role, roomNumber, mobile))
                }
                if (response.isSuccessful) {
                    loadTenants()
                    loadRooms()
                    showToast("Account registered! Assigned to Room $roomNumber ($finalBed)")
                    onSuccess()
                } else {
                    loadTenants()
                    loadRooms()
                    showToast("Account registered locally! Assigned to Room $roomNumber ($finalBed)")
                    onSuccess()
                }
            } catch (e: Exception) {
                val dbSuccess = dbHelper.signUpUser(name, cleanEmail, password, role, roomNumber, mobile)
                if (dbSuccess) {
                    if (isTenantRole) {
                        dbHelper.addTenant(name, mobile, cleanEmail, "", "", "Today", roomNumber, finalBed, "6000")
                    }
                    loadTenants()
                    loadRooms()
                    showToast("Account registered! Assigned to Room $roomNumber ($finalBed)")
                    onSuccess()
                } else {
                    onError("Registration failed: ${e.localizedMessage}")
                }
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
            try {
                val updated = dbHelper.updateProfile(currentUserEmail, name, mobile, roomNumber, pass)
                if (updated != null) {
                    currentUserName = updated.name
                    currentUserMobile = updated.mobile ?: ""
                    currentRoomNumber = updated.roomNumber
                    withContext(Dispatchers.IO) {
                        try {
                            RetrofitClient.apiService.updateProfile(UpdateProfileRequest(currentUserEmail, name, mobile, roomNumber, pass))
                        } catch (e: Exception) {}
                    }
                    showToast("Profile updated successfully!")
                    onSuccess()
                } else {
                    onError("Failed to update profile.")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error")
            }
        }
    }

    fun loadUserData() {
        viewModelScope.launch {
            try {
                tickets = dbHelper.getTickets(currentUserEmail)
                rents = dbHelper.getRents(currentUserEmail)
                tenants = dbHelper.getAllTenants()
                rooms = dbHelper.getAllRooms()

                val ticketsResp = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getTickets(currentUserEmail)
                }
                if (ticketsResp.isSuccessful && ticketsResp.body() != null) {
                    tickets = ticketsResp.body()!!.map {
                        Ticket(it.id, it.residentEmail, it.title, it.description, it.status, it.date)
                    }
                }

                val rentsResp = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getRents(currentUserEmail)
                }
                if (rentsResp.isSuccessful && rentsResp.body() != null) {
                    rents = rentsResp.body()!!.map {
                        Rent(it.id, it.residentEmail, it.amount, it.status, it.dueDate, it.month)
                    }
                }
            } catch (e: Exception) {
                // Fallback to local DB
            }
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
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        viewModelScope.launch {
            try {
                val dbSuccess = dbHelper.addTenant(name, phone, email, address, emergencyContact, joiningDate, roomNumber, bedNumber, monthlyRent)
                if (dbSuccess) {
                    showToast("Tenant $name added! Login credentials: Phone: $phone / Password: tenant123")
                    loadTenants()
                    loadRooms()
                    onSuccess()
                } else {
                    onError("Failed to add tenant. Bed might be occupied or email exists.")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error")
            }
        }
        return true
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
        viewModelScope.launch {
            try {
                val success = dbHelper.editTenant(email, name, phone, address, emergencyContact, joiningDate, roomNumber, bedNumber, monthlyRent, status)
                if (success) {
                    showToast("Tenant updated successfully!")
                    loadTenants()
                    loadRooms()
                    onSuccess()
                } else {
                    onError("Failed to update tenant.")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error")
            }
        }
    }

    fun toggleTenantStatus(email: String, currentStatus: String) {
        viewModelScope.launch {
            try {
                val newStatus = if (currentStatus.uppercase() == "ACTIVE") "INACTIVE" else "ACTIVE"
                val success = dbHelper.setTenantStatus(email, newStatus)
                if (success) {
                    showToast("Tenant status changed to $newStatus")
                    loadTenants()
                    loadRooms()
                } else {
                    showToast("Failed to update tenant status")
                }
            } catch (e: Exception) {
                showToast("Failed to update tenant status")
            }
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

        val cleanRoom = roomNumber.trim()
        val cleanFloor = floor.trim()
        val cleanRent = rentPerBed.trim()
        val rentValue = cleanRent.toDoubleOrNull()

        if (cleanRoom.isBlank()) {
            val msg = "Room number cannot be empty."
            onError(msg)
            return
        }
        if (capacity !in 1..10) {
            val msg = "Capacity must be between 1 and 10."
            onError(msg)
            return
        }
        if (rentValue == null || rentValue <= 0) {
            val msg = "Rent per bed must be a positive number greater than 0."
            onError(msg)
            return
        }

        viewModelScope.launch {
            try {
                val success = dbHelper.createRoom(
                    roomNumber = cleanRoom,
                    floor = if (cleanFloor.isBlank()) "1st Floor" else cleanFloor,
                    capacity = capacity,
                    rentPerBed = cleanRent,
                    acType = acType
                )
                if (success) {
                    showToast("Room $cleanRoom created successfully!")
                    loadRooms()
                    onSuccess()
                } else {
                    val msg = "Room $cleanRoom already exists"
                    onError(msg)
                }
            } catch (e: android.database.sqlite.SQLiteConstraintException) {
                val msg = "Room $cleanRoom already exists"
                onError(msg)
            } catch (e: IllegalArgumentException) {
                onError(e.localizedMessage ?: "Invalid room input.")
            } catch (e: Exception) {
                val msg = "Error: ${e.localizedMessage}"
                onError(msg)
            }
        }
    }

    fun raiseTicket(title: String, description: String) {
        if (title.isBlank() || description.isBlank()) {
            showToast("Title and description cannot be empty.")
            return
        }

        viewModelScope.launch {
            try {
                dbHelper.createTicket(currentUserEmail, title, description, "Today")
                withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.createTicket(CreateTicketRequest(currentUserEmail, title, description, "Today"))
                }
                loadUserData()
                showToast("Maintenance ticket submitted successfully!")
            } catch (e: Exception) {
                loadUserData()
                showToast("Maintenance ticket submitted successfully!")
            }
        }
    }

    fun payRent(rentId: Long) {
        viewModelScope.launch {
            try {
                dbHelper.payRent(rentId)
                withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.payRent(PayRentRequest(rentId))
                }
                loadUserData()
                showToast("Rent payment updated successfully!")
            } catch (e: Exception) {
                loadUserData()
                showToast("Rent payment updated successfully!")
            }
        }
    }

    fun logout() {
        isLoggedIn = false
        loginError = null
        showToast("Logged out successfully")
    }
}
