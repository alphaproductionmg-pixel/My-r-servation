package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mg.alphaproduction.mreservation.domain.Format
import mg.alphaproduction.mreservation.i18n.LocalStrings
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(vm: MainViewModel) {
    val s = LocalStrings.current
    val lang = langCode()
    val today = remember { Format.today() }
    var monthOffset by remember { mutableStateOf(0L) }
    var selectedDay by remember { mutableStateOf(today) }

    val yearMonth = YearMonth.from(LocalDate.ofEpochDay(today)).plusMonths(monthOffset)
    val firstDay = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()
    // Lundi = 1 … dimanche = 7 (ISO)
    val leadingBlanks = firstDay.dayOfWeek.value - 1

    val dayBookings by vm.reservationsOnDay(selectedDay)
        .collectAsState(initial = emptyList())
    val allReservations by vm.allReservations.collectAsState()

    Column(Modifier.fillMaxSize()) {
        // En-tête de mois
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { monthOffset-- }) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = s.prevMonth)
            }
            Text(
                Format.monthYear(firstDay.toEpochDay(), lang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { monthOffset++ }) {
                Icon(Icons.Filled.ChevronRight, contentDescription = s.nextMonth)
            }
        }

        // Jours de la semaine
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            for (d in 1..7) {
                Text(
                    Format.weekday(d, lang),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        // Grille des jours
        val cells = leadingBlanks + daysInMonth
        val rows = (cells + 6) / 7
        Column(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (row in 0 until rows) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (col in 0 until 7) {
                        val index = row * 7 + col
                        val dayOfMonth = index - leadingBlanks + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayOfMonth in 1..daysInMonth) {
                                val day = firstDay.withDayOfMonth(dayOfMonth).toEpochDay()
                                DayCell(
                                    dayOfMonth = dayOfMonth,
                                    isSelected = day == selectedDay,
                                    isToday = day == today,
                                    hasBookings = allReservations.any { r ->
                                        r.status != mg.alphaproduction.mreservation.data.ReservationStatus.CANCELLED &&
                                            r.startDay <= day && r.endDay > day
                                    },
                                    onClick = { selectedDay = day }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Réservations du jour sélectionné
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "${s.reservationsOfTheDay} — ${Format.date(selectedDay, lang)}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            if (dayBookings.isEmpty()) {
                item {
                    Text(s.noReservationThisDay, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(dayBookings, key = { it.id }) { r ->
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
                                "${Format.range(r.startDay, r.endDay, lang)} · " +
                                    Format.moneyWithCurrency(
                                        r.total,
                                        vm.establishment.value?.currency ?: "Ar",
                                        lang
                                    ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    dayOfMonth: Int,
    isSelected: Boolean,
    isToday: Boolean,
    hasBookings: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        isSelected -> MaterialTheme.colorScheme.primary
        hasBookings -> MaterialTheme.colorScheme.primaryContainer
        isToday -> MaterialTheme.colorScheme.surfaceVariant
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday || hasBookings) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}
