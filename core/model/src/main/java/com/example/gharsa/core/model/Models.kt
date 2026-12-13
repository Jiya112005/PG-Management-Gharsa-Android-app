package com.example.gharsa.core.model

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
    val status: String,
    val monthlyRent: String,
    val rentStatus: String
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

data class UserResponse(
    val email: String,
    val name: String,
    val role: String,
    val roomNumber: String,
    val mobile: String?
)

data class Notice(
    val id: Long,
    val title: String,
    val message: String,
    val priority: String,
    val createdBy: String,
    val date: String
)
