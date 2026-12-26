package com.example.gharsa.core.database

import android.content.Context
import com.example.gharsa.model.*
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreSyncManager(context: Context) {
    private val dbHelper = DatabaseHelper(context)
    private val firestore = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    fun listenToNotices(onUpdate: (List<Notice>) -> Unit) {
        onUpdate(dbHelper.getAllNotices())

        firestore?.collection("notices")?.addSnapshotListener { snapshot, _ ->
            if (snapshot != null && !snapshot.isEmpty) {
                val list = snapshot.documents.map { doc ->
                    Notice(
                        id = doc.getLong("id") ?: 0L,
                        title = doc.getString("title") ?: "",
                        message = doc.getString("message") ?: "",
                        priority = doc.getString("priority") ?: "NORMAL",
                        createdBy = doc.getString("createdBy") ?: "Manager",
                        date = doc.getString("date") ?: ""
                    )
                }
                onUpdate(list)
            }
        }
    }

    fun createNotice(title: String, message: String, priority: String, createdBy: String, date: String, onResult: (Boolean) -> Unit) {
        val localSuccess = dbHelper.createNotice(title, message, priority, createdBy, date)
        val noticeId = System.currentTimeMillis()
        val notice = Notice(noticeId, title, message, priority, createdBy, date)

        firestore?.collection("notices")?.document(noticeId.toString())?.set(notice)
        onResult(localSuccess)
    }

    fun deleteNotice(noticeId: Long, onResult: (Boolean) -> Unit) {
        val localSuccess = dbHelper.deleteNotice(noticeId)
        firestore?.collection("notices")?.document(noticeId.toString())?.delete()
        onResult(localSuccess)
    }

    fun listenToTickets(email: String?, onUpdate: (List<Ticket>) -> Unit) {
        if (email.isNullOrEmpty()) {
            onUpdate(dbHelper.getAllTickets())
        } else {
            onUpdate(dbHelper.getTickets(email))
        }

        val query = if (email.isNullOrEmpty()) {
            firestore?.collection("tickets")
        } else {
            firestore?.collection("tickets")?.whereEqualTo("residentEmail", email)
        }

        query?.addSnapshotListener { snapshot, _ ->
            if (snapshot != null && !snapshot.isEmpty) {
                val list = snapshot.documents.map { doc ->
                    Ticket(
                        id = doc.getLong("id") ?: 0L,
                        residentEmail = doc.getString("residentEmail") ?: "",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        status = doc.getString("status") ?: "OPEN",
                        date = doc.getString("date") ?: ""
                    )
                }
                onUpdate(list)
            }
        }
    }

    fun createTicket(residentEmail: String, title: String, description: String, date: String, onResult: (Boolean) -> Unit) {
        val localSuccess = dbHelper.createTicket(residentEmail, title, description, date)
        val ticketId = System.currentTimeMillis()
        val ticket = Ticket(ticketId, residentEmail, title, description, "IN_PROGRESS", date)

        firestore?.collection("tickets")?.document(ticketId.toString())?.set(ticket)
        onResult(localSuccess)
    }

    fun updateTicketStatus(ticketId: Long, newStatus: String, onResult: (Boolean) -> Unit) {
        val localSuccess = dbHelper.updateTicketStatus(ticketId, newStatus)
        firestore?.collection("tickets")?.document(ticketId.toString())?.update("status", newStatus)
        onResult(localSuccess)
    }

    fun getAllTenants(): List<Tenant> = dbHelper.getAllTenants()
    fun getAllRooms(): List<Room> = dbHelper.getAllRooms()
    fun getRents(email: String): List<Rent> = dbHelper.getRents(email)
    fun payRent(rentId: Long): Boolean = dbHelper.payRent(rentId)
    fun addTenant(name: String, phone: String, email: String, address: String, emergency: String, join: String, room: String, bed: String, rent: String): Boolean =
        dbHelper.addTenant(name, phone, email, address, emergency, join, room, bed, rent)
    fun setTenantStatus(email: String, status: String): Boolean = dbHelper.setTenantStatus(email, status)
    fun createRoom(roomNumber: String, floor: String, capacity: Int, rentPerBed: String, acType: String): Boolean =
        dbHelper.createRoom(roomNumber, floor, capacity, rentPerBed, acType)
    fun getUserByEmail(email: String) = dbHelper.getUserByEmail(email)
    fun loginUser(email: String, pass: String) = dbHelper.loginUser(email, pass)
}
