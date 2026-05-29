package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BudgetEntity
import com.example.data.model.TransactionEntity
import com.example.ui.viewmodel.FinanceViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BudgetScreen(
    viewModel: FinanceViewModel
) {
    val budgets by viewModel.budgets.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val lang by viewModel.settingsManager.language.collectAsState()
    val currencySymbol by viewModel.settingsManager.currency.collectAsState()

    var showSetDialog by remember { mutableStateOf(false) }
    var selectedCategoryForm by remember { mutableStateOf("Food") }
    var budgetLimitStr by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val expenseCategories = listOf(
        "Grocery", "Food", "Shopping", "Transport", "Medicine", "Rent",
        "Utilities", "Entertainment", "Education", "Travel", "Mobile Recharge",
        "Internet", "Others"
    )

    // Current month filter
    val cal = Calendar.getInstance()
    val currentMonth = cal.get(Calendar.MONTH)
    val currentYear = cal.get(Calendar.YEAR)

    // Calculate actual expenses per category this month
    val monthlyExpensesByCategory = remember(transactions) {
        transactions.filter { tx ->
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.date }
            tx.type == "EXPENSE" && txCal.get(Calendar.MONTH) == currentMonth && txCal.get(Calendar.YEAR) == currentYear
        }.groupBy { it.category }
         .mapValues { entry -> entry.value.sumOf { it.amount } }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSetDialog = true; budgetLimitStr = "" },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("budget_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Configure Budget")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (lang == "bn") "মাসিক বাজেট নিয়ন্ত্রণ" else "Monthly Budgets",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (lang == "bn") "ক্যাটাগরি-ভিত্তিক মাসিক খরচের সীমা নির্ধারণ করুন এবং সতর্কবার্তা পান" else "Set monthly category boundaries, monitor spending paces, and receive alerts before overflows",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
            }

            if (budgets.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = "Empty",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (lang == "bn") "কোনো বাজেট যোগ করা হয়নি" else "No budgets configured yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                            Text(
                                text = if (lang == "bn") "নিয়ন্ত্রণ শুরু করতে নতুন ক্যাটাগরি বাজেট যোগ করুন" else "Create category budgets to avoid daily overspending",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(budgets) { budget ->
                    val actualSpent = monthlyExpensesByCategory[budget.category] ?: 0.0
                    val remaining = budget.amount - actualSpent
                    val overspent = actualSpent > budget.amount
                    val closeToLimit = !overspent && actualSpent >= (budget.amount * 0.90)

                    val progressFraction = (actualSpent / budget.amount).toFloat().coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = progressFraction,
                        animationSpec = tween(durationMillis = 800)
                    )

                    val indicatorColor = when {
                        overspent -> MaterialTheme.colorScheme.error
                        closeToLimit -> Color(0xFFFFB74D) // Amber/orange warnings
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(28.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = getCategoryIcon(budget.category),
                                        contentDescription = budget.category,
                                        tint = indicatorColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = budget.category,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Alert Badges
                                    if (overspent) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = Color.White,
                                            modifier = Modifier.padding(end = 8.dp)
                                        ) {
                                            Text(
                                                text = if (lang == "bn") "উপচে গেছে!" else "Exceeded!",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (closeToLimit) {
                                        Badge(
                                            containerColor = Color(0xFFFFB74D),
                                            contentColor = Color.Black,
                                            modifier = Modifier.padding(end = 8.dp)
                                        ) {
                                            Text(
                                                text = if (lang == "bn") "সতর্ক" else "90% Warn",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteBudget(budget.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Budget",
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Finance metrics Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (lang == "bn") "বরাদ্দ" else "Limit",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = "$currencySymbol${"%.0f".format(budget.amount)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (lang == "bn") "ব্যয় হয়েছে" else "Spent",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = "$currencySymbol${"%.0f".format(actualSpent)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (overspent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (lang == "bn") "অবশিষ্ট" else "Remaining",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = if (remaining >= 0) "$currencySymbol${"%.0f".format(remaining)}" else "-$currencySymbol${"%.0f".format(-remaining)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (remaining >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Animated linear bar
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = indicatorColor,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Modal Set Budget Category input configuration Dialog
    if (showSetDialog) {
        AlertDialog(
            onDismissRequest = { showSetDialog = false; errorMessage = "" },
            title = {
                Text(
                    text = if (lang == "bn") "মাসিক বাজেট নির্ধারণ" else "Set Monthly Category Budget",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (errorMessage.isNotEmpty()) {
                        Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    // Spend Category Selector Spinner Simulation
                    Text(
                        text = if (lang == "bn") "খরচের বিভাগ নির্বাচন" else "Select Category Boundary",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        expenseCategories.forEach { category ->
                            val selected = selectedCategoryForm == category
                            val activeBorderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent

                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategoryForm = category },
                                label = { Text(category, fontSize = 11.sp) }
                            )
                        }
                    }

                    // Budget Numerical Input
                    OutlinedTextField(
                        value = budgetLimitStr,
                        onValueChange = { budgetLimitStr = it },
                        label = { Text(if (lang == "bn") "বাজেট সীমা ($currencySymbol)" else "Budget Limit ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_limit_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limit = budgetLimitStr.toDoubleOrNull()
                        if (limit == null || limit <= 0.0) {
                            errorMessage = if (lang == "bn") "অনুগ্রহ করে সঠিক পরিমাণ লিখুন!" else "Please enter a valid amount!"
                            return@Button
                        }

                        viewModel.setCategoryBudget(
                            category = selectedCategoryForm,
                            amount = limit
                        )
                        showSetDialog = false
                    },
                    modifier = Modifier.testTag("budget_save_submit")
                ) {
                    Text(if (lang == "bn") "সংরক্ষণ" else "Set Budget")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetDialog = false; errorMessage = "" }) {
                    Text(if (lang == "bn") "বাতিল" else "Cancel")
                }
            }
        )
    }
}
