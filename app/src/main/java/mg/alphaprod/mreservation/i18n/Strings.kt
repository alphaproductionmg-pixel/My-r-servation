package mg.alphaprod.mreservation.i18n

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Textes de l'interface, en français et en anglais.
 * La langue est choisie dans les Réglages et reste mémorisée sur l'appareil.
 */
interface Strings {
    // Générique
    val ok: String
    val cancel: String
    val confirm: String
    val close: String
    val delete: String
    val edit: String
    val add: String
    val save: String
    val retry: String
    val error: String
    val optional: String
    val none: String
    val requiredName: String

    // Navigation
    val navHome: String
    val navCalendar: String
    val navReservations: String
    val navCatalog: String
    val navSettings: String

    // Configuration initiale
    val setupTitle: String
    val setupSubtitle: String
    val establishmentName: String
    val currency: String
    val timezone: String
    val createSpace: String

    // Tableau de bord
    val dashboard: String
    val today: String
    val arrivals: String
    val departures: String
    val pendingCount: String
    val dayPlannedAmount: String
    val arrivalsCaption: String
    val departuresCaption: String
    val dayAmountCaption: String
    val upcoming: String
    val noUpcoming: String
    val noDataYet: String
    val newReservation: String
    val activeReservations: String

    // Calendrier
    val calendar: String
    val prevMonth: String
    val nextMonth: String
    val reservationsOfTheDay: String
    val noReservationThisDay: String

    // Liste des réservations
    val reservations: String
    val searchPlaceholder: String
    val filterAll: String
    val statusPending: String
    val statusConfirmed: String
    val statusCompleted: String
    val statusCancelled: String
    val paymentUnpaid: String
    val paymentPartial: String
    val paymentPaid: String
    val noReservations: String
    val totalLabel: String
    val depositLabel: String
    val soldeLabel: String
    val reference: String
    val client: String
    val notes: String
    val createdAtLabel: String
    val status: String
    val payment: String
    val optionsSection: String
    val addOption: String
    val editOption: String
    val optionName: String
    val optionDescription: String
    val noOptionsYet: String
    val confirmDeleteOption: String
    val optionsHint: String
    val sectionPrestations: String
    val selectedOptions: String
    val editLine: String
    val optionsOnService: String

    // Édition de réservation
    val newReservationTitle: String
    val editReservationTitle: String
    val clientName: String
    val clientPhone: String
    val clientEmail: String
    val addService: String
    val noLineYet: String
    val quantity: String
    val arrival: String
    val departure: String
    val fromDate: String
    val toDate: String
    val dateLabel: String
    val startTimeLabel: String
    val endTimeLabel: String
    val timeOptional: String
    val chooseCategory: String
    val chooseService: String
    val lineTotalLabel: String
    val enterClientName: String
    val atLeastOneLine: String
    val endDateBeforeStart: String
    val savedOk: String
    val conflictTitle: String
    val conflictTemplate: String
    val cancelReservationAction: String
    val confirmCancelReservation: String
    val deleteReservationAction: String
    val confirmDeleteReservation: String
    val lineCount: String

    // Catalogue
    val catalog: String
    val categories: String
    val newCategory: String
    val renameCategory: String
    val archiveCategory: String
    val unarchiveCategory: String
    val moveUp: String
    val moveDown: String
    val categoryName: String
    val confirmArchiveCategory: String
    val services: String
    val newService: String
    val editService: String
    val serviceName: String
    val description: String
    val price: String
    val unitLabel: String
    val unitPerNight: String
    val unitPerTrip: String
    val unitPerPerson: String
    val unitPerHour: String
    val unitPerDay: String
    val unitPerUnit: String
    val unitPerFlat: String
    val capacityLabel: String
    val occupancyLabel: String
    val occNone: String
    val occNights: String
    val occQuantity: String
    val activeLabel: String
    val showArchived: String
    val noCategoryYet: String
    val noServiceYet: String
    val confirmArchiveService: String
    val servicesInCategory: String
    val archivedTag: String
    val inactiveTag: String

