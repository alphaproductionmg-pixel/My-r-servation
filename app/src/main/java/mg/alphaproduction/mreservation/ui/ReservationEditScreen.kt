package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.alphaproduction.mreservation.data.Category
import mg.alphaproduction.mreservation.data.OccupancyMode
import mg.alphaproduction.mreservation.data.PaymentStatus
import mg.alphaproduction.mreservation.data.PricingUnit
import mg.alphaproduction.mreservation.data.ReservationStatus
import mg.alphaproduction.mreservation.data.Service
import mg.alphaproduction.mreservation.domain.Availability
import mg.alphaproduction.mreservation.domain.ConflictInfo
import mg.alphaproduction.mreservation.domain.Format
import mg.alphaproduction.mreservation.i18n.LocalStrings

private data class LineUi(
    val draft: LineDraft,
    val service: Service
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationEditScreen(
    vm: MainViewModel,
    reservationId: Long,
    onDone: () -> Unit
) {
    val s = LocalStrings.current
    val lang = langCode()
    val scope = rememberCoroutineScope()
    val currency = vm.establishment.value?.currency ?: "Ar"
    val isNew = reservationId == 0L

    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientEmail by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(ReservationStatus.CONFIRMED) }
    var paymentStatus by remember { mutableStateOf(PaymentStatus.UNPAID) }
    var depositText by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var createdAt by remember { mutableStateOf(0L) }
    var lines by remember { mutableStateOf<List<LineUi>>(emptyList()) }
    var loaded by remember { mutableStateOf(isNew) }

    var showAddLine by remember { mutableStateOf(false) }
    var conflicts by remember { mutableStateOf<List<ConflictInfo>?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showCancel by remember { mutableStateOf(false) }

    LaunchedEffect(reservationId) {
        if (!isNew) {
            val r = vm.getReservation(reservationId) ?: return@LaunchedEffect
            clientName = r.clientName
            clientPhone = r.clientPhone
            clientEmail = r.clientEmail
            notes = r.notes
            status = r.status
            paymentStatus = r.paymentStatus
            depositText = r.deposit.toString()
            reference = r.reference
            createdAt = r.createdAt
            lines = vm.getLines(reservationId).mapNotNull { line ->
                val service = vm.getService(line.serviceId) ?: return@mapNotNull null
                LineUi(
                    draft = LineDraft(
                        serviceId = line.serviceId,
                        quantity = line.quantity,
                        startDay = line.startDay,
                        endDay = line.endDay,
                        startTime = line.startTime,
                        endTime = line.endTime
                    ),
                    service = service
                )
            }
            loaded = true
        }
    }

    fun lineAmount(ui: LineUi): Long {
        val (ns, ne) = Availability.normalize(ui.draft.startDay, ui.draft.endDay)
        return Format.lineTotal(ui.service.price, ui.draft.quantity, ui.service.unit, ns, ne)
    }

    val total = lines.sumOf { lineAmount(it) }
    val deposit = (depositText.toLongOrNull() ?: 0L).coerceIn(0L, total)
    val solde = total - deposit

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isNew) s.newReservationTitle else s.editReservationTitle) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.close)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isNew && reference.isNotEmpty()) {
                Text(
                    "$reference · ${s.createdAtLabel} ${Format.date(Format.millisToLocalEpochDay(createdAt), lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it; formError = null },
                label = { Text(s.clientName) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clientPhone,
                onValueChange = { clientPhone = it },
                label = { Text(s.clientPhone) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clientEmail,
                onValueChange = { clientEmail = it },
                label = { Text(s.clientEmail) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Statut de réservation
            Text(s.status, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ReservationStatus.PENDING to s.statusPending,
                    ReservationStatus.CONFIRMED to s.statusConfirmed,
                    ReservationStatus.COMPLETED to s.statusCompleted,
                    ReservationStatus.CANCELLED to s.statusCancelled
                ).forEach { (st, label) ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(label) }
                    )
                }
            }

            // Statut de paiement
            Text(s.payment, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    PaymentStatus.UNPAID to s.paymentUnpaid,
                    PaymentStatus.PARTIAL to s.paymentPartial,
                    PaymentStatus.PAID to s.paymentPaid
                ).forEach { (ps, label) ->
                    FilterChip(
                        selected = paymentStatus == ps,
                        onClick = { paymentStatus = ps },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = depositText,
                onValueChange = { depositText = it.filter { c -> c.isDigit() } },
                label = { Text("${s.depositLabel} (${currency})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(s.notes) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Prestations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.addService, style = MaterialTheme.typography.titleMedium)
                Text(s.lineCount.format(lines.size), style = MaterialTheme.typography.labelMedium)
            }

            if (lines.isEmpty()) {
                Text(s.noLineYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            lines.forEachIndexed { index, ui ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ui.service.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { lines = lines.filterIndexed { i, _ -> i != index } }) {
                                Icon(Icons.Filled.Delete, contentDescription = s.delete)
                            }
                        }
                        Text(
                            "${s.quantity} : ${ui.draft.quantity} · " +
                                "${Format.range(ui.draft.startDay, ui.draft.endDay, lang)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (ui.draft.startTime != null || ui.draft.endTime != null) {
                            Text(
                                "${Format.time(ui.draft.startTime)} → ${Format.time(ui.draft.endTime)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            "${s.lineTotalLabel} : ${Format.moneyWithCurrency(lineAmount(ui), currency, lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showAddLine = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ ${s.addService}")
            }

            ErrorText(formError)

            // Totaux
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.totalLabel, fontWeight = FontWeight.Bold)
                        Text(Format.moneyWithCurrency(total, currency, lang), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.depositLabel)
                        Text(Format.moneyWithCurrency(deposit, currency, lang))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.soldeLabel)
                        Text(Format.moneyWithCurrency(solde, currency, lang))
                    }
                }
            }

            Button(
                onClick = {
                    when {
                        clientName.isBlank() -> formError = s.enterClientName
                        lines.isEmpty() -> formError = s.atLeastOneLine
                        lines.any { it.draft.endDay < it.draft.startDay } -> formError = s.endDateBeforeStart
                        else -> {
                            formError = null
                            saving = true
                            val draft = ReservationDraft(
                                id = reservationId,
                                clientName = clientName,
                                clientPhone = clientPhone,
                                clientEmail = clientEmail,
                                status = status,
                                paymentStatus = paymentStatus,
                                deposit = deposit,
                                notes = notes,
                                lines = lines.map { it.draft }
                            )
                            scope.launch {
                                when (val result = vm.saveReservation(draft)) {
                                    is SaveResult.Success -> onDone()
                                    is SaveResult.Conflicts -> {
                                        conflicts = result.conflicts
                                        saving = false
                                    }
                                    is SaveResult.Failure -> {
                                        formError = if (result.message == "no-lines") s.atLeastOneLine else s.error
                                        saving = false
                                    }
                                }
                            }
                        }
                    }
                },
                enabled = !saving && loaded,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(s.save)
            }

            if (!isNew) {
                OutlinedButton(
                    onClick = { showCancel = true },
                    enabled = status != ReservationStatus.CANCELLED,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(s.cancelReservationAction)
                }
                OutlinedButton(
                    onClick = { showDelete = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(s.deleteReservationAction, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showAddLine) {
        AddLineDialog(
            vm = vm,
            onDismiss = { showAddLine = false },
            onConfirm = { lineUi ->
                lines = lines + lineUi
                showAddLine = false
            }
        )
    }

    conflicts?.let { list ->
        AlertDialog(
            onDismissRequest = { conflicts = null },
            title = { Text(s.conflictTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    list.forEach { c ->
                        Text(s.conflictTemplate.format(c.serviceName, c.existing, c.capacity, c.requested))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { conflicts = null }) { Text(s.ok) }
            }
        )
    }

    if (showDelete) {
        ConfirmDialog(
            title = s.deleteReservationAction,
            message = s.confirmDeleteReservation,
            confirmLabel = s.delete,
            destructive = true,
            onConfirm = {
                showDelete = false
                scope.launch {
                    vm.deleteReservation(reservationId)
                    onDone()
                }
            },
            onDismiss = { showDelete = false }
        )
    }

    if (showCancel) {
        ConfirmDialog(
            title = s.cancelReservationAction,
            message = s.confirmCancelReservation,
            confirmLabel = s.confirm,
            onConfirm = {
                showCancel = false
                scope.launch {
                    vm.setReservationStatus(reservationId, ReservationStatus.CANCELLED)
                    onDone()
                }
            },
            onDismiss = { showCancel = false }
        )
    }
}

// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerField(label: String, day: Long, onDay: (Long) -> Unit) {
    val s = LocalStrings.current
    val lang = langCode()
    var show by remember { mutableStateOf(false) }
    val state = rememberDatePickerState(initialSelectedDateMillis = Format.epochDayToMillis(day))

    OutlinedTextField(
        value = Format.date(day, lang),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { show = true }) {
                Icon(Icons.Filled.CalendarToday, contentDescription = label)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { show = true }
    )

    if (show) {
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onDay(Format.millisToEpochDay(it)) }
                    show = false
                }) { Text(s.ok) }
            },
            dismissButton = {
                TextButton(onClick = { show = false }) { Text(s.cancel) }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerField(label: String, minutes: Int?, onMinutes: (Int?) -> Unit) {
    val s = LocalStrings.current
    var show by remember { mutableStateOf(false) }
    val state = rememberTimePickerState(
        initialHour = (minutes ?: 720) / 60,
        initialMinute = (minutes ?: 720) % 60
    )

    OutlinedTextField(
        value = Format.time(minutes),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { show = true }) {
                Icon(Icons.Filled.CalendarToday, contentDescription = label)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { show = true }
    )

    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text(label) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    onMinutes(state.hour * 60 + state.minute)
                    show = false
                }) { Text(s.ok) }
            },
            dismissButton = {
                Row {
                    if (minutes != null) {
                        TextButton(onClick = {
                            onMinutes(null)
                            show = false
                        }) { Text(s.none) }
                    }
                    TextButton(onClick = { show = false }) { Text(s.cancel) }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLineDialog(
    vm: MainViewModel,
    onDismiss: () -> Unit,
    onConfirm: (LineUi) -> Unit
) {
    val s = LocalStrings.current
    val lang = langCode()
    val currency = vm.establishment.value?.currency ?: "Ar"
    val categories = vm.categories.value.filter { !it.archived }

    var selectedCategory by remember { mutableStateOf<Category?>(categories.firstOrNull()) }
    var selectedService by remember { mutableStateOf<Service?>(null) }
    var quantityText by remember { mutableStateOf("1") }
    var startDay by remember { mutableStateOf(Format.today()) }
    var endDay by remember { mutableStateOf(Format.today()) }
    var startTime by remember { mutableStateOf<Int?>(null) }
    var endTime by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val services = vm.services.value.filter {
        it.categoryId == selectedCategory?.id && it.active && !it.archived
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.addService) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // Catégorie
                Text(s.chooseCategory, style = MaterialTheme.typography.labelLarge)
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    androidx.compose.foundation.lazy.items(categories, key = { it.id }) { c ->
                        FilterChip(
                            selected = selectedCategory?.id == c.id,
                            onClick = {
                                selectedCategory = c
                                selectedService = null
                            },
                            label = { Text(c.name) }
                        )
                    }
                }

                // Service
                Text(s.chooseService, style = MaterialTheme.typography.labelLarge)
                if (services.isEmpty()) {
                    Text(s.noServiceYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        androidx.compose.foundation.lazy.items(services, key = { it.id }) { service ->
                            FilterChip(
                                selected = selectedService?.id == service.id,
                                onClick = { selectedService = service },
                                label = { Text(service.name) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter { c -> c.isDigit() } },
                    label = { Text(s.quantity) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val isNight = selectedService?.unit == PricingUnit.PER_NIGHT
                if (isNight) {
                    DatePickerField(s.arrival, startDay) { startDay = it }
                    DatePickerField(s.departure, endDay) { endDay = it }
                } else {
                    DatePickerField(s.dateLabel, startDay) { startDay = it; if (endDay < startDay) endDay = startDay }
                    DatePickerField(s.toDate, endDay) { endDay = it }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box1(Modifier.weight(1f)) {
                        TimePickerField(s.startTimeLabel, startTime) { startTime = it }
                    }
                    Box1(Modifier.weight(1f)) {
                        TimePickerField(s.endTimeLabel, endTime) { endTime = it }
                    }
                }

                selectedService?.let { service ->
                    val (ns, ne) = Availability.normalize(startDay, endDay)
                    val qty = (quantityText.toIntOrNull() ?: 1).coerceAtLeast(1)
                    val amount = Format.lineTotal(service.price, qty, service.unit, ns, ne)
                    Text(
                        "${s.lineTotalLabel} : ${Format.moneyWithCurrency(amount, currency, lang)}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (service.occupancyMode == OccupancyMode.NONE || service.capacity <= 0) {
                        Text(s.occNone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(
                            "${s.occupancyLabel} : ${service.capacity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                ErrorText(error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val service = selectedService
                val qty = quantityText.toIntOrNull() ?: 1
                when {
                    service == null -> error = if (services.isEmpty()) s.noServiceYet else s.chooseService
                    endDay < startDay -> error = s.endDateBeforeStart
                    else -> onConfirm(
                        LineUi(
                            draft = LineDraft(
                                serviceId = service.id,
                                quantity = qty.coerceAtLeast(1),
                                startDay = startDay,
                                endDay = endDay,
                                startTime = startTime,
                                endTime = endTime
                            ),
                            service = service
                        )
                    )
                }
            }) { Text(s.add) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

/** Petit conteneur pour aligner deux champs sur une ligne. */
@Composable
private fun Box1(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier) { content() }
}
