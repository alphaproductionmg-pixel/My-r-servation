package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.alphaproduction.mreservation.i18n.LocalStrings

private val CURRENCIES = listOf("Ar", "MGA", "EUR", "USD")

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(vm: MainViewModel, onDone: () -> Unit) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("Ar") }
    var timezone by remember { mutableStateOf("Indian/Antananarivo") }
    var nameError by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(s.setupTitle, style = MaterialTheme.typography.headlineSmall)
        Text(
            s.setupSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; nameError = false },
            label = { Text(s.establishmentName) },
            singleLine = true,
            isError = nameError,
            supportingText = if (nameError) {
                { Text(s.requiredName) }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )

        Text(s.currency, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CURRENCIES.forEach { c ->
                FilterChip(
                    selected = currency == c,
                    onClick = { currency = c },
                    label = { Text(c) }
                )
            }
        }

        OutlinedTextField(
            value = timezone,
            onValueChange = { timezone = it },
            label = { Text(s.timezone) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (name.isBlank()) {
                    nameError = true
                } else {
                    saving = true
                    scope.launch {
                        vm.createEstablishment(name.trim(), currency, timezone.trim())
                        onDone()
                    }
                }
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(s.createSpace)
        }
    }
}
