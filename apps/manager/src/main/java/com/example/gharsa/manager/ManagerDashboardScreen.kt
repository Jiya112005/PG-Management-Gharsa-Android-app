package com.example.gharsa.manager

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gharsa.model.Notice
import com.example.gharsa.model.Room
import com.example.gharsa.model.Tenant
import com.example.gharsa.model.Ticket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerDashboardScreen(viewModel: ManagerViewModel = viewModel()) {
    val context = LocalContext.current
    val user = viewModel.currentUser

    LaunchedEffect(viewModel.toastMessage) {
        viewModel.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            viewModel.clearToast()
        }
    }

    if (user == null) {
        // Login / Sign Up View
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (viewModel.isSignUpMode) "Register Manager" else "GharSa Manager Portal",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (viewModel.isSignUpMode) "Create a new property manager account" else "Property Owner & Manager Access",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        if (viewModel.isSignUpMode) {
                            OutlinedTextField(
                                value = viewModel.signUpName,
                                onValueChange = { viewModel.signUpName = it },
                                label = { Text("Full Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = viewModel.signUpEmail,
                                onValueChange = { viewModel.signUpEmail = it },
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = viewModel.signUpMobile,
                                onValueChange = { viewModel.signUpMobile = it },
                                label = { Text("Mobile Number") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = viewModel.signUpPassword,
                                onValueChange = { viewModel.signUpPassword = it },
                                label = { Text("Password") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
                            )
                        } else {
                            OutlinedTextField(
                                value = viewModel.emailInput,
                                onValueChange = { viewModel.emailInput = it },
                                label = { Text("Manager Email") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = viewModel.passwordInput,
                                onValueChange = { viewModel.passwordInput = it },
                                label = { Text("Password") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
                            )
                        }

                        if (viewModel.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = viewModel.errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp
                            )
                        }

                        if (viewModel.toastMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = viewModel.toastMessage!!,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (viewModel.isSignUpMode) {
                                    viewModel.signUpManager()
                                } else {
                                    viewModel.login(viewModel.emailInput, viewModel.passwordInput)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (viewModel.isSignUpMode) "Register Manager" else "Login as Manager", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = {
                            viewModel.isSignUpMode = !viewModel.isSignUpMode
                            viewModel.clearError()
                        }) {
                            Text(if (viewModel.isSignUpMode) "Already have an account? Login" else "Don't have an account? Register Manager")
                        }
                    }
                }
            }
        }
        return
    }

    // Dashboard Main View
    var selectedTab by remember { mutableStateOf(0) }
    var showAddTenantDialog by remember { mutableStateOf(false) }
    var showAddRoomDialog by remember { mutableStateOf(false) }
    var selectedRoomForEdit by remember { mutableStateOf<Room?>(null) }
    var showAddNoticeDialog by remember { mutableStateOf(false) }
    var showGenerateRentDialog by remember { mutableStateOf(false) }
    var showRecordCashDialog by remember { mutableStateOf(false) }
    var showUpiSettingsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("GharSa Manager", fontWeight = FontWeight.Bold)
                        Text("Welcome, ${user.name}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                    actions = {
                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                        label = { Text("Overview", fontSize = 10.sp, maxLines = 1) },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.People, contentDescription = null) },
                        label = { Text("Tenants", fontSize = 10.sp, maxLines = 1) },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.MeetingRoom, contentDescription = null) },
                        label = { Text("Rooms", fontSize = 10.sp, maxLines = 1) },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                        label = { Text("Notices", fontSize = 10.sp, maxLines = 1) },
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Build, contentDescription = null) },
                        label = { Text("Tickets", fontSize = 10.sp, maxLines = 1) },
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        label = { Text("Rent", fontSize = 10.sp, maxLines = 1) },
                        selected = selectedTab == 5,
                        onClick = { selectedTab = 5 }
                    )
                }
            },
            floatingActionButton = {
                if (selectedTab == 1) {
                    FloatingActionButton(onClick = {
                        viewModel.clearError()
                        showAddTenantDialog = true
                    }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Tenant")
                    }
                } else if (selectedTab == 2) {
                    FloatingActionButton(onClick = {
                        viewModel.clearError()
                        showAddRoomDialog = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Room")
                    }
                } else if (selectedTab == 3) {
                    FloatingActionButton(onClick = {
                        viewModel.clearError()
                        showAddNoticeDialog = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Post Notice")
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                when (selectedTab) {
                    0 -> OverviewTab(viewModel.tenants, viewModel.rooms)
                    1 -> TenantsTab(viewModel.tenants) { email, status -> viewModel.updateTenantStatus(email, status) }
                    2 -> RoomsTab(
                        rooms = viewModel.rooms,
                        onEditRoom = { selectedRoomForEdit = it },
                        onDeleteRoom = { roomNumber -> viewModel.deleteRoomSafely(roomNumber) }
                    )
                    3 -> NoticesTab(viewModel.notices) { noticeId -> viewModel.deleteNotice(noticeId) }
                    4 -> TicketsTab(viewModel.tickets) { ticketId, status -> viewModel.updateTicketStatus(ticketId, status) }
                    5 -> PaymentsAndRentTab(
                        property = viewModel.property,
                        rents = viewModel.rents,
                        payments = viewModel.payments,
                        onGenerateRentClick = { showGenerateRentDialog = true },
                        onRecordCashClick = { showRecordCashDialog = true },
                        onUpiSettingsClick = { showUpiSettingsDialog = true },
                        onVerifyPayment = { paymentId, invoiceId, isApproved, remarks ->
                            viewModel.verifyPayment(paymentId, invoiceId, isApproved, remarks)
                        }
                    )
                }
            }
        }

        // Add Tenant Dialog
        if (showAddTenantDialog) {
            AddTenantDialog(
                rooms = viewModel.rooms,
                errorMessage = viewModel.errorMessage,
                onClearError = { viewModel.clearError() },
                onDismiss = {
                    viewModel.clearError()
                    showAddTenantDialog = false
                },
                onSubmit = { name, phone, email, address, emergency, joinDate, room, bed, rent ->
                    val added = viewModel.addTenant(name, phone, email, address, emergency, joinDate, room, bed, rent)
                    if (added) {
                        showAddTenantDialog = false
                    }
                }
            )
        }

        // Add Room Dialog
        if (showAddRoomDialog) {
            AddRoomDialog(
                errorMessage = viewModel.errorMessage,
                onClearError = { viewModel.clearError() },
                onDismiss = {
                    viewModel.clearError()
                    showAddRoomDialog = false
                },
                onSubmit = { roomNum, floor, cap, rent, ac ->
                    val added = viewModel.addRoom(roomNum, floor, cap, rent, ac)
                    if (added && viewModel.errorMessage == null) {
                        showAddRoomDialog = false
                    }
                }
            )
        }

        // Post Notice Dialog
        if (showAddNoticeDialog) {
            AddNoticeDialog(
                errorMessage = viewModel.errorMessage,
                onClearError = { viewModel.clearError() },
                onDismiss = {
                    viewModel.clearError()
                    showAddNoticeDialog = false
                },
                onSubmit = { title, message, priority ->
                    val posted = viewModel.createNotice(title, message, priority)
                    if (posted) {
                        showAddNoticeDialog = false
                    }
                }
            )
        }

        // Generate Rent Dialog
        if (showGenerateRentDialog) {
            GenerateRentDialog(
                onDismiss = { showGenerateRentDialog = false },
                onSubmit = { month, dueDate ->
                    viewModel.generateMonthlyRent(month, dueDate)
                    showGenerateRentDialog = false
                }
            )
        }

        // Record Cash Payment Dialog
        if (showRecordCashDialog) {
            RecordCashPaymentDialog(
                tenants = viewModel.tenants,
                onDismiss = { showRecordCashDialog = false },
                onSubmit = { email, amount, month, remarks ->
                    viewModel.recordManualPayment(email, amount, month, remarks)
                    showRecordCashDialog = false
                }
            )
        }

        // UPI Settings Dialog
        if (showUpiSettingsDialog) {
            UpiSettingsDialog(
                currentUpiId = viewModel.property.upiId,
                currentPayeeName = viewModel.property.payeeName,
                currentPhone = viewModel.property.contactPhone,
                onDismiss = { showUpiSettingsDialog = false },
                onSubmit = { upiId, payee, phone ->
                    viewModel.updatePropertyUpi(upiId, payee, phone)
                    showUpiSettingsDialog = false
                }
            )
        }

        // Edit Room Dialog
        if (selectedRoomForEdit != null) {
            EditRoomDialog(
                room = selectedRoomForEdit!!,
                errorMessage = viewModel.errorMessage,
                onClearError = { viewModel.clearError() },
                onDismiss = {
                    viewModel.clearError()
                    selectedRoomForEdit = null
                },
                onSubmit = { roomNumber, floor, capacity, rent, ac ->
                    val updated = viewModel.editRoom(selectedRoomForEdit!!.roomNumber, roomNumber, floor, capacity, rent, ac)
                    if (updated && viewModel.errorMessage == null) {
                        selectedRoomForEdit = null
                    }
                }
            )
        }
    }

@Composable
fun OverviewTab(tenants: List<Tenant>, rooms: List<Room>) {
    val totalRooms = rooms.size
    val totalBeds = rooms.sumOf { it.capacity }
    val occupiedBeds = rooms.sumOf { it.occupiedCount }
    val activeTenants = tenants.count { it.status == "ACTIVE" }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Property Summary", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total Rooms", totalRooms.toString(), Icons.Default.MeetingRoom, Modifier.weight(1f))
                StatCard("Active Tenants", activeTenants.toString(), Icons.Default.People, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Bed Occupancy", "$occupiedBeds / $totalBeds", Icons.Default.Bed, Modifier.weight(1f))
                StatCard("Pending Rents", tenants.count { it.rentStatus == "PENDING" }.toString(), Icons.Default.Payment, Modifier.weight(1f))
            }
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Recent Tenants", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        items(tenants.take(5)) { tenant ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(tenant.name, fontWeight = FontWeight.Bold)
                        Text("Room ${tenant.roomNumber} (${tenant.bedNumber}) • Ph: ${tenant.mobile}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Badge(containerColor = if (tenant.status == "ACTIVE") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer) {
                        Text(tenant.status, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TenantsTab(tenants: List<Tenant>, onStatusChange: (String, String) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("All Tenants (${tenants.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        items(tenants) { tenant ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(tenant.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("₹${tenant.monthlyRent}/mo", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Email: ${tenant.email}", fontSize = 13.sp)
                    Text("Phone: ${tenant.mobile}", fontSize = 13.sp)
                    Text("Room: ${tenant.roomNumber} - ${tenant.bedNumber}", fontSize = 13.sp)
                    Text("Emergency: ${tenant.emergencyContact}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onStatusChange(tenant.email, if (tenant.status == "ACTIVE") "DEACTIVATED" else "ACTIVE") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tenant.status == "ACTIVE") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Text(
                                text = if (tenant.status == "ACTIVE") "Deactivate Tenant" else "Activate Tenant",
                                color = if (tenant.status == "ACTIVE") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomsTab(
    rooms: List<Room>,
    onEditRoom: (Room) -> Unit,
    onDeleteRoom: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Rooms Directory (${rooms.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        items(rooms) { room ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Room ${room.roomNumber} (${room.floor})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Capacity: ${room.capacity} | Active: ${room.occupiedCount} | ₹${room.rentPerBed}/bed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(room.acType, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onEditRoom(room) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Room", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { onDeleteRoom(room.roomNumber) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Room", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Bed Occupancy Map:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))

                    val bedsToDisplay = if (room.beds.isNotEmpty()) {
                        room.beds
                    } else {
                        val roomResidents = room.residents
                        (0 until room.capacity).map { idx ->
                            val bedName = "Bed ${('A' + idx)}"
                            val occupant = roomResidents.firstOrNull { it.bedNumber.trim().equals(bedName, ignoreCase = true) }
                            com.example.gharsa.model.BedStatusInfo(
                                bedNumber = bedName,
                                status = if (occupant != null) "OCCUPIED" else "VACANT",
                                occupantName = occupant?.name,
                                occupantMobile = occupant?.mobile
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        bedsToDisplay.forEach { bed ->
                            val (badgeBg, badgeFg) = when (bed.status) {
                                "OCCUPIED" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
                                "NOTICE_PERIOD" -> Color(0xFFFFE0B2) to Color(0xFFE65100)
                                "RESERVED" -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
                                else -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                            }
                            Surface(
                                color = badgeBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(bed.bedNumber, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeFg)
                                    Text(bed.status, fontSize = 9.sp, fontWeight = FontWeight.Medium, color = badgeFg)
                                    val occupant = bed.occupantName
                                    if (occupant != null) {
                                        Text(occupant, fontSize = 9.sp, color = badgeFg, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (room.residents.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Active Residents:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        room.residents.forEach { res ->
                            Text("• ${res.name} (${res.bedNumber}) - ${res.mobile}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddTenantDialog(
    rooms: List<Room>,
    errorMessage: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var emergency by remember { mutableStateOf("") }
    var joinDate by remember { mutableStateOf("2024-04-01") }
    var roomNumber by remember { mutableStateOf(rooms.firstOrNull()?.roomNumber ?: "101") }
    var bedNumber by remember { mutableStateOf("Bed A") }
    var monthlyRent by remember { mutableStateOf("6000") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val occupiedBy = remember(rooms, roomNumber, bedNumber) {
        rooms.firstOrNull { it.roomNumber.trim().equals(roomNumber.trim(), ignoreCase = true) }
            ?.residents
            ?.firstOrNull { it.bedNumber.trim().equals(bedNumber.trim(), ignoreCase = true) }
    }

    val activeWarning = errorMessage
        ?: validationError
        ?: occupiedBy?.let {
            "Warning: Room ${roomNumber.trim()} (${bedNumber.trim()}) is already allocated to ${it.name}."
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Tenant") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (activeWarning != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = activeWarning,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            validationError = null
                        },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            validationError = null
                        },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = roomNumber,
                        onValueChange = {
                            roomNumber = it
                            validationError = null
                            onClearError()
                        },
                        label = { Text("Room Number") },
                        isError = occupiedBy != null || errorMessage != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = bedNumber,
                        onValueChange = {
                            bedNumber = it
                            validationError = null
                            onClearError()
                        },
                        label = { Text("Bed Number (e.g. Bed A)") },
                        isError = occupiedBy != null || errorMessage != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item { OutlinedTextField(value = monthlyRent, onValueChange = { monthlyRent = it }, label = { Text("Monthly Rent") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = emergency, onValueChange = { emergency = it }, label = { Text("Emergency Contact") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth()) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank() || phone.isBlank() || roomNumber.isBlank() || bedNumber.isBlank()) {
                    validationError = "Please enter Full Name, Mobile Number, Room Number, and Bed Number."
                } else {
                    validationError = null
                    onSubmit(name, phone, email, address, emergency, joinDate, roomNumber, bedNumber, monthlyRent)
                }
            }) {
                Text("Add Tenant")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddRoomDialog(
    errorMessage: String? = null,
    onClearError: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, String, String) -> Unit
) {
    var roomNum by remember { mutableStateOf("") }
    var floor by remember { mutableStateOf("1st Floor") }
    var capacityText by remember { mutableStateOf("2") }
    var rent by remember { mutableStateOf("6000") }
    var acType by remember { mutableStateOf("AC") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val displayError = errorMessage ?: validationError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Room", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (displayError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = displayError,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = roomNum,
                    onValueChange = {
                        roomNum = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("Room Number (e.g. 101) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = floor,
                    onValueChange = {
                        floor = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("Floor (e.g. 1st Floor)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = {
                        capacityText = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("Total Beds / Capacity (1-10) *") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rent,
                    onValueChange = {
                        rent = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("Rent Per Bed (₹) *") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = acType,
                    onValueChange = {
                        acType = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("AC Type (AC / NON_AC)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Live Bed Preview
                val parsedCap = capacityText.toIntOrNull()
                val isCapValid = parsedCap != null && parsedCap in 1..10

                Text(
                    text = "Generated Beds Preview:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isCapValid) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 0 until parsedCap) {
                            val bedName = "Bed ${('A' + i)}"
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE8F5E9)
                            ) {
                                Text(
                                    text = bedName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Enter capacity between 1 and 10 to preview beds",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cap = capacityText.toIntOrNull()
                    val rentVal = rent.toDoubleOrNull()
                    if (roomNum.isBlank()) {
                        validationError = "Room number is required."
                    } else if (cap == null || cap !in 1..10) {
                        validationError = "Capacity must be between 1 and 10."
                    } else if (rentVal == null || rentVal <= 0) {
                        validationError = "Rent per bed must be a positive number greater than 0."
                    } else {
                        validationError = null
                        onSubmit(roomNum, floor, cap, rent, acType)
                    }
                }
            ) {
                Text("Create Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun NoticesTab(notices: List<Notice>, onDelete: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Notice Board (${notices.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        if (notices.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No notices posted yet. Tap + to publish an announcement.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(notices) { notice ->
                val isUrgent = notice.priority.equals("URGENT", ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUrgent) {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isUrgent) Icons.Default.Warning else Icons.Default.Campaign,
                                    contentDescription = null,
                                    tint = if (isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = notice.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Badge(
                                    containerColor = if (isUrgent) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    }
                                ) {
                                    Text(
                                        text = notice.priority,
                                        color = if (isUrgent) {
                                            MaterialTheme.colorScheme.onError
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp
                                    )
                                }
                                IconButton(onClick = { onDelete(if (notice.noticeId.isNotBlank()) notice.noticeId else notice.id.toString()) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Notice",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = notice.message, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Posted by ${notice.createdBy} • ${notice.date}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddNoticeDialog(
    errorMessage: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("NORMAL") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val activeError = errorMessage ?: validationError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post New Notice") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (activeError != null) {
                    Text(
                        text = activeError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("Notice Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        validationError = null
                        onClearError()
                    },
                    label = { Text("Notice Message") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Priority", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = priority == "NORMAL",
                        onClick = { priority = "NORMAL" },
                        label = { Text("NORMAL") }
                    )
                    FilterChip(
                        selected = priority == "URGENT",
                        onClick = { priority = "URGENT" },
                        label = { Text("URGENT") }
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() || message.isBlank()) {
                    validationError = "Please enter both Notice Title and Notice Message."
                } else {
                    validationError = null
                    onSubmit(title, message, priority)
                }
            }) {
                Text("Post Notice")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TicketsTab(tickets: List<Ticket>, onStatusChange: (String, String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Maintenance Tickets (${tickets.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        if (tickets.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No maintenance tickets raised by residents yet.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(tickets) { ticket ->
                val ticketKey = if (ticket.ticketId.isNotBlank()) ticket.ticketId else ticket.id.toString()
                val isResolved = ticket.status.equals("RESOLVED", ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isResolved) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = ticket.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Badge(
                                containerColor = if (isResolved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.error
                            ) {
                                Text(
                                    text = ticket.status,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    color = if (isResolved) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onError
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Resident: ${ticket.residentEmail}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = ticket.description, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = ticket.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (ticket.status != "IN_PROGRESS") {
                                    Button(onClick = { onStatusChange(ticketKey, "IN_PROGRESS") }, modifier = Modifier.height(32.dp)) {
                                        Text("In Progress", fontSize = 11.sp)
                                    }
                                }
                                if (ticket.status != "RESOLVED") {
                                    Button(onClick = { onStatusChange(ticketKey, "RESOLVED") }, modifier = Modifier.height(32.dp)) {
                                        Text("Resolve", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentsAndRentTab(
    property: com.example.gharsa.model.Property,
    rents: List<com.example.gharsa.model.Rent>,
    payments: List<com.example.gharsa.model.Payment>,
    onGenerateRentClick: () -> Unit,
    onRecordCashClick: () -> Unit,
    onUpiSettingsClick: () -> Unit,
    onVerifyPayment: (paymentId: String, invoiceId: String, isApproved: Boolean, remarks: String?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("UPI Payment Config", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("UPI ID: ${property.upiId}", fontSize = 13.sp)
                            Text("Payee: ${property.payeeName}", fontSize = 13.sp)
                        }
                        IconButton(onClick = onUpiSettingsClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit UPI Settings")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onGenerateRentClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate Rent", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onRecordCashClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Record Cash", fontSize = 12.sp)
                }
            }
        }

        item {
            Text("Submitted Payments for Verification (${payments.count { it.status == "SUBMITTED_FOR_VERIFICATION" }})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        val pendingPayments = payments.filter { it.status == "SUBMITTED_FOR_VERIFICATION" }
        if (pendingPayments.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No pending payment verifications.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(pendingPayments) { payment ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("₹${payment.amount}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                            Badge { Text(payment.status) }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Resident: ${payment.residentEmail}", fontSize = 13.sp)
                        Text("Txn Ref: ${payment.transactionRef}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Method: ${payment.paymentMethod} • Date: ${payment.submissionDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!payment.proofUrl.isNullOrBlank()) {
                            Text("Proof: Attached (${payment.proofType ?: "Receipt"})", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onVerifyPayment(payment.paymentId, payment.invoiceId, true, "Verified by Manager") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Text("Approve & Mark Paid")
                            }
                            OutlinedButton(
                                onClick = { onVerifyPayment(payment.paymentId, payment.invoiceId, false, "Invalid Transaction Reference") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("All Rent Invoices (${rents.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        if (rents.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No rent invoices generated yet. Tap 'Generate Rent' above to create invoices for active tenants.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(rents) { rent ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rent.residentName.ifBlank { rent.residentEmail }} • Room ${rent.roomNumber}", fontWeight = FontWeight.Bold, maxLines = 1)
                            Text("Month: ${rent.month} • Due: ${rent.dueDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            Text("Invoice ID: ${rent.invoiceId}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline, maxLines = 1)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${rent.amount}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                            val isPaid = rent.status == "PAID" || rent.status == "VERIFIED"
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            ) {
                                Text(
                                    rent.status,
                                    color = if (isPaid) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GenerateRentDialog(
    onDismiss: () -> Unit,
    onSubmit: (month: String, dueDate: String) -> Unit
) {
    var month by remember { mutableStateOf("May 2025") }
    var dueDate by remember { mutableStateOf("05 May 2025") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Generate Monthly Rent") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Generate rent invoices for all ACTIVE tenants for the selected billing month.", fontSize = 13.sp)
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it },
                    label = { Text("Billing Month (e.g., May 2025)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date (e.g., 05 May 2025)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(month, dueDate) }) {
                Text("Generate Invoices")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun RecordCashPaymentDialog(
    tenants: List<Tenant>,
    onDismiss: () -> Unit,
    onSubmit: (email: String, amount: String, month: String, remarks: String) -> Unit
) {
    var email by remember { mutableStateOf(tenants.firstOrNull()?.email ?: "") }
    var amount by remember { mutableStateOf("6000") }
    var month by remember { mutableStateOf("May 2025") }
    var remarks by remember { mutableStateOf("Paid via cash at office") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Cash / Offline Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Tenant Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it },
                    label = { Text("Month") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Manager Remarks / Audit Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(email, amount, month, remarks) }) {
                Text("Record Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UpiSettingsDialog(
    currentUpiId: String,
    currentPayeeName: String,
    currentPhone: String,
    onDismiss: () -> Unit,
    onSubmit: (upiId: String, payee: String, phone: String) -> Unit
) {
    var upiId by remember { mutableStateOf(currentUpiId) }
    var payee by remember { mutableStateOf(currentPayeeName) }
    var phone by remember { mutableStateOf(currentPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Property UPI Config") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Configure the official UPI payment gateway details displayed to residents during rent payment.", fontSize = 13.sp)
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID / VPA (e.g., gharsa.pg@upi)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = payee,
                    onValueChange = { payee = it },
                    label = { Text("Payee Merchant Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Property Contact Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(upiId, payee, phone) }) {
                Text("Save UPI Config")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditRoomDialog(
    room: Room,
    errorMessage: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (roomNumber: String, floor: String, capacity: Int, rentPerBed: String, acType: String) -> Unit
) {
    var roomNumber by remember { mutableStateOf(room.roomNumber) }
    var floor by remember { mutableStateOf(room.floor) }
    var capacityText by remember { mutableStateOf(room.capacity.toString()) }
    var rentText by remember { mutableStateOf(room.rentPerBed) }
    var acType by remember { mutableStateOf(room.acType) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val activeError = errorMessage ?: validationError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Room ${room.roomNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (activeError != null) {
                    Text(text = activeError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it; validationError = null; onClearError() },
                    label = { Text("Room Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = floor,
                    onValueChange = { floor = it; validationError = null; onClearError() },
                    label = { Text("Floor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it; validationError = null; onClearError() },
                    label = { Text("Capacity (Beds)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rentText,
                    onValueChange = { rentText = it; validationError = null; onClearError() },
                    label = { Text("Rent Per Bed (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("AC Type:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    FilterChip(selected = acType == "AC", onClick = { acType = "AC" }, label = { Text("AC") })
                    FilterChip(selected = acType == "NON_AC", onClick = { acType = "NON_AC" }, label = { Text("NON_AC") })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cap = capacityText.toIntOrNull() ?: 2
                onSubmit(roomNumber, floor, cap, rentText, acType)
            }) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
