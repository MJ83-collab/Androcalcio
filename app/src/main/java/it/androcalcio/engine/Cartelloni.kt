package it.androcalcio.engine

import kotlin.random.Random

/**
 * Cartelloni pubblicitari dello stadio (stile PC Calcio 7): quattro settori, Nord, Sud, Est, Ovest.
 * Per ogni settore libero arrivano da 1 a 4 offerte (società, anni 1..3, importo annuo).
 * Importo: circa il 5% dello sponsor di maglia (vero o stimato), in proporzione ai posti del settore.
 * Il contratto vale dalla stagione di firma per [Voce.anni] stagioni ([Voce.anno] = ultima stagione valida).
 * Si incassa a ogni partita in casa: importo annuo diviso per le partite in casa della stagione.
 * Offerte create all'apertura della schermata, una volta per stagione. Solo la tua squadra.
 * Dati nella chiave [KEY] di `stato`: `C|N|società|annuo|anni|anno;O|S|...`.
 */
object Cartelloni {
    const val KEY = "cartelloni"
    const val QUOTA = 0.05

    /** Settore della pianta: [posti] = parte dei posti dello stadio (curve 35% divise in due, distinti 25%, tribuna e VIP 40%). */
    data class Settore(val id: String, val nome: String, val zona: String, val posti: Double)

    val SETTORI = listOf(
        Settore("N", "Nord", "Curva nord", 0.175),
        Settore("S", "Sud", "Curva sud", 0.175),
        Settore("E", "Est", "Distinti", 0.25),
        Settore("O", "Ovest", "Tribuna", 0.40)
    )
    fun settore(id: String) = SETTORI.firstOrNull { it.id == id }

    /** Un contratto (C, [anno] = ultima stagione valida) o un'offerta (O, [anno] = stagione in cui è arrivata). */
    data class Voce(val contratto: Boolean, val settore: String, val societa: String, val annuo: Long, val anni: Int, val anno: Int)

    data class Dati(val contratti: List<Voce>, val offerte: List<Voce>)

    private val NOMI = listOf(
        "Ferramenta Bianchi", "Pasticceria Aurora", "Autosalone Rapido", "Birrificio del Lago", "Assicurazioni Torre",
        "Elettrodomestici Volta", "Mobilificio Quercia", "Ottica Lince", "Pizzeria Vesuvio", "Edilizia Roccia",
        "Gelateria Polare", "Trasporti Freccia", "Farmacia Centrale", "Palestra Titano", "Caseificio Valle",
        "Agenzia Viaggi Orizzonte", "Tipografia Gutenberg", "Vivaio Primavera", "Concessionaria Stella", "Banca del Borgo"
    )

    fun encode(d: Dati): String = (d.contratti + d.offerte).joinToString(";") {
        listOf(if (it.contratto) "C" else "O", it.settore, it.societa, it.annuo, it.anni, it.anno).joinToString("|")
    }

    fun decode(s: String?): Dati {
        val voci = s.orEmpty().split(";").mapNotNull {
            val p = it.split("|")
            if (p.size != 6 || p[0] !in setOf("C", "O") || settore(p[1]) == null) return@mapNotNull null
            Voce(p[0] == "C", p[1], p[2], p[3].toLongOrNull() ?: return@mapNotNull null,
                p[4].toIntOrNull() ?: return@mapNotNull null, p[5].toIntOrNull() ?: return@mapNotNull null)
        }
        return Dati(voci.filter { it.contratto }, voci.filter { !it.contratto })
    }

    /** Contratti ancora validi nella stagione [anno]. */
    fun attivi(d: Dati, anno: Int) = d.contratti.filter { it.anno >= anno }

    /** Importo annuo di un'offerta: 5% della maglia × peso del settore (media dei settori = 1) × durata × caso. */
    fun importo(maglia: Long, settore: Settore, anni: Int, caso: Double): Long {
        val v = QUOTA * maglia * (settore.posti / 0.25) * (1.1 - 0.05 * anni) * caso
        return maxOf(5_000L, (v / 1_000).toLong() * 1_000L)
    }

    /** Servono offerte nuove: nessuna offerta di questa stagione (una volta per stagione). */
    fun servonoOfferte(d: Dati, anno: Int) = d.offerte.none { it.anno == anno }

    /** Offerte nuove per i settori senza contratto valido: da 1 a 4 per settore, società diverse. */
    fun nuoveOfferte(d: Dati, anno: Int, maglia: Long, rng: Random): Dati {
        val occupati = attivi(d, anno).map { it.settore }.toSet()
        val usati = attivi(d, anno).map { it.societa }.toSet()
        val nomi = NOMI.filter { it !in usati }.shuffled(rng).iterator()
        val off = SETTORI.filter { it.id !in occupati }.flatMap { s ->
            (1..rng.nextInt(1, 5)).mapNotNull {
                if (!nomi.hasNext()) return@mapNotNull null
                val y = rng.nextInt(1, 4)
                Voce(false, s.id, nomi.next(), importo(maglia, s, y, 0.85 + rng.nextDouble() * 0.3), y, anno)
            }
        }
        return Dati(attivi(d, anno), off)
    }

    /** Accetta un'offerta: diventa contratto fino a [anno] + anni − 1; spariscono le altre offerte del settore. */
    fun accetta(d: Dati, o: Voce, anno: Int): Dati? {
        if (o !in d.offerte || attivi(d, anno).any { it.settore == o.settore }) return null
        val c = o.copy(contratto = true, anno = anno + o.anni - 1)
        return Dati(attivi(d, anno) + c, d.offerte.filter { it.settore != o.settore })
    }

    /** Incasso di una partita in casa: somma degli annui validi divisa per le partite in casa. */
    fun incassoPartita(d: Dati, anno: Int, partiteCasa: Int): Long =
        if (partiteCasa <= 0) 0L else attivi(d, anno).sumOf { it.annuo } / partiteCasa
}
