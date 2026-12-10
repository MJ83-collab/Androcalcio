package it.androcalcio.engine

/**
 * Bonus dei trofei: ogni trofeo sbloccato dà un piccolo vantaggio, solo alla tua squadra.
 * I bonus dello stesso tipo si sommano fino a un massimo.
 */
object BonusObiettivi {
    /** passo = quanto vale un trofeo; massimo = tetto. Per la fama sono punti di reputazione, dati una volta sola. */
    enum class Tipo(val passo: Int, val massimo: Int, val testo: String) {
        CRESCITA(3, 25, "Bonus: crescita +3%"),
        RECUPERO(5, 30, "Bonus: recupero a riposo +5%"),
        CANTIERI(4, 25, "Bonus: cantieri più veloci del 4%"),
        FAMA(3, 100, "Bonus: reputazione +3"),
        STAFF(4, 30, "Bonus: staff da 5 stelle più probabile (+4%)")
    }

    /** Percentuale attiva per il tipo, dati i trofei sbloccati. */
    fun totale(ids: Set<String>, t: Tipo): Int =
        (Achievement.TUTTI.count { it.id in ids && it.bonus == t } * t.passo).coerceAtMost(t.massimo)

    /** Caricati dal ViewModel (come Fisio.caricoLeggero): le altre squadre restano invariate. */
    @Volatile private var sbloccati: Set<String> = emptySet()
    @Volatile private var miei: Set<Long> = emptySet()

    fun carica(ids: Set<String>, giocatori: Set<Long>) { sbloccati = ids; miei = giocatori }

    fun fattoreCrescita(id: Long): Double = if (id in miei) 1.0 + totale(sbloccati, Tipo.CRESCITA) / 100.0 else 1.0

    fun fattoreRecupero(id: Long): Double = if (id in miei) 1.0 + totale(sbloccati, Tipo.RECUPERO) / 100.0 else 1.0

    /** Durata di un cantiere dopo il bonus (almeno 1 giornata). */
    fun durata(giornate: Int): Int =
        Math.round(giornate * (1.0 - totale(sbloccati, Tipo.CANTIERI) / 100.0)).toInt().coerceAtLeast(1)

    /** Probabilità in più (0..0,30) di un fuoriclasse tra le risposte agli annunci. */
    fun extraStaff(): Double = totale(sbloccati, Tipo.STAFF) / 100.0
}
