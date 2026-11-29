package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mg.alphaproduction.mreservation.domain.Format
import mg.alphaproduction.mreservation.i18n.LocalStrings

@Composable
fun HomeScreen(vm: MainViewModel, onNewReservation: () -> Unit = {}) {
    val s = LocalStrings.current
    val establishment by vm.establishment.collectAsState()
    val dayBookings by vm.dayBookings.collectAsState()
    val dayLines by vm.dayLines.collectAsState()
    val upcoming by vm.upcoming.collectAsState()

    val today = vm.today.value
    val arrivalsCount = dayBookings.count { it.startDay == today }
    val departuresCount = dayBookings.count { it.endDay == today }
    val pendingCount = dayBookings.count {
        it.status == mg.alphaproduction.mreservation.data.ReservationStatus.PENDING
    }
    val dayAmount = dayLines.sumOf { it.lineTotal }
    val currency = establishment?.currency ?: "Ar"

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewReservation,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(s.newReservation) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        establishment?.name ?: "",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        s.dashboard,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Text(s.today, style = MaterialTheme.typography.titleMedium)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        title = s.arrivals,
                        value = arrivalsCount.toString(),
                        caption = s.arrivalsCaption,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = s.departures,
                        value = departuresCount.toString(),
                        caption = s.departuresCaption,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        title = s.pendingCount,
                        value = pendingCount.toString(),
                        caption = null,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = s.dayPlannedAmount,
                        value = Format.moneyWithCurrency(dayAmount, currency, s.let { langCode() }),
                        caption = s.dayAmountCaption,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(s.upcoming, style = MaterialTheme.typography.titleMedium)
            }

            if (upcoming.isEmpty()) {
                item {
                    Text(s.noUpcoming, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(upcoming, key = { it.id }) { r ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(r.reference, style = MaterialTheme.typography.labelMedium)
                                Text(statusLabel(r.status), style = MaterialTheme.typography.labelMedium)
                            }
                            Text(r.clientName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${Format.range(r.startDay, r.endDay, langCode())} · " +
                                    Format.moneyWithCurrency(r.total, currency, langCode()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    s.noSyncInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/** Code langue courant (fr/en) pour les formats. */
@Composable
fun langCode(): String = LocalStrings.current.let {
    if (it === mg.alphaproduction.mreservation.i18n.StringsEn) "en" else "fr"
}

@Composable
private fun StatCard(title: String, value: String, caption: String?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (caption != null) {
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
