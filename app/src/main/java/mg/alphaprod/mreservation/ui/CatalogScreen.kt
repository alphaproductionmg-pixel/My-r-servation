package mg.alphaprod.mreservation.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import mg.alphaprod.mreservation.data.Category
import mg.alphaprod.mreservation.data.CategoryOption
import mg.alphaprod.mreservation.data.OccupancyMode
import mg.alphaprod.mreservation.data.PricingUnit
import mg.alphaprod.mreservation.data.Service
import mg.alphaprod.mreservation.data.ServiceOption
import mg.alphaprod.mreservation.domain.Format
import mg.alphaprod.mreservation.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(vm: MainViewModel) {
    val s = LocalStrings.current
    val lang = langCode()
    val scope = rememberCoroutineScope()
    val currency = vm.establishment.value?.currency ?: "Ar"

    val allCategories by vm.categories.collectAsState()
    val allServices by vm.services.collectAsState()
    val showArchivedCat by vm.showArchivedCategories.collectAsState()
    val showArchivedSvc by vm.showArchivedServices.collectAsState()
    val selectedId by vm.selectedCategoryId.collectAsState()

    val visibleCategories = allCategories.filter { showArchivedCat || !it.archived }
    val selectedCategory = visibleCategories.firstOrNull { it.id == selectedId }
        ?: visibleCategories.firstOrNull()
    val allOptions by vm.categoryOptions.collectAsState()
    val allServiceOptions by vm.serviceOptions.collectAsState()
    val visibleOptions = allOptions.filter {
        it.categoryId == selectedCategory?.id && (showArchivedSvc || !it.archived)
    }
    val visibleServices = allServices.filter {
        it.categoryId == selectedCategory?.id && (showArchivedSvc || !it.archived)
    }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryDialogMode by remember { mutableStateOf(CategoryDialogMode.ADD) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var showArchiveCategoryConfirm by remember { mutableStateOf(false) }
    var serviceDialogService by remember { mutableStateOf<Service?>(null) }
    var showServiceDialog by remember { mutableStateOf(false) }
    var serviceToArchive by remember { mutableStateOf<Service?>(null) }
    var showOptionSheet by remember { mutableStateOf(false) }
    var optionToEdit by remember { mutableStateOf<CategoryOption?>(null) }
    var optionToDelete by remember { mutableStateOf<CategoryOption?>(null) }

    Scaffold(
        floatingActionButton = {
            if (selectedCategory != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        serviceDialogService = null
                        showServiceDialog = true
                    },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(s.newService) }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(s.catalog, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            // ------------------------------------------------------- catégories
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.categories, style = MaterialTheme.typography.titleMedium)
                    Row {
                        IconButton(onClick = {
                            categoryDialogMode = CategoryDialogMode.ADD
                            categoryToEdit = null
                            showCategoryDialog = true
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = s.newCategory)
                        }
                    }
                }
            }

            if (visibleCategories.isEmpty()) {
                item { Text(s.noCategoryYet, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(visibleCategories, key = { it.id }) { c ->
                            FilterChip(
                                selected = selectedCategory?.id == c.id,
                                onClick = { vm.selectedCategoryId.value = c.id },
                                label = {
                                    Text(if (c.archived) "${c.name} (${s.archivedTag})" else c.name)
                                }
                            )
                        }
                    }
                }
            }

            // Actions catégorie
            if (selectedCategory != null) {
                val cat = selectedCategory
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            categoryDialogMode = CategoryDialogMode.RENAME
                            categoryToEdit = cat
                            showCategoryDialog = true
                        }) { Text(s.renameCategory) }

                        TextButton(onClick = {
                            if (cat.archived) {
                                scope.launch { vm.setCategoryArchived(cat.id, false) }
                            } else {
                                showArchiveCategoryConfirm = true
                            }
                        }) {
                            Text(if (cat.archived) s.unarchiveCategory else s.archiveCategory)
                        }

                        IconButton(onClick = { scope.launch { vm.moveCategory(cat.id, true) } }) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = s.moveUp)
                        }
                        IconButton(onClick = { scope.launch { vm.moveCategory(cat.id, false) } }) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = s.moveDown)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(s.showArchived, style = MaterialTheme.typography.labelSmall)
                            Switch(
                                checked = showArchivedSvc,
                                onCheckedChange = { vm.showArchivedServices.value = it }
                            )
                        }
                    }
                }
            }

            // --------------------------------------------------------- services
            item {
                Text(
                    s.servicesInCategory,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (selectedCategory == null) {
                item { Text(s.noCategoryYet, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else if (visibleServices.isEmpty()) {
                item { Text(s.noServiceYet, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            items(visibleServices, key = { it.id }) { service ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(service.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Row {
                                IconButton(onClick = {
                                    serviceDialogService = service
                                    showServiceDialog = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = s.edit)
                                }
                                IconButton(onClick = { serviceToArchive = service }) {
                                    Icon(Icons.Filled.Archive, contentDescription = s.archiveCategory)
                                }
                            }
                        }
                        Text(
                            "${Format.moneyWithCurrency(service.price, currency, lang)} · ${unitLabel(service.unit, s)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        val serviceOpts = allServiceOptions.filter {
                            it.serviceId == service.id && !it.archived
                        }
                        if (serviceOpts.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                serviceOpts.forEach { opt ->
                                    Text(
                                        "• ${opt.name}" +
                                            (if (opt.description.isNotBlank()) " — ${opt.description}" else ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${s.occupancyLabel} : ${occupancyLabel(service.occupancyMode, s)}" +
                                    (if (service.capacity > 0) " (${service.capacity})" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (service.archived) {
                                    Text(s.archivedTag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                } else if (!service.active) {
                                    Text(s.inactiveTag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                }
                                Switch(
                                    checked = service.active,
                                    onCheckedChange = { checked ->
                                        scope.launch { vm.setServiceActive(service.id, checked) }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // --------------------------------------- options personnalisées (maquette 3)
            if (selectedCategory != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            s.optionsSection,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = {
                            optionToEdit = null
                            showOptionSheet = true
                        }) {
                            Text("+ ${s.addOption}")
                        }
                    }
                }
                item {
                    Text(
                        s.optionsHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (visibleOptions.isEmpty()) {
                    item {
                        Text(s.noOptionsYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(visibleOptions, key = { it.id }) { option ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(option.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    if (option.description.isNotBlank()) {
                                        Text(
                                            option.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { optionToEdit = option; showOptionSheet = true }) {
                                    Icon(Icons.Filled.Edit, contentDescription = s.edit)
                                }
                                IconButton(onClick = { optionToDelete = option }) {
                                    Icon(Icons.Filled.Delete, contentDescription = s.delete)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = {
                        categoryDialogMode = CategoryDialogMode.ADD
                        categoryToEdit = null
                        showCategoryDialog = true
                    }) { Text("+ ${s.newCategory}") }
                }
            }
        }
    }

    if (showOptionSheet && selectedCategory != null) {
        val categoryId = selectedCategory!!.id
        val editing = optionToEdit
        OptionSheet(
            initial = editing,
            onDismiss = {
                showOptionSheet = false
                optionToEdit = null
            },
            onConfirm = { name, description ->
                showOptionSheet = false
                scope.launch {
                    vm.saveOption(
                        CategoryOption(
                            id = editing?.id ?: 0L,
                            categoryId = categoryId,
                            name = name,
                            description = description,
                            sortOrder = editing?.sortOrder ?: 0,
                            archived = editing?.archived ?: false
                        )
                    )
                    optionToEdit = null
                }
            }
        )
    }

    optionToDelete?.let { option ->
        ConfirmDialog(
            title = s.delete,
            message = s.confirmDeleteOption,
            confirmLabel = s.delete,
            destructive = true,
            onConfirm = {
                optionToDelete = null
                scope.launch { vm.deleteOption(option.id) }
            },
            onDismiss = { optionToDelete = null }
        )
    }

    if (showCategoryDialog) {
        CategoryDialog(
            mode = categoryDialogMode,
            initialName = categoryToEdit?.name ?: "",
            onConfirm = { name ->
                showCategoryDialog = false
                scope.launch {
                    when (categoryDialogMode) {
                        CategoryDialogMode.ADD -> vm.addCategory(name)
                        CategoryDialogMode.RENAME -> categoryToEdit?.let { vm.renameCategory(it.id, name) }
                    }
                }
            },
            onDismiss = { showCategoryDialog = false }
        )
    }

    selectedCategory?.let { cat ->
        if (showArchiveCategoryConfirm) {
            ConfirmDialog(
                title = s.archiveCategory,
                message = s.confirmArchiveCategory,
                confirmLabel = s.confirm,
                onConfirm = {
                    showArchiveCategoryConfirm = false
                    scope.launch { vm.setCategoryArchived(cat.id, true) }
                },
                onDismiss = { showArchiveCategoryConfirm = false }
            )
        }
    }

    serviceToArchive?.let { service ->
        ConfirmDialog(
            title = s.archiveCategory,
            message = s.confirmArchiveService,
            confirmLabel = s.confirm,
            onConfirm = {
                val id = service.id
                serviceToArchive = null
                scope.launch { vm.setServiceArchived(id, true) }
            },
            onDismiss = { serviceToArchive = null }
        )
    }

    if (showServiceDialog && selectedCategory != null) {
        ServiceDialog(
            service = serviceDialogService,
            categoryId = selectedCategory!!.id,
            initialOptions = serviceDialogService?.let { svc ->
                vm.serviceOptions.value
                    .filter { it.serviceId == svc.id && !it.archived }
                    .map { it.name to it.description }
            } ?: emptyList(),
            onConfirm = { service, optionDrafts ->
                showServiceDialog = false
                scope.launch {
                    val savedId = vm.saveService(service)
                    vm.replaceServiceOptions(savedId, optionDrafts)
                }
            },
            onDismiss = { showServiceDialog = false }
        )
    }
}

private enum class CategoryDialogMode { ADD, RENAME }

@Composable
private fun CategoryDialog(
    mode: CategoryDialogMode,
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(initialName) }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (mode == CategoryDialogMode.ADD) s.newCategory else s.renameCategory)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = false },
                label = { Text(s.categoryName) },
                singleLine = true,
                isError = error,
                supportingText = if (error) {
                    { Text(s.requiredName) }
                } else null
            )
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) error = true else onConfirm(name.trim())
            }) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceDialog(
    service: Service?,
    categoryId: Long,
    initialOptions: List<Pair<String, String>>,
    onConfirm: (Service, List<Pair<String, String>>) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(service?.name ?: "") }
    var description by remember { mutableStateOf(service?.description ?: "") }
    var priceText by remember { mutableStateOf(service?.price?.toString() ?: "0") }
    var unit by remember { mutableStateOf(service?.unit ?: PricingUnit.PER_UNIT) }
    var capacityText by remember { mutableStateOf(service?.capacity?.toString() ?: "0") }
    var occupancy by remember { mutableStateOf(service?.occupancyMode ?: OccupancyMode.NONE) }
    var active by remember { mutableStateOf(service?.active ?: true) }
    var error by remember { mutableStateOf(false) }
    var optionDrafts by remember { mutableStateOf(initialOptions) }
    var optionName by remember { mutableStateOf("") }
    var optionDesc by remember { mutableStateOf("") }
    var optionError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (service == null) s.newService else s.editService) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = false },
                    label = { Text(s.serviceName) },
                    singleLine = true,
                    isError = error,
                    supportingText = if (error) {
                        { Text(s.requiredName) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.description) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text(s.price) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(s.unitLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PricingUnit.entries.forEach { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(unitLabel(u, s)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it.filter { c -> c.isDigit() } },
                    label = { Text(s.capacityLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(s.occupancyLabel, style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        OccupancyMode.NONE to s.occNone,
                        OccupancyMode.NIGHTS to s.occNights,
                        OccupancyMode.QUANTITY to s.occQuantity
                    ).forEach { (m, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.RadioButton(
                                selected = occupancy == m,
                                onClick = { occupancy = m }
                            )
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.activeLabel, modifier = Modifier.padding(end = 8.dp))
                    Switch(checked = active, onCheckedChange = { active = it })
                }

                // ---- Options ajoutées librement par l'utilisateur (ex. Fabricant : Steinberg)
                Spacer(Modifier.height(4.dp))
                Text(s.optionsOnService, style = MaterialTheme.typography.labelLarge)
                if (optionDrafts.isEmpty()) {
                    Text(
                        s.noOptionsYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                optionDrafts.forEachIndexed { index, (optName, optDescription) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(optName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            if (optDescription.isNotBlank()) {
                                Text(
                                    optDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = {
                            optionDrafts = optionDrafts.filterIndexed { i, _ -> i != index }
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = s.delete)
                        }
                    }
                }
                OutlinedTextField(
                    value = optionName,
                    onValueChange = { optionName = it; optionError = false },
                    label = { Text(s.optionName) },
                    singleLine = true,
                    isError = optionError,
                    supportingText = if (optionError) {
                        { Text(s.requiredName) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = optionDesc,
                    onValueChange = { optionDesc = it },
                    label = { Text(s.optionDescription) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        if (optionName.isBlank()) {
                            optionError = true
                        } else {
                            optionDrafts = optionDrafts + (optionName.trim() to optionDesc.trim())
                            optionName = ""
                            optionDesc = ""
                            optionError = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ ${s.addOption}")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) {
                    error = true
                } else {
                    onConfirm(
                        Service(
                            id = service?.id ?: 0L,
                            categoryId = categoryId,
                            name = name.trim(),
                            description = description.trim(),
                            price = priceText.toLongOrNull() ?: 0L,
                            unit = unit,
                            capacity = capacityText.toIntOrNull() ?: 0,
                            occupancyMode = occupancy,
                            active = active,
                            archived = service?.archived ?: false,
                            sortOrder = service?.sortOrder ?: 0
                        ),
                        optionDrafts
                    )
                }
            }) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
private fun unitLabel(unit: PricingUnit, s: mg.alphaprod.mreservation.i18n.Strings): String =
    when (unit) {
        PricingUnit.PER_NIGHT -> s.unitPerNight
        PricingUnit.PER_TRIP -> s.unitPerTrip
        PricingUnit.PER_PERSON -> s.unitPerPerson
        PricingUnit.PER_HOUR -> s.unitPerHour
        PricingUnit.PER_DAY -> s.unitPerDay
        PricingUnit.PER_UNIT -> s.unitPerUnit
        PricingUnit.PER_FLAT -> s.unitPerFlat
    }

@Composable
private fun occupancyLabel(mode: OccupancyMode, s: mg.alphaprod.mreservation.i18n.Strings): String =
    when (mode) {
        OccupancyMode.NONE -> s.occNone
        OccupancyMode.NIGHTS -> s.occNights
        OccupancyMode.QUANTITY -> s.occQuantity
    }

/** Feuille « Ajouter / Modifier une option » (maquette 3). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionSheet(
    initial: CategoryOption?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, description: String) -> Unit
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var error by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (initial == null) s.addOption else s.editOption,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                s.optionsHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = false },
                label = { Text(s.optionName) },
                singleLine = true,
                isError = error,
                supportingText = if (error) {
                    { Text(s.requiredName) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(s.optionDescription) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (name.isBlank()) error = true
                    else onConfirm(name.trim(), description.trim())
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(s.save)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
