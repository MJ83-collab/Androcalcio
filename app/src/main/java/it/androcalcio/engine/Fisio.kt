package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/**
 * Fisioterapia: propensione agli infortuni nascosta (si scopre solo con un test a pagamento)
 * e operazione per accorciare lo stop. Precisione, costo ed esito dipendono dallo specialista.
 */
object Fisio {
    fun chiaveTest(id: Long) = "test_fisio_$id"
    fun chiaveOperato(id: Long) = "operato_$id"
    fun chiavePrev(id: Long) = "prev_$id"            // punti di propensione tolti (0..PREV_MAX)
    fun chiaveCarico(id: Long) = "carico_leggero_$id" // "1" = carico leggero acceso

    const val PREV_MAX = 30

    /** Con il carico leggero il giocatore si allena meno: la sua crescita vale solo questa parte (Marco 09/12: "cresce meno"). */
    const val CRESCITA_CARICO = 0.7

    /** Tuoi giocatori con il carico leggero acceso (caricati dal ViewModel; le altre squadre non ne hanno: motore invariato). */
    val caricoLeggero: MutableSet<Long> = java.util.concurrent.ConcurrentHashMap.newKeySet()

    fun fattoreCrescita(id: Long): Double = if (id in caricoLeggero) CRESCITA_CARICO else 1.0

    /** Punti tolti alla fragilità dei TUOI giocatori (caricati dal ViewModel; le altre squadre non ne hanno: motore invariato). */
    val riduzioni = java.util.concurrent.ConcurrentHashMap<Long, Int>()

    fun costoPrevenzione(skill: Int, gia: Int): Long = 20_000L + skill * 500L + gia * 2_000L
    fun puntiPrevenzione(skill: Int): Int = 3 + skill / 25
    /** Carico leggero: gratis, ma lento (1 punto a settimana di gioco). */
    fun puntiCarico(giorni: Int): Int = (giorni / 7).coerceAtLeast(if (giorni > 0) 1 else 0)

    /** Fragilità 0..100: fissa per giocatore, cresce dopo i 29 anni, si abbassa con la prevenzione e il carico leggero. */
    fun fragilita(p: Player): Int {
        val h = ((p.id * 2654435761L) ushr 7).toInt() and 0x7fffffff
        return (10 + h % 61 + (p.age - 29).coerceAtLeast(0) * 4 - (riduzioni[p.id] ?: 0)).coerceIn(0, 100)
    }

    /** Peso per scegliere chi si fa male: un fragile rischia fino a 5 volte un robusto. */
    fun peso(p: Player): Double = 1.0 + fragilita(p) / 25.0

    fun <T> sceltaPesata(l: List<T>, rng: Random, peso: (T) -> Double): T {
        var r = rng.nextDouble() * l.sumOf(peso)
        for (x in l) { r -= peso(x); if (r <= 0) return x }
        return l.last()
    }

    fun livello(f: Int) = when { f >= 60 -> "ALTA"; f >= 35 -> "MEDIA"; else -> "BASSA" }

    fun costoTest(skill: Int): Long = 30_000L + skill * 1_000L
    fun errore(skill: Int): Int = ((100 - skill) / 5).coerceIn(2, 15)

    /** Esito salvato come "stima:errore". */
    fun esegui(p: Player, skill: Int, rng: Random): String {
        val e = errore(skill)
        return "${(fragilita(p) + rng.nextInt(-e, e + 1)).coerceIn(0, 100)}:$e"
    }

    fun testo(s: String?): String? {
        val (v, e) = s?.split(":")?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 2 } ?: return null
        return "Propensione ${livello(v)} ($v/100 ±$e)"
    }

    /** Lavoro 111: sotto questi giorni di stop l'operazione non serve. */
    const val GIORNI_MIN_OPERAZIONE = 14

    /** Costo dell'operazione: [giorni] di stop, tariffa per settimana di stop (per eccesso). */
    fun costoOperazione(p: Player, giorni: Int): Long = 100_000L + Infortuni.settimane(giorni) * 50_000L + p.overall * 2_000L
    /** Giorni di stop risparmiati operando (almeno 1, lasciando almeno 1 giorno). */
    fun turniRisparmiati(giorni: Int, skill: Int): Int = (giorni * (0.3 + skill / 200.0)).toInt().coerceIn(1, (giorni - 1).coerceAtLeast(1))
    fun rischioRicaduta(skill: Int): Int = (25 - skill / 5).coerceIn(5, 20)

    /** Nuovi giorni di stop dopo l'operazione; con la ricaduta si perde il vantaggio e si aggiunge una settimana. */
    fun opera(giorni: Int, skill: Int, rng: Random): Pair<Int, Boolean> {
        val ricaduta = rng.nextInt(100) < rischioRicaduta(skill)
        return if (ricaduta) (giorni + Infortuni.SETTIMANA) to true else (giorni - turniRisparmiati(giorni, skill)).coerceAtLeast(1) to false
    }
}
