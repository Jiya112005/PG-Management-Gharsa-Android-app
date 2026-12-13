package com.example.gharsa.core.database

import android.content.Context
import com.example.gharsa.core.model.Notice
import com.example.gharsa.core.model.Rent
import com.example.gharsa.core.model.Room
import com.example.gharsa.core.model.Tenant
import com.example.gharsa.core.model.Ticket

class FirestoreSyncManager(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    // --- Real-time Local & Cloud Listeners ---

    fun listenToTenants(onUpdate: (List<Tenant>) -> Unit) {
        onUpdate(dbHelper.getAllTenants())
    }

    fun listenToRooms(onUpdate: (List<Room>) -> Unit) {
        onUpdate(dbHelper.getAllRooms())
    }

    fun listenToTickets(residentEmail: String?, onUpdate: (List<Ticket>) -> Unit) {
        if (residentEmail.isNullOrEmpty()) {
            onUpdate(emptyList())
        } else {
            onUpdate(dbHelper.getTickets(residentEmail))
        }
    }

    fun listenToRents(residentEmail: String?, onUpdate: (List<Rent>) -> Unit) {
        if (residentEmail.isNullOrEmpty()) {
            onUpdate(emptyList())
        } else {
            onUpdate(dbHelper.getRents(residentEmail))
        }
    }

    // --- Bed Occupancy Validation ---

    fun isBedOccupied(roomNumber: String, bedNumber: String, currentTenantEmail: String? = null): Boolean {
        return dbHelper.isBedOccupied(roomNumber, bedNumber, currentTenantEmail)
    }

    // --- Data Mutations ---

    fun saveTenant(
        tenant: Tenant,
        onResult: (Boolean, String?) -> Unit
    ) {
        // Validate Bed Occupancy first to prevent double-booking
        if (tenant.status == "ACTIVE" && isBedOccupied(tenant.roomNumber, tenant.bedNumber, tenant.email)) {
            onResult(false, "Room ${tenant.roomNumber} (${tenant.bedNumber}) is already occupied by another active tenant!")
            return
        }

        val dbSuccess = dbHelper.addTenant(
            name = tenant.name,
            phone = tenant.mobile,
            email = tenant.email,
            address = tenant.address,
            emergencyContact = tenant.emergencyContact,
            joiningDate = tenant.joiningDate,
            roomNumber = tenant.roomNumber,
            bedNumber = tenant.bedNumber,
            monthlyRent = tenant.monthlyRent
        )

        onResult(dbSuccess, if (dbSuccess) null else "Failed to save tenant to database")
    }

    fun setTenantStatus(email: String, newStatus: String, onResult: (Boolean) -> Unit) {
        val dbSuccess = dbHelper.setTenantStatus(email, newStatus)
        onResult(dbSuccess)
    }

    fun createTicket(residentEmail: String, title: String, description: String, date: String, onResult: (Boolean) -> Unit) {
        val dbSuccess = dbHelper.createTicket(residentEmail, title, description, date)
        onResult(dbSuccess)
    }

    fun payRent(rentId: Long, onResult: (Boolean) -> Unit) {
        val dbSuccess = dbHelper.payRent(rentId)
        onResult(dbSuccess)
    }

    fun listenToNotices(onUpdate: (List<Notice>) -> Unit) {
        onUpdate(dbHelper.getAllNotices())
    }

    fun createNotice(title: String, message: String, priority: String, createdBy: String, date: String, onResult: (Boolean) -> Unit) {
        val dbSuccess = dbHelper.createNotice(title, message, priority, createdBy, date)
        onResult(dbSuccess)
    }

    fun deleteNotice(noticeId: Long, onResult: (Boolean) -> Unit) {
        val dbSuccess = dbHelper.deleteNotice(noticeId)
        onResult(dbSuccess)
    }
}
