package com.example.gharsa.model

enum class UserRole {
    RESIDENT, MANAGER
}

data class Property(
    val id: String = "prop_default",
    val name: String = "GreenLeaf PG & Hostel",
    val address: String = "123 University Road, Tech Hub",
    val managerEmail: String = "manager.rajesh@gharsa.in",
    val totalRooms: Int = 10,
    val upiId: String = "gharsa.pg@upi",
    val payeeName: String = "GreenLeaf PG Operations",
    val contactPhone: String = "9123456789"
)

data class TicketHistoryEntry(
    val status: String = "OPEN",
    val updatedBy: String = "",
    val timestamp: String = "",
    val remarks: String? = null
)

data class Ticket(
    val id: Long = System.currentTimeMillis(),
    val ticketId: String = "TKT_${System.currentTimeMillis()}",
    val propertyId: String = "prop_default",
    val residentEmail: String = "",
    val residentName: String = "",
    val roomNumber: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "GENERAL",
    val imageUrl: String? = null,
    var status: String = "OPEN", // OPEN, IN_PROGRESS, RESOLVED, CLOSED, REJECTED, CANCELLED
    val date: String = "",
    val assignedStaff: String? = null,
    val managerRemarks: String? = null,
    val history: List<TicketHistoryEntry> = emptyList()
)

data class Rent(
    val id: Long = System.currentTimeMillis(),
    val invoiceId: String = "INV_${System.currentTimeMillis()}",
    val propertyId: String = "prop_default",
    val residentEmail: String = "",
    val residentName: String = "",
    val roomNumber: String = "",
    val amount: String = "0",
    var status: String = "PENDING", // PENDING, SUBMITTED, VERIFIED, REJECTED, OVERDUE
    val dueDate: String = "",
    val month: String = "",
    val upiId: String = "gharsa.pg@upi",
    val payeeName: String = "GreenLeaf PG Operations",
    val createdAt: String = ""
)

data class Payment(
    val paymentId: String = "PAY_${System.currentTimeMillis()}",
    val rentId: Long = 0L,
    val invoiceId: String = "",
    val residentEmail: String = "",
    val residentName: String = "",
    val propertyId: String = "prop_default",
    val amount: String = "0",
    val transactionRef: String = "",
    val upiId: String = "",
    val paymentMethod: String = "UPI_INTENT", // UPI_INTENT, MANUAL_RECEIPT, CASH
    val status: String = "SUBMITTED_FOR_VERIFICATION", // SUBMITTED_FOR_VERIFICATION, VERIFIED, REJECTED
    val proofUrl: String? = null,
    val proofType: String? = null, // IMAGE, PDF
    val submissionDate: String = "",
    val verifiedBy: String? = null,
    val verificationDate: String? = null,
    val remarks: String? = null
)

data class Tenant(
    val email: String = "",
    val name: String = "",
    val mobile: String = "",
    val propertyId: String = "prop_default",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val address: String = "",
    val emergencyContact: String = "",
    val joiningDate: String = "",
    val status: String = "ACTIVE", // ACTIVE, INACTIVE, DEACTIVATED, NOTICE_PERIOD
    val monthlyRent: String = "0",
    val rentStatus: String = "PENDING", // PAID, PENDING, OVERDUE
    val deposit: String = "0",
    val remarks: String = ""
)

data class RoomResident(
    val email: String = "",
    val name: String = "",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val mobile: String = ""
)

data class BedStatusInfo(
    val bedNumber: String = "",
    val status: String = "VACANT", // VACANT, OCCUPIED, RESERVED, NOTICE_PERIOD
    val occupantEmail: String? = null,
    val occupantName: String? = null,
    val occupantMobile: String? = null
)

data class Reservation(
    val id: Long = System.currentTimeMillis(),
    val propertyId: String = "prop_default",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val guestName: String = "",
    val guestMobile: String = "",
    val status: String = "PENDING"
)

data class Room(
    val id: Long = System.currentTimeMillis(),
    val propertyId: String = "prop_default",
    val roomNumber: String = "",
    val floor: String = "1st Floor",
    val capacity: Int = 2,
    val occupiedCount: Int = 0,
    val rentPerBed: String = "5000",
    val acType: String = "AC", // AC, NON_AC
    val residents: List<RoomResident> = emptyList(),
    val beds: List<BedStatusInfo> = emptyList()
)

data class UserResponse(
    val email: String = "",
    val name: String = "",
    val role: String = "RESIDENT",
    val propertyId: String = "prop_default",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val mobile: String? = null,
    val emergencyContact: String? = null,
    val status: String = "ACTIVE",
    val fcmToken: String? = null
)

data class Notice(
    val id: Long = System.currentTimeMillis(),
    val noticeId: String = "NOT_${System.currentTimeMillis()}",
    val propertyId: String = "prop_default",
    val title: String = "",
    val message: String = "",
    val priority: String = "NORMAL", // LOW, NORMAL, HIGH, URGENT
    val createdBy: String = "",
    val date: String = "",
    val targetPropertyId: String = "ALL" // ALL or specific propertyId
)

data class NotificationItem(
    val id: String = "NOTIF_${System.currentTimeMillis()}",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "GENERAL", // TICKET, NOTICE, PAYMENT, RENT
    val targetId: String? = null,
    val timestamp: String = "",
    val isRead: Boolean = false
)
