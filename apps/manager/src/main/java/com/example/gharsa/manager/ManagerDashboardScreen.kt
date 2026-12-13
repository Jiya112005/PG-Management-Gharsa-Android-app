package com.example.gharsa.manager

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gharsa.core.model.Notice
import com.example.gharsa.core.model.Room
import com.example.gharsa.core.model.Tenant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerDashboardScreen(viewModel: ManagerViewModel) {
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
    } else {
        // Dashboard Main View
        var selectedTab by remember { mutableStateOf(0) }
        var showAddTenantDialog by remember { mutableStateOf(false) }
        var showAddRoomDialog by remember { mutableStateOf(false) }
        var showAddNoticeDialog by remember { mutableStateOf(false) }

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
                        label = { Text("Overview") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.People, contentDescription = null) },
                        label = { Text("Tenants") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.MeetingRoom, contentDescription = null) },
                        label = { Text("Rooms") },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                        label = { Text("Notices") },
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 }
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
                    2 -> RoomsTab(viewModel.rooms)
                    3 -> NoticesTab(viewModel.notices) { noticeId -> viewModel.deleteNotice(noticeId) }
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
                onDismiss = { showAddRoomDialog = false },
                onSubmit = { roomNum, floor, cap, rent, ac ->
                    viewModel.addRoom(roomNum, floor, cap, rent, ac)
                    showAddRoomDialog = false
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
                            onClick = { onStatusChange(tenant.email, if (tenant.status == "ACTIVE") "INACTIVE" else "ACTIVE") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tenant.status == "ACTIVE") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Text(
                                text = if (tenant.status == "ACTIVE") "Deactivate" else "Activate",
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
fun RoomsTab(rooms: List<Room>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Rooms Directory (${rooms.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        items(rooms) { room ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Room ${room.roomNumber} (${room.floor})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Badge { Text(room.acType) }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Capacity: ${room.capacity} | Occupied: ${room.occupiedCount}", fontSize = 13.sp)
                    Text("Rent per Bed: ₹${room.rentPerBed}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    if (room.residents.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Residents:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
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
fun AddRoomDialog(onDismiss: () -> Unit, onSubmit: (String, String, Int, String, String) -> Unit) {
    var roomNum by remember { mutableStateOf("") }
    var floor by remember { mutableStateOf("1st Floor") }
    var capacity by remember { mutableStateOf("2") }
    var rent by remember { mutableStateOf("6000") }
    var acType by remember { mutableStateOf("AC") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Room") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = roomNum, onValueChange = { roomNum = it }, label = { Text("Room Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = floor, onValueChange = { floor = it }, label = { Text("Floor") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = capacity, onValueChange = { capacity = it }, label = { Text("Capacity (Beds)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rent, onValueChange = { rent = it }, label = { Text("Rent Per Bed") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = acType, onValueChange = { acType = it }, label = { Text("AC Type (AC / NON_AC)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (roomNum.isNotBlank()) {
                    onSubmit(roomNum, floor, capacity.toIntOrNull() ?: 2, rent, acType)
                }
            }) {
                Text("Create Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun NoticesTab(notices: List<Notice>, onDelete: (Long) -> Unit) {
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
                                IconButton(onClick = { onDelete(notice.id) }) {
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
