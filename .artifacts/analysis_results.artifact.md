# GharSa PG Management - Comprehensive Architecture & Feature Audit

As requested, here is a thorough architectural analysis and feature audit of the GharSa PG Management application conducted by a senior Android architect. No files have been modified.

---

## 1. Module Breakdown & Responsibilities

The project is structured as a multi-module Gradle project with 5 sub-projects:

1. **`:app` (Android App Module - `com.example.gharsa`)**
   - **Responsibility**: Houses the primary Resident portal, authentication flow, guest welcome screen, profile management, room directory, and tenant management screens. Contains its own local `DatabaseHelper` and Retrofit API client.
2. **`:apps:manager` (Android App Module - `com.example.gharsa.manager`)**
   - **Responsibility**: Dedicated Property Manager / Owner portal (`ManagerMainActivity`, `ManagerDashboardScreen`, `ManagerViewModel`). Consumes `:core:database` and `:core:model`.
3. **`:apps:resident` (Android App Module - `com.example.gharsa.resident`)**
   - **Responsibility**: Intended as a dedicated Resident app module. However, it is currently a skeleton containing only an `AndroidManifest.xml` declaring `ResidentMainActivity` with **zero source code files or activities**.
4. **`:core:database` (Android Library Module - `com.example.gharsa.core.database`)**
   - **Responsibility**: Provides shared data persistence (`DatabaseHelper` SQLite helper) and Retrofit networking services (`ApiService`, `RetrofitClient`) used by modular apps.
5. **`:core:model` (Android Library Module - `com.example.gharsa.core.model`)**
   - **Responsibility**: Defines shared domain models and data classes (`UserRole`, `Ticket`, `Rent`, `Tenant`, `RoomResident`, `Room`, `UserResponse`).

---

## 2. Manager & Resident Navigation Flows

- **Resident / Main App (`:app`)**:
  - *Logged Out*: Starts at `LOGIN` (`LoginScreen`) -> can navigate to `SIGN_UP` (`SignUpScreen`), `MOBILE_LOGIN` (`MobileLoginScreen`), or `GUEST_WELCOME` (`GuestWelcomeScreen`).
  - *Logged In*: Transitions to `DASHBOARD` (`DashboardScreen`) based on `authViewModel.isLoggedIn`. From Dashboard, users can navigate to `PROFILE` (`ProfileScreen`), `ROOM_MANAGEMENT` (`RoomManagementScreen`), or `TENANT_MANAGEMENT` (`TenantManagementScreen`, which enforces an explicit Manager role check).
- **Manager App (`:apps:manager`)**:
  - Single activity (`ManagerMainActivity`) hosting `ManagerDashboardScreen`.
  - Unauthenticated state shows a Manager Login / Registration card. Once authenticated as a Manager, it presents a 3-tab BottomNavigation: **Overview**, **Tenants**, and **Rooms**, with floating action buttons for adding tenants and rooms.
- **Resident App (`:apps:resident`)**:
  - Non-functional due to missing activity implementation.

---

## 3. Screen Inventory & XML Layouts

- **UI Framework**: Built almost entirely using **Jetpack Compose** (Declarative UI with Material 3).
- **XML Layouts**:
  - `app/src/main/res/layout/activity_main.xml` (Standard layout container wrapper for Compose activity).
  - No custom view XML layout files exist; all screens are written in Compose (`LoginScreen`, `SignUpScreen`, `DashboardScreen`, `TenantManagementScreen`, `RoomManagementScreen`, `ProfileScreen`, `GuestWelcomeScreen`, `MobileLoginScreen`, `ManagerDashboardScreen`).

---

## 4. Data Layer & Persistence (`DatabaseHelper`, SQLite, Models)

- **Persistence Technology**: Traditional **SQLiteOpenHelper** (`DatabaseHelper`) rather than Room ORM.
- **Database Name**: `GharSaDatabase.db` (Version 1).
- **Tables**:
  - `users`: Stores email (PK), password (SHA-256 hashed), name, role, roomNumber, mobile.
  - `tenants`: Stores email (PK), name, mobile, roomNumber, bedNumber, address, emergencyContact, joiningDate, status (`ACTIVE`/`INACTIVE`), monthlyRent, rentStatus (`PAID`/`PENDING`).
  - `rooms`: Stores id (PK auto-increment), roomNumber (unique), floor, capacity, occupiedCount, rentPerBed, acType (`AC`/`NON_AC`).
  - `tickets`: Stores id (PK), residentEmail, title, description, status (`IN_PROGRESS`/`RESOLVED`), date.
  - `rents`: Stores id (PK), residentEmail, amount, status (`PAID`/`PENDING`), dueDate, month.
- **Architectural Flaw**: There are **two separate `DatabaseHelper` implementations**—one in `:app` and one in `:core:database`.

