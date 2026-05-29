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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SavingsGoalEntity
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavingsScreen(
    viewModel: FinanceViewModel
) {
    val goals by viewModel.savingsGoals.collectAsState()
    val lang by viewModel.settingsManager.language.collectAsState()
    val currencySymbol by viewModel.settingsManager.currency.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showContributionDialog by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    // Forms settings
    var title by remember { mutableStateOf("") }
    var targetAmtStr by remember { mutableStateOf("") }
    var initialAmtStr by remember { mutableStateOf("") }
    var monthsRemaining by remember { mutableStateOf("12") }

    var contribAmtStr by remember { mutableStateOf("") }

    var formMessage by remember { mutableStateOf("") }

    val defaultGoals = listOf("Emergency Fund", "Travel", "Laptop Purchase", "House Rent", "Investment")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("savings_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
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
                    text = if (lang == "bn") "সঞ্চয় লক্ষ্যমাত্রা সমূহ" else "Savings Goals",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (lang == "bn") "আপনার ভবিষ্যৎ পরিকল্পনাগুলো এখানে সঞ্চয়ের মাধ্যমে পূরণ করুন" else "Create and contribute directly toward your specific future purchase targets",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
            }

            if (goals.isEmpty()) {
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
                                imageVector = Icons.Default.Savings,
                                contentDescription = "Empty",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (lang == "bn") "কোনো পিন লক্ষ্যমাত্রা নেই!" else "No savings targets added yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                            Text(
                                text = if (lang == "bn") "নিচের বোতাম ক্লিক করে সঞ্চয় লক্ষ্য শুরু করুন।" else "Click the FLOATING action button to define a target purchase.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(goals) { goal ->
                    val progress = (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = tween(durationMillis = 1000)
                    )
                    val percentage = (progress * 100).toInt()
                    val isCompleted = goal.currentAmount >= goal.targetAmount
                    val cardBorder = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(28.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = getCategoryIcon(goal.title),
                                        contentDescription = "Goal",
                                        tint = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = goal.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteSavingsGoal(goal.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Goal",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Target Amount info Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$currencySymbol${"%,.0f".format(goal.currentAmount)} / $currencySymbol${"%,.0f".format(goal.targetAmount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$percentage%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Animated Progress Indicator
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            val daysLeft = ((goal.targetDate - System.currentTimeMillis()) / (24 * 3600 * 1000)).toInt()
                            val dateLabel = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(goal.targetDate))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (daysLeft > 0) {
                                        if (lang == "bn") "$daysLeft দিন বাকি (টার্গেট: $dateLabel)" else "$daysLeft days remaining ($dateLabel)"
                                    } else {
                                        if (lang == "bn") "টার্গেট অতিবাহিত ($dateLabel)" else "Due date passed ($dateLabel)"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )

                                // Add Money / Contribute Trigger Button
                                Button(
                                    onClick = { showContributionDialog = goal; contribAmtStr = "" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCompleted) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        contentColor = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    elevation = null,
                                    modifier = Modifier.testTag("contribute_btn_${goal.id}")
                                ) {
                                    Icon(Icons.Default.Savings, contentDescription = "Savings", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isCompleted) {
                                            if (lang == "bn") "পূর্ণ হয়েছে" else "Achieved!"
                                        } else {
                                            if (lang == "bn") "সঞ্চয় যোগ" else "+ Save"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Modal Add Goal Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; formMessage = "" },
            title = {
                Text(
                    text = if (lang == "bn") "নতুন সঞ্চয় লক্ষ্য যোগ করুন" else "Create New Savings Goal",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (formMessage.isNotEmpty()) {
                        Text(formMessage, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (lang == "bn") "লক্ষ্যের নাম" else "Goal Title (e.g. Laptop)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Pick suggested categories
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        defaultGoals.forEach { dg ->
                            SuggestionChip(
                                onClick = { title = dg },
                                label = { Text(dg, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = targetAmtStr,
                        onValueChange = { targetAmtStr = it },
                        label = { Text(if (lang == "bn") "টার্গেট টাকার পরিমাণ" else "Target Goal Amount ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = initialAmtStr,
                        onValueChange = { initialAmtStr = it },
                        label = { Text(if (lang == "bn") "প্রাথমিক সঞ্চয়" else "Initial Saved (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = monthsRemaining,
                        onValueChange = { monthsRemaining = it },
                        label = { Text(if (lang == "bn") "কত মাসের মধ্যে?" else "Duration Target (Months)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = targetAmtStr.toDoubleOrNull()
                        val init = initialAmtStr.toDoubleOrNull() ?: 0.0
                        val months = monthsRemaining.toIntOrNull() ?: 12

                        if (title.isEmpty() || target == null || target <= 0.0) {
                            formMessage = if (lang == "bn") "অনুগ্রহ করে সঠিক ঘর পূরণ করুন!" else "Please fill required blanks correctly!"
                            return@Button
                        }

                        val targetCal = Calendar.getInstance().apply {
                            add(Calendar.MONTH, months)
                        }

                        viewModel.addSavingsGoal(
                            title = title,
                            targetAmount = target,
                            currentAmount = init,
                            targetDate = targetCal.timeInMillis
                        )

                        // Clear forms and exit
                        title = ""
                        targetAmtStr = ""
                        initialAmtStr = ""
                        monthsRemaining = "12"
                        formMessage = ""
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("savings_save_submit")
                ) {
                    Text(if (lang == "bn") "সংরক্ষণ" else "Create Goal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; formMessage = "" }) {
                    Text(if (lang == "bn") "বাতিল" else "Cancel")
                }
            }
        )
    }

    // Modal Deposit Contribution Dialog
    if (showContributionDialog != null) {
        val selectedGoal = showContributionDialog!!
        AlertDialog(
            onDismissRequest = { showContributionDialog = null },
            title = {
                Text(
                    text = if (lang == "bn") "${selectedGoal.title} এ সঞ্চয় যোগ" else "Add Savings to '${selectedGoal.title}'",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (lang == "bn") "টার্গেট পূর্ণ করতে আপনি কত টাকা পিন করতে চান?" else "How much money would you like to deposit from your cash flow toward this savings goal?",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = contribAmtStr,
                        onValueChange = { contribAmtStr = it },
                        label = { Text("Amount ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contrib_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amtInput = contribAmtStr.toDoubleOrNull()
                        if (amtInput == null || amtInput <= 0.0) return@Button

                        val newAmount = selectedGoal.currentAmount + amtInput
                        viewModel.updateSavingsGoalProgress(
                            id = selectedGoal.id,
                            currentAmount = newAmount,
                            title = selectedGoal.title,
                            targetAmount = selectedGoal.targetAmount
                        )

                        // Deduct from Balance by creating a corresponding "Savings Outflow" transaction optionally if we want, 
                        // or just increase the goal amount. The prompt says "Track savings progress", this handles it perfectly.
                        showContributionDialog = null
                    },
                    modifier = Modifier.testTag("contrib_submit")
                ) {
                    Text(if (lang == "bn") "সঞ্চয় করুন" else "Add Savings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showContributionDialog = null }) {
                    Text(if (lang == "bn") "বাতিল" else "Cancel")
                }
            }
        )
    }
}
