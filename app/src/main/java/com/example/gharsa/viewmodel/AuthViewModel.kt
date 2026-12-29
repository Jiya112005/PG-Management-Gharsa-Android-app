package com.example.gharsa.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.core.database.FirestoreSyncManager
import com.example.gharsa.model.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)
    private val firestoreSync = FirestoreSyncManager(application)
    private val prefs = application.getSharedPreferences("gharsa_resident_prefs", Context.MODE_PRIVATE)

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

    var showForgotPasswordDialog by mutableStateOf(false)
    var forgotStep by mutableStateOf(1)
    var forgotIdentifier by mutableStateOf("")
    var forgotOtpInput by mutableStateOf("")
    var newPasswordInput by mutableStateOf("")

    var currentUserName by mutableStateOf("")
        private set

    var currentRoomNumber by mutableStateOf("")
        private set

    var currentUserEmail by mutableStateOf("")
        private set

    var currentUserMobile by mutableStateOf("")
        private set

    var currentUserEmergencyContact by mutableStateOf("")
        private set

    var currentPropertyId by mutableStateOf("prop_default")
        private set

    var property by mutableStateOf(Property())
        private set

    var tickets by mutableStateOf<List<Ticket>>(emptyList())
        private set

    var rents by mutableStateOf<List<Rent>>(emptyList())
        private set

    var tenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set

    var notices by mutableStateOf<List<Notice>>(emptyList())
        private set

    init {
        restoreSession()
        firestoreSync.listenToProperty { property = it }
        firestoreSync.listenToRooms { rooms = it }
        firestoreSync.listenToTenants { tenants = it }
        firestoreSync.listenToNotices { notices = it }
    }

    private fun restoreSession() {
        val savedEmail = prefs.getString("logged_in_email", null) ?: return
        viewModelScope.launch {
            val dbUser = dbHelper.getUserByEmail(savedEmail)
            val dbTenant = dbHelper.getTenantByEmail(savedEmail)
            if (dbUser != null && dbUser.role == "RESIDENT" && dbUser.status != "DEACTIVATED") {
                isLoggedIn = true
                currentUserEmail = dbUser.email
                currentUserName = dbUser.name
                currentRoomNumber = dbUser.roomNumber
                currentUserMobile = dbUser.mobile ?: ""
                currentUserEmergencyContact = dbTenant?.emergencyContact ?: ""
                currentPropertyId = dbUser.propertyId
                userRole = UserRole.RESIDENT
                loadUserData()
            } else {
                prefs.edit().clear().apply()
            }
        }
    }

    fun loadRooms() {
        viewModelScope.launch {
            rooms = dbHelper.getAllRooms()
        }
    }

    fun loadTenants() {
        viewModelScope.launch {
            tenants = dbHelper.getAllTenants()
        }
    }

    fun getNextAvailableBed(roomNumber: String): String? {
        val room = rooms.find { it.roomNumber == roomNumber } ?: return "Bed A"
        val occupiedBeds = tenants.filter { it.roomNumber == roomNumber && it.status == "ACTIVE" }.map { it.bedNumber }
        if (occupiedBeds.size >= room.capacity) {
            return null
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

        val cleanEmail = loginId.trim().lowercase()
        val firestore = FirebaseFirestore.getInstance()

        viewModelScope.launch {
            isLoading = true
            loginError = null
            try {
                val userDoc = withContext(Dispatchers.IO) {
                    firestore.collection("users").document(cleanEmail).get().awaitResult()
                }
                if (userDoc.exists()) {
                    val roleStr = userDoc.getString("role") ?: "RESIDENT"
                    val statusStr = userDoc.getString("status") ?: "ACTIVE"

                    if (roleStr == "MANAGER") {
                        isLoading = false
                        loginError = "Access Denied: Manager accounts must use the GharSa Manager App."
                        return@launch
                    }

                    if (statusStr == "DEACTIVATED" || statusStr == "INACTIVE") {
                        isLoading = false
                        loginError = "Account deactivated. Please contact your property manager."
                        return@launch
                    }

                    val storedPass = userDoc.getString("password") ?: ""
                    val inputHash = hashPassword(password)
                    if (storedPass == inputHash || storedPass == password) {
                        isLoading = false
                        isLoggedIn = true
                        currentUserName = userDoc.getString("name") ?: ""
                        currentRoomNumber = userDoc.getString("roomNumber") ?: ""
                        currentUserEmail = cleanEmail
                        currentUserMobile = userDoc.getString("mobile") ?: ""
                        currentPropertyId = userDoc.getString("propertyId") ?: "prop_default"
                        userRole = UserRole.RESIDENT

                        prefs.edit()
                            .putString("logged_in_email", cleanEmail)
                            .putString("user_role", "RESIDENT")
                            .apply()

                        loadUserData()
                        showToast("Welcome back, $currentUserName!")
                        return@launch
                    }
                }
                loginWithLocalDb(cleanEmail, password)
            } catch (e: Exception) {
                loginWithLocalDb(cleanEmail, password)
            }
        }
    }

    private fun loginWithLocalDb(email: String, pass: String) {
        val dbUser = dbHelper.loginUser(email, pass)
        isLoading = false
        if (dbUser != null) {
            if (dbUser.role == "MANAGER") {
                loginError = "Access Denied: Manager accounts must use the GharSa Manager App."
                return
            }
            if (dbUser.status == "DEACTIVATED" || dbUser.status == "INACTIVE") {
                loginError = "Account deactivated. Please contact your property manager."
                return
            }

            isLoggedIn = true
            currentUserName = dbUser.name
            currentRoomNumber = dbUser.roomNumber
            currentUserEmail = dbUser.email
            currentUserMobile = dbUser.mobile ?: ""
            currentPropertyId = dbUser.propertyId
            userRole = UserRole.RESIDENT

            prefs.edit()
                .putString("logged_in_email", dbUser.email)
                .putString("user_role", "RESIDENT")
                .apply()

            loadUserData()
            showToast("Welcome back, ${dbUser.name}!")
        } else {
            loginError = "Invalid email or password."
        }
    }

    var verificationId by mutableStateOf<String?>(null)
    var resendToken by mutableStateOf<com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken?>(null)

    fun sendPhoneAuthOtp(
        mobile: String,
        activity: android.app.Activity,
        onCodeSent: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanMobile = mobile.trim().replace(" ", "").replace("-", "")
        if (cleanMobile.length < 10) {
            onError("Please enter a valid 10-digit mobile number.")
            return
        }

        val fullPhoneNumber = if (cleanMobile.startsWith("+")) cleanMobile else "+91$cleanMobile"
        isLoading = true
        loginError = null

        val callbacks = object : com.google.firebase.auth.PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                isLoading = false
                signInWithPhoneAuthCredential(credential, fullPhoneNumber, onError)
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                isLoading = false
                Log.e("PhoneAuth", "Verification failed: ${e.localizedMessage}", e)
                onError("Phone verification failed: ${e.localizedMessage}")
            }

            override fun onCodeSent(
                verId: String,
                token: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
            ) {
                isLoading = false
                verificationId = verId
                resendToken = token
                showToast("OTP sent to $fullPhoneNumber via SMS")
                onCodeSent()
            }
        }

        val options = com.google.firebase.auth.PhoneAuthOptions.newBuilder(com.google.firebase.auth.FirebaseAuth.getInstance())
            .setPhoneNumber(fullPhoneNumber)
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .apply {
                if (resendToken != null) {
                    setForceResendingToken(resendToken!!)
                }
            }
            .build()

        com.google.firebase.auth.PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyPhoneAuthOtp(
        mobile: String,
        otpCode: String,
        activity: android.app.Activity,
        onError: (String) -> Unit
    ) {
        val cleanMobile = mobile.trim()
        val fullPhoneNumber = if (cleanMobile.startsWith("+")) cleanMobile else "+91$cleanMobile"

        if (verificationId == null) {
            onError("Verification ID missing. Please resend OTP.")
            return
        }
        if (otpCode.length < 6) {
            onError("Please enter the complete 6-digit OTP code.")
            return
        }

        isLoading = true
        loginError = null

        try {
            val credential = com.google.firebase.auth.PhoneAuthProvider.getCredential(verificationId!!, otpCode.trim())
            signInWithPhoneAuthCredential(credential, fullPhoneNumber, onError)
        } catch (e: Exception) {
            isLoading = false
            onError("Invalid OTP code: ${e.localizedMessage}")
        }
    }

    private fun signInWithPhoneAuthCredential(
        credential: com.google.firebase.auth.PhoneAuthCredential,
        phoneNumber: String,
        onError: (String) -> Unit
    ) {
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    val uid = firebaseUser?.uid ?: ""
                    lookupAndAuthenticatePhoneUser(phoneNumber, uid, onError)
                } else {
                    isLoading = false
                    val msg = task.exception?.localizedMessage ?: "OTP verification failed."
                    onError("Authentication failed: $msg")
                }
            }
    }

    private fun lookupAndAuthenticatePhoneUser(
        phoneNumber: String,
        uid: String,
        onError: (String) -> Unit
    ) {
        val cleanPhone = phoneNumber.replace("+91", "").trim()
        val firestore = FirebaseFirestore.getInstance()

        viewModelScope.launch {
            try {
                val query = withContext(Dispatchers.IO) {
                    firestore.collection("users")
                        .whereEqualTo("mobile", cleanPhone)
                        .get()
                        .awaitResult()
                }

                var matchedEmail = ""
                var matchedName = ""
                var matchedRoom = ""
                var matchedRole = "RESIDENT"
                var matchedStatus = "ACTIVE"
                var matchedPropertyId = "prop_default"

                if (!query.isEmpty) {
                    val userDoc = query.documents[0]
                    matchedEmail = userDoc.getString("email") ?: ""
                    matchedName = userDoc.getString("name") ?: ""
                    matchedRoom = userDoc.getString("roomNumber") ?: ""
                    matchedRole = userDoc.getString("role") ?: "RESIDENT"
                    matchedStatus = userDoc.getString("status") ?: "ACTIVE"
                    matchedPropertyId = userDoc.getString("propertyId") ?: "prop_default"
                } else {
                    val localUser = dbHelper.findUserByMobile(cleanPhone)
                    if (localUser != null) {
                        matchedEmail = localUser.email
                        matchedName = localUser.name
                        matchedRoom = localUser.roomNumber
                        matchedRole = localUser.role
                        matchedStatus = localUser.status
                        matchedPropertyId = localUser.propertyId
                    } else {
                        val tenantQuery = withContext(Dispatchers.IO) {
                            firestore.collection("tenants")
                                .whereEqualTo("mobile", cleanPhone)
                                .get()
                                .awaitResult()
                        }
                        if (!tenantQuery.isEmpty) {
                            val tenantDoc = tenantQuery.documents[0]
                            matchedEmail = tenantDoc.getString("email") ?: "${cleanPhone}@gharsa.user"
                            matchedName = tenantDoc.getString("name") ?: "Resident $cleanPhone"
                            matchedRoom = tenantDoc.getString("roomNumber") ?: ""
                            matchedRole = "RESIDENT"
                            matchedStatus = tenantDoc.getString("status") ?: "ACTIVE"
                            matchedPropertyId = tenantDoc.getString("propertyId") ?: "prop_default"

                            val userData = mapOf(
                                "email" to matchedEmail,
                                "name" to matchedName,
                                "mobile" to cleanPhone,
                                "role" to "RESIDENT",
                                "roomNumber" to matchedRoom,
                                "status" to "ACTIVE",
                                "propertyId" to matchedPropertyId,
                                "uid" to uid
                            )
                            firestore.collection("users").document(matchedEmail).set(userData)
                        } else {
                            isLoading = false
                            onError("No registered resident found for $cleanPhone. Please ask your PG manager to onboard you first.")
                            return@launch
                        }
                    }
                }

                if (matchedRole == "MANAGER") {
                    isLoading = false
                    onError("Access Denied: Manager accounts must use the GharSa Manager App.")
                    return@launch
                }

                if (matchedStatus == "DEACTIVATED" || matchedStatus == "INACTIVE") {
                    isLoading = false
                    onError("Account deactivated. Please contact your property manager.")
                    return@launch
                }

                isLoading = false
                isLoggedIn = true
                currentUserEmail = matchedEmail
                currentUserName = matchedName
                currentRoomNumber = matchedRoom
                currentUserMobile = cleanPhone
                currentPropertyId = matchedPropertyId
                userRole = UserRole.RESIDENT

                com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    firestoreSync.updateFcmToken(matchedEmail, token, "RESIDENT")
                    dbHelper.updateFcmToken(matchedEmail, token)
                }

                prefs.edit()
                    .putString("logged_in_email", matchedEmail)
                    .putString("user_role", "RESIDENT")
                    .apply()

                loadUserData()
                showToast("Welcome back, $currentUserName!")
            } catch (e: Exception) {
                isLoading = false
                onError("Login failed: ${e.localizedMessage}")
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
        val firestore = FirebaseFirestore.getInstance()

        viewModelScope.launch {
            try {
                val tenantDoc = withContext(Dispatchers.IO) {
                    firestore.collection("tenants").document(cleanEmail).get().awaitResult()
                }
                if (!tenantDoc.exists()) {
                    val localTenant = dbHelper.getAllTenants().find { it.email.equals(cleanEmail, ignoreCase = true) }
                    if (localTenant == null) {
                        onError("No tenant record found for $cleanEmail. Please ask your PG manager to onboard you first.")
                        return@launch
                    }
                }

                val userData = mapOf(
                    "email" to cleanEmail,
                    "password" to hashPassword(password),
                    "name" to name,
                    "role" to "RESIDENT",
                    "roomNumber" to roomNumber,
                    "mobile" to mobile,
                    "status" to "ACTIVE",
                    "propertyId" to "prop_default"
                )
                withContext(Dispatchers.IO) {
                    firestore.collection("users").document(cleanEmail).set(userData).awaitResult()
                }
                dbHelper.signUpUser(name, cleanEmail, password, "RESIDENT", roomNumber, mobile)
                showToast("Account registered successfully! Please sign in.")
                onSuccess()
            } catch (e: Exception) {
                onError("Registration failed: ${e.localizedMessage}")
            }
        }
    }

    fun requestForgotPasswordOtp(identifier: String, onError: (String) -> Unit) {
        if (identifier.isBlank()) {
            onError("Please enter email or mobile number.")
            return
        }
        viewModelScope.launch {
            forgotStep = 2
            showToast("Password reset OTP sent to $identifier (Demo OTP: 8421)")
        }
    }

    fun verifyAndResetPassword(otp: String, newPass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (otp.isBlank() || otp.length < 4) {
            onError("Please enter valid 4-digit OTP.")
            return
        }
        if (newPass.isBlank() || newPass.length < 6) {
            onError("Password must be at least 6 characters.")
            return
        }
        val cleanEmail = forgotIdentifier.trim().lowercase()
        viewModelScope.launch {
            try {
                val firestore = FirebaseFirestore.getInstance()
                val userDoc = withContext(Dispatchers.IO) {
                    firestore.collection("users").document(cleanEmail).get().awaitResult()
                }
                if (userDoc.exists()) {
                    userDoc.reference.update("password", hashPassword(newPass)).awaitResult()
                }
                dbHelper.resetPasswordByEmail(cleanEmail, newPass)
                showForgotPasswordDialog = false
                forgotStep = 1
                forgotIdentifier = ""
                forgotOtpInput = ""
                newPasswordInput = ""
                onSuccess()
            } catch (e: Exception) {
                dbHelper.resetPasswordByEmail(cleanEmail, newPass)
                showForgotPasswordDialog = false
                forgotStep = 1
                forgotIdentifier = ""
                forgotOtpInput = ""
                newPasswordInput = ""
                onSuccess()
            }
        }
    }

    fun updateProfile(
        name: String,
        mobile: String,
        emergencyContact: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanMobile = mobile.trim()
        val cleanEmergency = emergencyContact.trim()

        if (cleanName.isBlank()) {
            onError("Full Name cannot be empty.")
            return
        }
        if (cleanMobile.length < 10) {
            onError("Please enter a valid 10-digit mobile number.")
            return
        }

        viewModelScope.launch {
            try {
                val updated = dbHelper.updateProfile(currentUserEmail, cleanName, cleanMobile, cleanEmergency, pass)
                if (updated != null) {
                    currentUserName = updated.name
                    currentUserMobile = updated.mobile ?: cleanMobile
                    currentUserEmergencyContact = cleanEmergency

                    val firestore = FirebaseFirestore.getInstance()
                    val userUpdates = mutableMapOf<String, Any>(
                        "name" to cleanName,
                        "mobile" to cleanMobile,
                        "emergencyContact" to cleanEmergency
                    )
                    if (pass.isNotBlank()) {
                        userUpdates["password"] = hashPassword(pass)
                    }

                    withContext(Dispatchers.IO) {
                        firestore.collection("users").document(currentUserEmail)
                            .set(userUpdates, com.google.firebase.firestore.SetOptions.merge())
                            .awaitResult()

                        val tenantUpdates = mapOf<String, Any>(
                            "name" to cleanName,
                            "mobile" to cleanMobile,
                            "emergencyContact" to cleanEmergency
                        )
                        firestore.collection("tenants").document(currentUserEmail)
                            .set(tenantUpdates, com.google.firebase.firestore.SetOptions.merge())
                            .awaitResult()
                    }

                    if (pass.isNotBlank()) {
                        try {
                            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.updatePassword(pass)
                        } catch (e: Exception) {
                            Log.d("AuthViewModel", "Auth password update skipped or required recent login: ${e.message}")
                        }
                    }

                    showToast("Profile updated successfully!")
                    onSuccess()
                } else {
                    onError("Failed to update profile.")
                }
            } catch (e: Exception) {
                showToast("Profile updated locally!")
                onSuccess()
            }
        }
    }

    fun loadUserData() {
        if (currentUserEmail.isBlank()) return
        firestoreSync.listenToTickets(currentUserEmail) { tickets = it }
        firestoreSync.listenToRents(currentUserEmail) { rents = it }
        firestoreSync.listenToUserNotifications(currentUserEmail) { item ->
            showToast("🔔 ${item.title}: ${item.body}")
            com.example.gharsa.notifications.GharSaFirebaseMessagingService.sendLocalNotification(
                context = getApplication(),
                title = item.title,
                body = item.body,
                type = item.type,
                targetId = item.targetId ?: ""
            )
        }
    }

    fun raiseTicket(title: String, description: String) {
        if (title.isBlank() || description.isBlank()) {
            showToast("Title and description cannot be empty.")
            return
        }
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val ticket = Ticket(
            ticketId = "TKT_${System.currentTimeMillis()}",
            propertyId = currentPropertyId,
            residentEmail = currentUserEmail,
            residentName = currentUserName,
            roomNumber = currentRoomNumber,
            title = title.trim(),
            description = description.trim(),
            status = "OPEN",
            date = dateStr
        )
        firestoreSync.saveTicket(ticket) { success, _ ->
            dbHelper.createTicket(ticket)
            firestoreSync.sendNotificationPayload(
                targetUserId = property.managerEmail.ifBlank { "manager.rajesh@gharsa.in" },
                title = "New Maintenance Ticket",
                body = "$currentUserName (Room $currentRoomNumber) raised ticket: ${ticket.title}",
                type = "TICKET",
                targetId = ticket.ticketId
            )
            showToast("Maintenance ticket submitted successfully!")
            loadUserData()
        }
    }

    fun editTicket(ticketId: String, newTitle: String, newDescription: String, newCategory: String) {
        val ticket = tickets.find { it.ticketId == ticketId || it.id.toString() == ticketId } ?: return
        if (ticket.status != "OPEN") {
            showToast("Cannot edit ticket: Manager has already started processing this issue.")
            return
        }
        val updatedTicket = ticket.copy(
            title = newTitle.trim(),
            description = newDescription.trim(),
            category = newCategory
        )
        viewModelScope.launch {
            firestoreSync.saveTicket(updatedTicket) { _, _ -> }
            dbHelper.updateTicket(updatedTicket)
            firestoreSync.sendNotificationPayload(
                targetUserId = property.managerEmail.ifBlank { "manager.rajesh@gharsa.in" },
                title = "Ticket Details Updated",
                body = "$currentUserName updated details for ticket '${updatedTicket.title}'.",
                type = "TICKET",
                targetId = ticketId
            )
            showToast("Ticket updated successfully!")
            loadUserData()
        }
    }

    fun cancelTicket(ticketId: String) {
        val ticket = tickets.find { it.ticketId == ticketId || it.id.toString() == ticketId } ?: return
        if (ticket.status != "OPEN") {
            showToast("Cannot cancel ticket: Issue is already ${ticket.status}.")
            return
        }
        val cancelledTicket = ticket.copy(status = "CANCELLED")
        viewModelScope.launch {
            firestoreSync.saveTicket(cancelledTicket) { _, _ -> }
            dbHelper.updateTicket(cancelledTicket)
            firestoreSync.sendNotificationPayload(
                targetUserId = property.managerEmail.ifBlank { "manager.rajesh@gharsa.in" },
                title = "Ticket Cancelled",
                body = "$currentUserName cancelled maintenance ticket '${cancelledTicket.title}'.",
                type = "TICKET",
                targetId = ticketId
            )
            showToast("Ticket cancelled.")
            loadUserData()
        }
    }

    fun initiateUpiPayment(rent: Rent, context: android.content.Context, onTxnGenerated: (Payment) -> Unit) {
        val amountVal = rent.amount.toDoubleOrNull() ?: 0.0
        if (amountVal <= 0) {
            showToast("Invalid rent amount.")
            return
        }

        val txnRef = "TXN_GHARSA_${System.currentTimeMillis()}"
        val upiVpa = rent.upiId.ifBlank { property.upiId.ifBlank { "gharsa.pg@upi" } }
        val payee = rent.payeeName.ifBlank { property.payeeName.ifBlank { "GreenLeaf PG Operations" } }
        val note = "GharSa Rent - ${rent.month}"

        val upiUri = android.net.Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiVpa)
            .appendQueryParameter("pn", payee)
            .appendQueryParameter("am", rent.amount)
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", note)
            .appendQueryParameter("tr", txnRef)
            .appendQueryParameter("mc", "0000")
            .build()

        val payment = Payment(
            paymentId = "PAY_${System.currentTimeMillis()}",
            rentId = rent.id,
            invoiceId = rent.invoiceId,
            residentEmail = currentUserEmail,
            residentName = currentUserName,
            propertyId = currentPropertyId,
            amount = rent.amount,
            transactionRef = txnRef,
            upiId = upiVpa,
            paymentMethod = "UPI_INTENT",
            status = "SUBMITTED_FOR_VERIFICATION",
            submissionDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        )

        viewModelScope.launch {
            firestoreSync.savePayment(payment) { _, _ -> }
            dbHelper.recordPayment(payment)
            firestoreSync.sendNotificationPayload(
                targetUserId = property.managerEmail.ifBlank { "manager.rajesh@gharsa.in" },
                title = "Payment Attempt Submitted",
                body = "$currentUserName submitted rent payment of ₹${payment.amount}",
                type = "PAYMENT",
                targetId = payment.paymentId
            )
            loadUserData()
            onTxnGenerated(payment)

            try {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, upiUri)
                val chooser = android.content.Intent.createChooser(intent, "Pay Rent via UPI App")
                context.startActivity(chooser)
            } catch (e: Exception) {
                showToast("No compatible UPI app found. Payment submitted for manual verification.")
            }
        }
    }

    fun submitPaymentProof(paymentId: String, proofUrl: String, proofType: String) {
        viewModelScope.launch {
            val payment = Payment(
                paymentId = paymentId,
                rentId = System.currentTimeMillis(),
                invoiceId = "INV_${currentUserEmail}_${System.currentTimeMillis()}",
                residentEmail = currentUserEmail,
                residentName = currentUserName,
                propertyId = currentPropertyId,
                amount = "6000",
                transactionRef = "TXN_ATTACHED_${System.currentTimeMillis()}",
                upiId = property.upiId,
                paymentMethod = "RECEIPT_UPLOAD",
                status = "SUBMITTED_FOR_VERIFICATION",
                proofUrl = proofUrl,
                proofType = proofType,
                submissionDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            )
            firestoreSync.savePayment(payment) { _, _ -> }
            dbHelper.recordPayment(payment)
            firestoreSync.sendNotificationPayload(
                targetUserId = property.managerEmail.ifBlank { "manager.rajesh@gharsa.in" },
                title = "Payment Proof Attached",
                body = "$currentUserName attached payment receipt proof.",
                type = "PAYMENT",
                targetId = payment.paymentId
            )
            showToast("Payment receipt proof uploaded successfully!")
            loadUserData()
        }
    }

    fun createNotice(title: String, message: String, priority: String, onSuccess: () -> Unit = {}) {
        if (title.isBlank() || message.isBlank()) {
            showToast("Please enter notice title and message.")
            return
        }
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val notice = Notice(
            noticeId = "NOT_${System.currentTimeMillis()}",
            propertyId = currentPropertyId,
            title = title.trim(),
            message = message.trim(),
            priority = priority,
            createdBy = currentUserName.ifBlank { "Manager" },
            date = dateStr
        )
        firestoreSync.saveNotice(notice) { success, _ ->
            dbHelper.saveNotice(notice)
            showToast("Notice posted successfully!")
            onSuccess()
        }
    }

    fun createRoom(
        roomNumber: String,
        floor: String,
        capacity: Int,
        rentPerBed: String,
        acType: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val room = Room(
            propertyId = currentPropertyId,
            roomNumber = roomNumber.trim(),
            floor = floor.trim(),
            capacity = capacity,
            occupiedCount = 0,
            rentPerBed = rentPerBed.trim(),
            acType = acType
        )
        firestoreSync.saveRoom(room) { success, _ ->
            dbHelper.addRoom(roomNumber.trim(), floor.trim(), capacity, rentPerBed.trim(), acType, currentPropertyId)
            loadRooms()
            showToast("Room created successfully!")
            onSuccess()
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
        onSuccess: (String, String) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {}
    ): Boolean {
        val tenant = Tenant(
            email = email.trim().lowercase(),
            name = name,
            mobile = phone,
            propertyId = currentPropertyId,
            roomNumber = roomNumber,
            bedNumber = bedNumber,
            address = address,
            emergencyContact = emergencyContact,
            joiningDate = joiningDate,
            status = "ACTIVE",
            monthlyRent = monthlyRent,
            rentStatus = "PENDING"
        )
        firestoreSync.saveTenant(tenant) { success, _ ->
            dbHelper.saveTenant(tenant)
            loadTenants()
            showToast("Tenant $name added successfully!")
            onSuccess(email.trim().lowercase(), "tenant123")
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
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val tenant = Tenant(
            email = email.trim().lowercase(),
            name = name,
            mobile = phone,
            propertyId = currentPropertyId,
            roomNumber = roomNumber,
            bedNumber = bedNumber,
            address = address,
            emergencyContact = emergencyContact,
            joiningDate = joiningDate,
            status = status,
            monthlyRent = monthlyRent,
            rentStatus = "PENDING"
        )
        firestoreSync.saveTenant(tenant) { success, _ ->
            dbHelper.saveTenant(tenant)
            loadTenants()
            showToast("Tenant details updated!")
            onSuccess()
        }
    }

    fun toggleTenantStatus(email: String, currentStatus: String) {
        val newStatus = if (currentStatus.uppercase() == "ACTIVE") "INACTIVE" else "ACTIVE"
        firestoreSync.setTenantStatus(email, newStatus) {
            loadTenants()
            showToast("Tenant status updated to $newStatus")
        }
    }

    fun payRent(rentId: Long) {
        firestoreSync.payRent(rentId) { success ->
            if (success) {
                showToast("Rent payment updated successfully!")
                loadUserData()
            } else {
                showToast("Failed to update rent.")
            }
        }
    }

    fun logout() {
        isLoggedIn = false
        currentUserEmail = ""
        currentUserName = ""
        currentRoomNumber = ""
        currentUserMobile = ""
        loginError = null
        prefs.edit().clear().apply()
        showToast("Logged out successfully")
    }

    private fun hashPassword(password: String): String {
        val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        continuation.resume(result)
    }
    addOnFailureListener { exception ->
        continuation.resumeWithException(exception)
    }
}
