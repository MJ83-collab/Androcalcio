package it.androcalcio.engine

/** Il tiro in porta disegnato (solo scena, 2D e 3D): calcio, tuffo del portiere, palla in rete. Non cambia i risultati. */
object ScenaTiro {
    enum class Esito { GOL, PARATA, FUORI }

    /** Secondi della scena: calcio, tuffo (0,1-0,55), portiere a terra (fino a 1,5), reazione (fino alla fine). */
    const val DURATA = 3.2f
    const val STACCO = 0.10f
    const val ATTERRA = 0.55f
    const val REAZIONE = 1.5f

    /**
     * [t] = secondi dal calcio (negativo = il tiratore sta arrivando sul pallone), [volo] = durata del volo,
     * [daX], [daY] = punto del tiro, [aX], [aY] = punto di arrivo, [casa] = tira la squadra di casa (verso destra).
     */
    data class Tiro(
        val casa: Boolean, val esito: Esito, val daX: Float, val daY: Float, val aX: Float, val aY: Float,
        val t: Float, val volo: Float, val tiratoreId: Long = 0L,
        /** Palla alta: il portiere salta e devia sopra la traversa invece di tuffarsi basso. */
        val alto: Boolean = false,
        /** Tipo di conclusione (rovesciata, testa, ecc.): sceglie il gesto del tiratore. */
        val tipo: TipoGol.Tipo = TipoGol.Tipo.RASOTERRA,
        /** Portiere al momento del tiro: dov'è e quanto vale (parata, riflessi). Vedi [Portieri]. */
        val gkX: Float = if (casa) 0.955f else 0.045f, val gkY: Float = 0.5f, val portiere: Portieri.Dati = Portieri.Dati()
    ) {
        /** Gesto acrobatico del tiratore (rovesciata, tuffo, ecc.); null = calcio normale. */
        val gestoTipo: Animazioni.Gesto? get() = gesto(tipo)
        /** Avanzamento 0..1 del gesto acrobatico: parte 0,45 s prima del colpo, finisce 0,75 s dopo (colpo a 0,375). */
        val acrobazia: Float? get() = if (gestoTipo == null || t < -0.45f || t > 0.75f) null else ((t + 0.45f) / 1.2f).coerceIn(0f, 1f)
        /** Avanzamento del gesto del calcio 0..1 (l'impatto è al calcio); null se non sta calciando. */
        val calcio: Float? get() = if (t < -0.3f || t > 0.4f) null else ((t + 0.3f) / 0.7f).coerceIn(0f, 1f)
        /** Quanto è disteso il portiere 0..1. */
        val tuffo: Float get() = (t / 0.3f).coerceIn(0f, 1f)
        /** Quanto è gonfia la rete 0..1: solo sui gol, dopo che la palla è arrivata. */
        val rete: Float get() {
            val d = t - volo
            if (esito != Esito.GOL || d < 0f) return 0f
            return if (d < 0.15f) d / 0.15f else (1f - (d - 0.15f) / 1.6f).coerceIn(0.35f, 1f)
        }
        /** Verso del tuffo: +1 verso il basso dello schermo, -1 verso l'alto. */
        val lato: Float get() = if (aY >= 0.5f) 1f else -1f
        /** Dove va il portiere: sui gol non ci arriva, sulle parate sì. */
        val portiereX: Float get() = if (casa) 0.945f else 0.055f
        val portiereY: Float get() = when (esito) {
            Esito.PARATA -> aY
            Esito.GOL -> 0.5f + (aY - 0.5f) * 0.45f
            Esito.FUORI -> 0.5f + (aY - 0.5f) * 0.35f
        }
    }

    /** Gesto al volo di un tipo di conclusione (null = calcio normale). */
    fun gesto(tipo: TipoGol.Tipo?): Animazioni.Gesto? = when (tipo) {
        TipoGol.Tipo.ROVESCIATA -> Animazioni.Gesto.ROVESCIATA
        TipoGol.Tipo.SFORBICIATA -> Animazioni.Gesto.SFORBICIATA
        TipoGol.Tipo.TUFFO_TESTA -> Animazioni.Gesto.TUFFO_TESTA
        TipoGol.Tipo.TESTA -> Animazioni.Gesto.TESTA
        TipoGol.Tipo.VOLEE -> Animazioni.Gesto.VOLEE
        TipoGol.Tipo.TACCO -> Animazioni.Gesto.TACCO
        else -> null
    }

    /** Punto di arrivo: gol dentro la rete (angolo opposto al tiro), parata sul portiere, fuori oltre il palo. */
    fun bersaglio(esito: Esito, casa: Boolean, yTiro: Float, tre: Boolean): Pair<Float, Float> {
        val incrocia = yTiro < 0.5f
        val x = when (esito) {
            Esito.GOL -> if (tre) 1.012f else 0.977f
            Esito.PARATA -> 0.945f
            Esito.FUORI -> if (tre) 1.03f else 0.99f
        }
        val y = when (esito) {
            Esito.GOL -> if (incrocia) 0.535f else 0.465f
            Esito.PARATA -> if (incrocia) 0.55f else 0.45f
            Esito.FUORI -> if (incrocia) 0.64f else 0.36f
        }
        return (if (casa) x else 1f - x) to y
    }

    /** Tipo di parata (22/12), fisso per lo stesso tiro: 0 a due mani, 1 a una mano, 2 di pugno, 3 di riflesso, 4 presa in piedi. Lo decide [Portieri.mossa]. */
    fun stileParata(t: Tiro): Int = Portieri.mossa(t).stile

    fun esitoDi(tipo: EventType): Esito = when (tipo) {
        EventType.GOAL -> Esito.GOL
        EventType.SAVE -> Esito.PARATA
        else -> Esito.FUORI
    }
}
