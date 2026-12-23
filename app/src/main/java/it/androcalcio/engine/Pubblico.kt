package it.androcalcio.engine

import kotlin.random.Random

/**
 * Il pubblico che si vede sugli spalti: quale coreografia fa la curva, come reagisce agli eventi, quanti posti sono pieni.
 * Solo logica: il disegno sta in ui/Spalti.kt. Legato alle Tifoserie: umore della curva (chiave `ultras`) e ultima
 * coreografia della curva di casa (chiave `coreo_storico`).
 */
object Pubblico {
    /**
     * 30 coreografie della curva. [min]..[max] = umore (0..100) a cui la curva la fa; [testo] per striscioni e scritte a mosaico.
     * Tutte usano i colori della squadra (disegno in ui/Spalti.kt).
     */
    enum class Coreo(val nome: String, val min: Int = 0, val max: Int = 100, val testo: String = "") {
        ONDA("Ola"),
        BANDIERE("Bandieroni", 40),
        MOSAICO("Mosaico coi colori sociali", 70),
        FUMOGENI("Fumogeni colorati", 70),
        STRISCIONE("Striscione"),
        TORCE("Torce dei telefoni", 70),
        PALLONI("Palloni gonfiabili", 40),
        SALTI("Chi non salta...", 40),
        SCIARPE("Sciarpata"),
        MOSAICO_STRISCE("Mosaico a strisce", 55),
        MOSAICO_SCACCHI("Mosaico a scacchi", 55),
        MOSAICO_DIAGONALE("Mosaico diagonale", 55),
        MOSAICO_ONDE("Mosaico a onde", 60),
        MOSAICO_CUORE("Mosaico: il cuore", 70),
        MOSAICO_STELLA("Mosaico: la stella", 70),
        MOSAICO_CERCHI("Mosaico a cerchi", 65),
        SCRITTA_FORZA("Mosaico: FORZA", 65, testo = "FORZA"),
        SCRITTA_SIAMO_NOI("Mosaico: SIAMO NOI", 75, testo = "SIAMO NOI"),
        SCRITTA_OLE("Mosaico: OLE", 60, testo = "OLE"),
        OLE("OLÉ OLÉ OLÉ!", 50),
        CORIANDOLI("Pioggia di coriandoli", 70),
        CARTONCINI("Cartoncini a intermittenza", 65),
        BANDIERA_GIGANTE("Bandiera gigante", 80),
        BATTIMANI("Battimani"),
        BANDIERINE("Bandierine", 45),
        FUMO_E_TORCE("Fumogeni e torce", 85),
        SOSTEGNO("Striscione di sostegno", 45, testo = "NOI CI SIAMO SEMPRE"),
        CONTESTAZIONE("Contestazione", 0, 35, testo = "SVEGLIATEVI!"),
        ONORATE("Striscione per la squadra", 0, 40, testo = "ONORATE LA MAGLIA"),
        SILENZIO("Braccia conserte: silenzio", 0, 25),
        FIGURA("La figura della curva", 30),
        /** Solo nelle gare speciali (min 101 = mai a caso): vedi [inCorso]. */
        SCRITTA_DERBY("Mosaico: DERBY", 101, 101, testo = "DERBY"),
        SCRITTA_FINALE("Mosaico: FINALE", 101, 101, testo = "FINALE")
    }

    enum class Reazione(val grido: String) {
        FESTA("OLÉ OLÉ OLÉ!"),          // gol della squadra di casa: tutta la curva salta
        FESTA_OSPITI("OLÉ!"),           // gol degli ospiti: salta solo il settore ospiti, la casa ammutolisce
        FISCHI("FISCHI!"),
        OOOH("OOOH!")
    }

