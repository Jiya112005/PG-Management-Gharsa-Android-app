package com.example.gharsa.resident

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResidentDashboardScreen(viewModel: ResidentViewModel) {
    val context = LocalContext.current
    val user = viewModel.currentUser

    LaunchedEffect(viewModel.toastMessage) {
        viewModel.toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    if (user == null) {
        // Login / Sign Up Screen
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("GharSa Resident App", fontWeight = FontWeight.Bold) }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (viewModel.isSignUpMode) "Resident Registration" else "Resident Sign In",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (viewModel.errorMessage != null) {
                    Text(
                        text = viewModel.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                if (!viewModel.isSignUpMode) {
                    OutlinedTextField(
                        value = viewModel.emailInput,
                        onValueChange = { viewModel.emailInput = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = viewModel.passwordInput,
                        onValueChange = { viewModel.passwordInput = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.login(viewModel.emailInput, viewModel.passwordInput) },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Sign In", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { viewModel.isSignUpMode = true }) {
                        Text("New Tenant? Register Account")
                    }
                } else {
                    OutlinedTextField(
                        value = viewModel.signUpName,
                        onValueChange = { viewModel.signUpName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = viewModel.signUpEmail,
                        onValueChange = { viewModel.signUpEmail = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = viewModel.signUpMobile,
                        onValueChange = { viewModel.signUpMobile = it },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = viewModel.signUpRoom,
                        onValueChange = { viewModel.signUpRoom = it },
                        label = { Text("Room Number") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = viewModel.signUpPassword,
                        onValueChange = { viewModel.signUpPassword = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.signUpResident() },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Register", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { viewModel.isSignUpMode = false }) {
                        Text("Already have an account? Sign In")
                    }
                }
            }
        }
    } else {
        // Resident Logged In Dashboard
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("GharSa • Room ${user.roomNumber}", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { viewModel.refreshData() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { viewModel.showAddTicketDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Raise Ticket")
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Profile Header Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Welcome, ${user.name}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Room ${user.roomNumber} • ${user.email}", fontSize = 14.sp)
                        }
                    }
                }

                item {
                    Text(text = "Notice Board", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                if (viewModel.notices.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No notices posted yet.",
                                modifier = Modifier.padding(16.dp),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(viewModel.notices) { notice ->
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
                                    if (isUrgent) {
                                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                                            Text(
                                                text = "URGENT",
                                                color = MaterialTheme.colorScheme.onError,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = notice.message, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Posted by ${notice.createdBy} • ${notice.date}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Text(text = "Rent Payments", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                items(viewModel.rents) { rent ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = rent.month, fontWeight = FontWeight.Bold)
                                Text(text = "Amount: ₹${rent.amount} • Due: ${rent.dueDate}")
                                Text(text = "Status: ${rent.status}", color = if (rent.status == "PAID") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            }
                            if (rent.status != "PAID") {
                                Button(onClick = { viewModel.payRent(rent.id) }) {
                                    Text("Pay Now")
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Maintenance Tickets", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                items(viewModel.tickets) { ticket ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = ticket.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = ticket.description, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Status: ${ticket.status} • Date: ${ticket.date}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        if (viewModel.showAddTicketDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.showAddTicketDialog = false },
                title = { Text("Raise Maintenance Ticket") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = viewModel.ticketTitle,
                            onValueChange = { viewModel.ticketTitle = it },
                            label = { Text("Issue Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = viewModel.ticketDescription,
                            onValueChange = { viewModel.ticketDescription = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.createTicket() }) {
                        Text("Submit Ticket")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.showAddTicketDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
