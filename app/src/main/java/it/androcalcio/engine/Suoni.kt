package it.androcalcio.engine

/**
 * Motore dei suoni di partita: decide QUALE effetto suonare, non lo riproduce.
 * La riproduzione sta in audio/ (sorgente intercambiabile): così, in futuro, si può cambiare
 * la sorgente (libreria sonora, file, sintesi) senza toccare le regole qui.
 */
object Suoni {
    enum class Effetto { FISCHIO_INIZIO, FISCHIO_FINALE, FOLLA, TIRO, PALO, GOL, FISCHIO_FALLO, CARTELLINO }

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
        EventType.SAVE -> listOf(Effetto.TIRO)
        EventType.MISS -> listOf(Effetto.TIRO, Effetto.PALO)
        EventType.YELLOW, EventType.RED -> listOf(Effetto.CARTELLINO)
        EventType.OFFSIDE -> listOf(Effetto.FISCHIO_FALLO)
        else -> emptyList()
    }

    /** Sottofondo di folla: resta acceso per tutta la partita, più forte nei momenti caldi. */
    fun volumeFolla(umore: Int, derby: Boolean): Float {
        val base = 0.25f + umore.coerceIn(0, 100) / 200f
        return (if (derby) base + 0.15f else base).coerceIn(0f, 1f)
    }
}