    /** Striscioni scherzosi: nomi e fatti inventati, nessun club o persona reale. */
    val STRISCIONI = listOf(
        "IL MISTER HA UN PIANO. NOI UN PANINO",
        "SIAMO QUI. PURTROPPO ANCHE IL PARCHEGGIO",
        "IL VAR C'È. LA VISTA DELL'ARBITRO ANCORA NO",
        "SE PERDIAMO TORNIAMO LO STESSO (MA IN RITARDO)",
        "FORZA RAGAZZI, CHE LA BIRRA SI SCALDA",
        "PER NOI SIETE FUORICLASSE. ANCHE IL PORTIERE",
        "DIFESA ASSENTE GIUSTIFICATA, TIFO PRESENTE",
        "OLÉ OLÉ! (SOLO SE SEGNIAMO)",
        "UN CAPITANO, UNA BANDIERA, ZERO PREVISIONI",
        "IL SECONDO TEMPO È SEMPRE PIÙ BELLO DEL PRIMO",
        "NON CAPIAMO IL FUORIGIOCO MA LO AMIAMO",
        "ABBIAMO PIÙ CORI CHE TIRI IN PORTA"
    )

    fun striscione(seme: Long): String = STRISCIONI[Math.floorMod(seme, STRISCIONI.size.toLong()).toInt()]

    /** La coreografia che la curva ha preparato (testo dello storico delle Tifoserie) → quella da disegnare. */
    fun daTesto(testo: String?): Coreo? {
        val t = testo?.lowercase() ?: return null
        return when {
            "pirotecnica" in t -> Coreo.FUMOGENI
            "torce" in t -> Coreo.TORCE
            "bandieroni" in t -> Coreo.BANDIERE
            "colori sociali" in t -> Coreo.MOSAICO
            "striscion" in t -> Coreo.STRISCIONE
            "coro" in t -> Coreo.SALTI
            else -> null
        }
    }

    /** Coreografia a caso adatta all'umore (0..100): curva calda = più spettacolo, curva fredda = poco. */
    fun scegli(umore: Int, derby: Boolean, rng: Random): Coreo {
        val lista = Coreo.values().filter { umore in it.min..it.max }.ifEmpty { listOf(Coreo.ONDA) }
        return if (derby && rng.nextInt(100) < 35) Coreo.FUMOGENI else lista[rng.nextInt(lista.size)]
    }

    /**
     * La curva non si ferma mai (richiesta di Marco 04/12): cambia ogni 4 minuti. La preferita apre la partita;
     * con curva non fredda si alternano olé e figure generate.
     */
    fun inCorso(minuto: Int, seme: Long, umore: Int, derby: Boolean, preferita: Coreo?, speciale: Coreo? = null): Coreo {
        val blocco = minuto / 4
        // Derby e finali (22/12): scritta gigante all'inizio, a metà e nel finale, poi telone e fumogeni con torce
        if (speciale != null) when (blocco % 11) { 0 -> return speciale; 1 -> return Coreo.BANDIERA_GIGANTE; 2 -> return Coreo.FUMO_E_TORCE }
        if (blocco == 0 && preferita != null) return preferita
        if (umore >= 50 && blocco % 4 == 1) return Coreo.OLE
        if (umore >= 30 && blocco % 4 == 3) return Coreo.FIGURA
        return scegli(umore, derby, Random(seme * 31 + blocco))
    }

    /** Ogni quanti secondi parte un coro: da 9 (curva caldissima) a 30 (curva fredda). */
    fun pausaCori(umore: Int): Int = 30 - umore.coerceIn(0, 100) * 21 / 100

    /** Reazione del pubblico agli eventi appena arrivati: gol > espulsione > ammonizione > rigore o occasione. */
    fun reazione(nuovi: List<MatchEvent>): Reazione? {
        nuovi.lastOrNull { it.type == EventType.GOAL }?.let { return if (it.home) Reazione.FESTA else Reazione.FESTA_OSPITI }
        if (nuovi.any { it.type == EventType.RED || it.type == EventType.YELLOW }) return Reazione.FISCHI
        if (nuovi.any { (it.type == EventType.SAVE || it.type == EventType.MISS) && it.text.contains("rigore", true) }) return Reazione.OOOH
        return null
    }

    /** Valore % da "Infuocata (78%)" (testo dell'atmosfera), 60 se non si legge. */
    fun valoreAtmosfera(testo: String): Int =
        Regex("\\((\\d+)%\\)").find(testo)?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(0, 100) ?: 60

    /** Quota di posti occupati: mai stadio del tutto vuoto, mai tutto pieno a basso umore. */
    fun densita(atmosfera: Int, umore: Int): Float = (0.30f + 0.50f * atmosfera / 100f + 0.20f * umore / 100f).coerceIn(0.30f, 1f)
}
