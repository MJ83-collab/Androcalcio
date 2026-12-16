package it.androcalcio.engine

/**
 * 16/12 (Marco): i trofei vinti migliorano a lungo termine il rapporto con giocatori, dirigenza, staff e tifosi.
 * Il bonus cala piano in 3 stagioni (100%, 66%, 33%) e cresce con l'importanza del trofeo.
 * Stato: KEY = "stagione:punti:nome;..." (una voce per trofeo).
 */
object MemoriaTrofei {
    const val KEY = "trofei_memoria"

    data class Trofeo(val stagione: String, val punti: Int, val nome: String)

    /** Punti del trofeo: scudetto e coppe europee contano di più. */
    fun punti(competizione: String, massimaSerie: Boolean): Int = when {
        competizione.startsWith("Coppa dei Campioni") -> 30
        competizione == "Coppa Europa" -> 22
        competizione == "Coppa delle Coppe" -> 20
        competizione.startsWith("Campionato") -> if (massimaSerie) 25 else 12
        competizione == "Coppa" -> 14
        competizione.startsWith("Playoff") -> 8
        competizione == "Supercoppa" -> 6
        else -> 5
    }

    fun encode(l: List<Trofeo>) = l.joinToString(";") { "${it.stagione}:${it.punti}:${it.nome.replace(";", ",").replace(":", " ")}" }
    fun decode(s: String?): List<Trofeo> = s.orEmpty().split(";").mapNotNull {
        val p = it.split(":"); if (p.size < 3) null else p[1].toIntOrNull()?.let { n -> Trofeo(p[0], n, p[2]) }
    }

    /** Anno di partenza della stagione ("1998/99" -> 1998). */
    fun anno(stagione: String): Int = stagione.take(4).toIntOrNull() ?: 0

    fun fattore(anniFa: Int): Double = when (anniFa) { 0 -> 1.0; 1 -> 0.66; 2 -> 0.33; else -> 0.0 }

    /** Bonus della memoria nella stagione [ora]: somma dei punti dei trofei recenti, scalati con il tempo. */
    fun bonus(l: List<Trofeo>, ora: String): Double = l.sumOf { it.punti * fattore(anno(ora) - anno(it.stagione)) }

    /** Tiene solo i trofei che contano ancora (ultime 3 stagioni). */
    fun pulisci(l: List<Trofeo>, ora: String): List<Trofeo> = l.filter { anno(ora) - anno(it.stagione) in 0..2 }

    data class Effetti(val fiducia: Int, val tifosi: Int, val clima: Int, val morale: Int, val scontoStaffPct: Int)

    /**
     * Effetti di una stagione: fiducia della dirigenza, umore dei tifosi, clima dello spogliatoio, morale dei giocatori
     * e sconto sugli ingaggi dello staff ai rinnovi (lo staff resta più volentieri). Con limiti, per non rompere il gioco.
     */
    fun effetti(bonus: Double): Effetti = Effetti(
        fiducia = (bonus * 0.35).toInt().coerceAtMost(20),
        tifosi = (bonus * 0.4).toInt().coerceAtMost(25),
        clima = (bonus * 0.3).toInt().coerceAtMost(15),
        morale = (bonus * 0.2).toInt().coerceAtMost(12),
        scontoStaffPct = (bonus * 0.25).toInt().coerceAtMost(15)
    )
}
