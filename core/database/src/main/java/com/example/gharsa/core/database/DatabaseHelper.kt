package com.example.gharsa.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.gharsa.model.*
import java.security.MessageDigest

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "GharSaDatabase.db"
        private const val DATABASE_VERSION = 8

        // Tables
        private const val TABLE_PROPERTIES = "properties"
        private const val TABLE_USERS = "users"
        private const val TABLE_TENANTS = "tenants"
        private const val TABLE_ROOMS = "rooms"
        private const val TABLE_BEDS = "beds"
        private const val TABLE_TICKETS = "tickets"
        private const val TABLE_RENTS = "rents"
        private const val TABLE_PAYMENTS = "payments"
        private const val TABLE_NOTICES = "notices"
        private const val TABLE_NOTIFICATIONS = "notifications"
        private const val TABLE_RESERVATIONS = "reservations"

        // Common
        private const val KEY_ID = "id"
        private const val KEY_PROPERTY_ID = "propertyId"

        // Users
        private const val KEY_USER_EMAIL = "email"
        private const val KEY_USER_PASSWORD = "password"
        private const val KEY_USER_NAME = "name"
        private const val KEY_USER_ROLE = "role"
        private const val KEY_USER_ROOM = "roomNumber"
        private const val KEY_USER_BED = "bedNumber"
        private const val KEY_USER_MOBILE = "mobile"
        private const val KEY_USER_STATUS = "status"
        private const val KEY_USER_FCM_TOKEN = "fcmToken"

        // Properties
        private const val KEY_PROP_NAME = "name"
        private const val KEY_PROP_ADDRESS = "address"
        private const val KEY_PROP_MANAGER_EMAIL = "managerEmail"
        private const val KEY_PROP_TOTAL_ROOMS = "totalRooms"
        private const val KEY_PROP_UPI_ID = "upiId"
        private const val KEY_PROP_PAYEE_NAME = "payeeName"
        private const val KEY_PROP_CONTACT_PHONE = "contactPhone"

        // Tenants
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
        private const val KEY_TENANT_DEPOSIT = "deposit"
        private const val KEY_TENANT_REMARKS = "remarks"
        private const val KEY_IS_DELETED = "isDeleted"

        // Rooms
        private const val KEY_ROOM_NUMBER = "roomNumber"
        private const val KEY_ROOM_FLOOR = "floor"
        private const val KEY_ROOM_CAPACITY = "capacity"
        private const val KEY_ROOM_OCCUPIED = "occupiedCount"
        private const val KEY_ROOM_RENT = "rentPerBed"
        private const val KEY_ROOM_AC = "acType"

        // Beds
        private const val KEY_BED_ROOM = "roomNumber"
        private const val KEY_BED_LABEL = "bedLabel"
        private const val KEY_BED_STATUS = "status"
        private const val KEY_BED_OCCUPANT_EMAIL = "occupantEmail"
        private const val KEY_BED_OCCUPANT_NAME = "occupantName"
        private const val KEY_BED_OCCUPANT_MOBILE = "occupantMobile"

        // Tickets
        private const val KEY_TICKET_ID_STR = "ticketId"
        private const val KEY_TICKET_RESIDENT_EMAIL = "residentEmail"
        private const val KEY_TICKET_RESIDENT_NAME = "residentName"
        private const val KEY_TICKET_ROOM = "roomNumber"
        private const val KEY_TICKET_TITLE = "title"
        private const val KEY_TICKET_DESC = "description"
        private const val KEY_TICKET_CATEGORY = "category"
        private const val KEY_TICKET_IMAGE_URL = "imageUrl"
        private const val KEY_TICKET_STATUS = "status"
        private const val KEY_TICKET_DATE = "date"
        private const val KEY_TICKET_STAFF = "assignedStaff"
        private const val KEY_TICKET_REMARKS = "managerRemarks"

        // Rents
        private const val KEY_RENT_INVOICE_ID = "invoiceId"
        private const val KEY_RENT_RESIDENT_EMAIL = "residentEmail"
        private const val KEY_RENT_RESIDENT_NAME = "residentName"
        private const val KEY_RENT_ROOM = "roomNumber"
        private const val KEY_RENT_AMOUNT = "amount"
        private const val KEY_RENT_STATUS = "status"
        private const val KEY_RENT_DUE_DATE = "dueDate"
        private const val KEY_RENT_MONTH = "month"
        private const val KEY_RENT_UPI_ID = "upiId"
        private const val KEY_RENT_PAYEE_NAME = "payeeName"
        private const val KEY_RENT_CREATED_AT = "createdAt"

        // Payments
        private const val KEY_PAYMENT_ID = "paymentId"
        private const val KEY_PAYMENT_RENT_ID = "rentId"
        private const val KEY_PAYMENT_INVOICE_ID = "invoiceId"
        private const val KEY_PAYMENT_RESIDENT_EMAIL = "residentEmail"
        private const val KEY_PAYMENT_RESIDENT_NAME = "residentName"
        private const val KEY_PAYMENT_AMOUNT = "amount"
        private const val KEY_PAYMENT_TXN_REF = "transactionRef"
        private const val KEY_PAYMENT_UPI_ID = "upiId"
        private const val KEY_PAYMENT_METHOD = "paymentMethod"
        private const val KEY_PAYMENT_STATUS = "status"
        private const val KEY_PAYMENT_PROOF_URL = "proofUrl"
        private const val KEY_PAYMENT_PROOF_TYPE = "proofType"
        private const val KEY_PAYMENT_SUBMIT_DATE = "submissionDate"
        private const val KEY_PAYMENT_VERIFIED_BY = "verifiedBy"
        private const val KEY_PAYMENT_VERIFY_DATE = "verificationDate"
        private const val KEY_PAYMENT_REMARKS = "remarks"

        // Notices
        private const val KEY_NOTICE_ID_STR = "noticeId"
        private const val KEY_NOTICE_TITLE = "title"
        private const val KEY_NOTICE_MESSAGE = "message"
        private const val KEY_NOTICE_PRIORITY = "priority"
        private const val KEY_NOTICE_CREATED_BY = "createdBy"
        private const val KEY_NOTICE_DATE = "date"
        private const val KEY_NOTICE_TARGET_PROP = "targetPropertyId"

        // Notifications
        private const val KEY_NOTIF_USER_ID = "userId"
        private const val KEY_NOTIF_TITLE = "title"
        private const val KEY_NOTIF_BODY = "body"
        private const val KEY_NOTIF_TYPE = "type"
        private const val KEY_NOTIF_TARGET_ID = "targetId"
        private const val KEY_NOTIF_TIMESTAMP = "timestamp"
        private const val KEY_NOTIF_IS_READ = "isRead"

        // Reservations
        private const val KEY_RES_ROOM = "roomNumber"
        private const val KEY_RES_BED = "bedNumber"
        private const val KEY_RES_GUEST = "guestName"
        private const val KEY_RES_MOBILE = "guestMobile"
        private const val KEY_RES_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_PROPERTIES (
                $KEY_ID TEXT PRIMARY KEY,
                $KEY_PROP_NAME TEXT NOT NULL,
                $KEY_PROP_ADDRESS TEXT NOT NULL,
                $KEY_PROP_MANAGER_EMAIL TEXT NOT NULL,
                $KEY_PROP_TOTAL_ROOMS INTEGER NOT NULL,
                $KEY_PROP_UPI_ID TEXT NOT NULL,
                $KEY_PROP_PAYEE_NAME TEXT NOT NULL,
                $KEY_PROP_CONTACT_PHONE TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $KEY_USER_EMAIL TEXT PRIMARY KEY,
                $KEY_USER_PASSWORD TEXT NOT NULL,
                $KEY_USER_NAME TEXT NOT NULL,
                $KEY_USER_ROLE TEXT NOT NULL,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_USER_ROOM TEXT NOT NULL DEFAULT '',
                $KEY_USER_BED TEXT NOT NULL DEFAULT '',
                $KEY_USER_MOBILE TEXT,
                $KEY_USER_STATUS TEXT NOT NULL DEFAULT 'ACTIVE',
                $KEY_USER_FCM_TOKEN TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_TENANTS (
                $KEY_TENANT_EMAIL TEXT PRIMARY KEY,
                $KEY_TENANT_NAME TEXT NOT NULL,
                $KEY_TENANT_MOBILE TEXT NOT NULL,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_TENANT_ROOM TEXT NOT NULL,
                $KEY_TENANT_BED TEXT NOT NULL,
                $KEY_TENANT_ADDRESS TEXT,
                $KEY_TENANT_EMERGENCY TEXT,
                $KEY_TENANT_JOIN_DATE TEXT,
                $KEY_TENANT_STATUS TEXT NOT NULL DEFAULT 'ACTIVE',
                $KEY_TENANT_RENT TEXT NOT NULL,
                $KEY_TENANT_RENT_STATUS TEXT NOT NULL DEFAULT 'PENDING',
                $KEY_TENANT_DEPOSIT TEXT DEFAULT '0',
                $KEY_TENANT_REMARKS TEXT DEFAULT '',
                $KEY_IS_DELETED INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_ROOMS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_ROOM_NUMBER TEXT UNIQUE NOT NULL,
                $KEY_ROOM_FLOOR TEXT NOT NULL,
                $KEY_ROOM_CAPACITY INTEGER NOT NULL,
                $KEY_ROOM_OCCUPIED INTEGER DEFAULT 0,
                $KEY_ROOM_RENT TEXT NOT NULL,
                $KEY_ROOM_AC TEXT NOT NULL,
                $KEY_IS_DELETED INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_BEDS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_BED_ROOM TEXT NOT NULL,
                $KEY_BED_LABEL TEXT NOT NULL,
                $KEY_BED_STATUS TEXT NOT NULL DEFAULT 'VACANT',
                $KEY_BED_OCCUPANT_EMAIL TEXT,
                $KEY_BED_OCCUPANT_NAME TEXT,
                $KEY_BED_OCCUPANT_MOBILE TEXT,
                UNIQUE($KEY_BED_ROOM, $KEY_BED_LABEL)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_TICKETS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_TICKET_ID_STR TEXT UNIQUE NOT NULL,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_TICKET_RESIDENT_EMAIL TEXT NOT NULL,
                $KEY_TICKET_RESIDENT_NAME TEXT DEFAULT '',
                $KEY_TICKET_ROOM TEXT DEFAULT '',
                $KEY_TICKET_TITLE TEXT NOT NULL,
                $KEY_TICKET_DESC TEXT NOT NULL,
                $KEY_TICKET_CATEGORY TEXT DEFAULT 'GENERAL',
                $KEY_TICKET_IMAGE_URL TEXT,
                $KEY_TICKET_STATUS TEXT NOT NULL DEFAULT 'OPEN',
                $KEY_TICKET_DATE TEXT NOT NULL,
                $KEY_TICKET_STAFF TEXT,
                $KEY_TICKET_REMARKS TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_RENTS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_RENT_INVOICE_ID TEXT UNIQUE NOT NULL,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_RENT_RESIDENT_EMAIL TEXT NOT NULL,
                $KEY_RENT_RESIDENT_NAME TEXT DEFAULT '',
                $KEY_RENT_ROOM TEXT DEFAULT '',
                $KEY_RENT_AMOUNT TEXT NOT NULL,
                $KEY_RENT_STATUS TEXT NOT NULL DEFAULT 'PENDING',
                $KEY_RENT_DUE_DATE TEXT NOT NULL,
                $KEY_RENT_MONTH TEXT NOT NULL,
                $KEY_RENT_UPI_ID TEXT DEFAULT 'gharsa.pg@upi',
                $KEY_RENT_PAYEE_NAME TEXT DEFAULT 'GreenLeaf PG Operations',
                $KEY_RENT_CREATED_AT TEXT DEFAULT ''
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_PAYMENTS (
                $KEY_PAYMENT_ID TEXT PRIMARY KEY,
                $KEY_PAYMENT_RENT_ID INTEGER NOT NULL,
                $KEY_PAYMENT_INVOICE_ID TEXT NOT NULL,
                $KEY_PAYMENT_RESIDENT_EMAIL TEXT NOT NULL,
                $KEY_PAYMENT_RESIDENT_NAME TEXT DEFAULT '',
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_PAYMENT_AMOUNT TEXT NOT NULL,
                $KEY_PAYMENT_TXN_REF TEXT NOT NULL,
                $KEY_PAYMENT_UPI_ID TEXT DEFAULT '',
                $KEY_PAYMENT_METHOD TEXT NOT NULL DEFAULT 'UPI_INTENT',
                $KEY_PAYMENT_STATUS TEXT NOT NULL DEFAULT 'SUBMITTED_FOR_VERIFICATION',
                $KEY_PAYMENT_PROOF_URL TEXT,
                $KEY_PAYMENT_PROOF_TYPE TEXT,
                $KEY_PAYMENT_SUBMIT_DATE TEXT NOT NULL,
                $KEY_PAYMENT_VERIFIED_BY TEXT,
                $KEY_PAYMENT_VERIFY_DATE TEXT,
                $KEY_PAYMENT_REMARKS TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_NOTICES (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_NOTICE_ID_STR TEXT UNIQUE NOT NULL,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_NOTICE_TITLE TEXT NOT NULL,
                $KEY_NOTICE_MESSAGE TEXT NOT NULL,
                $KEY_NOTICE_PRIORITY TEXT NOT NULL DEFAULT 'NORMAL',
                $KEY_NOTICE_CREATED_BY TEXT NOT NULL,
                $KEY_NOTICE_DATE TEXT NOT NULL,
                $KEY_NOTICE_TARGET_PROP TEXT NOT NULL DEFAULT 'ALL'
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_NOTIFICATIONS (
                $KEY_ID TEXT PRIMARY KEY,
                $KEY_NOTIF_USER_ID TEXT NOT NULL,
                $KEY_NOTIF_TITLE TEXT NOT NULL,
                $KEY_NOTIF_BODY TEXT NOT NULL,
                $KEY_NOTIF_TYPE TEXT NOT NULL DEFAULT 'GENERAL',
                $KEY_NOTIF_TARGET_ID TEXT,
                $KEY_NOTIF_TIMESTAMP TEXT NOT NULL,
                $KEY_NOTIF_IS_READ INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_RESERVATIONS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_PROPERTY_ID TEXT NOT NULL DEFAULT 'prop_default',
                $KEY_RES_ROOM TEXT NOT NULL,
                $KEY_RES_BED TEXT NOT NULL,
                $KEY_RES_GUEST TEXT NOT NULL,
                $KEY_RES_MOBILE TEXT NOT NULL,
                $KEY_RES_STATUS TEXT NOT NULL DEFAULT 'RESERVED'
            )
        """.trimIndent())

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PROPERTIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TENANTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ROOMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BEDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TICKETS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PAYMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTICES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTIFICATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RESERVATIONS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Seed default Property
        val cvProp = ContentValues().apply {
            put(KEY_ID, "prop_default")
            put(KEY_PROP_NAME, "GreenLeaf PG & Hostel")
            put(KEY_PROP_ADDRESS, "123 University Road, Tech Hub")
            put(KEY_PROP_MANAGER_EMAIL, "manager.rajesh@gharsa.in")
            put(KEY_PROP_TOTAL_ROOMS, 10)
            put(KEY_PROP_UPI_ID, "gharsa.pg@upi")
            put(KEY_PROP_PAYEE_NAME, "GreenLeaf PG Operations")
            put(KEY_PROP_CONTACT_PHONE, "9123456789")
        }
        db.insertWithOnConflict(TABLE_PROPERTIES, null, cvProp, SQLiteDatabase.CONFLICT_REPLACE)

        // Seed default Manager user
        insertUserRaw(db, "manager.rajesh@gharsa.in", "admin123", "Rajesh Manager", "MANAGER", "prop_default", "Office", "", "9123456789")

        // Seed default Rooms
        insertRoomRaw(db, "101", "1st Floor", 2, 2, "6000", "AC")
        insertRoomRaw(db, "102", "1st Floor", 2, 0, "5500", "NON_AC")
        insertRoomRaw(db, "103", "2nd Floor", 3, 0, "5000", "NON_AC")

        // Seed default Tenants
        insertTenantRaw(db, "sneha.roy@example.com", "Sneha Roy", "9876543210", "101", "Bed A", "45 Park Street, City", "9876543299", "01 Jan 2024", "ACTIVE", "6000", "PENDING")
        insertTenantRaw(db, "ananya.sharma@example.com", "Ananya Sharma", "9876543211", "101", "Bed B", "72 Hill View, City", "9876543298", "15 Feb 2024", "ACTIVE", "6000", "PENDING")

        // Seed default Rents
        insertRentRaw(db, "sneha.roy@example.com", "Sneha Roy", "101", "6000", "PENDING", "05 May 2025", "May 2025")
        insertRentRaw(db, "ananya.sharma@example.com", "Ananya Sharma", "101", "6000", "PENDING", "05 May 2025", "May 2025")
    }

    private fun insertRoomRaw(db: SQLiteDatabase, roomNumber: String, floor: String, capacity: Int, occupied: Int, rent: String, acType: String) {
        val cv = ContentValues().apply {
            put(KEY_PROPERTY_ID, "prop_default")
            put(KEY_ROOM_NUMBER, roomNumber)
            put(KEY_ROOM_FLOOR, floor)
            put(KEY_ROOM_CAPACITY, capacity)
            put(KEY_ROOM_OCCUPIED, occupied)
            put(KEY_ROOM_RENT, rent)
            put(KEY_ROOM_AC, acType)
            put(KEY_IS_DELETED, 0)
        }
        db.insertWithOnConflict(TABLE_ROOMS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)

        for (i in 0 until capacity) {
            val bedLabel = "Bed ${('A' + i)}"
            val cvBed = ContentValues().apply {
                put(KEY_BED_ROOM, roomNumber)
                put(KEY_BED_LABEL, bedLabel)
                put(KEY_BED_STATUS, if (i < occupied) "OCCUPIED" else "VACANT")
            }
            db.insertWithOnConflict(TABLE_BEDS, null, cvBed, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    private fun insertTenantRaw(db: SQLiteDatabase, email: String, name: String, mobile: String, room: String, bed: String, address: String, emergency: String, joinDate: String, status: String, rent: String, rentStatus: String) {
        val cv = ContentValues().apply {
            put(KEY_TENANT_EMAIL, email.trim().lowercase())
            put(KEY_TENANT_NAME, name)
            put(KEY_TENANT_MOBILE, mobile)
            put(KEY_PROPERTY_ID, "prop_default")
            put(KEY_TENANT_ROOM, room)
            put(KEY_TENANT_BED, bed)
            put(KEY_TENANT_ADDRESS, address)
            put(KEY_TENANT_EMERGENCY, emergency)
            put(KEY_TENANT_JOIN_DATE, joinDate)
            put(KEY_TENANT_STATUS, status)
            put(KEY_TENANT_RENT, rent)
            put(KEY_TENANT_RENT_STATUS, rentStatus)
            put(KEY_TENANT_DEPOSIT, "0")
            put(KEY_TENANT_REMARKS, "")
            put(KEY_IS_DELETED, 0)
        }
        db.insertWithOnConflict(TABLE_TENANTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)

        val cvUser = ContentValues().apply {
            put(KEY_USER_EMAIL, email.trim().lowercase())
            put(KEY_USER_PASSWORD, hashPassword("pgSuperSecure99!"))
            put(KEY_USER_NAME, name)
            put(KEY_USER_ROLE, "RESIDENT")
            put(KEY_PROPERTY_ID, "prop_default")
            put(KEY_USER_ROOM, room)
            put(KEY_USER_BED, bed)
            put(KEY_USER_MOBILE, mobile)
            put(KEY_USER_STATUS, status)
        }
        db.insertWithOnConflict(TABLE_USERS, null, cvUser, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun insertRentRaw(db: SQLiteDatabase, email: String, name: String, room: String, amount: String, status: String, dueDate: String, month: String) {
        val cv = ContentValues().apply {
            put(KEY_RENT_INVOICE_ID, "INV_${email.replace("@", "_").replace(".", "_")}_${month.replace(" ", "_")}")
            put(KEY_PROPERTY_ID, "prop_default")
            put(KEY_RENT_RESIDENT_EMAIL, email.trim().lowercase())
            put(KEY_RENT_RESIDENT_NAME, name)
            put(KEY_RENT_ROOM, room)
            put(KEY_RENT_AMOUNT, amount)
            put(KEY_RENT_STATUS, status)
            put(KEY_RENT_DUE_DATE, dueDate)
            put(KEY_RENT_MONTH, month)
            put(KEY_RENT_UPI_ID, "gharsa.pg@upi")
            put(KEY_RENT_PAYEE_NAME, "GreenLeaf PG Operations")
            put(KEY_RENT_CREATED_AT, "01 May 2025")
        }
        db.insertWithOnConflict(TABLE_RENTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun insertUserRaw(
        db: SQLiteDatabase,
        email: String,
        pass: String,
        name: String,
        role: String,
        propertyId: String,
        room: String,
        bed: String,
        mobile: String
    ) {
        val cv = ContentValues().apply {
            put(KEY_USER_EMAIL, email.trim().lowercase())
            put(KEY_USER_PASSWORD, hashPassword(pass))
            put(KEY_USER_NAME, name)
            put(KEY_USER_ROLE, role)
            put(KEY_PROPERTY_ID, propertyId)
            put(KEY_USER_ROOM, room)
            put(KEY_USER_BED, bed)
            put(KEY_USER_MOBILE, mobile)
            put(KEY_USER_STATUS, "ACTIVE")
        }
        db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // --- Authentication & Users ---

    fun loginUser(email: String, pass: String): UserResponse? {
        val db = this.readableDatabase
        val hashedPass = hashPassword(pass)
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_PROPERTY_ID, KEY_USER_ROOM, KEY_USER_BED, KEY_USER_MOBILE, KEY_USER_STATUS),
            "$KEY_USER_EMAIL=? AND ($KEY_USER_PASSWORD=? OR $KEY_USER_PASSWORD=?)",
            arrayOf(email.trim().lowercase(), hashedPass, pass),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                propertyId = cursor.getString(3),
                roomNumber = cursor.getString(4),
                bedNumber = cursor.getString(5),
                mobile = cursor.getString(6),
                status = cursor.getString(7)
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
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_PROPERTY_ID, KEY_USER_ROOM, KEY_USER_BED, KEY_USER_MOBILE, KEY_USER_STATUS),
            "$KEY_USER_MOBILE=?",
            arrayOf(cleanMobile),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                propertyId = cursor.getString(3),
                roomNumber = cursor.getString(4),
                bedNumber = cursor.getString(5),
                mobile = cursor.getString(6),
                status = cursor.getString(7)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun getUserByEmail(email: String): UserResponse? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_EMAIL, KEY_USER_NAME, KEY_USER_ROLE, KEY_PROPERTY_ID, KEY_USER_ROOM, KEY_USER_BED, KEY_USER_MOBILE, KEY_USER_STATUS),
            "$KEY_USER_EMAIL=?",
            arrayOf(email.trim().lowercase()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = UserResponse(
                email = cursor.getString(0),
                name = cursor.getString(1),
                role = cursor.getString(2),
                propertyId = cursor.getString(3),
                roomNumber = cursor.getString(4),
                bedNumber = cursor.getString(5),
                mobile = cursor.getString(6),
                status = cursor.getString(7)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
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
        db.update(TABLE_USERS, cv, "$KEY_USER_EMAIL=?", arrayOf(email.trim().lowercase()))
        return getUserByEmail(email)
    }

    fun signUpUser(
        name: String,
        email: String,
        pass: String,
        role: String,
        roomNumber: String,
        mobile: String,
        propertyId: String = "prop_default"
    ): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_USER_EMAIL, email.trim().lowercase())
            put(KEY_USER_PASSWORD, hashPassword(pass))
            put(KEY_USER_NAME, name)
            put(KEY_USER_ROLE, role)
            put(KEY_PROPERTY_ID, propertyId)
            put(KEY_USER_ROOM, roomNumber)
            put(KEY_USER_MOBILE, mobile)
            put(KEY_USER_STATUS, "ACTIVE")
        }
        val result = db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }

    fun resetPasswordByEmail(email: String, newPass: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_USER_PASSWORD, hashPassword(newPass))
        }
        val count = db.update(TABLE_USERS, cv, "$KEY_USER_EMAIL=?", arrayOf(email.trim().lowercase()))
        return count > 0
    }

    fun updateFcmToken(email: String, token: String) {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put(KEY_USER_FCM_TOKEN, token) }
        db.update(TABLE_USERS, cv, "$KEY_USER_EMAIL=?", arrayOf(email.trim().lowercase()))
    }

    fun getTenantByEmail(email: String): Tenant? {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_TENANTS, null, "$KEY_TENANT_EMAIL=?", arrayOf(email.trim().lowercase()), null, null, null)
        return if (cursor.moveToFirst()) {
            val tenant = Tenant(
                email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMAIL)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_NAME)),
                mobile = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_MOBILE)),
                propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ROOM)),
                bedNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_BED)),
                address = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ADDRESS)) ?: "",
                emergencyContact = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMERGENCY)) ?: "",
                joiningDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_JOIN_DATE)) ?: "",
                status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_STATUS)),
                monthlyRent = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT)),
                rentStatus = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT_STATUS)),
                deposit = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_DEPOSIT)) ?: "0",
                remarks = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_REMARKS)) ?: ""
            )
            cursor.close()
            tenant
        } else {
            cursor.close()
            null
        }
    }

    // --- Properties ---

    fun getProperty(propertyId: String = "prop_default"): Property {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_PROPERTIES, null, "$KEY_ID=?", arrayOf(propertyId), null, null, null)
        return if (cursor.moveToFirst()) {
            val prop = Property(
                id = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROP_NAME)),
                address = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROP_ADDRESS)),
                managerEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROP_MANAGER_EMAIL)),
                totalRooms = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROP_TOTAL_ROOMS)),
                upiId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROP_UPI_ID)),
                payeeName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROP_PAYEE_NAME)),
                contactPhone = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROP_CONTACT_PHONE))
            )
            cursor.close()
            prop
        } else {
            cursor.close()
            Property()
        }
    }

    fun updateProperty(property: Property): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_PROP_NAME, property.name)
            put(KEY_PROP_ADDRESS, property.address)
            put(KEY_PROP_MANAGER_EMAIL, property.managerEmail)
            put(KEY_PROP_TOTAL_ROOMS, property.totalRooms)
            put(KEY_PROP_UPI_ID, property.upiId)
            put(KEY_PROP_PAYEE_NAME, property.payeeName)
            put(KEY_PROP_CONTACT_PHONE, property.contactPhone)
        }
        val result = db.update(TABLE_PROPERTIES, cv, "$KEY_ID=?", arrayOf(property.id))
        if (result == 0) {
            cv.put(KEY_ID, property.id)
            return db.insert(TABLE_PROPERTIES, null, cv) != -1L
        }
        return true
    }

    // --- Tenants ---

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
                        propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                        roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ROOM)),
                        bedNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_BED)),
                        address = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_ADDRESS)) ?: "",
                        emergencyContact = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_EMERGENCY)) ?: "",
                        joiningDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_JOIN_DATE)) ?: "",
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_STATUS)),
                        monthlyRent = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT)),
                        rentStatus = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_RENT_STATUS)),
                        deposit = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_DEPOSIT)) ?: "0",
                        remarks = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TENANT_REMARKS)) ?: ""
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun saveTenant(tenant: Tenant): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TENANT_EMAIL, tenant.email.trim().lowercase())
            put(KEY_TENANT_NAME, tenant.name)
            put(KEY_TENANT_MOBILE, tenant.mobile)
            put(KEY_PROPERTY_ID, tenant.propertyId)
            put(KEY_TENANT_ROOM, tenant.roomNumber)
            put(KEY_TENANT_BED, tenant.bedNumber)
            put(KEY_TENANT_ADDRESS, tenant.address)
            put(KEY_TENANT_EMERGENCY, tenant.emergencyContact)
            put(KEY_TENANT_JOIN_DATE, tenant.joiningDate)
            put(KEY_TENANT_STATUS, tenant.status)
            put(KEY_TENANT_RENT, tenant.monthlyRent)
            put(KEY_TENANT_RENT_STATUS, tenant.rentStatus)
            put(KEY_TENANT_DEPOSIT, tenant.deposit)
            put(KEY_TENANT_REMARKS, tenant.remarks)
            put(KEY_IS_DELETED, 0)
        }
        val res = db.insertWithOnConflict(TABLE_TENANTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        if (res != -1L) {
            // Also create/update User table entry
            val cvUser = ContentValues().apply {
                put(KEY_USER_EMAIL, tenant.email.trim().lowercase())
                put(KEY_USER_PASSWORD, hashPassword("tenant123"))
                put(KEY_USER_NAME, tenant.name)
                put(KEY_USER_ROLE, "RESIDENT")
                put(KEY_PROPERTY_ID, tenant.propertyId)
                put(KEY_USER_ROOM, tenant.roomNumber)
                put(KEY_USER_BED, tenant.bedNumber)
                put(KEY_USER_MOBILE, tenant.mobile)
                put(KEY_USER_STATUS, tenant.status)
            }
            db.insertWithOnConflict(TABLE_USERS, null, cvUser, SQLiteDatabase.CONFLICT_IGNORE)
        }
        return res != -1L
    }

    fun softDeactivateTenant(email: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TENANT_STATUS, "DEACTIVATED")
            put(KEY_IS_DELETED, 0)
        }
        val count = db.update(TABLE_TENANTS, cv, "$KEY_TENANT_EMAIL=?", arrayOf(email.trim().lowercase()))
        val cvUser = ContentValues().apply { put(KEY_USER_STATUS, "DEACTIVATED") }
        db.update(TABLE_USERS, cvUser, "$KEY_USER_EMAIL=?", arrayOf(email.trim().lowercase()))
        return count > 0
    }

    // --- Rooms & Beds ---

    fun getAllRooms(): List<Room> {
        val list = mutableListOf<Room>()
        val db = this.readableDatabase
        val activeTenants = getAllTenants().filter { it.status == "ACTIVE" }
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ROOMS WHERE $KEY_IS_DELETED = 0 ORDER BY $KEY_ROOM_NUMBER ASC", null)
        if (cursor.moveToFirst()) {
            do {
                val roomNum = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_NUMBER))
                val beds = getBedsForRoom(roomNum)
                val activeCountInRoom = activeTenants.count { it.roomNumber.trim().equals(roomNum.trim(), ignoreCase = true) }
                list.add(
                    Room(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                        propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                        roomNumber = roomNum,
                        floor = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_FLOOR)),
                        capacity = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ROOM_CAPACITY)),
                        occupiedCount = activeCountInRoom,
                        rentPerBed = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_RENT)),
                        acType = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROOM_AC)),
                        residents = emptyList(),
                        beds = beds
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getBedsForRoom(roomNumber: String): List<BedStatusInfo> {
        val beds = mutableListOf<BedStatusInfo>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_BEDS, null, "$KEY_BED_ROOM=?", arrayOf(roomNumber), null, null, "$KEY_BED_LABEL ASC")
        if (cursor.moveToFirst()) {
            do {
                beds.add(
                    BedStatusInfo(
                        bedNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BED_LABEL)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BED_STATUS)),
                        occupantEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BED_OCCUPANT_EMAIL)),
                        occupantName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BED_OCCUPANT_NAME)),
                        occupantMobile = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BED_OCCUPANT_MOBILE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return beds
    }

    fun saveRoom(room: Room): Boolean {
        return addRoom(
            roomNumber = room.roomNumber,
            floor = room.floor,
            capacity = room.capacity,
            rent = room.rentPerBed,
            acType = room.acType,
            propertyId = room.propertyId
        )
    }

    fun addRoom(roomNumber: String, floor: String, capacity: Int, rent: String, acType: String, propertyId: String = "prop_default"): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_PROPERTY_ID, propertyId)
            put(KEY_ROOM_NUMBER, roomNumber.trim())
            put(KEY_ROOM_FLOOR, floor.trim())
            put(KEY_ROOM_CAPACITY, capacity)
            put(KEY_ROOM_OCCUPIED, 0)
            put(KEY_ROOM_RENT, rent.trim())
            put(KEY_ROOM_AC, acType)
            put(KEY_IS_DELETED, 0)
        }
        val res = db.insertWithOnConflict(TABLE_ROOMS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        if (res != -1L) {
            for (i in 0 until capacity) {
                val label = "Bed ${('A' + i)}"
                val cvBed = ContentValues().apply {
                    put(KEY_BED_ROOM, roomNumber.trim())
                    put(KEY_BED_LABEL, label)
                    put(KEY_BED_STATUS, "VACANT")
                }
                db.insertWithOnConflict(TABLE_BEDS, null, cvBed, SQLiteDatabase.CONFLICT_IGNORE)
            }
        }
        return res != -1L
    }

    fun deleteRoomSafely(roomNumber: String): Pair<Boolean, String> {
        val db = this.writableDatabase
        // Check if any active tenants reside in this room
        val tenantCursor = db.query(TABLE_TENANTS, null, "$KEY_TENANT_ROOM=? AND $KEY_TENANT_STATUS='ACTIVE' AND $KEY_IS_DELETED=0", arrayOf(roomNumber.trim()), null, null, null)
        val activeCount = tenantCursor.count
        tenantCursor.close()

        if (activeCount > 0) {
            return Pair(false, "Cannot delete Room $roomNumber: It currently has $activeCount active resident(s).")
        }

        val cv = ContentValues().apply { put(KEY_IS_DELETED, 1) }
        val count = db.update(TABLE_ROOMS, cv, "$KEY_ROOM_NUMBER=?", arrayOf(roomNumber.trim()))
        return if (count > 0) Pair(true, "Room $roomNumber deleted successfully.") else Pair(false, "Room not found.")
    }

    // --- Tickets ---

    fun getTickets(residentEmail: String?): List<Ticket> {
        val list = mutableListOf<Ticket>()
        val db = this.readableDatabase
        val selection = if (residentEmail.isNullOrBlank()) null else "$KEY_TICKET_RESIDENT_EMAIL=?"
        val selectionArgs = if (residentEmail.isNullOrBlank()) null else arrayOf(residentEmail.trim().lowercase())

        val cursor = db.query(TABLE_TICKETS, null, selection, selectionArgs, null, null, "$KEY_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Ticket(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                        ticketId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_ID_STR)),
                        propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                        residentEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_RESIDENT_EMAIL)),
                        residentName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_RESIDENT_NAME)) ?: "",
                        roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_ROOM)) ?: "",
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_DESC)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_CATEGORY)) ?: "GENERAL",
                        imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_IMAGE_URL)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_STATUS)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_DATE)),
                        assignedStaff = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_STAFF)),
                        managerRemarks = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TICKET_REMARKS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun createTicket(ticket: Ticket): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TICKET_ID_STR, ticket.ticketId)
            put(KEY_PROPERTY_ID, ticket.propertyId)
            put(KEY_TICKET_RESIDENT_EMAIL, ticket.residentEmail.trim().lowercase())
            put(KEY_TICKET_RESIDENT_NAME, ticket.residentName)
            put(KEY_TICKET_ROOM, ticket.roomNumber)
            put(KEY_TICKET_TITLE, ticket.title)
            put(KEY_TICKET_DESC, ticket.description)
            put(KEY_TICKET_CATEGORY, ticket.category)
            put(KEY_TICKET_IMAGE_URL, ticket.imageUrl)
            put(KEY_TICKET_STATUS, ticket.status)
            put(KEY_TICKET_DATE, ticket.date)
            put(KEY_TICKET_STAFF, ticket.assignedStaff)
            put(KEY_TICKET_REMARKS, ticket.managerRemarks)
        }
        return db.insert(TABLE_TICKETS, null, cv) != -1L
    }

    fun updateTicket(ticket: Ticket): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TICKET_TITLE, ticket.title)
            put(KEY_TICKET_DESC, ticket.description)
            put(KEY_TICKET_CATEGORY, ticket.category)
            put(KEY_TICKET_IMAGE_URL, ticket.imageUrl)
            put(KEY_TICKET_STATUS, ticket.status)
            put(KEY_TICKET_STAFF, ticket.assignedStaff)
            put(KEY_TICKET_REMARKS, ticket.managerRemarks)
        }
        return db.update(TABLE_TICKETS, cv, "$KEY_TICKET_ID_STR=? OR $KEY_ID=?", arrayOf(ticket.ticketId, ticket.ticketId)) > 0
    }

    fun updateTicketStatus(ticketId: String, newStatus: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_TICKET_STATUS, newStatus)
        }
        return db.update(TABLE_TICKETS, cv, "$KEY_TICKET_ID_STR=? OR $KEY_ID=?", arrayOf(ticketId, ticketId)) > 0
    }

    // --- Rents & Payments ---

    fun getRents(residentEmail: String?): List<Rent> {
        val list = mutableListOf<Rent>()
        val db = this.readableDatabase
        val selection = if (residentEmail.isNullOrBlank()) null else "$KEY_RENT_RESIDENT_EMAIL=?"
        val selectionArgs = if (residentEmail.isNullOrBlank()) null else arrayOf(residentEmail.trim().lowercase())

        val cursor = db.query(TABLE_RENTS, null, selection, selectionArgs, null, null, "$KEY_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Rent(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                        invoiceId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_INVOICE_ID)),
                        propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                        residentEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_RESIDENT_EMAIL)),
                        residentName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_RESIDENT_NAME)) ?: "",
                        roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_ROOM)) ?: "",
                        amount = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_AMOUNT)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_STATUS)),
                        dueDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_DUE_DATE)),
                        month = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_MONTH)),
                        upiId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_UPI_ID)) ?: "gharsa.pg@upi",
                        payeeName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_PAYEE_NAME)) ?: "GreenLeaf PG Operations",
                        createdAt = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RENT_CREATED_AT)) ?: ""
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun saveRent(rent: Rent): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_RENT_INVOICE_ID, rent.invoiceId)
            put(KEY_PROPERTY_ID, rent.propertyId)
            put(KEY_RENT_RESIDENT_EMAIL, rent.residentEmail.trim().lowercase())
            put(KEY_RENT_RESIDENT_NAME, rent.residentName)
            put(KEY_RENT_ROOM, rent.roomNumber)
            put(KEY_RENT_AMOUNT, rent.amount)
            put(KEY_RENT_STATUS, rent.status)
            put(KEY_RENT_DUE_DATE, rent.dueDate)
            put(KEY_RENT_MONTH, rent.month)
            put(KEY_RENT_UPI_ID, rent.upiId)
            put(KEY_RENT_PAYEE_NAME, rent.payeeName)
            put(KEY_RENT_CREATED_AT, rent.createdAt)
        }
        return db.insertWithOnConflict(TABLE_RENTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE) != -1L
    }

    fun recordPayment(payment: Payment): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_PAYMENT_ID, payment.paymentId)
            put(KEY_PAYMENT_RENT_ID, payment.rentId)
            put(KEY_PAYMENT_INVOICE_ID, payment.invoiceId)
            put(KEY_PAYMENT_RESIDENT_EMAIL, payment.residentEmail.trim().lowercase())
            put(KEY_PAYMENT_RESIDENT_NAME, payment.residentName)
            put(KEY_PROPERTY_ID, payment.propertyId)
            put(KEY_PAYMENT_AMOUNT, payment.amount)
            put(KEY_PAYMENT_TXN_REF, payment.transactionRef)
            put(KEY_PAYMENT_UPI_ID, payment.upiId)
            put(KEY_PAYMENT_METHOD, payment.paymentMethod)
            put(KEY_PAYMENT_STATUS, payment.status)
            put(KEY_PAYMENT_PROOF_URL, payment.proofUrl)
            put(KEY_PAYMENT_PROOF_TYPE, payment.proofType)
            put(KEY_PAYMENT_SUBMIT_DATE, payment.submissionDate)
            put(KEY_PAYMENT_VERIFIED_BY, payment.verifiedBy)
            put(KEY_PAYMENT_VERIFY_DATE, payment.verificationDate)
            put(KEY_PAYMENT_REMARKS, payment.remarks)
        }
        val res = db.insertWithOnConflict(TABLE_PAYMENTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        if (res != -1L) {
            val cvRent = ContentValues().apply { put(KEY_RENT_STATUS, payment.status) }
            db.update(TABLE_RENTS, cvRent, "$KEY_RENT_INVOICE_ID=?", arrayOf(payment.invoiceId))
        }
        return res != -1L
    }

    fun getAllPayments(): List<Payment> {
        val list = mutableListOf<Payment>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_PAYMENTS, null, null, null, null, null, "$KEY_PAYMENT_SUBMIT_DATE DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Payment(
                        paymentId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_ID)),
                        rentId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_PAYMENT_RENT_ID)),
                        invoiceId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_INVOICE_ID)),
                        residentEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_RESIDENT_EMAIL)),
                        residentName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_RESIDENT_NAME)) ?: "",
                        propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                        amount = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_AMOUNT)),
                        transactionRef = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_TXN_REF)),
                        upiId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_UPI_ID)) ?: "",
                        paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_METHOD)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_STATUS)),
                        proofUrl = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_PROOF_URL)),
                        proofType = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_PROOF_TYPE)),
                        submissionDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_SUBMIT_DATE)),
                        verifiedBy = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_VERIFIED_BY)),
                        verificationDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_VERIFY_DATE)),
                        remarks = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_REMARKS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // --- Notices ---

    fun getAllNotices(): List<Notice> {
        val list = mutableListOf<Notice>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NOTICES ORDER BY $KEY_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Notice(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                        noticeId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_ID_STR)),
                        propertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROPERTY_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_TITLE)),
                        message = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_MESSAGE)),
                        priority = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_PRIORITY)),
                        createdBy = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_CREATED_BY)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_DATE)),
                        targetPropertyId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOTICE_TARGET_PROP)) ?: "ALL"
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun saveNotice(notice: Notice): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(KEY_NOTICE_ID_STR, notice.noticeId)
            put(KEY_PROPERTY_ID, notice.propertyId)
            put(KEY_NOTICE_TITLE, notice.title)
            put(KEY_NOTICE_MESSAGE, notice.message)
            put(KEY_NOTICE_PRIORITY, notice.priority)
            put(KEY_NOTICE_CREATED_BY, notice.createdBy)
            put(KEY_NOTICE_DATE, notice.date)
            put(KEY_NOTICE_TARGET_PROP, notice.targetPropertyId)
        }
        return db.insertWithOnConflict(TABLE_NOTICES, null, cv, SQLiteDatabase.CONFLICT_REPLACE) != -1L
    }

    fun deleteNotice(noticeId: String): Boolean {
        val db = this.writableDatabase
        return db.delete(TABLE_NOTICES, "$KEY_NOTICE_ID_STR=?", arrayOf(noticeId)) > 0
    }
}