    // Réglages
    val settings: String
    val establishmentSection: String
    val interfaceSection: String
    val backupSection: String
    val exportBackup: String
    val importBackup: String
    val backupPasswordTitle: String
    val backupPasswordHint: String
    val backupPassword: String
    val exportDone: String
    val importConfirmTitle: String
    val importConfirmMessage: String
    val importPasswordTitle: String
    val wrongPassword: String
    val invalidBackup: String
    val tooNewBackup: String
    val importDone: String
    val localDataInfo: String
    val noSyncInfo: String
    val versionLabel: String
    val languageFR: String
    val languageEN: String
    val passwordLostWarning: String
    val backupEncryptedTag: String
}

val LocalStrings = staticCompositionLocalOf<Strings> { StringsFr }

fun stringsFor(languageCode: String): Strings =
    if (languageCode == "en") StringsEn else StringsFr

object StringsFr : Strings {
    override val ok = "OK"
    override val cancel = "Annuler"
    override val confirm = "Confirmer"
    override val close = "Fermer"
    override val delete = "Supprimer"
    override val edit = "Modifier"
    override val add = "Ajouter"
    override val save = "Enregistrer"
    override val retry = "Réessayer"
    override val error = "Une erreur est survenue."
    override val optional = "optionnel"
    override val none = "Aucun"
    override val requiredName = "Le nom est obligatoire."

    override val navHome = "Accueil"
    override val navCalendar = "Calendrier"
    override val navReservations = "Réservations"
    override val navCatalog = "Catalogue"
    override val navSettings = "Réglages"

    override val setupTitle = "Créer votre espace"
    override val setupSubtitle =
        "Cet espace reste sur ce téléphone. Aucune inscription en ligne n'est nécessaire."
    override val establishmentName = "Nom de l'activité"
    override val currency = "Devise"
    override val timezone = "Fuseau horaire"
    override val createSpace = "Créer mon espace"

    override val dashboard = "Tableau de bord"
    override val today = "Aujourd'hui"
    override val arrivals = "Arrivées"
    override val departures = "Départs"
    override val pendingCount = "En attente"
    override val dayPlannedAmount = "Montant prévu du jour"
    override val arrivalsCaption = "Réservations dont l'arrivée est aujourd'hui."
    override val departuresCaption = "Réservations dont le départ est aujourd'hui (jour libéré)."
    override val dayAmountCaption =
        "Somme des prestations actives couvrant aujourd'hui — montant prévu, pas encaissé."
    override val upcoming = "Prochaines réservations"
    override val noUpcoming = "Aucune réservation à venir."
    override val noDataYet = "Aucune donnée pour l'instant."
    override val newReservation = "Nouvelle réservation"
    override val activeReservations = "Réservations actives"

    override val calendar = "Calendrier"
    override val prevMonth = "Mois précédent"
    override val nextMonth = "Mois suivant"
    override val reservationsOfTheDay = "Réservations du jour"
    override val noReservationThisDay = "Aucune réservation ce jour."

    override val reservations = "Réservations"
    override val searchPlaceholder = "Rechercher un client ou une référence"
    override val filterAll = "Tous"
    override val statusPending = "En attente"
    override val statusConfirmed = "Confirmée"
    override val statusCompleted = "Terminée"
    override val statusCancelled = "Annulée"
    override val paymentUnpaid = "Non payé"
    override val paymentPartial = "Acompte versé"
    override val paymentPaid = "Payé"
    override val noReservations = "Aucune réservation."
    override val totalLabel = "Total"
    override val depositLabel = "Acompte"
    override val soldeLabel = "Solde"
    override val reference = "Référence"
    override val client = "Client"
    override val notes = "Notes"
    override val createdAtLabel = "Créée le"
    override val status = "Statut"
    override val payment = "Paiement"
    override val optionsSection = "Vos options de catégorie"
    override val addOption = "Ajouter une option"
    override val editOption = "Modifier l'option"
    override val optionName = "Nom de l'option"
    override val optionDescription = "Votre description"
    override val noOptionsYet = "Aucune option pour le moment."
    override val confirmDeleteOption = "Supprimer définitivement cette option ?"
    override val optionsHint = "Créez vos propres champs : nom + description, pour plus de flexibilité."
    override val sectionPrestations = "Prestations"
    override val selectedOptions = "Options choisies"
    override val editLine = "Modifier la ligne"
    override val optionsOnService = "Vos options sur ce service"

