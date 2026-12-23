package it.androcalcio.engine

/**
 * Scene a tutto schermo in stile manga: quale evento della partita ne merita una, con titolo, onomatopea e durata.
 * Solo logica (nessun disegno). Le scene valgono uguali in 2D e in 3D; a velocità ×20 non si mostrano (lo decide la schermata).
 *
 * Scene "maggiori": gol, rigori, espulsioni, infortuni, VAR. Scene "minori" (cartellino giallo, punizione, angolo, cartello del
 * recupero) più brevi e rade: tra una minore e l'altra passano almeno [PAUSA_MINORI] minuti di gioco, e non coprono mai una maggiore.
 */
object Scene {
    enum class Tipo {
        GOL, GOL_RIGORE, GOL_PUNIZIONE, GOL_ANGOLO, GOL_ANNULLATO, RIGORE_ANNULLATO, GOL_VALIDO, VAR,
        ROSSO, INFORTUNIO, RIGORE_PARATO, RIGORE_SBAGLIATO,
        GIALLO, PUNIZIONE, ANGOLO, RECUPERO, METEO
    }

    data class Scena(
        val tipo: Tipo,
        val titolo: String,
        val onomatopea: String,
        val maggiore: Boolean,
        val durataMs: Int,
        /** 0 = nessuno, 1 = giallo, 2 = rosso: il cartellino da mostrare. */
        val cartellino: Int = 0,
        /** Scena della VAR (grafica blu e ciano invece dei colori della squadra). */
        val scenaVar: Boolean = false,
        /** Minuti di recupero per il cartello (solo per RECUPERO). */
        val minutiRecupero: Int = 0,
        /** Icona del tempo (solo per METEO). */
        val icona: String = ""
    )

    const val PAUSA_MINORI = 10
    private const val MAGGIORE_MS = 2000
    private const val MINORE_MS = 1400

    private val ONOMATOPEE_GOL = listOf("ZUUUM!", "BAAAM!", "SHOOT!", "DOOON!")

    private fun ha(e: MatchEvent, parola: String) = e.text.contains(parola, ignoreCase = true)
    private fun inizia(e: MatchEvent, parola: String) = e.text.startsWith(parola, ignoreCase = true)

    /** La scena di un evento, oppure null se l'evento non ne merita una. */
    fun da(e: MatchEvent): Scena? {
        val rigore = ha(e, "rigore")
        return when (e.type) {
            EventType.VAR -> when {
                // "l'arbitro aveva annullato, ma il gol è valido": prima il verdetto finale, poi l'annullamento
                ha(e, "valid") || ha(e, "conferm") -> Scena(Tipo.GOL_VALIDO, "GOL VALIDO!", "BIP BIP...", true, MAGGIORE_MS, scenaVar = true)
                ha(e, "annullat") -> Scena(if (rigore) Tipo.RIGORE_ANNULLATO else Tipo.GOL_ANNULLATO,
                    if (rigore) "RIGORE ANNULLATO!" else "GOL ANNULLATO!", "BIP BIP...", true, MAGGIORE_MS, scenaVar = true)
                else -> Scena(Tipo.VAR, "CONTROLLO VAR", "BIP BIP...", true, MAGGIORE_MS, scenaVar = true)
            }
            EventType.GOAL -> {
                val (tipo, titolo) = when {
                    rigore -> Tipo.GOL_RIGORE to "GOL SU RIGORE!"
                    ha(e, "punizione") -> Tipo.GOL_PUNIZIONE to "GOL SU PUNIZIONE!"
                    ha(e, "angolo") -> Tipo.GOL_ANGOLO to "GOL SU ANGOLO!"
                    else -> Tipo.GOL to "GOOOL!"
                }
                Scena(tipo, titolo, ONOMATOPEE_GOL[Math.floorMod(e.text.hashCode(), ONOMATOPEE_GOL.size)], true, MAGGIORE_MS)
            }
            EventType.RED -> Scena(Tipo.ROSSO, "ESPULSO!", "FIIIISCHIO!", true, MAGGIORE_MS, cartellino = 2)
            EventType.INJURY -> Scena(Tipo.INFORTUNIO, "INFORTUNIO!", "OOOH!", true, MAGGIORE_MS)
            EventType.SAVE -> when {
                rigore -> Scena(Tipo.RIGORE_PARATO, "RIGORE PARATO!", "WHAM!", true, MAGGIORE_MS)
                inizia(e, "Punizione") -> Scena(Tipo.PUNIZIONE, "PUNIZIONE!", "FWEEET!", true, MAGGIORE_MS)   // lavoro 13: sempre con la scena da dietro
                inizia(e, "Calcio d'angolo") -> Scena(Tipo.ANGOLO, "ANGOLO!", "TOC!", false, MINORE_MS)
                else -> null
            }
            EventType.MISS -> when {
                rigore -> Scena(Tipo.RIGORE_SBAGLIATO, "RIGORE SBAGLIATO!", "NOOO!", true, MAGGIORE_MS)
                inizia(e, "Punizione") -> Scena(Tipo.PUNIZIONE, "PUNIZIONE!", "FWEEET!", true, MAGGIORE_MS)   // lavoro 13: sempre con la scena da dietro
                inizia(e, "Calcio d'angolo") -> Scena(Tipo.ANGOLO, "ANGOLO!", "TOC!", false, MINORE_MS)
                else -> null
            }
            EventType.YELLOW -> Scena(Tipo.GIALLO, "FALLO! AMMONITO!", "FWEEET!", false, MINORE_MS, cartellino = 1)
            EventType.COMMENTO -> if (inizia(e, "Recupero:")) {
                val min = Regex("\\d+").find(e.text)?.value?.toIntOrNull() ?: return null
                Scena(Tipo.RECUPERO, "RECUPERO +$min", "TIC TAC...", false, 1800, minutiRecupero = min)
            } else if (inizia(e, "Meteo:")) meteo(e) else null
            else -> null
        }
    }

