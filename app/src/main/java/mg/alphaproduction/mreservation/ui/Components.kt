package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.alphaproduction.mreservation.data.PaymentStatus
import mg.alphaproduction.mreservation.data.ReservationStatus
import mg.alphaproduction.mreservation.i18n.LocalStrings

/** Carte de section avec titre. */
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

/** Boîte de dialogue de confirmation (suppression, restauration…). */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LocalStrings.current.cancel) }
        }
    )
}

/** Couleur de fond du badge selon le statut (chartre tropical). */
fun statusColor(status: ReservationStatus): androidx.compose.ui.graphics.Color =
    when (status) {
        ReservationStatus.PENDING -> androidx.compose.ui.graphics.Color(0xFFFFE9A8)
        ReservationStatus.CONFIRMED -> androidx.compose.ui.graphics.Color(0xFFCFF0EF)
        ReservationStatus.COMPLETED -> androidx.compose.ui.graphics.Color(0xFFD9F2DC)
        ReservationStatus.CANCELLED -> androidx.compose.ui.graphics.Color(0xFFE8E4DF)
    }

/** Couleur du texte du badge selon le statut. */
fun statusOnColor(status: ReservationStatus): androidx.compose.ui.graphics.Color =
    when (status) {
        ReservationStatus.PENDING -> androidx.compose.ui.graphics.Color(0xFF7A5C00)
        ReservationStatus.CONFIRMED -> androidx.compose.ui.graphics.Color(0xFF0B4F6C)
        ReservationStatus.COMPLETED -> androidx.compose.ui.graphics.Color(0xFF1B5E20)
        ReservationStatus.CANCELLED -> androidx.compose.ui.graphics.Color(0xFF6E645C)
    }

@Composable
fun statusLabel(status: ReservationStatus): String = when (status) {
    ReservationStatus.PENDING -> LocalStrings.current.statusPending
    ReservationStatus.CONFIRMED -> LocalStrings.current.statusConfirmed
    ReservationStatus.COMPLETED -> LocalStrings.current.statusCompleted
    ReservationStatus.CANCELLED -> LocalStrings.current.statusCancelled
}

@Composable
fun paymentLabel(status: PaymentStatus): String = when (status) {
    PaymentStatus.UNPAID -> LocalStrings.current.paymentUnpaid
    PaymentStatus.PARTIAL -> LocalStrings.current.paymentPartial
    PaymentStatus.PAID -> LocalStrings.current.paymentPaid
}

/** Message d'erreur sous un champ. */
@Composable
fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