    override val newReservationTitle = "Nouvelle réservation"
    override val editReservationTitle = "Modifier la réservation"
    override val clientName = "Nom du client"
    override val clientPhone = "Téléphone"
    override val clientEmail = "E-mail"
    override val addService = "Ajouter une prestation"
    override val noLineYet = "Aucune prestation. Ajoutez au moins une prestation."
    override val quantity = "Quantité"
    override val arrival = "Arrivée"
    override val departure = "Départ"
    override val fromDate = "Du"
    override val toDate = "Au"
    override val dateLabel = "Date"
    override val startTimeLabel = "Heure de début"
    override val endTimeLabel = "Heure de fin"
    override val timeOptional = "Heure (optionnelle)"
    override val chooseCategory = "Catégorie"
    override val chooseService = "Prestation"
    override val lineTotalLabel = "Sous-total"
    override val enterClientName = "Saisissez le nom du client."
    override val atLeastOneLine = "Ajoutez au moins une prestation."
    override val endDateBeforeStart = "La date de fin doit être après la date de début."
    override val savedOk = "Réservation enregistrée."
    override val conflictTitle = "Conflit de disponibilité"
    override val conflictTemplate =
        "%s : %d déjà réservé(s) sur la période, capacité %d, votre demande %d."
    override val cancelReservationAction = "Annuler la réservation"
    override val confirmCancelReservation = "Marquer cette réservation comme annulée ?"
    override val deleteReservationAction = "Supprimer la réservation"
    override val confirmDeleteReservation =
        "Supprimer définitivement cette réservation ? Cette action est irréversible."
    override val lineCount = "%d prestation(s)"

    override val catalog = "Catalogue"
    override val categories = "Catégories"
    override val newCategory = "Nouvelle catégorie"
    override val renameCategory = "Renommer la catégorie"
    override val archiveCategory = "Archiver"
    override val unarchiveCategory = "Rétablir"
    override val moveUp = "Monter"
    override val moveDown = "Descendre"
    override val categoryName = "Nom de la catégorie"
    override val confirmArchiveCategory =
        "Archiver cette catégorie ? Elle restera visible dans l'historique."
    override val services = "Services"
    override val newService = "Nouveau service"
    override val editService = "Modifier le service"
    override val serviceName = "Nom du service"
    override val description = "Description"
    override val price = "Prix"
    override val unitLabel = "Unité de tarification"
    override val unitPerNight = "Par nuit"
    override val unitPerTrip = "Par trajet"
    override val unitPerPerson = "Par personne"
    override val unitPerHour = "Par heure"
    override val unitPerDay = "Par jour"
    override val unitPerUnit = "À l'unité"
    override val unitPerFlat = "Forfait"
    override val capacityLabel = "Capacité (0 = illimitée)"
    override val occupancyLabel = "Contrôle de disponibilité"
    override val occNone = "Aucune limite"
    override val occNights = "Nuits — pas de chevauchement"
    override val occQuantity = "Quantité sur la période"
    override val activeLabel = "Actif"
    override val showArchived = "Afficher les archivés"
    override val noCategoryYet = "Aucune catégorie. Créez-en une d'abord."
    override val noServiceYet = "Aucun service dans cette catégorie."
    override val confirmArchiveService =
        "Archiver ce service ? Il restera dans l'historique des réservations."
    override val servicesInCategory = "Services de la catégorie"
    override val archivedTag = "Archivé"
    override val inactiveTag = "Inactif"