---

## 5. Authentication & Role-Based Access Control (RBAC)

- **Authentication Methods**: Email/Password and Mobile Number login. Passwords are securely hashed using SHA-256 (`MessageDigest`).
- **Roles**: `RESIDENT` and `MANAGER` (`UserRole` enum).
- **RBAC Enforcement**: Implemented via conditional checks in `MainActivity` (`authViewModel.userRole == UserRole.MANAGER`) and separate app entry points (`:apps:manager`). Unauthorized access triggers toast alerts and fallback navigation.

---

## 6. Core Domain Functionality Audit

- **Room & Bed Management**: Fully implemented. Tracks room capacity, floors, AC types, and calculates available beds (`getNextAvailableBed`).
- **Tenant Management**: Fully implemented. Allows adding, editing, and toggling tenant active/inactive statuses.
- **Rent & Payments**: Fully implemented. Residents can view rent dues and simulate payments (`payRent`), updating statuses instantly.
- **Complaints & Ticketing**: Fully implemented. Residents can submit and track maintenance tickets.

---

## 7. Room Image Upload Functionality

- **Status**: **Not Implemented**.
- There is no support for CameraX, Android Photo Picker, local file storage, or multipart Retrofit upload endpoints for room photos or maintenance attachments.

---

## 8. Notification Implementation

- **Status**: **Partially Implemented (In-App Only)**.
- Notifications are currently restricted to in-app toast messages and state strings (`toastMessage`, `errorMessage`) in ViewModels. There is **no Firebase Cloud Messaging (FCM)** and **no `NotificationCompat` local notification channel** setup.

---

## 9. Missing Functionality, Bugs & Architectural Inconsistencies

1. **Orphaned Module (`:apps:resident`)**: Declares `ResidentMainActivity` in its manifest, but the class does not exist.
2. **Duplicate `DatabaseHelper`**: Identical database helper code exists in both `:app` and `:core:database`, violating DRY principles.
3. **Local-Only SQLite**: No cloud synchronization or real-time multi-device sync between managers and residents.
4. **No Image Uploads or Push Notifications**: Missing media capture/upload and FCM push notifications.

---

## 10. Dependencies & Build Configuration

- **SDKs**: `compileSdk = 37`, `minSdk = 24`, `targetSdk = 37`.
- **Languages & Tooling**: Kotlin 2.0.20, Jetpack Compose compiler plugin.
- **Libraries**: Compose BOM (`2024.04.01`), Material 3, Material Icons Extended, Lifecycle ViewModel Compose, Retrofit 2.9.0 + Gson.

---

## 11. Feature-by-Feature Status Audit Table

| Feature / Component | Status | Notes |
| :--- | :--- | :--- |
| **Authentication (Email/Password & Mobile)** | 🟢 Fully implemented and working | SHA-256 password hashing, pre-seeded accounts working. |
| **Role-Based Access Control (Manager vs. Resident)** | 🟢 Fully implemented and working | Enforced via ViewModel and UI navigation guards. |
| **Manager Portal (`:apps:manager`)** | 🟢 Fully implemented and working | Dedicated app module with Overview, Tenants, and Rooms tabs. |
| **Room & Bed Allocation Management** | 🟢 Fully implemented and working | Tracks room capacity, AC/Non-AC, and bed numbers. |
| **Tenant Lifecycle Management** | 🟢 Fully implemented and working | Add, edit, activate, and deactivate tenants. |
| **Rent Tracking & Payment Simulation** | 🟢 Fully implemented and working | View dues and update payment status (`PAID`/`PENDING`). |
| **Maintenance Ticketing / Complaints** | 🟢 Fully implemented and working | Residents can raise tickets and track status. |
| **Resident App Module (`:apps:resident`)** | 🔴 Broken | Manifest references `ResidentMainActivity`, but class is missing. |
| **Database Architecture (`DatabaseHelper`)** | 🟡 Partially implemented | Uses SQLiteOpenHelper; duplicated in `:app` and `:core:database`. |
| **Room Image / Attachment Upload** | ⚪ Not implemented | No camera or gallery picker / upload logic exists. |
| **Push Notifications (FCM / Local)** | ⚪ Not implemented | Limited to in-app toast messages. |

---

## 12. Inter-Module Dependencies & Architectural Risks

- **Dependency Risk**: `:app` module duplicates logic from `:core:database` and `:core:model` rather than fully depending on them, leading to maintenance divergence.
- **Build Risk**: `:apps:resident` points to a non-existent activity, which will cause compilation/manifest merger issues if built or tested independently.
- **Scalability Risk**: Pure SQLite without cloud synchronization means tenant/rent updates on a manager's device do not propagate to residents in real time.
