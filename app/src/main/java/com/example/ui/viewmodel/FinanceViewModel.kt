package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SettingsManager
import com.example.data.api.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(database.financeDao())
    val settingsManager = SettingsManager(application)

    // User session flow
    val userIdStr: StateFlow<String> = settingsManager.currentUserEmail
        .stateIn(viewModelScope, SharingStarted.Eagerly, "default_user")

    // Reactive database flows
    val transactions: StateFlow<List<TransactionEntity>> = userIdStr
        .flatMapLatest { uid -> repository.getAllTransactionsStream(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoalEntity>> = userIdStr
        .flatMapLatest { uid -> repository.getAllSavingsGoalsStream(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentMonthYear: StateFlow<String> = flow {
        val cal = Calendar.getInstance()
        val monthStr = String.format("%02d-%04d", cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR))
        emit(monthStr)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, "05-2026")

    val budgets: StateFlow<List<BudgetEntity>> = combine(userIdStr, currentMonthYear) { uid, my ->
        Pair(uid, my)
    }.flatMapLatest { (uid, my) ->
        repository.getBudgetsStream(uid, my)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = userIdStr
        .flatMapLatest { uid -> repository.getAllNotificationsStream(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Analytics State Flow
    private val _aiAnalysisText = MutableStateFlow<String>("")
    val aiAnalysisText: StateFlow<String> = _aiAnalysisText

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading

    init {
        // Run initial budget scan on startup to check for any alerts
        scanBudgetsForAlerts()
    }

    // --- DB ACTIONS & BUDGET ALERTS ---
    fun addTransaction(amount: Double, type: String, category: String, date: Long, paymentMethod: String, note: String, photoUri: String? = null) {
        viewModelScope.launch {
            val tx = TransactionEntity(
                amount = amount,
                type = type,
                category = category,
                date = date,
                paymentMethod = paymentMethod,
                note = note,
                photoUri = photoUri,
                userId = userIdStr.value
            )
            repository.insertTransaction(tx)
            // Re-scan budgets anytime an expense is added
            if (type == "EXPENSE") {
                checkBudgetLimit(category, amount)
            }
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    // --- SAVINGS GOALS ---
    fun addSavingsGoal(title: String, targetAmount: Double, currentAmount: Double, targetDate: Long) {
        viewModelScope.launch {
            val goal = SavingsGoalEntity(
                title = title,
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                targetDate = targetDate,
                userId = userIdStr.value
            )
            repository.insertSavingsGoal(goal)
            
            // Generate goal notification reminder
            sendLocalNotification(
                title = "New Savings Goal Added",
                message = "Goal '$title' set! Save ৳${"%.0f".format(targetAmount)} by target date.",
                type = "SAVINGS_REMINDER"
            )
        }
    }

    fun updateSavingsGoalProgress(id: Int, currentAmount: Double, title: String, targetAmount: Double) {
        viewModelScope.launch {
            val existing = savingsGoals.value.find { it.id == id }
            if (existing != null) {
                val updated = existing.copy(currentAmount = currentAmount)
                repository.updateSavingsGoal(goal = updated)

                if (currentAmount >= targetAmount) {
                    sendLocalNotification(
                        title = "Goal Achieved! 🎉",
                        message = "Congratulations! You have completed your savings target for '$title'!",
                        type = "SAVINGS_REMINDER"
                    )
                }
            }
        }
    }

    fun deleteSavingsGoal(id: Int) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(id)
        }
    }

    // --- BUDGET MANAGEMENT ---
    fun setCategoryBudget(category: String, amount: Double) {
        viewModelScope.launch {
            val uid = userIdStr.value
            val mYear = currentMonthYear.value
            // Remove existing budget for this category & month
            repository.deleteBudgetByCategory(uid, category, mYear)
            // Insert new key
            val b = BudgetEntity(
                category = category,
                amount = amount,
                monthYear = mYear,
                userId = uid
            )
            repository.insertBudget(b)
            
            sendLocalNotification(
                title = "Budget Target Configured",
                message = "You configured a monthly budget of ৳${"%.0f".format(amount)} for '$category'.",
                type = "SYSTEM"
            )
        }
    }

    fun deleteBudget(id: Int) {
        viewModelScope.launch {
            repository.deleteBudget(id)
        }
    }

    // --- NOTIFICATION MANAGER ---
    fun sendLocalNotification(title: String, message: String, type: String) {
        viewModelScope.launch {
            val noti = NotificationEntity(
                title = title,
                message = message,
                type = type,
                date = System.currentTimeMillis(),
                userId = userIdStr.value,
                isRead = false
            )
            repository.insertNotification(noti)
        }
    }

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications(userIdStr.value)
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    // Scanning budget alerts
    private fun scanBudgetsForAlerts() {
        viewModelScope.launch(Dispatchers.Default) {
            val uid = userIdStr.value
            val mYear = currentMonthYear.value
            // Retrieve recent monthly expenses
            val txList = transactions.value.filter { it.type == "EXPENSE" }
            val budgetList = repository.getBudgets(uid, mYear)

            for (budget in budgetList) {
                val totalSpent = txList.filter { it.category == budget.category }.sumOf { it.amount }
                if (totalSpent >= budget.amount) {
                    sendNotificationIfNotDuplicate(
                        title = "Overspending Alert: ${budget.category}!",
                        message = "You spent ৳${"%.0f".format(totalSpent)} exceeding your ৳${"%.0f".format(budget.amount)} budget limit!",
                        type = "BUDGET_WARNING"
                    )
                } else if (totalSpent >= budget.amount * 0.90) {
                    sendNotificationIfNotDuplicate(
                        title = "Budget Warning: ${budget.category}",
                        message = "Warning! You spent ৳${"%.0f".format(totalSpent)} (90%) of your ৳${"%.0f".format(budget.amount)} budget.",
                        type = "BUDGET_WARNING"
                    )
                }
            }
        }
    }

    private suspend fun checkBudgetLimit(category: String, addedAmount: Double) {
        val mYear = currentMonthYear.value
        val budgetList = repository.getBudgets(userIdStr.value, mYear)
        val budget = budgetList.find { it.category == category } ?: return

        val totalSpent = transactions.value
            .filter { it.type == "EXPENSE" && it.category == category }
            .sumOf { it.amount } + addedAmount

        if (totalSpent >= budget.amount) {
            sendLocalNotification(
                title = "Overspending Alert: $category!",
                message = "Critical: You spent ৳${"%.0f".format(totalSpent)} on $category, which exceeds your monthly budget of ৳${"%.0f".format(budget.amount)}!",
                type = "BUDGET_WARNING"
            )
        } else if (totalSpent >= budget.amount * 0.90) {
            sendLocalNotification(
                title = "Budget Threshold Alert: $category",
                message = "Warning: 90% budget threshold reached for $category! Spent: ৳${"%.0f".format(totalSpent)} / Limit: ৳${"%.0f".format(budget.amount)}",
                type = "BUDGET_WARNING"
            )
        }
    }

    private suspend fun sendNotificationIfNotDuplicate(title: String, message: String, type: String) {
        val existingNotis = notifications.value
        val exists = existingNotis.any { it.title == title && (System.currentTimeMillis() - it.date < 24 * 3600 * 1000) }
        if (!exists) {
            sendLocalNotification(title, message, type)
        }
    }

    // --- SMART EXPENSE ANALYST: AI GEMINI ADVICE ---
    fun requestAiInsight(language: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = withContext(Dispatchers.Default) {
                buildAiPrompt(language)
            }
            _aiAnalysisText.value = GeminiClient.analyzeExpenses(prompt)
            _isAiLoading.value = false
        }
    }

    private fun buildAiPrompt(language: String): String {
        val txs = transactions.value
        val incomes = txs.filter { it.type == "INCOME" }
        val expenses = txs.filter { it.type == "EXPENSE" }

        val totalIncome = incomes.sumOf { it.amount }
        val totalExpense = expenses.sumOf { it.amount }
        val saving = totalIncome - totalExpense

        val expenseCategorySummary = expenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .map { "- ${it.key}: ৳${it.value}" }
            .joinToString("\n")

        val budgetsSummary = budgets.value.map { "- ${it.category}: Limit ৳${it.amount}" }.joinToString("\n")

        val langConstraint = if (language == "bn") {
            "Please respond strictly in Bengali (Bangla language) using beautiful formal terms."
        } else {
            "Please respond strictly in English using elegant financial advice."
        }

        return """
            You are a highly premium Smart AI Financial Planner. Analyze the user's spending habits.
            
            Current Financial Snapshot:
            - Total Income: ৳$totalIncome
            - Total Expenses: ৳$totalExpense
            - Net Monthly Savings: ৳$saving
            - Financial Health Score: ${calculateHealthScore(totalIncome, totalExpense)}/100
            
            Budget Limits Configured:
            $budgetsSummary
            
            Expense Category Breakdown:
            $expenseCategorySummary
            
            Please provide a structured response containing:
            1. An overall concise summary of their spending habits (1-2 sentences).
            2. Three specific, actionable suggestions for saving based on overspending or expense categories (e.g., recommend cuts in entertainment or food).
            3. A budget warning or congratulations on saving progress.
            
            Rules:
            - Avoid listing technical instructions or file hierarchies.
            - Speak directly to the user as "your personal AI financial analyst".
            - $langConstraint
        """.trimIndent()
    }

    fun calculateHealthScore(totalIncome: Double, totalExpense: Double): Int {
        if (totalIncome <= 0) return 30 // base standard
        val savingsRate = ((totalIncome - totalExpense) / totalIncome) * 100
        val baseScore = (savingsRate * 0.8 + 50).toInt().coerceIn(0, 100)
        
        // Penalize slightly if budgets are exceeded
        var penalty = 0
        budgets.value.forEach { budget ->
            val spent = transactions.value.filter { it.type == "EXPENSE" && it.category == budget.category }.sumOf { it.amount }
            if (spent > budget.amount) penalty += 8
        }
        return (baseScore - penalty).coerceIn(10, 100)
    }

    // --- CSV & JSON BACKUP CONTROLLERS ---
    fun performExportBackup(onCompleted: (String) -> Unit) {
        viewModelScope.launch {
            val jsonStr = repository.exportToJson(userIdStr.value)
            onCompleted(jsonStr)
        }
    }

    fun performImportBackup(jsonStr: String, onCompleted: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.importFromJson(userIdStr.value, jsonStr)
            onCompleted(result)
        }
    }

    fun performExportCsv(onCompleted: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.generateCsvString(userIdStr.value)
            onCompleted(csv)
        }
    }

    fun performExportPdfReport(onCompleted: (String) -> Unit) {
        viewModelScope.launch {
            val report = repository.generateReportText(userIdStr.value)
            onCompleted(report)
        }
    }
}
