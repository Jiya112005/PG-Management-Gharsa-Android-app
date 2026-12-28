package com.example.gharsa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gharsa.model.UserRole
import com.example.gharsa.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import android.content.ContentValues
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AuthViewModel,
    onNavigateToProfile: () -> Unit,
    onNavigateToTenantManagement: () -> Unit,
    onNavigateToRoomManagement: () -> Unit
) {
    val scrollState = rememberScrollState()
    val isResident = viewModel.userRole == UserRole.RESIDENT

    var showTicketDialog by remember { mutableStateOf(false) }
    var ticketTitle by remember { mutableStateOf("") }
    var ticketDesc by remember { mutableStateOf("") }
    var selectedTicketForDetails by remember { mutableStateOf<com.example.gharsa.model.Ticket?>(null) }

    var showPostNoticeDialog by remember { mutableStateOf(false) }
    var noticeTitle by remember { mutableStateOf("") }
    var noticeMessage by remember { mutableStateOf("") }
    var noticePriority by remember { mutableStateOf("NORMAL") }
    var showUploadProofDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gharsa_resident_prefs", android.content.Context.MODE_PRIVATE) }

    val activeRent = viewModel.rents.firstOrNull() ?: com.example.gharsa.model.Rent(
        id = System.currentTimeMillis(),
        invoiceId = "INV_CURRENT_${viewModel.currentUserEmail}",
        propertyId = viewModel.currentPropertyId,
        residentEmail = viewModel.currentUserEmail,
        residentName = viewModel.currentUserName,
        roomNumber = viewModel.currentRoomNumber,
        amount = "6000",
        status = "PENDING",
        dueDate = "05th of Month",
        month = "Current Month",
        upiId = viewModel.property.upiId.ifBlank { "gharsa.pg@upi" },
        payeeName = viewModel.property.payeeName.ifBlank { "GreenLeaf PG Operations" }
    )

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ ->
        prefs.edit().putBoolean("storage_permission_asked", true).apply()
        downloadFeeReceiptPdf(
            context = context,
            tenantName = viewModel.currentUserName,
            roomNumber = viewModel.currentRoomNumber,
            amount = activeRent.amount,
            month = activeRent.month
        )
        viewModel.showToast("Fee receipt PDF saved to Downloads folder!")
    }

    val handleDownloadReceipt: () -> Unit = {
        val askedBefore = prefs.getBoolean("storage_permission_asked", false)
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q && !askedBefore) {
            val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                storagePermissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                downloadFeeReceiptPdf(
                    context = context,
                    tenantName = viewModel.currentUserName,
                    roomNumber = viewModel.currentRoomNumber,
                    amount = activeRent.amount,
                    month = activeRent.month
                )
                viewModel.showToast("Fee receipt PDF saved to Downloads folder!")
            }
        } else {
            downloadFeeReceiptPdf(
                context = context,
                tenantName = viewModel.currentUserName,
                roomNumber = viewModel.currentRoomNumber,
                amount = activeRent.amount,
                month = activeRent.month
            )
            viewModel.showToast("Fee receipt PDF saved to Downloads folder!")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadUserData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isResident) Icons.Default.Bed else Icons.Default.Domain,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isResident) "GharSa Resident" else "GharSa Owner Portal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isResident) "GreenLeaf PG • Room ${viewModel.currentRoomNumber}" else "GreenLeaf PG Hub • ${viewModel.tenants.size} Residents",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.loadUserData()
                        viewModel.showToast("Refreshed latest data")
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Data", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Welcome Banner Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hello, ${viewModel.currentUserName} 👋",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isResident) "Your room stay is active in Room ${viewModel.currentRoomNumber}." else "${viewModel.tenants.size} tenants registered • ${viewModel.rooms.size} rooms managed",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isResident) Icons.Default.Verified else Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Notice Board Card (Visible to BOTH Manager & Resident)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(text = "Notice Board & Announcements", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            }
                            if (!isResident) {
                                TextButton(onClick = { showPostNoticeDialog = true }) {
                                    Text(text = "+ Post Notice", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        text = "${viewModel.notices.size} Notices",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        if (viewModel.notices.isEmpty()) {
                            Text(text = "No broadcast notices posted yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            viewModel.notices.forEachIndexed { index, notice ->
                                val isUrgent = notice.priority.equals("URGENT", ignoreCase = true)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (isUrgent) {
                                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.errorContainer) {
                                                    Text("URGENT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                            }
                                            Text(text = notice.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }
                                        Text(text = notice.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(text = notice.date, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (index < viewModel.notices.size - 1) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                                }
                            }
                        }
                    }
                }

                if (isResident) {
                    // Resident Dash Content

                    // Rent Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        val rentAmount = activeRent.amount
                        val isPaid = activeRent.status == "PAID" || activeRent.status == "VERIFIED"

                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Payment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(text = "Monthly Rent Status", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                }
                                Surface(shape = CircleShape, color = if (isPaid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer) {
                                    Text(
                                        text = activeRent.status,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPaid) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = "₹$rentAmount / month (Includes Wi-Fi, Water & Electricity)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            if (!isPaid) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.initiateUpiPayment(activeRent, context) { payment ->
                                                viewModel.showToast("UPI Payment attempt ${payment.transactionRef} created. Please submit proof if paying offline.")
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                    ) {
                                        Icon(Icons.Default.Payment, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Pay Rent ₹$rentAmount via UPI", color = MaterialTheme.colorScheme.onSecondary)
                                    }

                                    OutlinedButton(
                                        onClick = { showUploadProofDialog = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Upload Payment Receipt Proof")
                                    }
                                }
                            } else {
                                Button(
                                    onClick = handleDownloadReceipt,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Download Fee Receipt PDF", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    // Room & Roommates Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToRoomManagement() },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Bed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(text = "My Room & Roommates", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Room ${viewModel.currentRoomNumber} • GreenLeaf PG", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Maintenance Tickets Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(text = "Maintenance Tickets", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                }
                                TextButton(onClick = { showTicketDialog = true }) {
                                    Text(text = "+ Raise Ticket", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            if (viewModel.tickets.isEmpty()) {
                                Text(text = "No maintenance tickets raised yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                            } else {
                                viewModel.tickets.forEachIndexed { index, ticket ->
                                    ListItem(
                                        modifier = Modifier.clickable { selectedTicketForDetails = ticket },
                                        headlineContent = { Text(ticket.title) },
                                        supportingContent = { Text("${ticket.description} • ${ticket.date}") },
                                        trailingContent = {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (ticket.status == "RESOLVED") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer
                                            ) {
                                                Text(
                                                    ticket.status,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (ticket.status == "RESOLVED") MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                        }
                                    )
                                    if (index < viewModel.tickets.size - 1) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                                    }
                                }
                            }
                        }
                    }

                } else {
                    // Manager Dash Content
                    // Admin Modules Grid
                    Text(
                        text = "Admin Property Modules",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tenant Management Module Card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToTenantManagement() },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "Tenant Management", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = "${viewModel.tenants.size} Active Tenants • Search, Add, Edit",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Manage Tenants", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        // Room & Bed Management Module Card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToRoomManagement() },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Bed, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "Rooms & Beds", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = "${viewModel.rooms.size} Rooms • Bed Occupancy & Slots",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Manage Rooms", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }

                    // Metrics Overview
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Occupancy Rate", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "92%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "${viewModel.tenants.size} Residents Enrolled", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Medium)
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Monthly Revenue", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "₹2.75L", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "Rent Dues Tracked", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    // Recent Tenants Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Active Tenant Directory", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                TextButton(onClick = onNavigateToTenantManagement) {
                                    Text("View All (${viewModel.tenants.size})")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            viewModel.tenants.take(3).forEachIndexed { index, tenant ->
                                ListItem(
                                    modifier = Modifier.clickable { onNavigateToTenantManagement() },
                                    headlineContent = { Text("${tenant.name} (Room ${tenant.roomNumber})") },
                                    supportingContent = { Text("Phone: ${tenant.mobile} • ${tenant.status}") },
                                    trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) }
                                )
                                if (index < viewModel.tenants.take(3).size - 1) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                                }
                            }
                        }
                    }
                }
            }

            // Raise Ticket Dialog
            if (showTicketDialog) {
                AlertDialog(
                    onDismissRequest = { showTicketDialog = false },
                    title = { Text("Raise Maintenance Ticket") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ticketTitle,
                                onValueChange = { ticketTitle = it },
                                label = { Text("Issue Title (e.g. Water Leakage)") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = ticketDesc,
                                onValueChange = { ticketDesc = it },
                                label = { Text("Description") }
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (ticketTitle.isNotBlank() && ticketDesc.isNotBlank()) {
                                    viewModel.raiseTicket(ticketTitle, ticketDesc)
                                    ticketTitle = ""
                                    ticketDesc = ""
                                    showTicketDialog = false
                                }
                            }
                        ) {
                            Text("Submit Ticket")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTicketDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            if (showPostNoticeDialog) {
                AlertDialog(
                    onDismissRequest = { showPostNoticeDialog = false },
                    title = { Text("Post New Announcement", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = noticeTitle,
                                onValueChange = { noticeTitle = it },
                                label = { Text("Notice Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = noticeMessage,
                                onValueChange = { noticeMessage = it },
                                label = { Text("Notice Message / Details") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Priority:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                FilterChip(
                                    selected = noticePriority == "NORMAL",
                                    onClick = { noticePriority = "NORMAL" },
                                    label = { Text("NORMAL") }
                                )
                                FilterChip(
                                    selected = noticePriority == "URGENT",
                                    onClick = { noticePriority = "URGENT" },
                                    label = { Text("URGENT") }
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (noticeTitle.isNotBlank() && noticeMessage.isNotBlank()) {
                                    viewModel.createNotice(noticeTitle, noticeMessage, noticePriority) {
                                        noticeTitle = ""
                                        noticeMessage = ""
                                        showPostNoticeDialog = false
                                    }
                                }
                            }
                        ) {
                            Text("Publish Notice")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPostNoticeDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Upload Payment Proof Dialog
            if (showUploadProofDialog) {
                com.example.gharsa.ui.components.MediaCaptureDialog(
                    title = "Upload Payment Receipt / Proof",
                    onDismiss = { showUploadProofDialog = false },
                    onMediaSelected = { uri, type ->
                        viewModel.submitPaymentProof("PAY_${System.currentTimeMillis()}", uri.toString(), type)
                        showUploadProofDialog = false
                    }
                )
            }

            // Ticket Detail Dialog
            if (selectedTicketForDetails != null) {
                TicketDetailDialog(
                    ticket = selectedTicketForDetails!!,
                    onDismiss = { selectedTicketForDetails = null },
                    onEdit = { ticketId, newTitle, newDesc, category ->
                        viewModel.editTicket(ticketId, newTitle, newDesc, category)
                        selectedTicketForDetails = null
                    },
                    onCancel = { ticketId ->
                        viewModel.cancelTicket(ticketId)
                        selectedTicketForDetails = null
                    }
                )
            }

            // Toast Snackbar Overlay
            AnimatedVisibility(
                visible = viewModel.toastMessage != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                viewModel.toastMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.inverseSurface,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(18.dp))
                                Text(text = msg, color = MaterialTheme.colorScheme.inverseOnSurface, fontSize = 13.sp)
                            }
                            TextButton(onClick = { viewModel.clearToast() }) {
                                Text(text = "DISMISS", color = MaterialTheme.colorScheme.secondaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    LaunchedEffect(msg) {
                        delay(3500)
                        viewModel.clearToast()
                    }
                }
            }
        }
    }
}

private fun downloadFeeReceiptPdf(context: android.content.Context, tenantName: String, roomNumber: String, amount: String, month: String) {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas: Canvas = page.canvas
    val paint = Paint().apply {
        textSize = 14f
        color = android.graphics.Color.BLACK
    }

    paint.textSize = 22f
    paint.isFakeBoldText = true
    canvas.drawText("GharSa PG Hub - Fee Receipt", 40f, 60f, paint)

    paint.textSize = 14f
    paint.isFakeBoldText = false
    val currentDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    canvas.drawText("Date: $currentDateStr", 40f, 100f, paint)
    canvas.drawText("----------------------------------------------------------------", 40f, 120f, paint)
    canvas.drawText("Tenant Name: $tenantName", 40f, 160f, paint)
    canvas.drawText("Room Number: $roomNumber", 40f, 190f, paint)
    canvas.drawText("Billing Month: $month", 40f, 220f, paint)
    canvas.drawText("Amount Paid: Rs. $amount", 40f, 250f, paint)
    canvas.drawText("Status: PAID", 40f, 280f, paint)
    canvas.drawText("----------------------------------------------------------------", 40f, 310f, paint)
    canvas.drawText("Thank you for staying with GharSa PG Hub!", 40f, 350f, paint)

    pdfDocument.finishPage(page)

    try {
        val fileName = "GharSa_Receipt_${System.currentTimeMillis()}.pdf"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
        if (uri != null) {
            val outputStream: OutputStream? = resolver.openOutputStream(uri)
            if (outputStream != null) {
                pdfDocument.writeTo(outputStream)
                outputStream.close()
            }
        }
        pdfDocument.close()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun TicketDetailDialog(
    ticket: com.example.gharsa.model.Ticket,
    onDismiss: () -> Unit,
    onEdit: (ticketId: String, newTitle: String, newDesc: String, category: String) -> Unit,
    onCancel: (ticketId: String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(ticket.title) }
    var desc by remember { mutableStateOf(ticket.description) }
    var category by remember { mutableStateOf(ticket.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEditing) "Edit Ticket" else ticket.title, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isEditing) {
                    Text("Category: ${ticket.category}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Description: ${ticket.description}", fontSize = 14.sp)
                    Text("Submitted Date: ${ticket.date}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Status: ${ticket.status}", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    if (!ticket.managerRemarks.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Manager Remarks:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text(ticket.managerRemarks!!, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }

                    if (ticket.status != "OPEN") {
                        Text("Note: This ticket is currently being processed by management and cannot be modified or cancelled.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isEditing) {
                    if (ticket.status == "OPEN") {
                        Button(onClick = { isEditing = true }) {
                            Text("Edit")
                        }
                        OutlinedButton(
                            onClick = {
                                onCancel(if (ticket.ticketId.isNotBlank()) ticket.ticketId else ticket.id.toString())
                                onDismiss()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Cancel Ticket")
                        }
                    } else {
                        Button(onClick = onDismiss) {
                            Text("Close")
                        }
                    }
                } else {
                    Button(onClick = {
                        onEdit(if (ticket.ticketId.isNotBlank()) ticket.ticketId else ticket.id.toString(), title, desc, category)
                        onDismiss()
                    }) {
                        Text("Save Changes")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
