package it.androcalcio.engine

/**
 * Piazzati giocabili (Marco 09/12): punizioni dirette e calci d'angolo della tua squadra si fermano e scegli dove mirare.
 * - Punizione: lato (0 sinistra, 1 centro, 2 destra) e colpo (a giro o secco). Scelta = lato + 3 se secco.
 * - Angolo: 0 primo palo, 1 centro dell'area, 2 secondo palo.
 * Il punto giusto ([migliore], [giroMigliore]) viene dalle cifre del numero già estratto dal motore: nessun numero in più.
 * Mira giusta ×1,5, sbagliata ×0,75 (colpo: ×1,1 / ×0,9): tirando a caso la media non cambia.
 * Un indizio dice il punto giusto 2 volte su 3: chi lo segue segna un po' di più.
 */
object PiazzatiGiocabili {
    const val GIUSTO = 1.5
    const val SBAGLIATO = 0.75
    const val COLPO_GIUSTO = 1.1
    const val COLPO_SBAGLIATO = 0.9
    const val SECONDI = 8f

    private fun cifra(r: Double, k: Long, n: Int) = ((r * k).toLong() % n).toInt()

    /** Zona giusta 0..2, dalle cifre di [r]. */
    fun migliore(r: Double) = cifra(r, 1_000_003L, 3)
    /** Colpo giusto per la punizione: true = a giro, false = secco. */
    fun giroMigliore(r: Double) = cifra(r, 7_000_003L, 2) == 0
    /** Esito se non è più gol: true = parata, false = fuori (solo quando prima era gol). */
    fun parataDaCifre(r: Double) = cifra(r, 31_000_013L, 2) == 0

    /** Zona indicata dall'indizio: giusta 2 volte su 3, altrimenti una delle altre due. */
    fun zonaIndizio(r: Double): Int {
        val m = migliore(r)
        return if (cifra(r, 13_000_027L, 3) != 0) m else (m + 1 + cifra(r, 17_000_023L, 2)) % 3
    }
    /** Colpo indicato dall'indizio: giusto 2 volte su 3. */
    fun giroIndizio(r: Double): Boolean = if (cifra(r, 19_000_043L, 3) != 0) giroMigliore(r) else !giroMigliore(r)

    /** Moltiplicatore della probabilità di gol per la [scelta]; -1 = decide il computer (1,0). */
    fun fattore(angolo: Boolean, scelta: Int, r: Double): Double {
        if (scelta < 0) return 1.0
        val lato = scelta % 3
        val f = if (lato == migliore(r)) GIUSTO else SBAGLIATO
        if (angolo) return f
        val giro = scelta < 3
        return f * (if (giro == giroMigliore(r)) COLPO_GIUSTO else COLPO_SBAGLIATO)
    }

    fun nomeAngolo(z: Int) = when (z) { 0 -> "Primo palo"; 1 -> "Centro dell'area"; else -> "Secondo palo" }

    /** Indizio da mostrare (italiano; tradotto in TraduzioniEnPiazzati). */
    fun indizio(angolo: Boolean, r: Double): String {
        val z = zonaIndizio(r)
        if (angolo) return when (z) {
            0 -> "Il primo palo è scoperto."
            1 -> "Al centro dell'area c'è un buco nella marcatura."
            else -> "Il secondo palo è libero."
        }
        val lato = when (z) {
            0 -> "Il portiere è spostato a destra: spazio sul palo sinistro."
            1 -> "Il portiere è già in tuffo verso un palo: spazio al centro."
            else -> "Il portiere è spostato a sinistra: spazio sul palo destro."
        }
        val colpo = if (giroIndizio(r)) "Barriera bassa: si può girare sopra." else "Barriera alta: meglio un tiro secco."
        return "$lato $colpo"
    }

    /** Testo aggiunto all'evento, letto dalla scena per la direzione del tiro. */
    fun testoScelta(angolo: Boolean, scelta: Int): String = when {
        scelta < 0 -> ""
        angolo -> " (mira ${nomeAngolo(scelta % 3).lowercase()})"
        else -> " (mira ${SerieRigori.nomeLato(scelta % 3).lowercase()}, ${if (scelta < 3) "a giro" else "tiro secco"})"
    }

    /** Dalla scritta dell'evento: lato 0..2 e a giro (true) o secco (false); null se non c'è stata scelta. */
    fun daTesto(t: String): Pair<Int, Boolean>? {
        val i = t.indexOf("(mira ")
        if (i < 0) return null
        val s = t.substring(i)
        val lato = when { s.contains("sinistr") || s.contains("primo palo") -> 0; s.contains("destr") || s.contains("secondo palo") -> 2; else -> 1 }
        return lato to !s.contains("tiro secco")
    }
}
