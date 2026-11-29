package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mg.alphaproduction.mreservation.data.Reservation
import mg.alphaproduction.mreservation.data.ReservationStatus
import mg.alphaproduction.mreservation.domain.Format
import mg.alphaproduction.mreservation.i18n.LocalStrings

/**
 * Accueil « cockpit » (maquette 1) : bandeau du jour, KPI,
 * actions rapides, prochaines réservations.
 */
@Composable
fun HomeScreen(
    vm: MainViewModel,
    onNewReservation: () -> Unit = {},
    onNavigate: (String) -> Unit = {}
) {
    val s = LocalStrings.current
    val lang = langCode()

    LaunchedEffect(Unit) { vm.refreshToday() }

    val establishment by vm.establishment.collectAsState()
    val dayBookings by vm.dayBookings.collectAsState()
    val dayLines by vm.dayLines.collectAsState()
    val upcoming by vm.upcoming.collectAsState()
    val allReservations by vm.allReservations.collectAsState()

    val today = vm.today.value
    val arrivalsCount = dayBookings.count { it.startDay == today }
    val departuresCount = dayBookings.count { it.endDay == today }
    val activeCount = allReservations.count { it.status != ReservationStatus.CANCELLED }
    val pendingCount = allReservations.count { it.status == ReservationStatus.PENDING }
    val dayAmount = dayLines.sumOf { it.lineTotal }
    val remaining = allReservations
        .filter { it.status != ReservationStatus.CANCELLED }
        .sumOf { it.solde }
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // -------------------------------------------------- bandeau du jour
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Palette.OceanBlue),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            establishment?.name ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "${s.today} · ${Format.date(today, lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // ------------------------------------------------ arrivées / départs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigStatCard(
                        title = s.arrivals,
                        value = arrivalsCount.toString(),
                        caption = s.arrivalsCaption,
                        icon = Icons.Filled.EventAvailable,
                        container = Palette.GreenArrivalBg,
                        content = Palette.GreenArrival,
                        modifier = Modifier.weight(1f)
                    )
                    BigStatCard(
                        title = s.departures,
                        value = departuresCount.toString(),
                        caption = s.departuresCaption,
                        icon = Icons.Filled.EventBusy,
                        container = Palette.OrangeDepartureBg,
                        content = Palette.OrangeDeparture,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ------------------------------------------------------------ KPI
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = s.activeReservations,
                        value = activeCount.toString(),
                        icon = Icons.Filled.CalendarMonth,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = s.pendingCount,
                        value = pendingCount.toString(),
                        icon = Icons.Filled.Pending,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = s.dayPlannedAmount,
                        value = Format.money(dayAmount, lang),
                        icon = Icons.Filled.Payments,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = s.soldeLabel,
                        value = Format.money(remaining, lang),
                        icon = Icons.Filled.Payments,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Text(
                    s.dayAmountCaption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // -------------------------------------------------- actions rapides
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickAction(
                        label = s.newReservation,
                        icon = Icons.Filled.Add,
                        onClick = onNewReservation,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAction(
                        label = s.navCalendar,
                        icon = Icons.Filled.CalendarMonth,
                        onClick = { onNavigate("calendar") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickAction(
                        label = s.navCatalog,
                        icon = Icons.Filled.Category,
                        onClick = { onNavigate("catalog") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ------------------------------------------------- prochaines résa
            item {
                Text(s.upcoming, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            if (upcoming.isEmpty()) {
                item {
                    Text(s.noUpcoming, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(upcoming, key = { it.id }) { r ->
                    BookingCard(r = r, currency = currency, lang = lang)
                }
            }

            item {
                Text(
                    s.noSyncInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun BigStatCard(
    title: String,
    value: String,
    caption: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = container),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.labelMedium, color = content)
            }
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = content)
            Text(caption, style = MaterialTheme.typography.bodySmall, color = content.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Palette.Turquoise, modifier = Modifier.size(20.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(onClick = onClick, modifier = modifier) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Text(" $label", style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun BookingCard(r: Reservation, currency: String, lang: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pastille d'initiales
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    r.clientName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(r.clientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${r.reference} · ${Format.range(r.startDay, r.endDay, lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    Format.moneyWithCurrency(r.total, currency, lang),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Palette.OceanBlue
                )
            }
            StatusBadge(r.status)
        }
    }
}

@Composable
fun StatusBadge(status: ReservationStatus) {
    val s = LocalStrings.current
    Box(
        modifier = Modifier
            .background(statusColor(status), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            statusLabel(status),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = statusOnColor(status)
        )
    }
}

/** Code langue courant (fr/en) pour les formats. */
@Composable
fun langCode(): String = LocalStrings.current.let {
    if (it === mg.alphaproduction.mreservation.i18n.StringsEn) "en" else "fr"
}
