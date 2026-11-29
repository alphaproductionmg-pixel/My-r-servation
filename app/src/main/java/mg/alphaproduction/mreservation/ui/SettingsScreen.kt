package mg.alphaproduction.mreservation.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.alphaproduction.mreservation.domain.BackupManager
import mg.alphaproduction.mreservation.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainViewModel) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val establishment by vm.establishment.collectAsState()
    val language by vm.language.collectAsState()

    var name by remember(establishment) { mutableStateOf(establishment?.name ?: "") }
    var currency by remember(establishment) { mutableStateOf(establishment?.currency ?: "Ar") }
    var timezone by remember(establishment) { mutableStateOf(establishment?.timezone ?: "") }
    var savedFlash by remember { mutableStateOf(false) }

    // Export : demande un mot de passe (optionnel) puis un emplacement de fichier.
    var showExportDialog by remember { mutableStateOf(false) }
    var pendingExportPassword by remember { mutableStateOf<String?>(null) }

    // Import : sélection → (mot de passe si chiffré) → confirmation du remplacement.
    var importUri by remember { mutableStateOf<Uri?>(null) }
    var importEncrypted by remember { mutableStateOf(false) }
    var importPassword by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    var importStage by remember { mutableStateOf(ImportStage.NONE) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val password = pendingExportPassword
            pendingExportPassword = null
            scope.launch {
                val result = vm.exportBackup(uri, password)
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) s.exportDone else s.error
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            importUri = uri
            importEncrypted = vm.readBackupEncrypted(uri)
            importPassword = ""
            importError = null
            importStage = if (importEncrypted) ImportStage.PASSWORD else ImportStage.CONFIRM
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(s.settings, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            // ------------------------------------------------------ établissement
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(s.establishmentSection, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(s.establishmentName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it },
                        label = { Text(s.currency) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = timezone,
                        onValueChange = { timezone = it },
                        label = { Text(s.timezone) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                vm.updateEstablishment(
                                    name.ifBlank { establishment?.name ?: "" },
                                    currency.ifBlank { "Ar" },
                                    timezone.ifBlank { establishment?.timezone ?: "" }
                                )
                                snackbarHostState.showSnackbar(s.save)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(s.save) }
                }
            }

            // ---------------------------------------------------------- interface
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(s.interfaceSection, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == "fr",
                            onClick = { vm.setLanguage("fr") },
                            label = { Text(s.languageFR) }
                        )
                        FilterChip(
                            selected = language == "en",
                            onClick = { vm.setLanguage("en") },
                            label = { Text(s.languageEN) }
                        )
                    }
                    Text(s.localDataInfo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(s.noSyncInfo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // --------------------------------------------------------- sauvegarde
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(s.backupSection, style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(s.exportBackup) }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(s.importBackup) }
                    Text(s.passwordLostWarning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }

            // ------------------------------------------------------------- version
            val version = try {
                val pm = androidx.compose.ui.platform.LocalContext.current.packageManager
                val info = pm.getPackageInfo(androidx.compose.ui.platform.LocalContext.current.packageName, 0)
                info.versionName ?: "1.0.0"
            } catch (e: Exception) {
                "1.0.0"
            }
            Text(
                "${s.versionLabel} : $version",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // ---------------------------------------------- dialogue export (mot de passe)
    if (showExportDialog) {
        var exportPassword by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(s.backupPasswordTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = exportPassword,
                        onValueChange = { exportPassword = it },
                        label = { Text(s.backupPassword) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(s.backupPasswordHint, style = MaterialTheme.typography.bodySmall)
                    Text(s.passwordLostWarning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    pendingExportPassword = exportPassword.ifBlank { null }
                    exportLauncher.launch("sauvegarde-myreservation.json")
                }) { Text(s.ok) }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text(s.cancel) }
            }
        )
    }

    // ------------------------------------- confirmation de restauration (remplace)
    if (importStage == ImportStage.CONFIRM && importUri != null) {
        AlertDialog(
            onDismissRequest = { importStage = ImportStage.NONE },
            title = { Text(s.importConfirmTitle) },
            text = { Text(s.importConfirmMessage) },
            confirmButton = {
                TextButton(onClick = {
                    val uri = importUri ?: return@TextButton
                    val password = if (importEncrypted) importPassword.ifBlank { null } else null
                    importStage = ImportStage.NONE
                    scope.launch {
                        val result = vm.restoreBackup(uri, password)
                        if (result.isSuccess) {
                            importUri = null
                            snackbarHostState.showSnackbar(s.importDone)
                        } else {
                            val message = errorMessage(result.exceptionOrNull(), s)
                            if (result.exceptionOrNull() is BackupManager.BackupException.WrongPassword) {
                                importError = message
                                importStage = ImportStage.PASSWORD
                                importUri = uri
                            } else {
                                importUri = null
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    }
                }) { Text(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { importStage = ImportStage.NONE; importUri = null }) {
                    Text(s.cancel)
                }
            }
        )
    }

    // ----------------------------------------- mot de passe de la sauvegarde
    if (importStage == ImportStage.PASSWORD && importUri != null) {
        AlertDialog(
            onDismissRequest = { importStage = ImportStage.NONE; importUri = null },
            title = { Text(s.importPasswordTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = importPassword,
                        onValueChange = { importPassword = it },
                        label = { Text(s.backupPassword) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    importError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    importError = null
                    importStage = ImportStage.CONFIRM
                }) { Text(s.ok) }
            },
            dismissButton = {
                TextButton(onClick = { importStage = ImportStage.NONE; importUri = null }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

private enum class ImportStage { NONE, PASSWORD, CONFIRM }

private fun errorMessage(e: Throwable?, s: mg.alphaproduction.mreservation.i18n.Strings): String =
    when (e) {
        is BackupManager.BackupException.WrongPassword -> s.wrongPassword
        is BackupManager.BackupException.UnsupportedVersion -> s.tooNewBackup
        else -> s.invalidBackup
    }
