package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionEntity
import com.example.ui.viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: FinanceViewModel
) {
    val transactions by viewModel.transactions.collectAsState()
    val lang by viewModel.settingsManager.language.collectAsState()
    val currencySymbol by viewModel.settingsManager.currency.collectAsState()

    val aiText by viewModel.aiAnalysisText.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    // Filter controls states
    var searchQuery by remember { mutableStateOf("") }
    var selectedMethodFilter by remember { mutableStateOf("All") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedTimeSpan by remember { mutableStateOf("All") } // "All", "Daily", "Weekly", "Monthly", "Yearly"

    val context = LocalContext.current

    // Aggregate values
    val incomes = remember(transactions) { transactions.filter { it.type == "INCOME" } }
    val expenses = remember(transactions) { transactions.filter { it.type == "EXPENSE" } }
    val totalIncome = incomes.sumOf { it.amount }
    val totalExpense = expenses.sumOf { it.amount }

    // Dynamic Financial Health Score calculation
    val finalScore = viewModel.calculateHealthScore(totalIncome, totalExpense)
    val animatedScore by animateIntAsState(
        targetValue = finalScore,
        animationSpec = tween(durationMillis = 1200)
    )

    // Filter transaction logic
    val filteredTransactions = remember(transactions, searchQuery, selectedMethodFilter, selectedCategoryFilter, selectedTimeSpan) {
        transactions.filter { tx ->
            // Search Query Filter
            val matchesSearch = tx.note.contains(searchQuery, ignoreCase = true) || 
                                tx.category.contains(searchQuery, ignoreCase = true)
            
            // Method Filter
            val matchesMethod = selectedMethodFilter == "All" || tx.paymentMethod == selectedMethodFilter
            
            // Category Filter
            val matchesCategory = selectedCategoryFilter == "All" || tx.category == selectedCategoryFilter

            // Time Filter
            val nowMs = System.currentTimeMillis()
            val matchesTime = when (selectedTimeSpan) {
                "Daily" -> (nowMs - tx.date) <= 24 * 3600 * 1000
                "Weekly" -> (nowMs - tx.date) <= 7 * 24 * 3600 * 1000
                "Monthly" -> (nowMs - tx.date) <= 30L * 24 * 3600 * 1000
                "Yearly" -> (nowMs - tx.date) <= 365L * 24 * 3600 * 1000
                else -> true
            }

            matchesSearch && matchesMethod && matchesCategory && matchesTime
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "bn") "বিশ্লেষণ ও এআই পরামর্শক" else "Analysis & AI Advisory",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (lang == "bn") "আপনার এআই আর্থিক স্বাস্থ্য স্কোর এবং সঞ্চয়ের পদ্বতি জানুন" else "Audit your dynamic financial integrity indices and prompt Gemini AI for cost mitigation recommendations",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
        }

        // Section 1: Financial Health Score Indicator
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lang == "bn") "আর্থিক স্বাস্থ্য সূচক স্কোর" else "Your Financial Health Score",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Circular score rating card
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                color = getScoreColor(animatedScore).copy(alpha = 0.12f),
                                shape = RoundedCornerShape(28.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$animatedScore",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = getScoreColor(animatedScore)
                            )
                            Text(
                                text = "/100",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = getScoreFeedback(animatedScore, lang),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = getScoreColor(animatedScore),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Section 2: Smart AI Financial Advisor Board (Gemini Integration)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (lang == "bn") "স্মার্ট এআই পরামর্শক" else "Gemini Financial Advisor",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Advisor button trigger
                        Button(
                            onClick = { viewModel.requestAiInsight(lang) },
                            enabled = !isAiLoading,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("ai_generate_btn")
                        ) {
                            if (isAiLoading) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = "Sync Advice", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (lang == "bn") "পরামর্শ নিন" else "Audit AI",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Text display or loading skeleton state
                    if (isAiLoading) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                            )
                        }
                    } else if (aiText.isNotEmpty()) {
                        Text(
                            text = aiText,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        // Empty Advice Board
                        Text(
                            text = if (lang == "bn") "আপনার আয়ের ও ব্যয়ের বিবরণ নিয়ে স্বয়ংক্রিয় বাজেট পরামর্শ পেতে 'পরামর্শ নিন' বোতামটি ক্লিক করুন।" else "Click 'Audit AI' to prompt Gemini with your current transaction values and retrieve budget improvement advice",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }

        // Section 3: Shared Export Reports Center (CSV / PDF Summary)
        item {
            Text(
                text = if (lang == "bn") "রিপোর্ট ও ডাটা রফতানি" else "Document & Data Exports",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // PDF File Export Button
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.performExportPdfReport { reportText ->
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Smart Expense Tracker Financial Report")
                                    putExtra(Intent.EXTRA_TEXT, reportText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share PDF-Text Report"))
                            }
                        }
                        .testTag("export_pdf_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "PDF",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Export PDF",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (lang == "bn") "সারসংক্ষেপ ফাইল পিডিএফ" else "Document report",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                // CSV Spreadsheet Export Button
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.performExportCsv { csvText ->
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_SUBJECT, "My-Smart-Transactions-Backup")
                                    putExtra(Intent.EXTRA_TEXT, csvText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Transactions CSV"))
                            }
                        }
                        .testTag("export_csv_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = "CSV",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Export CSV",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (lang == "bn") "স্প্রেডশিট এক্সেল ফাইল" else "Excel table sheet",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Section 4: Filter & Search Ledger Console (Itemized transaction lists)
        item {
            Text(
                text = if (lang == "bn") "লেনদেন খতিয়ান ও ফিল্টার" else "Transaction Ledger & Search",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            // Search Bar Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(if (lang == "bn") "বিবরণ বা ক্যাটাগরি খুঁজুন..." else "Search notes, tags...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ledger_search_field")
            )
        }

        // Dynamic Filters Panel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Time Span filter row
                Text(if (lang == "bn") "সময়কাল সীমা:" else "Filter Timespan:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Daily", "Weekly", "Monthly", "Yearly").forEach { span ->
                        val selected = selectedTimeSpan == span
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTimeSpan = span },
                            label = { Text(span, fontSize = 11.sp) }
                        )
                    }
                }

                // Method Filters row
                Text(if (lang == "bn") "অর্থ প্রদানের মাধ্যম:" else "Payment Methods Selection:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Cash", "Bkash", "Nagad", "Credit Card").forEach { method ->
                        val selected = selectedMethodFilter == method
                        FilterChip(
                            selected = selected,
                            onClick = { selectedMethodFilter = method },
                            label = { Text(method, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        if (filteredTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FilterListOff,
                            contentDescription = "Empty Filters",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (lang == "bn") "কোনো লেনদেন মিল খুঁজে পাওয়া যায়নি!" else "No transactions match your filtering constraints!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            items(filteredTransactions) { tx ->
                TransactionItemRow(
                    transaction = tx,
                    currencySymbol = currencySymbol,
                    lang = lang,
                    onDeleteClick = { viewModel.deleteTransaction(tx.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

fun getScoreColor(score: Int): Color {
    return when {
        score >= 80 -> Color(0xFF10B981) // Green / excellent
        score >= 55 -> Color(0xFFE2B93B) // Amber / orange alert
        else -> Color(0xFFEF4444) // Red / risky
    }
}

fun getScoreFeedback(score: Int, lang: String): String {
    return if (lang == "bn") {
        when {
            score >= 80 -> "চমৎকার! আপনার সঞ্চয়ের হার বৃদ্ধি পাচ্ছে। বাজেটগুলো সুরক্ষিত।"
            score >= 55 -> "ঝুঁকিপ্রবণ! আপনার খরচের গতি বাড়ায় বাজেট সতর্কতায় আছে।"
            else -> "সতর্কতা: খরচ অনেক বেশি হচ্ছে! বাজেট সীমা উপচে যাচ্ছে।"
        }
    } else {
        when {
            score >= 80 -> "Excellent! Sturdy budget integrity. Accumulating wealth efficiently."
            score >= 55 -> "Moderate. Budget metrics are approaching safety margins."
            else -> "Overbudget Hazard! Minimize miscellaneous card spending immediately."
        }
    }
}
