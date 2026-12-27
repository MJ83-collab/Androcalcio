package it.androcalcio.engine

import it.androcalcio.data.SeedData
import it.androcalcio.data.Staff
import kotlin.random.Random

/**
 * Ricerca dello staff con annunci: il club pubblica un annuncio per un posto e i professionisti
 * interessati rispondono. Le risposte dipendono dal fascino del club e si rinnovano ogni mese.
 * Tutto salvato come testo nella tabella Stato, senza cambiare il database.
 */
object Annunci {
    const val COSTO = 25_000L
    /** Quanti candidati rispondono a ogni annuncio (e a ogni "altri"). */
    const val PER_VOLTA = 10
    const val KEY_ANNUNCI = "staff_annunci"
    const val KEY_CAND = "staff_cand"
    const val KEY_MESE = "staff_mese"

    data class Annuncio(val role: String, val specialita: String = "") {
        val chiave get() = "$role|$specialita"
        val nome get() = Staffing.roleName(role, specialita)
    }

    fun decodeAnnunci(s: String?): List<Annuncio> = s.orEmpty().split(";").mapNotNull {
        val p = it.split("|")
        if (p.size == 2 && p[0].isNotEmpty()) Annuncio(p[0], p[1]) else null
    }
    fun encodeAnnunci(l: List<Annuncio>) = l.joinToString(";") { it.chiave }

    fun encodeCand(l: List<Staff>) = l.joinToString(";") {
        listOf(it.role, it.specialita, it.name.replace(";", "").replace("|", ""), it.skill, it.salary, it.contract, it.stile).joinToString("|")
    }
    fun decodeCand(s: String?): List<Staff> = s.orEmpty().split(";").mapNotNull {
        val p = it.split("|")
        if (p.size != 7) null else runCatching {
            Staff(teamId = 0, role = p[0], specialita = p[1], name = p[2], skill = p[3].toInt(),
                salary = p[4].toLong(), contract = p[5].toInt(), stile = p[6])
        }.getOrNull()
    }

    /** Fascino del club 10-95: rosa forte e bilancio sano attirano professionisti migliori. */
    fun fascino(mediaRosa: Double, budget: Long): Int =
        ((mediaRosa + Scala.PUNTI) * 1.1 - 22 + if (budget > 5_000_000) 5 else 0).toInt().coerceIn(10, 95)

    /**
     * Chi risponde a un annuncio. Con [rng] di default: sempre le stesse persone nel mese (cambio di inizio mese).
     * Una nuova pubblicazione passa un [rng] casuale: persone nuove ogni volta.
     */
    fun risposte(teamId: Long, a: Annuncio, mese: String, fascino: Int, scala: Double = 1.0,
                 rng: Random = Random((teamId.toString() + a.chiave + mese).hashCode()),
                 extra: Double = BonusObiettivi.extraStaff()): List<Staff> {
        val lista = mutableListOf<Staff>()
        // 08/12 (Marco): una decina di candidati per volta, e tra loro può esserci anche un fuoriclasse da 5 stelle
        val fuoriclasse = rng.nextDouble() < 0.18 + fascino / 100.0 * 0.4 + extra
        val posFuori = rng.nextInt(PER_VOLTA)
        repeat(PER_VOLTA) { i ->
            val sk = if (fuoriclasse && i == posFuori) rng.nextInt(95, 101)
                else (rng.nextInt(28, 66) + (fascino * 0.4).toInt() + rng.nextInt(-6, 7)).coerceIn(28, 94)
            lista += Staff(
                teamId = 0, role = a.role, specialita = a.specialita,
                name = NomiStaff.genera(rng),
                skill = sk, salary = Staffing.wage(sk, scala), contract = rng.nextInt(1, 4),
                stile = Stile.values()[rng.nextInt(Stile.values().size)].name
            )
        }
        return lista
    }

    /** Proposta di rinnovo: più anni = ingaggio un po' più basso; i più bravi chiedono di più. */
    fun nuovoIngaggio(s: Staff, anni: Int, scala: Double = 1.0): Long {
        val rialzo = if (s.skill >= 70) 1.15 else 1.05
        val sconto = 1.0 - 0.04 * (anni - 1)
        return ((Staffing.wage(s.skill, scala) * rialzo * sconto) / 1_000).toLong() * 1_000L
    }
}
