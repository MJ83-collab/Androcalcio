package it.androcalcio.engine

/**
 * Motore dei suoni di partita: decide QUALE effetto suonare, non lo riproduce.
 * La riproduzione sta in audio/ (sorgente intercambiabile): così, in futuro, si può cambiare
 * la sorgente (libreria sonora, file, sintesi) senza toccare le regole qui.
 */
object Suoni {
    enum class Effetto {
        FISCHIO_INIZIO, FISCHIO_FINALE, FOLLA, TIRO, PALO, GOL, FISCHIO_FALLO, CARTELLINO,
        /** Voci del pubblico, una per situazione */
        FOLLA_BOATO, FOLLA_OOH, FOLLA_SOSPIRO, FOLLA_FISCHI, FOLLA_CORO, FOLLA_TENSIONE,
        /** Pubblico vivo (pezzo 3, 08/12): applausi, battimani ritmico, ola */
        FOLLA_APPLAUSI, FOLLA_BATTIMANI, FOLLA_OLA,
        /** Tocco di palla nel campo 3D (passaggio o tiro) e parata */
        TOCCO, PARATA,
        /** Battito del cuore (intro) */
        CUORE
    }

    /** Sorgente usata dal campo 3D per i tocchi di palla: la imposta la schermata della partita. */
    @Volatile var campo: Sorgente = Silenzio

    /** Sorgente dei suoni: l'app ne usa una sola. Il Riproduttore reale sta in audio/. */
    interface Sorgente {
        fun suona(effetto: Effetto)
        fun ferma() {}
    }

    /** Sorgente vuota: il gioco funziona senza audio (usata anche nei test e quando il suono è spento). */
    object Silenzio : Sorgente { override fun suona(effetto: Effetto) {} }

    /** Effetti da suonare per un evento. Vuoto se l'evento non ha suono. */
    fun perEvento(tipo: EventType, gol: Boolean = false): List<Effetto> = when (tipo) {
        EventType.KICKOFF -> listOf(Effetto.FISCHIO_INIZIO)
        EventType.FULLTIME -> listOf(Effetto.FISCHIO_FINALE)
        EventType.GOAL -> listOf(Effetto.GOL, Effetto.FOLLA)
        EventType.SAVE -> listOf(Effetto.PARATA)
        EventType.MISS -> listOf(Effetto.TIRO)
        EventType.YELLOW, EventType.RED -> listOf(Effetto.CARTELLINO)
        EventType.OFFSIDE -> listOf(Effetto.FISCHIO_FALLO)
        else -> emptyList()
    }

    /** Sottofondo di folla: resta acceso per tutta la partita, più forte nei momenti caldi. */
    fun volumeFolla(umore: Int, derby: Boolean): Float {
        val base = 0.25f + umore.coerceIn(0, 100) / 200f
        return (if (derby) base + 0.15f else base).coerceIn(0f, 1f)
    }

    /**
     * Voce del pubblico per un evento, secondo chi gioca in casa e a chi va il favore dello stadio.
     * [stadioCasa] = lo stadio è della squadra di casa (sempre vero in partita normale).
     */
    fun pubblicoPerEvento(e: MatchEvent): List<Effetto> {
        // Lo stadio tifa la squadra di casa: gol e occasioni della casa = festa, degli ospiti = delusione o silenzio
        return when (e.type) {
            EventType.GOAL -> if (e.home) listOf(Effetto.FOLLA_BOATO) else listOf(Effetto.FOLLA_SOSPIRO)
            EventType.SAVE, EventType.MISS -> if (e.home) listOf(Effetto.FOLLA_OOH) else listOf(Effetto.FOLLA_APPLAUSI)
            EventType.YELLOW, EventType.RED, EventType.OFFSIDE -> if (e.home) listOf(Effetto.FOLLA_FISCHI) else listOf(Effetto.FOLLA_CORO)
            EventType.VAR -> listOf(Effetto.FOLLA_TENSIONE)
            EventType.HALFTIME, EventType.FULLTIME -> emptyList()
            EventType.COMMENTO -> if (e.text.contains("rigore", ignoreCase = true)) listOf(Effetto.FOLLA_TENSIONE) else emptyList()
            else -> emptyList()
        }
    }

    /**
     * Intensità del sottofondo (0..1) secondo la situazione: più forte quando la casa attacca nell'area
     * avversaria o nel finale in bilico, più basso quando la partita è tranquilla o la casa perde.
     */
    fun intensitaSituazione(minuto: Int, golCasa: Int, golOspiti: Int, possessoCasa: Boolean, ultimiTiriCasa: Int, ultimiTiriOspiti: Int): Float {
        var v = 0.55f
        v += if (possessoCasa) 0.10f else -0.10f
        v += 0.12f * ultimiTiriCasa.coerceAtMost(3) + 0.06f * ultimiTiriOspiti.coerceAtMost(3)
        if (minuto >= 75 && kotlin.math.abs(golCasa - golOspiti) <= 1) v += 0.15f     // finale in bilico
        if (golCasa < golOspiti && minuto >= 60) v -= 0.10f                            // lo stadio si spegne
        return v.coerceIn(0.25f, 1.0f)
    }
}
