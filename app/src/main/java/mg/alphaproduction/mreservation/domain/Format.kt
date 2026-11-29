package mg.alphaproduction.mreservation.domain

import mg.alphaproduction.mreservation.data.PricingUnit
import mg.alphaproduction.mreservation.data.ReservationLine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatage monétaire et date selon la langue de l'interface. */
object Format {

    /** Groupe les milliers : « 150 000 » (fr) ou « 150,000 » (en). */
    fun money(amount: Long, language: String): String {
        val negative = amount < 0
        val digits = kotlin.math.abs(amount).toString()
        val sep = if (language == "fr") "\u00A0" else ","
        val sb = StringBuilder()
        val len = digits.length
        for (i in digits.indices) {
            if (i > 0 && (len - i) % 3 == 0) sb.append(sep)
            sb.append(digits[i])
        }
        return (if (negative) "-" else "") + sb.toString()
    }

    fun moneyWithCurrency(amount: Long, currency: String, language: String): String =
        "${money(amount, language)} $currency"

    private fun datePattern(language: String) = if (language == "fr") "dd/MM/yyyy" else "MM/dd/yyyy"

    fun date(epochDay: Long, language: String): String =
        LocalDate.ofEpochDay(epochDay)
            .format(DateTimeFormatter.ofPattern(datePattern(language), locale(language)))

    private fun locale(language: String) = if (language == "fr") Locale.FRENCH else Locale.ENGLISH

    fun monthYear(epochDay: Long, language: String): String =
        LocalDate.ofEpochDay(epochDay)
            .format(DateTimeFormatter.ofPattern("MMMM yyyy", locale(language)))

    fun weekday(dayOfWeek: Int, language: String): String {
        // dayOfWeek : 1 = lundi … 7 = dimanche (ISO)
        val names = if (language == "fr") {
            listOf("", "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
        } else {
            listOf("", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        }
        return names.getOrElse(dayOfWeek) { "" }
    }

    fun time(minutes: Int?): String {
        if (minutes == null) return "—"
        val h = minutes / 60
        val m = minutes % 60
        return "%02d:%02d".format(h, m)
    }

    fun millisToEpochDay(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()

    /** Jour local (fuseau de l'appareil) correspondant à un instant. */
    fun millisToLocalEpochDay(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()

    fun epochDayToMillis(day: Long): Long =
        LocalDate.ofEpochDay(day).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun today(): Long = LocalDate.now().toEpochDay()

    /**
     * Facteur multiplicatif selon l'unité :
     *  - PER_NIGHT : nombre de nuits (départ - arrivée), minimum 1 ;
     *  - PER_DAY : nombre de journées incluses (fin - début), minimum 1 ;
     *  - autres unités : 1 (la quantité porte la durée/personnes).
     */
    fun billingFactor(unit: PricingUnit, startDay: Long, endDay: Long): Int = when (unit) {
        PricingUnit.PER_NIGHT -> kotlin.math.max(1, (endDay - startDay).toInt())
        PricingUnit.PER_DAY -> kotlin.math.max(1, (endDay - startDay).toInt())
        else -> 1
    }

    fun lineTotal(unitPrice: Long, quantity: Int, unit: PricingUnit, startDay: Long, endDay: Long): Long =
        unitPrice * quantity * billingFactor(unit, startDay, endDay)

    /** Total d'une ligne déjà enregistrée. */
    fun lineTotal(line: ReservationLine): Long = line.lineTotal

    /** Libellé de plage : « 12/06/2026 → 14/06/2026 » ou « 12/06/2026 ». */
    fun range(startDay: Long, endDay: Long, language: String): String {
        val s = date(startDay, language)
        val lastDay = endDay - 1
        return if (lastDay > startDay) "$s → ${date(lastDay, language)}" else s
    }
}
