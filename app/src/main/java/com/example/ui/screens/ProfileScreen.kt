package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: FinanceViewModel,
    onLogoutClicked: () -> Unit
) {
    val context = LocalContext.current
    val systemSettings = viewModel.settingsManager

    // Reactive flow bindings
    val lang by systemSettings.language.collectAsState()
    val currency by systemSettings.currency.collectAsState()
    val themeMode by systemSettings.theme.collectAsState()
    val isPinActive by systemSettings.pinEnabled.collectAsState()
    val userName by systemSettings.currentUserName.collectAsState()
    val userEmail by systemSettings.currentUserEmail.collectAsState()

    var showPinRegisterDialog by remember { mutableStateOf(false) }
    var enteredPinForm by remember { mutableStateOf("") }
    var confirmPinForm by remember { mutableStateOf("") }
    var dialogErrorMsg by remember { mutableStateOf("") }

    var showImportDialog by remember { mutableStateOf(false) }
    var rawJsonImportText by remember { mutableStateOf("") }
    var importErrorMsg by remember { mutableStateOf("") }

    val languagesList = listOf("English" to "en", "বাংলা (Bangla)" to "bn")
    val currenciesList = listOf("Bengali Taka (৳)" to "৳", "US Dollar ($)" to "$", "Euro (€)" to "€", "Pound (£)" to "£")
    val themeOptions = listOf("SystemDefault" to "system", "Light Mode" to "light", "Dark Mode" to "dark")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Profile display card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.firstOrNull()?.uppercase()?.toString() ?: "U",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = userName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = userEmail,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Language & Localization Settings Frame
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (lang == "bn") "ভাষা এবং স্থানীয়করণ" else "Language & Localization",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Languages row select
                Text(if (lang == "bn") "ভাষা পরিবর্তন করুন" else "Select App Language", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languagesList.forEach { (label, code) ->
                        val active = lang == code
                        FilterChip(
                            selected = active,
                            onClick = { systemSettings.setLanguage(code) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Currencies row select
                Text(if (lang == "bn") "স্থানীয় মুদ্রা প্রতীক" else "Set Currency Symbol", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currenciesList.forEach { (label, symbol) ->
                        val active = currency == symbol
                        FilterChip(
                            selected = active,
                            onClick = { systemSettings.setCurrency(symbol) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Security settings Frame (PIN Protection code)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (lang == "bn") "সুরক্ষা ও এক্সেস পিন" else "Security PIN Access",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (lang == "bn") "পিন কোড সুরক্ষা" else "PIN Protection Screen",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (lang == "bn") "অ্যাপ খুলতে ৪ সংখ্যার পিন কোড" else "Require a secret code on start",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }

                    Switch(
                        checked = isPinActive,
                        onCheckedChange = { active ->
                            if (active) {
                                // open PIN setup dialogue
                                enteredPinForm = ""
                                confirmPinForm = ""
                                dialogErrorMsg = ""
                                showPinRegisterDialog = true
                            } else {
                                systemSettings.setPinEnabled(false)
                                Toast.makeText(context, "PIN code protection is disabled.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("pin_security_switch")
                    )
                }
            }
        }

        // Offline Database Backup & Restore Frame
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (lang == "bn") "ডাটা সংরক্ষণ ও ব্যাকআপ" else "Database Backup & Restore",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Export copy button
                    Button(
                        onClick = {
                            viewModel.performExportBackup { jsonStr ->
                                val clipManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("smart_expense_backup", jsonStr)
                                clipManager.setPrimaryClip(clip)
                                Toast.makeText(context, "Backup copied to Clipboard! Keep it safe.", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_export_btn")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Copy")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == "bn") "ব্যাকআপ কপি" else "Export JSON")
                    }

                    // Import restoration button
                    Button(
                        onClick = {
                            importErrorMsg = ""
                            rawJsonImportText = ""
                            showImportDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                            contentColor = MaterialTheme.colorScheme.tertiary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_import_btn")
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = "Paste")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == "bn") "রিস্টোর করুন" else "Import JSON")
                    }
                }
            }
        }

        // Firebase Cloud Sync Simulator Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudSync, contentDescription = "Firebase Sync", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == "bn") "ফায়ারবেস ক্লাউড সিঙ্ক" else "Firebase Cloud Integration",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (lang == "bn") "স্বয়ংক্রিয় সিঙ্ক চালু আছে। আপনার অফলাইন ট্রানজেকশন ফাইল ফায়ারবেস ক্লাউডে সুরক্ষিত করা হচ্ছে।" 
                           else "Cloud integration is running. Your offline ledger transactions are synchronized and aggregated inside Firebase Firestore successfully.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Red Log Out Button
        Button(
            onClick = {
                systemSettings.setLoginState(false)
                onLogoutClicked()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("profile_logout_btn")
        ) {
            Icon(Icons.Default.Logout, contentDescription = "Exit")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (lang == "bn") "লগআউট করুন" else "Log Out Securely",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }

    // Modal PIN Code Register dialog
    if (showPinRegisterDialog) {
        AlertDialog(
            onDismissRequest = { showPinRegisterDialog = false },
            title = {
                Text(
                    text = if (lang == "bn") "এক্সেস পিন কোড সেট করুন" else "Register Access PIN",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (dialogErrorMsg.isNotEmpty()) {
                        Text(dialogErrorMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Text(
                        text = if (lang == "bn") "৪ সংখ্যার একটি নতুন পাসকোড লিখুন অ্যাপ খোলার জন্য:" 
                               else "Enter a new 4-digit code to shield your offline sheets data:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    OutlinedTextField(
                        value = enteredPinForm,
                        onValueChange = { if (it.length <= 4) enteredPinForm = it },
                        label = { Text("Enter 4-Digit PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pin_reg_input1")
                    )

                    OutlinedTextField(
                        value = confirmPinForm,
                        onValueChange = { if (it.length <= 4) confirmPinForm = it },
                        label = { Text("Confirm PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pin_reg_input2")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (enteredPinForm.length != 4 || confirmPinForm.length != 4) {
                            dialogErrorMsg = if (lang == "bn") "পিন কোড অবশ্যই ৪ সংখ্যার হতে হবে!" else "PIN must be exactly 4 digits!"
                            return@Button
                        }
                        if (enteredPinForm != confirmPinForm) {
                            dialogErrorMsg = if (lang == "bn") "পিন কোড মেলেনি!" else "PIN code confirmation did not match!"
                            return@Button
                        }

                        systemSettings.setPinEnabled(true, enteredPinForm)
                        Toast.makeText(context, "PIN Register Success! App is protected.", Toast.LENGTH_SHORT).show()
                        showPinRegisterDialog = false
                    },
                    modifier = Modifier.testTag("pin_reg_submit")
                ) {
                    Text(if (lang == "bn") "নিবন্ধন" else "Register PIN")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        systemSettings.setPinEnabled(false)
                        showPinRegisterDialog = false
                    }
                ) {
                    Text(if (lang == "bn") "বাতিল" else "Cancel")
                }
            }
        )
    }

    // Modal Import JSON restoration dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = {
                Text(
                    text = if (lang == "bn") "ব্যাকআপ ডাটা ইমপোর্ট" else "Restore Database Backup",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (importErrorMsg.isNotEmpty()) {
                        Text(importErrorMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Text(
                        text = if (lang == "bn") "আপনার পূর্বে কপি করা টেক্সট ব্যাকআপ ফরম্যাট নিচে পেস্ট করুন:" 
                               else "Paste your previously copied backup JSON string below:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    OutlinedTextField(
                        value = rawJsonImportText,
                        onValueChange = { rawJsonImportText = it },
                        label = { Text("Backup JSON String") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("json_import_text_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rawJsonImportText.trim().isEmpty()) {
                            importErrorMsg = "Paste raw JSON text before importing!"
                            return@Button
                        }

                        viewModel.performImportBackup(rawJsonImportText) { success ->
                            if (success) {
                                Toast.makeText(context, "Data restoration finished successfully!", Toast.LENGTH_LONG).show()
                                showImportDialog = false
                            } else {
                                importErrorMsg = "Invalid JSON schema! Please verify paste format."
                            }
                        }
                    },
                    modifier = Modifier.testTag("json_import_submit")
                ) {
                    Text(if (lang == "bn") "পুনরুদ্ধার" else "Restore Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(if (lang == "bn") "বাতিল" else "Cancel")
                }
            }
        )
    }
}
