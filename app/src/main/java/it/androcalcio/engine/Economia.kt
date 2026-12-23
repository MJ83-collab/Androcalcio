package it.androcalcio.engine

/**
 * Economia di fine stagione: un solo posto dove tararla. Sono funzioni pure, quindi si provano nei test
 * (EconomiaTest simula più stagioni con le rose vere del gioco).
 *
 * Incassi di un club: biglietti (capienza x prezzo x riempimento x partite in casa x quota che resta al club),
 * premio di piazzamento e diritti TV. Uscite: monte ingaggi. Per la tua squadra si aggiungono
 * sponsor e merchandising (entrate) e allenatore, manutenzione strutture, assicurazione (uscite).
 */
object Economia {
    const val INGAGGIO_MINIMO_PER_LIVELLO = 40_000L        // (livello - 40) x 40.000 € l'anno

    /** Quota dell'incasso lordo dei biglietti che resta al club: il resto copre i costi di gestione dello stadio. */
    const val QUOTA_INCASSO_STADIO = 0.55

    /** Diritti TV per divisione (0 = massima serie; l'ultimo valore vale anche per la Serie C), scalati dal piazzamento. */
    val DIRITTI_TV = listOf(7_000_000L, 4_000_000L, 1_800_000L, 3_800_000L)   // 24/11: B 3,2 -> 4 M, Serie C 1,5 -> 3,8 M (mai in passivo)

    /** Premio di piazzamento del primo classificato per divisione; il resto scende in proporzione. */
    private val PREMIO_BASE = listOf(8_000_000L, 3_000_000L, 1_500_000L)
    private const val PREMIO_BASE_MINORI = 2_500_000L   // 24/11: 1 -> 2,5 M
    private const val DIRITTI_TV_MINORI = 1_500_000L

    /** Riempimento dello stadio: 45% per la squadra più debole del campionato, 90% per la più forte. */
    fun riempimento(rel: Double) = 0.45 + 0.45 * rel.coerceIn(0.0, 1.0)

    /** Quota dei diritti TV: 60% in fondo alla classifica, 140% in cima. */
    fun quotaTv(frac: Double) = 0.6 + 0.8 * frac.coerceIn(0.0, 1.0)

    /** Partite in casa in un campionato a andata e ritorno con [squadre] squadre. */
    fun partiteInCasa(squadre: Int) = (squadre - 1).coerceAtLeast(1)

    /**
     * Campionati nuovi (solo massima serie): premio di piazzamento basso e diritti TV più alti, perché gli ingaggi
     * minimi per livello pesano molto sulle squadre deboli e gli stadi sono piccoli. Taratura 24/11 (replica Python
     * delle rose generate, 40 estrazioni): mediana +3..+4 M, peggiore tipica circa -1,5 M (Serie A: +5,6 e -2,8).
     */
    val PREMI_ESTERI = mapOf(            // nazione -> (premio della prima, diritti TV base)
        "Olanda" to (1_600_000L to 9_000_000L), "Portogallo" to (1_600_000L to 9_000_000L),
        "Belgio" to (1_600_000L to 9_500_000L), "Turchia" to (1_600_000L to 6_500_000L),
        "Grecia" to (1_600_000L to 8_500_000L), "Scozia" to (1_600_000L to 12_000_000L),
        // v0.9: stima (meno partite in casa = diritti più alti), da tarare dopo la prova
        "Croazia" to (1_600_000L to 12_000_000L), "Danimarca" to (1_600_000L to 11_000_000L),
        "Svizzera" to (1_600_000L to 11_000_000L), "Austria" to (1_600_000L to 11_000_000L),
        "Rep. Ceca" to (1_600_000L to 10_000_000L), "Norvegia" to (1_600_000L to 10_000_000L),
        "Svezia" to (1_600_000L to 10_000_000L), "Ucraina" to (1_600_000L to 10_000_000L),
        "Serbia" to (1_600_000L to 10_000_000L), "Polonia" to (1_600_000L to 9_000_000L),
        // v0.9: Sud America e MLS (stima, da tarare dopo la prova)
        "Colombia" to (1_600_000L to 9_000_000L), "Stati Uniti" to (1_600_000L to 9_000_000L),
        "Ecuador" to (1_600_000L to 8_000_000L), "Cile" to (1_600_000L to 8_000_000L),
        "Perù" to (1_600_000L to 7_000_000L), "Paraguay" to (1_600_000L to 7_000_000L),
        "Uruguay" to (1_600_000L to 7_000_000L)
    )

    fun diritti(divisione: Int, nazione: String = ""): Long =
        PREMI_ESTERI[nazione]?.takeIf { divisione == 0 }?.second ?: DIRITTI_TV.getOrElse(divisione) { DIRITTI_TV_MINORI }

    fun premioBase(divisione: Int, nazione: String = ""): Long =
        PREMI_ESTERI[nazione]?.takeIf { divisione == 0 }?.first ?: PREMIO_BASE.getOrElse(divisione) { PREMIO_BASE_MINORI }

    /** Premio di piazzamento più diritti TV; frac = 1 per la prima, 0 per l'ultima. */
    fun premioStagione(divisione: Int, frac: Double, nazione: String = ""): Long =
        (premioBase(divisione, nazione) * frac.coerceIn(0.0, 1.0) + diritti(divisione, nazione) * quotaTv(frac)).toLong()

    /** Incasso dei biglietti di una stagione; rel = forza relativa nel campionato (0 = ultima, 1 = prima). */
    fun incassoStadio(capienza: Int, prezzo: Int, rel: Double, squadreLega: Int): Long =
        (capienza.toLong() * prezzo * riempimento(rel) * partiteInCasa(squadreLega) * QUOTA_INCASSO_STADIO).toLong()

    /** Forza relativa (0..1) di una squadra tra quelle del suo campionato; 0,5 se sono tutte uguali. */
    fun forzaRelativa(forza: Double, tutte: Collection<Double>): Double {
        val lo = tutte.minOrNull() ?: return 0.5
        val hi = tutte.maxOrNull() ?: return 0.5
        return if (hi > lo) ((forza - lo) / (hi - lo)).coerceIn(0.0, 1.0) else 0.5
    }

    /** Prezzo del biglietto di partenza: scende con la divisione; i paesi sudamericani (non la MLS) costano meno. */
    fun prezzoBiglietto(nazione: String, divisione: Int): Int {
        val base = (45 - divisione * 8).coerceAtLeast(8)
        return if (nazione in it.androcalcio.data.RoseFisse.SUDAMERICA) (base * 0.6).toInt().coerceAtLeast(5) else base
    }

    /** Bilancio di una stagione senza sponsor e extra (come per le squadre guidate dall'IA). */
    fun saldoBase(incasso: Long, premio: Long, ingaggi: Long): Long = incasso + premio - ingaggi
}