    /** Cambio di tempo: il testo è quello di [Meteo.testoCambio]. */
    private fun meteo(e: MatchEvent): Scena? {
        val (parola, titolo, suono) = listOf(
            Triple("piovere", "PIOVE!", "SPLASH!"), Triple("nevicare", "NEVICA!", "BRRR!"),
            Triple("si copre", "ARRIVANO LE NUVOLE!", "HMMM..."), Triple("sole", "ESCE IL SOLE!", "SWOOSH!"),
            Triple("vento", "CHE VENTO!", "FWOOOSH!"), Triple("nebbia", "NEBBIA!", "WOOO..."),
            Triple("caldo", "CHE CALDO!", "PUFF PUFF!")
        ).firstOrNull { ha(e, it.first) } ?: return null
        val icona = mapOf("piovere" to Meteo.Tempo.PIOGGIA, "nevicare" to Meteo.Tempo.NEVE, "si copre" to Meteo.Tempo.NUVOLOSO,
            "sole" to Meteo.Tempo.SOLE, "vento" to Meteo.Tempo.VENTO, "nebbia" to Meteo.Tempo.NEBBIA, "caldo" to Meteo.Tempo.CALDO)
            .getValue(parola).icona
        return Scena(Tipo.METEO, titolo, suono, false, MAGGIORE_MS, icona = icona)
    }

    /**
     * Tra gli eventi nuovi sceglie la scena da mostrare: prima la VAR, poi l'ultima maggiore, infine un'eventuale
     * minore (solo se sono passati almeno [PAUSA_MINORI] minuti dall'ultima minore, [ultimaMinore] = minuto o null).
     */
    fun scegli(nuovi: List<MatchEvent>, ultimaMinore: Int?): Pair<MatchEvent, Scena>? {
        val tutte = nuovi.mapNotNull { e -> da(e)?.let { e to it } }
        tutte.lastOrNull { it.second.scenaVar && it.second.tipo == Tipo.VAR }?.let { return it }
        tutte.lastOrNull { it.second.maggiore }?.let { return it }
        // Il cambio di tempo capita al massimo una volta: passa sempre davanti alle altre minori
        tutte.lastOrNull { it.second.tipo == Tipo.METEO }?.let { return it }
        return tutte.lastOrNull { p -> !p.second.maggiore && (p.second.tipo == Tipo.RECUPERO ||
            ultimaMinore == null || p.first.minute - ultimaMinore >= PAUSA_MINORI || p.first.minute < ultimaMinore) }
    }
}
