package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val lang by viewModel.settingsManager.language.collectAsState()
    val currencySymbol by viewModel.settingsManager.currency.collectAsState()

    var activeType by remember { mutableStateOf("EXPENSE") } // "EXPENSE" or "INCOME"
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("Cash") }
    var selectedCategory by remember { mutableStateOf("") }
    var receiptPhotoUri by remember { mutableStateOf<String?>(null) }
    var selectedDateMs by remember { mutableStateOf(System.currentTimeMillis()) }

    var showError by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val incomeCategories = listOf("Salary", "Freelance", "Business", "Gift", "Bonus", "Others")
    val expenseCategories = listOf(
        "Grocery", "Food", "Shopping", "Transport", "Medicine", "Rent",
        "Utilities", "Entertainment", "Education", "Travel", "Mobile Recharge",
        "Internet", "Others"
    )

    // Set default category when type flips
    LaunchedEffect(activeType) {
        selectedCategory = if (activeType == "INCOME") "Salary" else "Grocery"
    }

    val paymentMethods = listOf("Cash", "Bkash", "Nagad", "Rocket", "Debit Card", "Credit Card", "Bank Transfer")

    // Image Picker for Receipt upload
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            receiptPhotoUri = uri.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang == "bn") "নতুন লেনদেন যোগ করুন" else "Add New Transaction",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Type toggle (Income vs Expense)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                // Income Button
                Button(
                    onClick = { activeType = "INCOME" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeType == "INCOME") MaterialTheme.colorScheme.tertiary else Color.Transparent,
                        contentColor = if (activeType == "INCOME") MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_tx_type_income"),
                    shape = RoundedCornerShape(8.dp),
                    elevation = null
                ) {
                    Text(if (lang == "bn") "আয়" else "Income")
                }

                // Expense Button
                Button(
                    onClick = { activeType = "EXPENSE" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeType == "EXPENSE") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (activeType == "EXPENSE") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_tx_type_expense"),
                    shape = RoundedCornerShape(8.dp),
                    elevation = null
                ) {
                    Text(if (lang == "bn") "ব্যয়" else "Expense")
                }
            }

            // Input fields Card container
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Amount Field
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text(if (lang == "bn") "টাকার পরিমাণ" else "Amount ($currencySymbol)") },
                        leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = "Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_tx_amount_field")
                    )

                    // Note Field
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(if (lang == "bn") "মন্তব্য" else "Add Note (Optional)") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = "Note") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_tx_note_field")
                    )

                    // Date selector field
                    val sdf = remember { SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault()) }
                    OutlinedTextField(
                        value = sdf.format(Date(selectedDateMs)),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (lang == "bn") "তারিখ" else "Transaction Date") },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = "Date") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        enabled = false, // click handled internally via box
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            // Category Selection Row/Scroll
            Text(
                text = if (lang == "bn") "ক্যাটাগরি নির্বাচন করুন" else "Select Category",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            val currentCategories = if (activeType == "INCOME") incomeCategories else expenseCategories
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                currentCategories.forEach { category ->
                    val selected = selectedCategory == category
                    val activeColor = if (activeType == "INCOME") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    val cellColor = if (selected) activeColor else MaterialTheme.colorScheme.surface
                    val textColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Payment Methods Selector
            Text(
                text = if (lang == "bn") "লেনদেনের মাধ্যম" else "Select Payment Method",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paymentMethods.forEach { method ->
                    val selected = selectedMethod == method
                    FilterChip(
                        selected = selected,
                        onClick = { selectedMethod = method },
                        label = { Text(method) },
                        leadingIcon = {
                            Icon(
                                imageVector = getMethodIcon(method),
                                contentDescription = method,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            // Photo receipt attachment Option
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (receiptPhotoUri != null) {
                        AsyncImage(
                            model = receiptPhotoUri,
                            contentDescription = "Receipt Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { receiptPhotoUri = null }
                        ) {
                            Text(
                                text = if (lang == "bn") "ছবি মুছুন" else "Remove Attachment",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                launcher.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = "Camera")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (lang == "bn") "রসিদ ছবি আপলোড" else "Attach Receipt Photo")
                        }
                    }
                }
            }

            if (showError.isNotEmpty()) {
                Text(
                    text = showError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Save Transaction Button
            Button(
                onClick = {
                    val amountVal = amountStr.toDoubleOrNull()
                    if (amountVal == null || amountVal <= 0.0) {
                        showError = if (lang == "bn") "অনুগ্রহ করে সঠিক পরিমাণ লিখুন!" else "Please enter a valid monetary amount!"
                        return@Button
                    }
                    if (selectedCategory.isEmpty()) {
                        showError = if (lang == "bn") "অনুগ্রহ করে একটি ক্যাটাগরি পিন করুন!" else "Please pick an item category!"
                        return@Button
                    }

                    viewModel.addTransaction(
                        amount = amountVal,
                        type = activeType,
                        category = selectedCategory,
                        date = selectedDateMs,
                        paymentMethod = selectedMethod,
                        note = note,
                        photoUri = receiptPhotoUri
                    )
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("add_tx_submit"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (lang == "bn") "সংরক্ষণ করুন" else "Save Transaction",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Modern material date picker fallback simulation dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val date = datePickerState.selectedDateMillis
                        if (date != null) {
                            selectedDateMs = date
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(if (lang == "bn") "ঠিক আছে" else "OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

fun getMethodIcon(method: String): ImageVector {
    return when (method.lowercase()) {
        "cash" -> Icons.Default.Money
        "bkash", "nagad", "rocket" -> Icons.Default.PhoneAndroid
        "debit card", "credit card" -> Icons.Default.CreditCard
        "bank transfer" -> Icons.Default.AccountBalance
        else -> Icons.Default.Payment
    }
}
