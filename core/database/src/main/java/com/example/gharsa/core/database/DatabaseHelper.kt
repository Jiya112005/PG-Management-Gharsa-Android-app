package com.example.gharsa.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.gharsa.model.*
import java.security.MessageDigest

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "GharSaDatabase.db"
        private const val DATABASE_VERSION = 6

        // Table Names
        private const val TABLE_USERS = "users"
        private const val TABLE_TENANTS = "tenants"
        private const val TABLE_ROOMS = "rooms"
        private const val TABLE_BEDS = "beds"
        private const val TABLE_TICKETS = "tickets"
        private const val TABLE_RENTS = "rents"
        private const val TABLE_NOTICES = "notices"
        private const val TABLE_RESERVATIONS = "reservations"

        // Users Columns
        private const val KEY_USER_EMAIL = "email"
        private const val KEY_USER_PASSWORD = "password"
        private const val KEY_USER_NAME = "name"
        private const val KEY_USER_ROLE = "role"
        private const val KEY_USER_ROOM = "roomNumber"
        private const val KEY_USER_MOBILE = "mobile"

        // Tenants Columns
        private const val KEY_TENANT_EMAIL = "email"
        private const val KEY_TENANT_NAME = "name"
        private const val KEY_TENANT_MOBILE = "mobile"
        private const val KEY_TENANT_ROOM = "roomNumber"
        private const val KEY_TENANT_BED = "bedNumber"
        private const val KEY_TENANT_ADDRESS = "address"
        private const val KEY_TENANT_EMERGENCY = "emergencyContact"
        private const val KEY_TENANT_JOIN_DATE = "joiningDate"
        private const val KEY_TENANT_STATUS = "status"
        private const val KEY_TENANT_RENT = "monthlyRent"
        private const val KEY_TENANT_RENT_STATUS = "rentStatus"

        // Rooms Columns
        private const val KEY_ROOM_ID = "id"
        private const val KEY_ROOM_NUMBER = "roomNumber"
        private const val KEY_ROOM_FLOOR = "floor"
        private const val KEY_ROOM_CAPACITY = "capacity"
        private const val KEY_ROOM_OCCUPIED = "occupiedCount"
        private const val KEY_ROOM_RENT = "rentPerBed"
        private const val KEY_ROOM_AC = "acType"

        // Beds Columns
        private const val KEY_BED_ID = "id"
        private const val KEY_BED_ROOM = "roomNumber"
        private const val KEY_BED_LABEL = "bedLabel"
        private const val KEY_BED_STATUS = "status"

        // Tickets Columns
        private const val KEY_TICKET_ID = "id"
        private const val KEY_TICKET_EMAIL = "residentEmail"
        private const val KEY_TICKET_TITLE = "title"
        private const val KEY_TICKET_DESC = "description"
        private const val KEY_TICKET_STATUS = "status"
        private const val KEY_TICKET_DATE = "date"

        // Rents Columns
        private const val KEY_RENT_ID = "id"
        private const val KEY_RENT_EMAIL = "residentEmail"
        private const val KEY_RENT_AMOUNT = "amount"
        private const val KEY_RENT_STATUS = "status"
        private const val KEY_RENT_DUE_DATE = "dueDate"
        private const val KEY_RENT_MONTH = "month"

        // Notices Columns
        private const val KEY_NOTICE_ID = "id"
        private const val KEY_NOTICE_TITLE = "title"
        private const val KEY_NOTICE_MESSAGE = "message"
        private const val KEY_NOTICE_PRIORITY = "priority"
        private const val KEY_NOTICE_CREATED_BY = "createdBy"
        private const val KEY_NOTICE_DATE = "date"

        // Reservations Columns
        private const val KEY_RES_ID = "id"
        private const val KEY_RES_ROOM = "roomNumber"
        private const val KEY_RES_BED = "bedNumber"
        private const val KEY_RES_GUEST = "guestName"
        private const val KEY_RES_MOBILE = "guestMobile"
        private const val KEY_RES_STATUS = "status"
    }

    private fun createNoticesTableSql(): String =
        "CREATE TABLE IF NOT EXISTS $TABLE_NOTICES(" +
            "$KEY_NOTICE_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "$KEY_NOTICE_TITLE TEXT NOT NULL," +
            "$KEY_NOTICE_MESSAGE TEXT NOT NULL," +
            "$KEY_NOTICE_PRIORITY TEXT NOT NULL," +
            "$KEY_NOTICE_CREATED_BY TEXT NOT NULL," +
            "$KEY_NOTICE_DATE TEXT NOT NULL)"

    private fun createReservationsTableSql(): String =
        "CREATE TABLE IF NOT EXISTS $TABLE_RESERVATIONS(" +
            "$KEY_RES_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "$KEY_RES_ROOM TEXT NOT NULL," +
            "$KEY_RES_BED TEXT NOT NULL," +
            "$KEY_RES_GUEST TEXT NOT NULL," +
            "$KEY_RES_MOBILE TEXT NOT NULL," +
            "$KEY_RES_STATUS TEXT NOT NULL)"

    private fun createBedsTableSql(): String =
        "CREATE TABLE IF NOT EXISTS $TABLE_BEDS(" +
            "$KEY_BED_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "$KEY_BED_ROOM TEXT NOT NULL," +
            "$KEY_BED_LABEL TEXT NOT NULL," +
            "$KEY_BED_STATUS TEXT NOT NULL DEFAULT 'VACANT'," +
            "UNIQUE($KEY_BED_ROOM, $KEY_BED_LABEL))"

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = ("CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_EMAIL + " TEXT PRIMARY KEY,"
                + KEY_USER_PASSWORD + " TEXT NOT NULL,"
                + KEY_USER_NAME + " TEXT NOT NULL,"
                + KEY_USER_ROLE + " TEXT NOT NULL,"
                + KEY_USER_ROOM + " TEXT NOT NULL,"
                + KEY_USER_MOBILE + " TEXT" + ")")

        val createTenantsTable = ("CREATE TABLE " + TABLE_TENANTS + "("
                + KEY_TENANT_EMAIL + " TEXT PRIMARY KEY,"
                + KEY_TENANT_NAME + " TEXT NOT NULL,"
                + KEY_TENANT_MOBILE + " TEXT NOT NULL,"
                + KEY_TENANT_ROOM + " TEXT NOT NULL,"
                + KEY_TENANT_BED + " TEXT NOT NULL,"
                + KEY_TENANT_ADDRESS + " TEXT,"
                + KEY_TENANT_EMERGENCY + " TEXT,"
                + KEY_TENANT_JOIN_DATE + " TEXT,"
                + KEY_TENANT_STATUS + " TEXT NOT NULL,"
                + KEY_TENANT_RENT + " TEXT NOT NULL,"
                + KEY_TENANT_RENT_STATUS + " TEXT NOT NULL" + ")")

        val createRoomsTable = ("CREATE TABLE " + TABLE_ROOMS + "("
                + KEY_ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_ROOM_NUMBER + " TEXT UNIQUE NOT NULL,"
                + KEY_ROOM_FLOOR + " TEXT NOT NULL,"
                + KEY_ROOM_CAPACITY + " INTEGER NOT NULL,"
                + KEY_ROOM_OCCUPIED + " INTEGER DEFAULT 0,"
                + KEY_ROOM_RENT + " TEXT NOT NULL,"
                + KEY_ROOM_AC + " TEXT NOT NULL" + ")")

        val createTicketsTable = ("CREATE TABLE " + TABLE_TICKETS + "("
                + KEY_TICKET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_TICKET_EMAIL + " TEXT NOT NULL,"
                + KEY_TICKET_TITLE + " TEXT NOT NULL,"
                + KEY_TICKET_DESC + " TEXT NOT NULL,"
                + KEY_TICKET_STATUS + " TEXT NOT NULL,"
                + KEY_TICKET_DATE + " TEXT NOT NULL" + ")")

        val createRentsTable = ("CREATE TABLE " + TABLE_RENTS + "("
                + KEY_RENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_RENT_EMAIL + " TEXT NOT NULL,"
                + KEY_RENT_AMOUNT + " TEXT NOT NULL,"
                + KEY_RENT_STATUS + " TEXT NOT NULL,"
                + KEY_RENT_DUE_DATE + " TEXT NOT NULL,"
                + KEY_RENT_MONTH + " TEXT NOT NULL" + ")")

        db.execSQL(createUsersTable)
        db.execSQL(createTenantsTable)
        db.execSQL(createRoomsTable)
        db.execSQL(createBedsTableSql())
        db.execSQL(createTicketsTable)
        db.execSQL(createRentsTable)
        db.execSQL(createNoticesTableSql())
        db.execSQL(createReservationsTableSql())

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 6) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_TENANTS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_ROOMS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_BEDS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_TICKETS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTICES")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_RESERVATIONS")
            onCreate(db)
        }
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        insertUserRaw(db, "sneha.roy@example.com", "pgSuperSecure99!", "Sneha Roy", "RESIDENT", "304", "9876543210")
        insertUserRaw(db, "manager.rajesh@gharsa.in", "admin123", "Rajesh Manager", "MANAGER", "Office", "9123456789")

        insertTenantRaw(db, "sneha.roy@example.com", "Sneha Roy", "9876543210", "304", "Bed A", "12 Park Street, Kolkata", "9876500000", "2024-01-15", "ACTIVE", "6500", "PAID")

        insertRoomRaw(db, "101", "1st Floor", 2, 0, "6000", "AC")
        insertRoomRaw(db, "102", "1st Floor", 3, 0, "5500", "NON_AC")
        insertRoomRaw(db, "304", "3rd Floor", 2, 1, "6500", "AC")

        // Seed Initial Notices
        insertNoticeRaw(db, "Water Supply Notice", "Water supply will be shut down between 1 PM to 3 PM today for maintenance.", "URGENT", "Manager Rajesh", "24 May 2024")
        insertNoticeRaw(db, "Monthly Rent Deadline", "Please pay your monthly rent by the 5th of the month to avoid late fees.", "NORMAL", "Manager Rajesh", "01 May 2024")

        // Seed Initial Maintenance Tickets
        insertTicketRaw(db, "sneha.roy@example.com", "AC Cooling Issue", "AC in Room 304 is not cooling properly.", "IN_PROGRESS", "24 May 2024")
        insertTicketRaw(db, "sneha.roy@example.com", "Bathroom Tap Leak", "Leaking tap in bathroom requiring plumber attention.", "OPEN", "22 May 2024")
    }

    private fun insertNoticeRaw(db: SQLiteDatabase, title: String, message: String, priority: String, createdBy: String, date: String) {
        val cv = ContentValues().apply {
            put(KEY_NOTICE_TITLE, title)
            put(KEY_NOTICE_MESSAGE, message)
            put(KEY_NOTICE_PRIORITY, priority)
            put(KEY_NOTICE_CREATED_BY, createdBy)
            put(KEY_NOTICE_DATE, date)
        }
        db.insert(TABLE_NOTICES, null, cv)
    }

    private fun insertTicketRaw(db: SQLiteDatabase, email: String, title: String, desc: String, status: String, date: String) {
        val cv = ContentValues().apply {
            put(KEY_TICKET_EMAIL, email)
            put(KEY_TICKET_TITLE, title)
            put(KEY_TICKET_DESC, desc)
            put(KEY_TICKET_STATUS, status)
            put(KEY_TICKET_DATE, date)
        }
        db.insert(TABLE_TICKETS, null, cv)
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun insertUserRaw(db: SQLiteDatabase, email: String, pass: String, name: String, role: String, room: String, mobile: String) {
        val cv = ContentValues().apply {
            put(KEY_USER_EMAIL, email)
            put(KEY_USER_PASSWORD, hashPassword(pass))
            put(KEY_USER_NAME, name)
            put(KEY_USER_ROLE, role)
            put(KEY_USER_ROOM, room)
            put(KEY_USER_MOBILE, mobile)
        }
        db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_IGNORE)
    }

    private fun insertTenantRaw(db: SQLiteDatabase, email: String, name: String, mobile: String, room: String, bed: String, address: String, emergency: String, joinDate: String, status: String, rent: String, rentStatus: String) {
        val cv = ContentValues().apply {
            put(KEY_TENANT_EMAIL, email)
            put(KEY_TENANT_NAME, name)
            put(KEY_TENANT_MOBILE, mobile)
            put(KEY_TENANT_ROOM, room)
            put(KEY_TENANT_BED, bed)
            put(KEY_TENANT_ADDRESS, address)
            put(KEY_TENANT_EMERGENCY, emergency)
            put(KEY_TENANT_JOIN_DATE, joinDate)
            put(KEY_TENANT_STATUS, status)
            put(KEY_TENANT_RENT, rent)
            put(KEY_TENANT_RENT_STATUS, rentStatus)
        }
        db.insertWithOnConflict(TABLE_TENANTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun insertRoomRaw(db: SQLiteDatabase, roomNumber: String, floor: String, capacity: Int, occupied: Int, rent: String, acType: String) {
        val cv = ContentValues().apply {
            put(KEY_ROOM_NUMBER, roomNumber)
            put(KEY_ROOM_FLOOR, floor)
            put(KEY_ROOM_CAPACITY, capacity)
            put(KEY_ROOM_OCCUPIED, occupied)
            put(KEY_ROOM_RENT, rent)
            put(KEY_ROOM_AC, acType)
        }
        db.insertWithOnConflict(TABLE_ROOMS, null, cv, SQLiteDatabase.CONFLICT_IGNORE)

        for (i in 0 until capacity) {
            val bedLabel = "Bed ${('A' + i)}"
            val cvBed = ContentValues().apply {
                put(KEY_BED_ROOM, roomNumber)
                put(KEY_BED_LABEL, bedLabel)
                put(KEY_BED_STATUS, "VACANT")
            }
            db.insertWithOnConflict(TABLE_BEDS, null, cvBed, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    private fun insertRentRaw(db: SQLiteDatabase, email: String, amount: String, status: String, dueDate: String, month: String) {
        val cv = ContentValues().apply {
            put(KEY_RENT_EMAIL, email)
            put(KEY_RENT_AMOUNT, amount)
            put(KEY_RENT_STATUS, status)
            put(KEY_RENT_DUE_DATE, dueDate)
            put(KEY_RENT_MONTH, month)
        }
        db.insert(TABLE_RENTS, null, cv)
    }

    fun loginUser(email: String, pass: String): UserResponse? {
        val db = this.readableDatabase
        val hashedPass = hashPassword(pass)
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_USER_ROOM, KEY_USER_MOBILE),
            "$KEY_USER_EMAIL=? AND $KEY_USER_PASSWORD=?",
            arrayOf(email.trim(), hashedPass),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                roomNumber = cursor.getString(3),
                mobile = cursor.getString(4)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun findUserByMobile(mobile: String): UserResponse? {
        val db = this.readableDatabase
        val cleanMobile = mobile.trim()
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_USER_ROOM, KEY_USER_MOBILE),
            "$KEY_USER_MOBILE=?",
            arrayOf(cleanMobile),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                roomNumber = cursor.getString(3),
                mobile = cursor.getString(4)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun findUserByEmailOrMobile(identifier: String): UserResponse? {
        val db = this.readableDatabase
        val query = "$KEY_USER_EMAIL=? OR $KEY_USER_MOBILE=?"
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_USER_ROOM, KEY_USER_MOBILE),
            query,
            arrayOf(identifier.trim(), identifier.trim()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                roomNumber = cursor.getString(3),
                mobile = cursor.getString(4)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun signUpUser(name: String, email: String, pass: String, role: String, roomNumber: String, mobile: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_USER_EMAIL, email.trim().lowercase())
            put(KEY_USER_PASSWORD, hashPassword(pass))
            put(KEY_USER_NAME, name)
            put(KEY_USER_ROLE, role)
            put(KEY_USER_ROOM, roomNumber)
            put(KEY_USER_MOBILE, mobile)
        }
        val result = db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }

    fun updateProfile(email: String, name: String, mobile: String, roomNumber: String, pass: String): UserResponse? {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_USER_NAME, name)
            put(KEY_USER_MOBILE, mobile)
            put(KEY_USER_ROOM, roomNumber)
            if (pass.isNotBlank()) {
                put(KEY_USER_PASSWORD, hashPassword(pass))
            }
        }
        db.update(TABLE_USERS, cv, "$KEY_USER_EMAIL=?", arrayOf(email))
        return getUserByEmail(email)
    }

    fun resetPasswordByEmail(email: String, newPass: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_USER_PASSWORD, hashPassword(newPass))
        }
        val count = db.update(TABLE_USERS, cv, "$KEY_USER_EMAIL=?", arrayOf(email.trim()))
        return count > 0
    }

    fun getUserByEmail(email: String): UserResponse? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_USER_ROOM, KEY_USER_MOBILE),
            "$KEY_USER_EMAIL=?",
            arrayOf(email.trim()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                roomNumber = cursor.getString(3),
                mobile = cursor.getString(4)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun getAllTenants(): List<Tenant> {
        val list = mutableListOf<Tenant>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TENANTS ORDER BY $KEY_TENANT_NAME ASC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Tenant(
                        email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMAIL)),
                        name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_NAME)),
                        mobile = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_MOBILE)),
                        roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ROOM)),
                        bedNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_BED)),
                        address = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ADDRESS)) ?: "",
                        emergencyContact = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMERGENCY)) ?: "",
                        joiningDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_JOIN_DATE)) ?: "",
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_STATUS)),
                        monthlyRent = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT)),
                        rentStatus = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT_STATUS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getTenantByEmail(email: String): Tenant? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_TENANTS,
            null,
            "$KEY_TENANT_EMAIL=?",
            arrayOf(email.trim().lowercase()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val tenant = Tenant(
                email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMAIL)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_NAME)),
                mobile = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_MOBILE)),
                roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ROOM)),
                bedNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_BED)),
                address = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ADDRESS)) ?: "",
                emergencyContact = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMERGENCY)) ?: "",
                joiningDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_JOIN_DATE)) ?: "",
                status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_STATUS)),
                monthlyRent = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT)),
                rentStatus = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT_STATUS))
            )
            cursor.close()
            tenant
        } else {
            cursor.close()
            null
        }
    }

    fun addReservation(roomNumber: String, bedNumber: String, guestName: String, guestMobile: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_RES_ROOM, roomNumber.trim())
            put(KEY_RES_BED, bedNumber.trim())
            put(KEY_RES_GUEST, guestName.trim())
            put(KEY_RES_MOBILE, guestMobile.trim())
            put(KEY_RES_STATUS, "RESERVED")
        }
        val result = db.insert(TABLE_RESERVATIONS, null, cv)
        return result != -1L
    }

    fun getAllReservations(): List<Reservation> {
        val list = mutableListOf<Reservation>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_RESERVATIONS, null, "$KEY_RES_STATUS='RESERVED'", null, null, null, "$KEY_RES_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Reservation(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_RES_ID)),
                        roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_ROOM)),
                        bedNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_BED)),
                        guestName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_GUEST)),
                        guestMobile = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_MOBILE)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_STATUS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun addTenant(name: String, phone: String, email: String, address: String, emergencyContact: String, joiningDate: String, roomNumber: String, bedNumber: String, monthlyRent: String): Boolean {
        val db = this.writableDatabase
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanRoom = roomNumber.trim()
        val cleanBed = bedNumber.trim()
        val cleanRent = monthlyRent.trim()
        val cleanEmail = if (email.isBlank()) "$cleanPhone@gharsa.user" else email.trim().lowercase()

        val rooms = getAllRooms()
        val targetRoom = rooms.firstOrNull { it.roomNumber.equals(cleanRoom, ignoreCase = true) }
        if (targetRoom != null && targetRoom.occupiedCount >= targetRoom.capacity) {
            return false
        }

        val allTenants = getAllTenants()
        val bedOccupied = allTenants.any {
            it.roomNumber.equals(cleanRoom, ignoreCase = true) &&
                it.bedNumber.equals(cleanBed, ignoreCase = true) &&
                (it.status == "ACTIVE" || it.status == "NOTICE_PERIOD")
        }
        if (bedOccupied) {
            return false
        }

        val reservations = getAllReservations()
        val bedReserved = reservations.any {
            it.roomNumber.equals(cleanRoom, ignoreCase = true) &&
                it.bedNumber.equals(cleanBed, ignoreCase = true) &&
                it.status == "RESERVED"
        }
        if (bedReserved) {
            return false
        }

        val cv = ContentValues().apply {
            put(KEY_TENANT_EMAIL, cleanEmail)
            put(KEY_TENANT_NAME, cleanName)
            put(KEY_TENANT_MOBILE, cleanPhone)
            put(KEY_TENANT_ROOM, cleanRoom)
            put(KEY_TENANT_BED, cleanBed)
            put(KEY_TENANT_ADDRESS, address.trim())
            put(KEY_TENANT_EMERGENCY, emergencyContact.trim())
            put(KEY_TENANT_JOIN_DATE, joiningDate.trim())
            put(KEY_TENANT_STATUS, "ACTIVE")
            put(KEY_TENANT_RENT, cleanRent)
            put(KEY_TENANT_RENT_STATUS, "PENDING")
        }
        val result = db.insertWithOnConflict(TABLE_TENANTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)

        insertUserRaw(db, cleanEmail, "tenant123", cleanName, "RESIDENT", cleanRoom, cleanPhone)
        insertRentRaw(db, cleanEmail, cleanRent, "PENDING", "5th of Month", "Current Month")

        return result != -1L
    }

    fun editTenant(email: String, name: String, phone: String, address: String, emergencyContact: String, joiningDate: String, roomNumber: String, bedNumber: String, monthlyRent: String, status: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TENANT_NAME, name)
            put(KEY_TENANT_MOBILE, phone)
            put(KEY_TENANT_ADDRESS, address)
            put(KEY_TENANT_EMERGENCY, emergencyContact)
            put(KEY_TENANT_JOIN_DATE, joiningDate)
            put(KEY_TENANT_ROOM, roomNumber)
            put(KEY_TENANT_BED, bedNumber)
            put(KEY_TENANT_RENT, monthlyRent)
            put(KEY_TENANT_STATUS, status.uppercase())
        }
        val count = db.update(TABLE_TENANTS, cv, "$KEY_TENANT_EMAIL=?", arrayOf(email))
        return count > 0
    }

    fun setTenantStatus(email: String, status: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TENANT_STATUS, status.uppercase())
        }
        val count = db.update(TABLE_TENANTS, cv, "$KEY_TENANT_EMAIL=?", arrayOf(email))
        return count > 0
    }

    fun getAllRooms(): List<Room> {
        val roomsList = mutableListOf<Room>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ROOMS ORDER BY $KEY_ROOM_NUMBER ASC", null)

        val allTenants = getAllTenants()
        val reservations = getAllReservations()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ROOM_ID))
                val roomNum = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_NUMBER))
                val floor = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_FLOOR))
                val capacity = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ROOM_CAPACITY))
                val rentPerBed = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_RENT))
                val acType = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_AC))

                val roomResidents = allTenants.filter {
                    it.roomNumber.trim().equals(roomNum.trim(), ignoreCase = true) &&
                        (it.status == "ACTIVE" || it.status == "NOTICE_PERIOD")
                }.map {
                    RoomResident(it.email, it.name, it.roomNumber, it.bedNumber, it.mobile)
                }

                val bedsCursor = db.query(
                    TABLE_BEDS,
                    null,
                    "$KEY_BED_ROOM=?",
                    arrayOf(roomNum),
                    null, null, "$KEY_BED_LABEL ASC"
                )
                val bedLabelsFromDb = mutableListOf<String>()
                if (bedsCursor.moveToFirst()) {
                    do {
                        val label = bedsCursor.getString(bedsCursor.getColumnIndexOrThrow(KEY_BED_LABEL))
                        bedLabelsFromDb.add(label)
                    } while (bedsCursor.moveToNext())
                }
                bedsCursor.close()

                val bedNamesToRender = if (bedLabelsFromDb.isNotEmpty()) {
                    bedLabelsFromDb
                } else {
                    val dbWritable = this.writableDatabase
                    val autoBeds = mutableListOf<String>()
                    for (i in 0 until capacity) {
                        val bedLabel = "Bed ${('A' + i)}"
                        val cvBed = ContentValues().apply {
                            put(KEY_BED_ROOM, roomNum)
                            put(KEY_BED_LABEL, bedLabel)
                            put(KEY_BED_STATUS, "VACANT")
                        }
                        dbWritable.insertWithOnConflict(TABLE_BEDS, null, cvBed, SQLiteDatabase.CONFLICT_IGNORE)
                        autoBeds.add(bedLabel)
                    }
                    autoBeds
                }

                val bedsList = mutableListOf<BedStatusInfo>()
                for (bedName in bedNamesToRender) {
                    val occupant = roomResidents.firstOrNull { it.bedNumber.trim().equals(bedName, ignoreCase = true) }
                    val tenantObj = allTenants.firstOrNull {
                        it.roomNumber.trim().equals(roomNum.trim(), ignoreCase = true) &&
                            it.bedNumber.trim().equals(bedName, ignoreCase = true) &&
                            (it.status == "ACTIVE" || it.status == "NOTICE_PERIOD")
                    }
                    val reservation = reservations.firstOrNull {
                        it.roomNumber.trim().equals(roomNum.trim(), ignoreCase = true) &&
                            it.bedNumber.trim().equals(bedName, ignoreCase = true) &&
                            it.status == "RESERVED"
                    }

                    val bedStatus = when {
                        tenantObj?.status == "NOTICE_PERIOD" -> "NOTICE_PERIOD"
                        occupant != null -> "OCCUPIED"
                        reservation != null -> "RESERVED"
                        else -> "VACANT"
                    }

                    bedsList.add(
                        BedStatusInfo(
                            bedNumber = bedName,
                            status = bedStatus,
                            occupantName = occupant?.name ?: reservation?.guestName,
                            occupantMobile = occupant?.mobile ?: reservation?.guestMobile
                        )
                    )
                }

                roomsList.add(
                    Room(
                        id = id,
                        roomNumber = roomNum,
                        floor = floor,
                        capacity = capacity,
                        occupiedCount = roomResidents.size,
                        rentPerBed = rentPerBed,
                        acType = acType,
                        residents = roomResidents,
                        beds = bedsList
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return roomsList
    }

    fun isBedOccupied(roomNumber: String, bedNumber: String, currentTenantEmail: String? = null): Boolean {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_TENANTS WHERE LOWER(TRIM($KEY_TENANT_ROOM))=LOWER(?) AND LOWER(TRIM($KEY_TENANT_BED))=LOWER(?) AND $KEY_TENANT_STATUS='ACTIVE'"
        val cursor = db.rawQuery(query, arrayOf(roomNumber.trim(), bedNumber.trim()))
        val isOccupied = if (cursor.moveToFirst()) {
            val occupiedEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMAIL))
            currentTenantEmail == null || !occupiedEmail.equals(currentTenantEmail.trim(), ignoreCase = true)
        } else {
            false
        }
        cursor.close()
        return isOccupied
    }

    @Throws(SQLiteConstraintException::class)
    fun createRoom(roomNumber: String, floor: String, capacity: Int, rentPerBed: String, acType: String): Boolean {
        val cleanRoomNum = roomNumber.trim()
        val cleanFloor = floor.trim()
        val cleanRent = rentPerBed.trim()
        val cleanAc = acType.trim()

        val db = this.writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues().apply {
                put(KEY_ROOM_NUMBER, cleanRoomNum)
                put(KEY_ROOM_FLOOR, cleanFloor)
                put(KEY_ROOM_CAPACITY, capacity)
                put(KEY_ROOM_OCCUPIED, 0)
                put(KEY_ROOM_RENT, cleanRent)
                put(KEY_ROOM_AC, cleanAc)
            }
            val result = db.insertOrThrow(TABLE_ROOMS, null, cv)
            if (result == -1L) {
                return false
            }

            for (i in 0 until capacity) {
                val bedLabel = "Bed ${('A' + i)}"
                val cvBed = ContentValues().apply {
                    put(KEY_BED_ROOM, cleanRoomNum)
                    put(KEY_BED_LABEL, bedLabel)
                    put(KEY_BED_STATUS, "VACANT")
                }
                db.insertOrThrow(TABLE_BEDS, null, cvBed)
            }

            db.setTransactionSuccessful()
            return true
        } catch (e: SQLiteConstraintException) {
            throw e
        } finally {
            db.endTransaction()
        }
    }

    fun getTickets(residentEmail: String): List<Ticket> {
        val list = mutableListOf<Ticket>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_TICKETS, null, "$KEY_TICKET_EMAIL=?", arrayOf(residentEmail), null, null, "$KEY_TICKET_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Ticket(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TICKET_ID)),
                        residentEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_EMAIL)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_DESC)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_STATUS)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_DATE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAllTickets(): List<Ticket> {
        val list = mutableListOf<Ticket>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_TICKETS, null, null, null, null, null, "$KEY_TICKET_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Ticket(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TICKET_ID)),
                        residentEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_EMAIL)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_DESC)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_STATUS)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_DATE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateTicketStatus(ticketId: Long, newStatus: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TICKET_STATUS, newStatus)
        }
        val count = db.update(TABLE_TICKETS, cv, "$KEY_TICKET_ID=?", arrayOf(ticketId.toString()))
        return count > 0
    }

    fun createTicket(residentEmail: String, title: String, description: String, date: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TICKET_EMAIL, residentEmail)
            put(KEY_TICKET_TITLE, title)
            put(KEY_TICKET_DESC, description)
            put(KEY_TICKET_STATUS, "IN_PROGRESS")
            put(KEY_TICKET_DATE, date)
        }
        val result = db.insert(TABLE_TICKETS, null, cv)
        return result != -1L
    }

    fun getRents(residentEmail: String): List<Rent> {
        val list = mutableListOf<Rent>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_RENTS, null, "$KEY_RENT_EMAIL=?", arrayOf(residentEmail), null, null, "$KEY_RENT_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Rent(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_RENT_ID)),
                        residentEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_EMAIL)),
                        amount = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_AMOUNT)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_STATUS)),
                        dueDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_DUE_DATE)),
                        month = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_MONTH))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun payRent(rentId: Long): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_RENT_STATUS, "PAID")
        }
        val count = db.update(TABLE_RENTS, cv, "$KEY_RENT_ID=?", arrayOf(rentId.toString()))
        return count > 0
    }

    fun getAllNotices(): List<Notice> {
        val list = mutableListOf<Notice>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_NOTICES, null, null, null, null, null, "$KEY_NOTICE_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Notice(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_NOTICE_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_TITLE)),
                        message = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_MESSAGE)),
                        priority = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_PRIORITY)),
                        createdBy = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_CREATED_BY)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_DATE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun createNotice(title: String, message: String, priority: String, createdBy: String, date: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_NOTICE_TITLE, title.trim())
            put(KEY_NOTICE_MESSAGE, message.trim())
            put(KEY_NOTICE_PRIORITY, priority.trim().uppercase())
            put(KEY_NOTICE_CREATED_BY, createdBy.trim())
            put(KEY_NOTICE_DATE, date.trim())
        }
        val result = db.insert(TABLE_NOTICES, null, cv)
        return result != -1L
    }

    fun deleteNotice(noticeId: Long): Boolean {
        val db = this.writableDatabase
        val count = db.delete(TABLE_NOTICES, "$KEY_NOTICE_ID=?", arrayOf(noticeId.toString()))
        return count > 0
    }
}
