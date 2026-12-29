package com.example.gharsa.manager

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.core.database.FirestoreSyncManager
import com.example.gharsa.model.*
import com.example.gharsa.model.UserResponse as ModelUserResponse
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

class ManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val firestore = FirebaseFirestore.getInstance()
    private val dbHelper = DatabaseHelper(application)
    private val firestoreSync = FirestoreSyncManager(application)
    private val prefs = application.getSharedPreferences("gharsa_manager_prefs", Context.MODE_PRIVATE)

    var currentUser by mutableStateOf<ModelUserResponse?>(null)
        private set

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    var isSignUpMode by mutableStateOf(false)
    var signUpName by mutableStateOf("")
    var signUpEmail by mutableStateOf("")
    var signUpMobile by mutableStateOf("")
    var signUpPassword by mutableStateOf("")

    var property by mutableStateOf(Property())
        private set

    var tenants by mutableStateOf<List<Tenant>>(emptyList())
        private set

    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set

    var notices by mutableStateOf<List<Notice>>(emptyList())
        private set

    var tickets by mutableStateOf<List<Ticket>>(emptyList())
        private set

    var rents by mutableStateOf<List<Rent>>(emptyList())
        private set

    var payments by mutableStateOf<List<Payment>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
    var toastMessage by mutableStateOf<String?>(null)

    init {
        restoreSession()
        firestoreSync.listenToProperty { if (it.name.isNotBlank()) property = it }
        firestoreSync.listenToAllTickets { cloud ->
            if (cloud.isNotEmpty()) tickets = cloud else tickets = dbHelper.getTickets(null)
        }
        firestoreSync.listenToTenants { cloudTenants ->
            if (cloudTenants.isNotEmpty()) {
                tenants = cloudTenants
                cloudTenants.forEach { dbHelper.saveTenant(it) }
            } else {
                tenants = dbHelper.getAllTenants()
            }
            rooms = dbHelper.getAllRooms()
        }
        firestoreSync.listenToRooms { cloudRooms ->
            if (cloudRooms.isNotEmpty()) {
                rooms = cloudRooms
                cloudRooms.forEach { dbHelper.saveRoom(it) }
            } else {
                rooms = dbHelper.getAllRooms()
            }
        }
        firestoreSync.listenToNotices { cloud ->
            if (cloud.isNotEmpty()) notices = cloud else notices = dbHelper.getAllNotices()
        }
        firestoreSync.listenToAllRents { cloud ->
            if (cloud.isNotEmpty()) rents = cloud else rents = dbHelper.getRents(null)
        }
        firestoreSync.listenToPayments { cloud ->
            if (cloud.isNotEmpty()) payments = cloud else payments = dbHelper.getAllPayments()
        }
    }

    private fun restoreSession() {
        val savedEmail = prefs.getString("logged_in_email", null) ?: return
        viewModelScope.launch {
            val dbUser = dbHelper.getUserByEmail(savedEmail)
            if (dbUser != null && dbUser.role == "MANAGER" && dbUser.status != "DEACTIVATED") {
                currentUser = dbUser
                loadData()
            } else {
                prefs.edit().clear().apply()
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            property = dbHelper.getProperty()
            tenants = dbHelper.getAllTenants()
            rooms = dbHelper.getAllRooms()
            tickets = dbHelper.getTickets(null)
            rents = dbHelper.getRents(null)
            notices = dbHelper.getAllNotices()
            payments = dbHelper.getAllPayments()

            if (currentUser != null) {
                firestoreSync.listenToUserNotifications(currentUser!!.email) { item ->
                    toastMessage = "🔔 ${item.title}: ${item.body}"
                    com.example.gharsa.manager.notifications.GharSaFirebaseMessagingService.sendLocalNotification(
                        context = getApplication(),
                        title = item.title,
                        body = item.body,
                        type = item.type,
                        targetId = item.targetId ?: ""
                    )
                }
            }
        }
    }

    fun login(email: String, pass: String) {
        val cleanEmail = email.trim().lowercase()
        viewModelScope.launch {
            try {
                val userDoc = withContext(Dispatchers.IO) {
                    firestore.collection("users").document(cleanEmail).get().awaitResult()
                }
                if (userDoc.exists()) {
                    val role = userDoc.getString("role") ?: "MANAGER"
                    val status = userDoc.getString("status") ?: "ACTIVE"

                    if (role == "RESIDENT") {
                        errorMessage = "Access Denied: Resident accounts must use the GharSa Resident App."
                        return@launch
                    }

                    if (status == "DEACTIVATED" || status == "INACTIVE") {
                        errorMessage = "Account deactivated. Please contact administrator."
                        return@launch
                    }

                    val storedPass = userDoc.getString("password") ?: ""
                    val inputHash = hashPassword(pass)
                    if (storedPass == inputHash || storedPass == pass) {
                        currentUser = ModelUserResponse(
                            email = cleanEmail,
                            name = userDoc.getString("name") ?: "",
                            role = role,
                            propertyId = userDoc.getString("propertyId") ?: "prop_default",
                            roomNumber = userDoc.getString("roomNumber") ?: "Office",
                            mobile = userDoc.getString("mobile") ?: ""
                        )
                        errorMessage = null

                        prefs.edit().putString("logged_in_email", cleanEmail).apply()
                        loadData()
                        toastMessage = "Welcome, ${currentUser?.name}!"
                        return@launch
                    }
                }

                // Fallback to local DB
                val dbUser = dbHelper.loginUser(cleanEmail, pass)
                if (dbUser != null) {
                    if (dbUser.role == "RESIDENT") {
                        errorMessage = "Access Denied: Resident accounts must use the GharSa Resident App."
                        return@launch
                    }
                    if (dbUser.status == "DEACTIVATED") {
                        errorMessage = "Account deactivated."
                        return@launch
                    }
                    currentUser = dbUser
                    errorMessage = null
                    prefs.edit().putString("logged_in_email", cleanEmail).apply()
                    loadData()
                    toastMessage = "Welcome back, ${currentUser?.name}!"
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
        val cleanEmail = signUpEmail.trim().lowercase()
        viewModelScope.launch {
            try {
                val userData = mapOf(
                    "email" to cleanEmail,
                    "password" to hashPassword(signUpPassword),
                    "name" to signUpName,
                    "role" to "MANAGER",
                    "propertyId" to "prop_default",
                    "roomNumber" to "Office",
                    "mobile" to signUpMobile.trim(),
                    "status" to "ACTIVE"
                )
                withContext(Dispatchers.IO) {
                    firestore.collection("users").document(cleanEmail).set(userData).awaitResult()
                }
                dbHelper.signUpUser(signUpName, cleanEmail, signUpPassword, "MANAGER", "Office", signUpMobile.trim())
                toastMessage = "Manager account created successfully! Please log in."
                isSignUpMode = false
                emailInput = cleanEmail
                passwordInput = signUpPassword
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun updateTicketStatus(ticketId: String, newStatus: String, remarks: String? = null) {
        val targetTicket = tickets.find { it.ticketId.equals(ticketId, ignoreCase = true) || it.id.toString() == ticketId }
        val targetEmail = targetTicket?.residentEmail ?: ""
        val targetTitle = targetTicket?.title ?: "Maintenance Issue"

        // 1. Instantly update in-memory list so screen never flashes empty
        tickets = tickets.map { t ->
            if (t.ticketId.equals(ticketId, ignoreCase = true) || t.id.toString() == ticketId) {
                t.copy(status = newStatus)
            } else {
                t
            }
        }

        // 2. Instantly update local SQLite database
        dbHelper.updateTicketStatus(ticketId, newStatus)
        if (targetTicket != null) {
            dbHelper.updateTicket(targetTicket.copy(status = newStatus))
        }

        // 3. Instantly send notification payload to Resident
        if (targetEmail.isNotBlank()) {
            firestoreSync.sendNotificationPayload(
                targetUserId = targetEmail.trim().lowercase(),
                title = "Ticket $newStatus",
                body = "Your ticket '$targetTitle' status was updated to $newStatus.",
                type = "TICKET",
                targetId = ticketId
            )
        }

        toastMessage = "Ticket marked as $newStatus"

        // 4. Update Cloud Firestore
        viewModelScope.launch {
            try {
                firestoreSync.updateTicketStatus(ticketId, newStatus) { success ->
                    loadData()
                }
            } catch (e: Exception) {
                // Local DB and resident notification already dispatched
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
        val cleanEmail = email.trim().lowercase()

        errorMessage = null
        viewModelScope.launch {
            try {
                val tenant = Tenant(
                    email = cleanEmail,
                    name = name,
                    mobile = phone,
                    propertyId = property.id,
                    roomNumber = trimmedRoom,
                    bedNumber = trimmedBed,
                    address = address,
                    emergencyContact = emergency,
                    joiningDate = joinDate,
                    status = "ACTIVE",
                    monthlyRent = rent,
                    rentStatus = "PENDING"
                )
                val userData = mapOf(
                    "email" to cleanEmail,
                    "password" to hashPassword("tenant123"),
                    "name" to name,
                    "role" to "RESIDENT",
                    "propertyId" to property.id,
                    "roomNumber" to trimmedRoom,
                    "bedNumber" to trimmedBed,
                    "mobile" to phone,
                    "status" to "ACTIVE"
                )
                firestore.collection("users").document(cleanEmail).set(userData)
                firestoreSync.saveTenant(tenant) { success, err ->
                    if (success) {
                        dbHelper.saveTenant(tenant)
                        firestoreSync.sendNotificationPayload(
                            targetUserId = cleanEmail,
                            title = "Welcome to GharSa PG!",
                            body = "You have been assigned Room $trimmedRoom ($trimmedBed). Monthly Rent: ₹$rent.",
                            type = "GENERAL",
                            targetId = cleanEmail
                        )
                        loadData()
                        toastMessage = "Tenant $name added successfully! Credentials: $cleanEmail / tenant123"
                    } else {
                        dbHelper.saveTenant(tenant)
                        toastMessage = "Tenant $name added (Offline mode)!"
                        loadData()
                    }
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
                if (status.uppercase() == "DEACTIVATED") {
                    dbHelper.softDeactivateTenant(email)
                }
                firestoreSync.setTenantStatus(email, status) { success ->
                    firestoreSync.sendNotificationPayload(
                        targetUserId = email,
                        title = "Account Status Updated",
                        body = "Your PG resident account status has been updated to $status.",
                        type = "GENERAL",
                        targetId = email
                    )
                    if (success) {
                        toastMessage = "Tenant status updated to $status!"
                        loadData()
                    } else {
                        toastMessage = "Updated status locally."
                        loadData()
                    }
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

        if (cleanRoom.isBlank()) {
            errorMessage = "Room number cannot be empty."
            return false
        }
        errorMessage = null
        viewModelScope.launch {
            try {
                val room = Room(
                    propertyId = property.id,
                    roomNumber = cleanRoom,
                    floor = if (cleanFloor.isBlank()) "1st Floor" else cleanFloor,
                    capacity = capacity,
                    occupiedCount = 0,
                    rentPerBed = cleanRent,
                    acType = acType
                )
                firestoreSync.saveRoom(room) { success, _ ->
                    dbHelper.addRoom(cleanRoom, cleanFloor, capacity, cleanRent, acType, property.id)
                    loadData()
                    toastMessage = "Room $cleanRoom created successfully!"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
        return true
    }

    fun editRoom(originalRoomNumber: String, roomNumber: String, floor: String, capacity: Int, rentPerBed: String, acType: String): Boolean {
        val cleanRoom = roomNumber.trim()
        val cleanFloor = floor.trim()
        val cleanRent = rentPerBed.trim()

        if (cleanRoom.isBlank()) {
            errorMessage = "Room number cannot be empty."
            return false
        }
        errorMessage = null
        viewModelScope.launch {
            try {
                val room = Room(
                    propertyId = property.id,
                    roomNumber = cleanRoom,
                    floor = if (cleanFloor.isBlank()) "1st Floor" else cleanFloor,
                    capacity = capacity,
                    occupiedCount = 0,
                    rentPerBed = cleanRent,
                    acType = acType
                )
                firestoreSync.saveRoom(room) { _, _ -> }
                dbHelper.addRoom(cleanRoom, cleanFloor, capacity, cleanRent, acType, property.id)
                loadData()
                toastMessage = "Room $cleanRoom updated successfully!"
            } catch (e: Exception) {
                errorMessage = "Error updating room: ${e.localizedMessage}"
            }
        }
        return true
    }

    fun deleteRoomSafely(roomNumber: String) {
        val (success, message) = dbHelper.deleteRoomSafely(roomNumber)
        if (success) {
            toastMessage = message
            loadData()
        } else {
            errorMessage = message
        }
    }

    fun createNotice(title: String, message: String, priority: String, targetPropertyId: String = "ALL"): Boolean {
        if (title.isBlank() || message.isBlank()) {
            errorMessage = "Please enter both notice title and message."
            return false
        }
        val author = currentUser?.name ?: "Manager"
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        errorMessage = null
        viewModelScope.launch {
            try {
                val notice = Notice(
                    noticeId = "NOT_${System.currentTimeMillis()}",
                    propertyId = property.id,
                    title = title.trim(),
                    message = message.trim(),
                    priority = priority,
                    createdBy = author,
                    date = dateStr,
                    targetPropertyId = targetPropertyId
                )
                firestoreSync.saveNotice(notice) { success, _ ->
                    dbHelper.saveNotice(notice)
                    tenants.filter { it.status == "ACTIVE" }.forEach { tenant ->
                        firestoreSync.sendNotificationPayload(
                            targetUserId = tenant.email,
                            title = "New Notice: ${notice.title}",
                            body = notice.message,
                            type = "NOTICE",
                            targetId = notice.noticeId
                        )
                    }
                    loadData()
                    toastMessage = "Notice posted to Notice Board!"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
        return true
    }

    fun deleteNotice(noticeId: String) {
        viewModelScope.launch {
            try {
                firestoreSync.deleteNotice(noticeId) {
                    dbHelper.deleteNotice(noticeId)
                    loadData()
                    toastMessage = "Notice deleted."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun generateMonthlyRent(month: String, dueDate: String) {
        val activeTenants = if (tenants.any { it.status == "ACTIVE" }) {
            tenants.filter { it.status == "ACTIVE" }
        } else {
            dbHelper.getAllTenants().filter { it.status == "ACTIVE" }
        }

        if (activeTenants.isEmpty()) {
            errorMessage = null
            toastMessage = "No active tenants found to generate rent for. Please add a tenant first."
            return
        }

        errorMessage = null
        viewModelScope.launch {
            var generatedCount = 0
            for (tenant in activeTenants) {
                val invoiceId = "INV_${tenant.email.replace("@", "_").replace(".", "_")}_${month.replace(" ", "_")}"
                val rent = Rent(
                    invoiceId = invoiceId,
                    propertyId = property.id,
                    residentEmail = tenant.email,
                    residentName = tenant.name,
                    roomNumber = tenant.roomNumber,
                    amount = if (tenant.monthlyRent.isNotBlank()) tenant.monthlyRent else "6000",
                    status = "PENDING",
                    dueDate = dueDate,
                    month = month,
                    upiId = property.upiId.ifBlank { "gharsa.pg@upi" },
                    payeeName = property.payeeName.ifBlank { "GreenLeaf PG Operations" },
                    createdAt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                )
                firestoreSync.saveRent(rent) { _, _ -> }
                dbHelper.saveRent(rent)
                firestoreSync.sendNotificationPayload(
                    targetUserId = tenant.email,
                    title = "New Rent Invoice ($month)",
                    body = "Monthly rent invoice of ₹${rent.amount} generated. Due on ${dueDate}.",
                    type = "RENT",
                    targetId = rent.invoiceId
                )
                generatedCount++
            }
            toastMessage = "Generated $generatedCount rent invoice(s) for $month."
            loadData()
        }
    }

    fun verifyPayment(paymentId: String, invoiceId: String, isApproved: Boolean, remarks: String? = null) {
        val newStatus = if (isApproved) "VERIFIED" else "REJECTED"
        val payment = payments.find { it.paymentId == paymentId } ?: return
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val updatedPayment = payment.copy(
            status = newStatus,
            verifiedBy = currentUser?.name ?: "Manager",
            verificationDate = dateStr,
            remarks = remarks
        )
        viewModelScope.launch {
            firestoreSync.savePayment(updatedPayment) { _, _ ->
                dbHelper.recordPayment(updatedPayment)
                firestoreSync.sendNotificationPayload(
                    targetUserId = payment.residentEmail,
                    title = "Rent Payment $newStatus",
                    body = "Your rent payment of ₹${payment.amount} was marked as $newStatus.",
                    type = "RENT",
                    targetId = payment.paymentId
                )
                toastMessage = "Payment marked as $newStatus."
                loadData()
            }
        }
    }

    fun recordManualPayment(residentEmail: String, amount: String, month: String, remarks: String) {
        val tenant = tenants.find { it.email.equals(residentEmail.trim(), ignoreCase = true) }
        val invoiceId = "INV_${residentEmail.trim().replace("@", "_").replace(".", "_")}_${month.replace(" ", "_")}"
        val paymentId = "PAY_MANUAL_${System.currentTimeMillis()}"
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        val payment = Payment(
            paymentId = paymentId,
            rentId = System.currentTimeMillis(),
            invoiceId = invoiceId,
            residentEmail = residentEmail.trim().lowercase(),
            residentName = tenant?.name ?: residentEmail,
            propertyId = property.id,
            amount = amount,
            transactionRef = "CASH_${System.currentTimeMillis()}",
            upiId = "MANUAL_CASH",
            paymentMethod = "MANUAL_CASH",
            status = "VERIFIED",
            submissionDate = dateStr,
            verifiedBy = currentUser?.name ?: "Manager",
            verificationDate = dateStr,
            remarks = remarks
        )

        viewModelScope.launch {
            firestoreSync.savePayment(payment) { _, _ ->
                dbHelper.recordPayment(payment)
                firestoreSync.sendNotificationPayload(
                    targetUserId = residentEmail,
                    title = "Rent Payment Recorded",
                    body = "Manual cash payment of ₹$amount for $month has been recorded & verified.",
                    type = "RENT",
                    targetId = payment.paymentId
                )
                toastMessage = "Manual cash payment of ₹$amount recorded."
                loadData()
            }
        }
    }

    fun updatePropertyUpi(upiId: String, payeeName: String, contactPhone: String) {
        val updatedProp = property.copy(
            upiId = upiId.trim(),
            payeeName = payeeName.trim(),
            contactPhone = contactPhone.trim()
        )
        viewModelScope.launch {
            firestoreSync.saveProperty(updatedProp) { _, _ ->
                dbHelper.updateProperty(updatedProp)
                property = updatedProp
                toastMessage = "Property payment settings updated."
            }
        }
    }

    fun logout() {
        currentUser = null
        emailInput = ""
        passwordInput = ""
        errorMessage = null
        prefs.edit().clear().apply()
        toastMessage = "Logged out successfully"
    }

    fun clearToast() {
        toastMessage = null
    }

    fun clearError() {
        errorMessage = null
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
