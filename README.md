# GHARSA – FULLY FUNCTIONAL PG & HOSTEL MANAGEMENT SYSTEM

**GharSa** is a production-style, dual-application Android management system built using **Kotlin**, **Jetpack Compose**, **Material 3**, **Firebase (Authentication, Firestore, Storage, Cloud Messaging)**, and **SQLite (Local Offline Caching)**.

---

## 📱 DUAL APPLICATION SYSTEM ARCHITECTURE

The project is structured into two dedicated Android applications and shared core libraries:

```
Gharsa Project Root
├── :app (GharSa Resident App) - Package: com.example.gharsa
├── :apps:manager (GharSa Manager App) - Package: com.example.gharsa.manager
├── :core:model (Shared Core Data Models)
└── :core:database (Shared SQLite & Firestore Synchronization Repository)
```

---

## 🔑 KEY FEATURES & FUNCTIONALITY

### 1. Role Isolation & Authentication
- **Resident App (`:app`)**: Dedicated portal for tenants/residents. Blocks logins from Manager role accounts with a clear role-mismatch error.
- **Manager App (`:apps:manager`)**: Dedicated portal for property owners and managers. Blocks logins from Resident role accounts.
- **Session Restoration**: Session state saved in `SharedPreferences`. App restarts automatically restore authenticated active sessions.
- **Password Reset**: OTP-based password reset workflow updating Firestore `users` collection and local database.
- **Deactivation Protection**: Deactivated or inactive tenant accounts are blocked from accessing the system.

### 2. Manager Application Capabilities
- **Property Management**: Configure property details, name, address, total rooms, UPI VPA ID, Payee merchant name, and emergency contact phone.
- **Room & Bed Allocation**: Add rooms with AC/Non-AC types, floor info, capacity, and rent rates. Visual bed grid (`Bed A`, `Bed B`, etc.) with occupancy status (`VACANT`, `OCCUPIED`).
- **Safe Room Deletion**: Prevents deletion of rooms that currently house active residents.
- **Resident Lifecycle**: Onboard tenants with full contact details, emergency contacts, room & bed assignments, monthly rent, and security deposit. Soft-deactivate or vacate tenants without destroying historical records.
- **Maintenance Operations**: View tickets raised by residents, assign status (`IN_PROGRESS`, `RESOLVED`, `REJECTED`, `CLOSED`), and add manager remarks.
- **Notice Board**: Publish announcements targeting specific properties or all tenants. Edit and delete notices.
- **Rent Generation & Verification**: 1-click monthly rent invoice generation for all active tenants. Review submitted UPI payment proofs and approve (`VERIFIED`) or reject (`REJECTED`) with audit remarks. Record manual cash payments.

### 3. Resident Application Capabilities
- **Authenticated Dashboard**: Displays resident's active stay details, room/bed assignment, rent status, and notice board.
- **Profile Management**: View and update profile details (Name, Mobile, Password, Emergency Contact).
- **Maintenance Tickets**: Raise maintenance tickets with category (`PLUMBING`, `ELECTRICAL`, `INTERNET`, `CLEANING`, `OTHER`) and optional photo attachments. Edit or cancel eligible tickets (`status == "OPEN"`). View manager remarks and status updates.
- **Rent Invoicing & Real UPI Payment**: View billing month, due date, outstanding dues, and UPI payment details. Click **"Pay Rent via UPI"** to launch external UPI applications (Google Pay, PhonePe, Paytm, BHIM) with constructed `upi://pay?pa=...&am=...&tr=...` URIs. Attach receipt photos or PDF proofs for manager verification.

### 4. Real-time Firebase & Offline Caching Synchronization
- Unified repository layer in `:core:database` (`DatabaseHelper` + `FirestoreSyncManager`).
- When online, Firestore `SnapshotListener`s keep UI screens updated in real time.
- When offline, local SQLite database caches operations seamlessly.

### 5. Push Notifications (FCM)
- FCM token registration and synchronization to Firestore `notificationTokens/{userId}`.
- `GharSaFirebaseMessagingService` creates high-importance Android Notification Channels and triggers status bar alerts on ticket status changes, new notices, and rent verification updates.

### 6. Android Phone Permissions & Media Attachments
- Runtime permission handlers for `POST_NOTIFICATIONS` (Android 13+) and `CAMERA`.
- Camera photo capture via `FileProvider` (`com.example.gharsa.fileprovider`).
- Photo Picker (`PickVisualMedia`) for gallery selection and Document Picker (`GetContent`) for PDF receipts.
- Graceful permission denial handling with direct link to App Settings.

---

## 🔒 SECURITY & RULES

- **Firestore Security Rules (`firestore.rules`)**: Role and document ownership-based access control. Residents read/write only their own records; Managers access authorized property records.
- **Storage Security Rules (`storage.rules`)**: Restricts file uploads to image MIME types and PDF documents up to 10MB.

---

## 🧪 TEST CREDENTIALS

| Role | Application | Email / Login ID | Password |
| :--- | :--- | :--- | :--- |
| **Manager** | GharSa Manager App (`:apps:manager`) | `manager.rajesh@gharsa.in` | `admin123` |
| **Resident A** | GharSa Resident App (`:app`) | `sneha.roy@example.com` | `pgSuperSecure99!` |
| **Resident B** | GharSa Resident App (`:app`) | `ananya.sharma@example.com` | `tenant123` |

---

## 🛠️ BUILD & SETUP INSTRUCTIONS

1. Open project in **Android Studio**.
2. Sync Gradle dependencies:
   ```bash
   ./gradlew sync
   ```
3. Build both applications:
   ```bash
   ./gradlew assembleDebug
   ```
4. Run Unit Tests:
   ```bash
   ./gradlew app:testDebugUnitTest
   ```
