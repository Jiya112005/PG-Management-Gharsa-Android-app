package com.example.gharsa.core.database

import android.content.Context
import android.util.Log
import com.example.gharsa.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirestoreSyncManager(context: Context? = null) {
    private val firestore = FirebaseFirestore.getInstance()

    // --- Real-time Cloud Listeners ---

    fun listenToProperty(propertyId: String = "prop_default", onUpdate: (Property) -> Unit): ListenerRegistration {
        return firestore.collection("properties").document(propertyId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToProperty error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val prop = Property(
                        id = snapshot.id,
                        name = snapshot.getString("name") ?: "GreenLeaf PG & Hostel",
                        address = snapshot.getString("address") ?: "123 University Road, Tech Hub",
                        managerEmail = snapshot.getString("managerEmail") ?: "manager.rajesh@gharsa.in",
                        totalRooms = snapshot.getLong("totalRooms")?.toInt() ?: 10,
                        upiId = snapshot.getString("upiId") ?: "gharsa.pg@upi",
                        payeeName = snapshot.getString("payeeName") ?: "GreenLeaf PG Operations",
                        contactPhone = snapshot.getString("contactPhone") ?: "9123456789"
                    )
                    onUpdate(prop)
                } else {
                    onUpdate(Property())
                }
            }
    }

    fun listenToTenants(onUpdate: (List<Tenant>) -> Unit): ListenerRegistration {
        return firestore.collection("tenants")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToTenants error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Tenant(
                            email = doc.getString("email") ?: doc.id,
                            name = doc.getString("name") ?: "",
                            mobile = doc.getString("mobile") ?: "",
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            roomNumber = doc.getString("roomNumber") ?: "",
                            bedNumber = doc.getString("bedNumber") ?: "",
                            address = doc.getString("address") ?: "",
                            emergencyContact = doc.getString("emergencyContact") ?: "",
                            joiningDate = doc.getString("joiningDate") ?: "",
                            status = doc.getString("status") ?: "ACTIVE",
                            monthlyRent = doc.getString("monthlyRent") ?: "6000",
                            rentStatus = doc.getString("rentStatus") ?: "PENDING",
                            deposit = doc.getString("deposit") ?: "0",
                            remarks = doc.getString("remarks") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToRooms(onUpdate: (List<Room>) -> Unit): ListenerRegistration {
        return firestore.collection("rooms")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToRooms error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Room(
                            id = doc.id.hashCode().toLong(),
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            roomNumber = doc.getString("roomNumber") ?: doc.id,
                            floor = doc.getString("floor") ?: "1st Floor",
                            capacity = doc.getLong("capacity")?.toInt() ?: 2,
                            occupiedCount = doc.getLong("occupiedCount")?.toInt() ?: 0,
                            rentPerBed = doc.getString("rentPerBed") ?: "6000",
                            acType = doc.getString("acType") ?: "AC",
                            residents = emptyList(),
                            beds = emptyList()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToTickets(residentEmail: String?, onUpdate: (List<Ticket>) -> Unit): ListenerRegistration? {
        if (residentEmail.isNullOrEmpty()) {
            onUpdate(emptyList())
            return null
        }
        return firestore.collection("tickets")
            .whereEqualTo("residentEmail", residentEmail.trim().lowercase())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToTickets error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Ticket(
                            id = doc.id.hashCode().toLong(),
                            ticketId = doc.getString("ticketId") ?: doc.id,
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            residentEmail = doc.getString("residentEmail") ?: "",
                            residentName = doc.getString("residentName") ?: "",
                            roomNumber = doc.getString("roomNumber") ?: "",
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            category = doc.getString("category") ?: "GENERAL",
                            imageUrl = doc.getString("imageUrl"),
                            status = doc.getString("status") ?: "OPEN",
                            date = doc.getString("date") ?: "",
                            assignedStaff = doc.getString("assignedStaff"),
                            managerRemarks = doc.getString("managerRemarks")
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToAllTickets(onUpdate: (List<Ticket>) -> Unit): ListenerRegistration {
        return firestore.collection("tickets")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToAllTickets error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Ticket(
                            id = doc.id.hashCode().toLong(),
                            ticketId = doc.getString("ticketId") ?: doc.id,
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            residentEmail = doc.getString("residentEmail") ?: "",
                            residentName = doc.getString("residentName") ?: "",
                            roomNumber = doc.getString("roomNumber") ?: "",
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            category = doc.getString("category") ?: "GENERAL",
                            imageUrl = doc.getString("imageUrl"),
                            status = doc.getString("status") ?: "OPEN",
                            date = doc.getString("date") ?: "",
                            assignedStaff = doc.getString("assignedStaff"),
                            managerRemarks = doc.getString("managerRemarks")
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToRents(residentEmail: String?, onUpdate: (List<Rent>) -> Unit): ListenerRegistration? {
        if (residentEmail.isNullOrEmpty()) {
            onUpdate(emptyList())
            return null
        }
        return firestore.collection("rents")
            .whereEqualTo("residentEmail", residentEmail.trim().lowercase())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToRents error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Rent(
                            id = doc.id.hashCode().toLong(),
                            invoiceId = doc.getString("invoiceId") ?: doc.id,
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            residentEmail = doc.getString("residentEmail") ?: "",
                            residentName = doc.getString("residentName") ?: "",
                            roomNumber = doc.getString("roomNumber") ?: "",
                            amount = doc.getString("amount") ?: "6500",
                            status = doc.getString("status") ?: "PENDING",
                            dueDate = doc.getString("dueDate") ?: "",
                            month = doc.getString("month") ?: "Current",
                            upiId = doc.getString("upiId") ?: "gharsa.pg@upi",
                            payeeName = doc.getString("payeeName") ?: "GreenLeaf PG Operations",
                            createdAt = doc.getString("createdAt") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToAllRents(onUpdate: (List<Rent>) -> Unit): ListenerRegistration {
        return firestore.collection("rents")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToAllRents error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Rent(
                            id = doc.id.hashCode().toLong(),
                            invoiceId = doc.getString("invoiceId") ?: doc.id,
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            residentEmail = doc.getString("residentEmail") ?: "",
                            residentName = doc.getString("residentName") ?: "",
                            roomNumber = doc.getString("roomNumber") ?: "",
                            amount = doc.getString("amount") ?: "6500",
                            status = doc.getString("status") ?: "PENDING",
                            dueDate = doc.getString("dueDate") ?: "",
                            month = doc.getString("month") ?: "Current",
                            upiId = doc.getString("upiId") ?: "gharsa.pg@upi",
                            payeeName = doc.getString("payeeName") ?: "GreenLeaf PG Operations",
                            createdAt = doc.getString("createdAt") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToPayments(onUpdate: (List<Payment>) -> Unit): ListenerRegistration {
        return firestore.collection("payments")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToPayments error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Payment(
                            paymentId = doc.getString("paymentId") ?: doc.id,
                            rentId = doc.getLong("rentId") ?: 0L,
                            invoiceId = doc.getString("invoiceId") ?: "",
                            residentEmail = doc.getString("residentEmail") ?: "",
                            residentName = doc.getString("residentName") ?: "",
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            amount = doc.getString("amount") ?: "0",
                            transactionRef = doc.getString("transactionRef") ?: "",
                            upiId = doc.getString("upiId") ?: "",
                            paymentMethod = doc.getString("paymentMethod") ?: "UPI_INTENT",
                            status = doc.getString("status") ?: "SUBMITTED_FOR_VERIFICATION",
                            proofUrl = doc.getString("proofUrl"),
                            proofType = doc.getString("proofType"),
                            submissionDate = doc.getString("submissionDate") ?: "",
                            verifiedBy = doc.getString("verifiedBy"),
                            verificationDate = doc.getString("verificationDate"),
                            remarks = doc.getString("remarks")
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    fun listenToNotices(onUpdate: (List<Notice>) -> Unit): ListenerRegistration {
        return firestore.collection("notices")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreSync", "listenToNotices error: ${error.localizedMessage}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Notice(
                            id = doc.id.hashCode().toLong(),
                            noticeId = doc.getString("noticeId") ?: doc.id,
                            propertyId = doc.getString("propertyId") ?: "prop_default",
                            title = doc.getString("title") ?: "",
                            message = doc.getString("message") ?: "",
                            priority = doc.getString("priority") ?: "NORMAL",
                            createdBy = doc.getString("createdBy") ?: "Manager",
                            date = doc.getString("date") ?: "",
                            targetPropertyId = doc.getString("targetPropertyId") ?: "ALL"
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                onUpdate(list)
            }
    }

    // --- Mutations ---

    fun saveProperty(property: Property, onResult: (Boolean, String?) -> Unit) {
        val data = mapOf(
            "id" to property.id,
            "name" to property.name,
            "address" to property.address,
            "managerEmail" to property.managerEmail,
            "totalRooms" to property.totalRooms,
            "upiId" to property.upiId,
            "payeeName" to property.payeeName,
            "contactPhone" to property.contactPhone
        )
        firestore.collection("properties").document(property.id)
            .set(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun saveTenant(tenant: Tenant, onResult: (Boolean, String?) -> Unit) {
        val data = mapOf(
            "email" to tenant.email.trim().lowercase(),
            "name" to tenant.name,
            "mobile" to tenant.mobile,
            "propertyId" to tenant.propertyId,
            "roomNumber" to tenant.roomNumber,
            "bedNumber" to tenant.bedNumber,
            "address" to tenant.address,
            "emergencyContact" to tenant.emergencyContact,
            "joiningDate" to tenant.joiningDate,
            "status" to tenant.status,
            "monthlyRent" to tenant.monthlyRent,
            "rentStatus" to tenant.rentStatus,
            "deposit" to tenant.deposit,
            "remarks" to tenant.remarks
        )
        firestore.collection("tenants").document(tenant.email.trim().lowercase())
            .set(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun setTenantStatus(email: String, status: String, onResult: (Boolean) -> Unit) {
        firestore.collection("tenants").document(email.trim().lowercase())
            .update("status", status.uppercase())
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun updateTicketStatus(ticketId: String, newStatus: String, onResult: (Boolean) -> Unit) {
        val cleanId = ticketId.trim()
        firestore.collection("tickets").document(cleanId)
            .update("status", newStatus)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener {
                firestore.collection("tickets")
                    .whereEqualTo("ticketId", cleanId)
                    .get()
                    .addOnSuccessListener { query ->
                        if (!query.isEmpty) {
                            for (doc in query.documents) {
                                doc.reference.update("status", newStatus)
                            }
                            onResult(true)
                        } else {
                            firestore.collection("tickets")
                                .get()
                                .addOnSuccessListener { allDocs ->
                                    var matched = false
                                    for (doc in allDocs.documents) {
                                        val tid = doc.getString("ticketId") ?: doc.id
                                        if (tid.equals(cleanId, ignoreCase = true)) {
                                            doc.reference.update("status", newStatus)
                                            matched = true
                                        }
                                    }
                                    onResult(matched)
                                }
                                .addOnFailureListener { onResult(false) }
                        }
                    }
                    .addOnFailureListener { onResult(false) }
            }
    }

    fun saveRoom(room: Room, onResult: (Boolean, String?) -> Unit) {
        val docId = if (room.roomNumber.isNotBlank()) room.roomNumber else "room_${room.id}"
        val data = mapOf(
            "propertyId" to room.propertyId,
            "roomNumber" to room.roomNumber,
            "floor" to room.floor,
            "capacity" to room.capacity,
            "occupiedCount" to room.occupiedCount,
            "rentPerBed" to room.rentPerBed,
            "acType" to room.acType
        )
        firestore.collection("rooms").document(docId)
            .set(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun saveTicket(ticket: Ticket, onResult: (Boolean, String?) -> Unit) {
        val docId = if (ticket.ticketId.isNotBlank()) ticket.ticketId else "tkt_${ticket.id}"
        val data = mapOf(
            "ticketId" to ticket.ticketId,
            "propertyId" to ticket.propertyId,
            "residentEmail" to ticket.residentEmail.trim().lowercase(),
            "residentName" to ticket.residentName,
            "roomNumber" to ticket.roomNumber,
            "title" to ticket.title,
            "description" to ticket.description,
            "category" to ticket.category,
            "imageUrl" to ticket.imageUrl,
            "status" to ticket.status,
            "date" to ticket.date,
            "assignedStaff" to ticket.assignedStaff,
            "managerRemarks" to ticket.managerRemarks
        )
        firestore.collection("tickets").document(docId)
            .set(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun payRent(rentId: Long, onResult: (Boolean) -> Unit) {
        firestore.collection("rents")
            .whereEqualTo("id", rentId)
            .get()
            .addOnSuccessListener { query ->
                for (doc in query.documents) {
                    doc.reference.update("status", "PAID")
                }
                onResult(true)
            }
            .addOnFailureListener { onResult(false) }
    }

    fun saveRent(rent: Rent, onResult: (Boolean, String?) -> Unit) {
        val docId = if (rent.invoiceId.isNotBlank()) rent.invoiceId else "inv_${rent.id}"
        val data = mapOf(
            "invoiceId" to rent.invoiceId,
            "propertyId" to rent.propertyId,
            "residentEmail" to rent.residentEmail.trim().lowercase(),
            "residentName" to rent.residentName,
            "roomNumber" to rent.roomNumber,
            "amount" to rent.amount,
            "status" to rent.status,
            "dueDate" to rent.dueDate,
            "month" to rent.month,
            "upiId" to rent.upiId,
            "payeeName" to rent.payeeName,
            "createdAt" to rent.createdAt
        )
        firestore.collection("rents").document(docId)
            .set(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun savePayment(payment: Payment, onResult: (Boolean, String?) -> Unit) {
        val data = mapOf(
            "paymentId" to payment.paymentId,
            "rentId" to payment.rentId,
            "invoiceId" to payment.invoiceId,
            "residentEmail" to payment.residentEmail.trim().lowercase(),
            "residentName" to payment.residentName,
            "propertyId" to payment.propertyId,
            "amount" to payment.amount,
            "transactionRef" to payment.transactionRef,
            "upiId" to payment.upiId,
            "paymentMethod" to payment.paymentMethod,
            "status" to payment.status,
            "proofUrl" to payment.proofUrl,
            "proofType" to payment.proofType,
            "submissionDate" to payment.submissionDate,
            "verifiedBy" to payment.verifiedBy,
            "verificationDate" to payment.verificationDate,
            "remarks" to payment.remarks
        )
        firestore.collection("payments").document(payment.paymentId)
            .set(data)
            .addOnSuccessListener {
                firestore.collection("rents").document(payment.invoiceId)
                    .update("status", payment.status)
                onResult(true, null)
            }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun saveNotice(notice: Notice, onResult: (Boolean, String?) -> Unit) {
        val docId = if (notice.noticeId.isNotBlank()) notice.noticeId else "not_${notice.id}"
        val data = mapOf(
            "noticeId" to notice.noticeId,
            "propertyId" to notice.propertyId,
            "title" to notice.title,
            "message" to notice.message,
            "priority" to notice.priority,
            "createdBy" to notice.createdBy,
            "date" to notice.date,
            "targetPropertyId" to notice.targetPropertyId
        )
        firestore.collection("notices").document(docId)
            .set(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun deleteNotice(noticeId: String, onResult: (Boolean) -> Unit) {
        firestore.collection("notices").document(noticeId)
            .delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun updateFcmToken(userId: String, token: String, role: String) {
        val data = mapOf(
            "userId" to userId.trim().lowercase(),
            "token" to token,
            "role" to role,
            "updatedAt" to System.currentTimeMillis().toString()
        )
        firestore.collection("notificationTokens").document(userId.trim().lowercase())
            .set(data)
    }

    fun sendNotificationPayload(
        targetUserId: String,
        title: String,
        body: String,
        type: String = "GENERAL",
        targetId: String = ""
    ) {
        val notifId = "NOTIF_${System.currentTimeMillis()}"
        val data = mapOf(
            "id" to notifId,
            "userId" to targetUserId.trim().lowercase(),
            "title" to title,
            "body" to body,
            "type" to type,
            "targetId" to targetId,
            "timestamp" to System.currentTimeMillis().toString(),
            "isRead" to false
        )
        firestore.collection("notifications").document(notifId).set(data)
    }

    fun listenToUserNotifications(
        userId: String,
        onNotificationReceived: (NotificationItem) -> Unit
    ): ListenerRegistration? {
        if (userId.isBlank()) return null
        var isInitialLoad = true
        return firestore.collection("notifications")
            .whereEqualTo("userId", userId.trim().lowercase())
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                if (isInitialLoad) {
                    isInitialLoad = false
                    return@addSnapshotListener
                }
                for (change in snapshot.documentChanges) {
                    if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                        val doc = change.document
                        val item = NotificationItem(
                            id = doc.id,
                            userId = doc.getString("userId") ?: "",
                            title = doc.getString("title") ?: "GharSa Alert",
                            body = doc.getString("body") ?: "You have a new update.",
                            type = doc.getString("type") ?: "GENERAL",
                            targetId = doc.getString("targetId"),
                            timestamp = doc.getString("timestamp") ?: "",
                            isRead = doc.getBoolean("isRead") ?: false
                        )
                        onNotificationReceived(item)
                    }
                }
            }
    }
}