    override val settings = "Réglages"
    override val establishmentSection = "Établissement"
    override val interfaceSection = "Interface"
    override val backupSection = "Sauvegarde"
    override val exportBackup = "Exporter une sauvegarde"
    override val importBackup = "Restaurer une sauvegarde"
    override val backupPasswordTitle = "Mot de passe de sauvegarde (optionnel)"
    override val backupPasswordHint = "Laisser vide pour une sauvegarde non chiffrée."
    override val backupPassword = "Mot de passe"
    override val exportDone = "Sauvegarde exportée."
    override val importConfirmTitle = "Restaurer cette sauvegarde ?"
    override val importConfirmMessage =
        "La restauration REMPLACE toutes les données de cet appareil par celles du fichier. Pensez à exporter une sauvegarde actuelle avant de continuer."
    override val importPasswordTitle = "Mot de passe de la sauvegarde"
    override val wrongPassword = "Mot de passe incorrect."
    override val invalidBackup = "Fichier de sauvegarde invalide ou endommagé."
    override val tooNewBackup = "Ce fichier provient d'une version plus récente de l'application."
    override val importDone = "Sauvegarde restaurée."
    override val localDataInfo = "Les données sont enregistrées uniquement sur ce téléphone."
    override val noSyncInfo =
        "Aucune synchronisation : un autre appareil ne reçoit rien automatiquement."
    override val versionLabel = "Version"
    override val languageFR = "Français"
    override val languageEN = "English"
    override val passwordLostWarning =
        "Si le mot de passe d'une sauvegarde chiffrée est perdu, elle devient impossible à restaurer."
    override val backupEncryptedTag = "chiffrée"
}

object StringsEn : Strings {
    override val ok = "OK"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val close = "Close"
    override val delete = "Delete"
    override val edit = "Edit"
    override val add = "Add"
    override val save = "Save"
    override val retry = "Retry"
    override val error = "Something went wrong."
    override val optional = "optional"
    override val none = "None"
    override val requiredName = "Name is required."

    override val navHome = "Home"
    override val navCalendar = "Calendar"
    override val navReservations = "Bookings"
    override val navCatalog = "Catalog"
    override val navSettings = "Settings"

    override val setupTitle = "Create your space"
    override val setupSubtitle =
        "This space stays on this phone. No online registration is required."
    override val establishmentName = "Business name"
    override val currency = "Currency"
    override val timezone = "Time zone"
    override val createSpace = "Create my space"

    override val dashboard = "Dashboard"
    override val today = "Today"
    override val arrivals = "Arrivals"
    override val departures = "Departures"
    override val pendingCount = "Pending"
    override val dayPlannedAmount = "Planned amount for the day"
    override val arrivalsCaption = "Bookings whose arrival is today."
    override val departuresCaption = "Bookings whose departure is today (room released)."
    override val dayAmountCaption =
        "Sum of active bookings covering today — planned amount, not collected."
    override val upcoming = "Upcoming bookings"
    override val noUpcoming = "No upcoming bookings."
    override val noDataYet = "No data yet."
    override val newReservation = "New booking"
    override val activeReservations = "Active bookings"

    override val calendar = "Calendar"
    override val prevMonth = "Previous month"
    override val nextMonth = "Next month"
    override val reservationsOfTheDay = "Bookings of the day"
    override val noReservationThisDay = "No booking this day."

    override val reservations = "Bookings"
    override val searchPlaceholder = "Search a client or reference"
    override val filterAll = "All"
    override val statusPending = "Pending"
    override val statusConfirmed = "Confirmed"
    override val statusCompleted = "Completed"
    override val statusCancelled = "Cancelled"
    override val paymentUnpaid = "Unpaid"
    override val paymentPartial = "Deposit paid"
    override val paymentPaid = "Paid"
    override val noReservations = "No bookings."
    override val totalLabel = "Total"
    override val depositLabel = "Deposit"
    override val soldeLabel = "Balance"
    override val reference = "Reference"
    override val client = "Client"
    override val notes = "Notes"
    override val createdAtLabel = "Created on"
    override val status = "Status"
    override val payment = "Payment"
    override val optionsSection = "Your category options"
    override val addOption = "Add an option"
    override val editOption = "Edit option"
    override val optionName = "Option name"
    override val optionDescription = "Your description"
    override val noOptionsYet = "No option yet."
    override val confirmDeleteOption = "Permanently delete this option?"
    override val optionsHint = "Create your own fields: name + description, for more flexibility."
    override val sectionPrestations = "Services"
    override val selectedOptions = "Selected options"
    override val editLine = "Edit line"
    override val optionsOnService = "Your options on this service"

