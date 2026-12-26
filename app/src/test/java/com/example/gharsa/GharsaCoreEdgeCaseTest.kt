package com.example.gharsa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GharsaCoreEdgeCaseTest {

    // Helper data classes for testing business rules
    data class RentPayment(val totalDue: Double, val paidAmount: Double) {
        val remainingBalance: Double
            get() = kotlin.math.max(0.0, totalDue - paidAmount)
        val status: String
            get() = when {
                paidAmount >= totalDue -> "PAID"
                paidAmount > 0.0 -> "PARTIAL"
                else -> "PENDING"
            }
    }

    data class ElectricitySplit(val totalBill: Double, val totalRoommates: Int, val activeDays: Int, val totalDaysInMonth: Int) {
        val individualShare: Double
            get() {
                val perDayRate = (totalBill / totalRoommates) / totalDaysInMonth
                return perDayRate * activeDays
            }
    }

    data class DepositSettlement(val securityDeposit: Double, val pendingDues: Double, val damageCharges: Double, val noticePenalty: Double) {
        val totalDeductions: Double
            get() = pendingDues + damageCharges + noticePenalty
        val netRefund: Double
            get() = securityDeposit - totalDeductions
    }

    data class ProfitLossStatement(val totalRentCollected: Double, val totalExpenses: Double) {
        val netProfitOrLoss: Double
            get() = totalRentCollected - totalExpenses
        val isProfitable: Boolean
            get() = netProfitOrLoss >= 0
    }

    class Room(val roomNum: String, val capacity: Int, var currentOccupied: Int) {
        fun canAssignBed(): Boolean {
            return roomNum.isNotBlank() && currentOccupied < capacity
        }
    }

    @Test
    fun testPartialPaymentAndOverdueBalance() {
        val rent = RentPayment(totalDue = 6000.0, paidAmount = 2500.0)
        assertEquals("PARTIAL", rent.status)
        assertEquals(3500.0, rent.remainingBalance, 0.001)

        val fullPayment = RentPayment(totalDue = 6000.0, paidAmount = 6000.0)
        assertEquals("PAID", fullPayment.status)
        assertEquals(0.0, fullPayment.remainingBalance, 0.001)

        val overPayment = RentPayment(totalDue = 6000.0, paidAmount = 6500.0)
        assertEquals("PAID", overPayment.status)
        assertEquals(0.0, overPayment.remainingBalance, 0.001)
    }

    @Test
    fun testElectricityBillSplittingWithProRata() {
        // Total bill 1500, 3 roommates, full month (30 days)
        val fullMonthSplit = ElectricitySplit(1500.0, 3, 30, 30)
        assertEquals(500.0, fullMonthSplit.individualShare, 0.001)

        // Roommate moves out on day 15 of 30-day month (pro-rata share)
        val proRataSplit = ElectricitySplit(1500.0, 3, 15, 30)
        assertEquals(250.0, proRataSplit.individualShare, 0.001)
    }

    @Test
    fun testSecurityDepositSettlementWithDuesAndDamages() {
        // Deposit 10000, pending rent 2000, damages 3000, notice penalty 1000
        val settlement = DepositSettlement(
            securityDeposit = 10000.0,
            pendingDues = 2000.0,
            damageCharges = 3000.0,
            noticePenalty = 1000.0
        )
        assertEquals(6000.0, settlement.totalDeductions, 0.001)
        assertEquals(4000.0, settlement.netRefund, 0.001)

        // Edge case: Deductions exceed security deposit (tenant owes balance)
        val negativeSettlement = DepositSettlement(
            securityDeposit = 5000.0,
            pendingDues = 3000.0,
            damageCharges = 4000.0,
            noticePenalty = 0.0
        )
        assertEquals(7000.0, negativeSettlement.totalDeductions, 0.001)
        assertEquals(-2000.0, negativeSettlement.netRefund, 0.001)
    }

    @Test
    fun testProfitAndLossCalculation() {
        // Profitable month: Rent 75000, Expenses 50000
        val profitStatement = ProfitLossStatement(75000.0, 50000.0)
        assertTrue(profitStatement.isProfitable)
        assertEquals(25000.0, profitStatement.netProfitOrLoss, 0.001)

        // Net loss month: Rent 40000, Expenses 55000
        val lossStatement = ProfitLossStatement(40000.0, 55000.0)
        assertFalse(lossStatement.isProfitable)
        assertEquals(-15000.0, lossStatement.netProfitOrLoss, 0.001)
    }

    @Test
    fun testRoomCapacityAndBedOccupancyValidation() {
        val room = Room("101", capacity = 2, currentOccupied = 1)
        assertTrue(room.canAssignBed())

        room.currentOccupied = 2
        assertFalse(room.canAssignBed())
    }

    data class RoomSetupRequest(
        val roomNumber: String,
        val floor: String,
        val capacity: Int,
        val rentPerBed: String,
        val acType: String
    ) {
        val isValidRoomNumber: Boolean get() = roomNumber.isNotBlank()
        val isValidCapacity: Boolean get() = capacity in 1..10
        val isValidRent: Boolean get() {
            val rentVal = rentPerBed.toDoubleOrNull()
            return rentVal != null && rentVal > 0
        }
        val validationError: String?
            get() = when {
                !isValidRoomNumber -> "Room number cannot be empty."
                !isValidCapacity -> "Capacity must be between 1 and 10."
                !isValidRent -> "Rent per bed must be a positive number greater than 0."
                else -> null
            }

        fun generateBedLabels(): List<String> {
            if (!isValidCapacity) return emptyList()
            return (0 until capacity).map { "Bed ${('A' + it)}" }
        }
    }

    class TransactionSimulator {
        private val existingRooms = mutableSetOf("101", "102", "304")

        fun createRoomAtomic(request: RoomSetupRequest): Pair<Boolean, String> {
            val err = request.validationError
            if (err != null) return false to err

            if (existingRooms.contains(request.roomNumber)) {
                return false to "Room ${request.roomNumber} already exists"
            }

            existingRooms.add(request.roomNumber)
            return true to "Room ${request.roomNumber} created with ${request.capacity} beds"
        }
    }

    @Test
    fun testRoomAndBedValidation() {
        val validRequest = RoomSetupRequest("201", "2nd Floor", 3, "5500", "AC")
        assertTrue(validRequest.isValidRoomNumber)
        assertTrue(validRequest.isValidCapacity)
        assertTrue(validRequest.isValidRent)
        assertEquals(null, validRequest.validationError)
        assertEquals(listOf("Bed A", "Bed B", "Bed C"), validRequest.generateBedLabels())

        // Negative rent invalid
        val invalidRent = RoomSetupRequest("202", "2nd Floor", 2, "-500", "AC")
        assertFalse(invalidRent.isValidRent)
        assertEquals("Rent per bed must be a positive number greater than 0.", invalidRent.validationError)

        // Capacity outside 1..10 invalid
        val invalidCap = RoomSetupRequest("203", "2nd Floor", 15, "6000", "AC")
        assertFalse(invalidCap.isValidCapacity)
        assertEquals("Capacity must be between 1 and 10.", invalidCap.validationError)

        // Blank room number invalid
        val blankRoom = RoomSetupRequest("", "1st Floor", 2, "6000", "AC")
        assertFalse(blankRoom.isValidRoomNumber)
        assertEquals("Room number cannot be empty.", blankRoom.validationError)
    }

    @Test
    fun testDuplicateRoomHandlingAndAtomicTransaction() {
        val simulator = TransactionSimulator()

        // Existing room 101 creation should fail with duplicate error
        val duplicateReq = RoomSetupRequest("101", "1st Floor", 2, "6000", "AC")
        val (dupResult, dupMsg) = simulator.createRoomAtomic(duplicateReq)
        assertFalse(dupResult)
        assertEquals("Room 101 already exists", dupMsg)

        // New room 202 creation succeeds atomically with generated beds
        val newReq = RoomSetupRequest("202", "2nd Floor", 4, "5000", "NON_AC")
        val (newResult, newMsg) = simulator.createRoomAtomic(newReq)
        assertTrue(newResult)
        assertEquals("Room 202 created with 4 beds", newMsg)
        assertEquals(listOf("Bed A", "Bed B", "Bed C", "Bed D"), newReq.generateBedLabels())
    }

    @Test
    fun testBedBadgeColorCoding() {
        fun getBedBadgeColor(status: String): String {
            return when (status) {
                "OCCUPIED" -> "Red"
                "VACANT" -> "Green"
                "RESERVED" -> "Yellow"
                else -> "Orange"
            }
        }

        assertEquals("Green", getBedBadgeColor("VACANT"))
        assertEquals("Red", getBedBadgeColor("OCCUPIED"))
        assertEquals("Yellow", getBedBadgeColor("RESERVED"))
    }
}