    override val newReservationTitle = "New booking"
    override val editReservationTitle = "Edit booking"
    override val clientName = "Client name"
    override val clientPhone = "Phone"
    override val clientEmail = "E-mail"
    override val addService = "Add a service"
    override val noLineYet = "No service. Add at least one service."
    override val quantity = "Quantity"
    override val arrival = "Arrival"
    override val departure = "Departure"
    override val fromDate = "From"
    override val toDate = "To"
    override val dateLabel = "Date"
    override val startTimeLabel = "Start time"
    override val endTimeLabel = "End time"
    override val timeOptional = "Time (optional)"
    override val chooseCategory = "Category"
    override val chooseService = "Service"
    override val lineTotalLabel = "Subtotal"
    override val enterClientName = "Enter the client name."
    override val atLeastOneLine = "Add at least one service."
    override val endDateBeforeStart = "The end date must be after the start date."
    override val savedOk = "Booking saved."
    override val conflictTitle = "Availability conflict"
    override val conflictTemplate =
        "%s: %d already booked for that period, capacity %d, your request %d."
    override val cancelReservationAction = "Cancel booking"
    override val confirmCancelReservation = "Mark this booking as cancelled?"
    override val deleteReservationAction = "Delete booking"
    override val confirmDeleteReservation =
        "Permanently delete this booking? This action cannot be undone."
    override val lineCount = "%d service(s)"

    override val catalog = "Catalog"
    override val categories = "Categories"
    override val newCategory = "New category"
    override val renameCategory = "Rename category"
    override val archiveCategory = "Archive"
    override val unarchiveCategory = "Restore"
    override val moveUp = "Move up"
    override val moveDown = "Move down"
    override val categoryName = "Category name"
    override val confirmArchiveCategory =
        "Archive this category? It will remain visible in the history."
    override val services = "Services"
    override val newService = "New service"
    override val editService = "Edit service"
    override val serviceName = "Service name"
    override val description = "Description"
    override val price = "Price"
    override val unitLabel = "Pricing unit"
    override val unitPerNight = "Per night"
    override val unitPerTrip = "Per trip"
    override val unitPerPerson = "Per person"
    override val unitPerHour = "Per hour"
    override val unitPerDay = "Per day"
    override val unitPerUnit = "Per unit"
    override val unitPerFlat = "Flat rate"
    override val capacityLabel = "Capacity (0 = unlimited)"
    override val occupancyLabel = "Availability control"
    override val occNone = "No limit"
    override val occNights = "Nights — no overlap"
    override val occQuantity = "Quantity over the period"
    override val activeLabel = "Active"
    override val showArchived = "Show archived"
    override val noCategoryYet = "No category yet. Create one first."
    override val noServiceYet = "No service in this category."
    override val confirmArchiveService =
        "Archive this service? It will remain in the booking history."
    override val servicesInCategory = "Services of the category"
    override val archivedTag = "Archived"
    override val inactiveTag = "Inactive"

    override val settings = "Settings"
    override val establishmentSection = "Business"
    override val interfaceSection = "Interface"
    override val backupSection = "Backup"
    override val exportBackup = "Export a backup"
    override val importBackup = "Restore a backup"
    override val backupPasswordTitle = "Backup password (optional)"
    override val backupPasswordHint = "Leave empty for an unencrypted backup."
    override val backupPassword = "Password"
    override val exportDone = "Backup exported."
    override val importConfirmTitle = "Restore this backup?"
    override val importConfirmMessage =
        "Restoring REPLACES all data on this device with the file contents. Consider exporting a current backup before continuing."
    override val importPasswordTitle = "Backup password"
    override val wrongPassword = "Wrong password."
    override val invalidBackup = "Invalid or corrupted backup file."
    override val tooNewBackup = "This file comes from a newer version of the app."
    override val importDone = "Backup restored."
    override val localDataInfo = "Data is stored only on this phone."
    override val noSyncInfo =
        "No synchronization: another device receives nothing automatically."
    override val versionLabel = "Version"
    override val languageFR = "Français"
    override val languageEN = "English"
    override val passwordLostWarning =
        "If the password of an encrypted backup is lost, it may become impossible to restore."
    override val backupEncryptedTag = "encrypted"
}
