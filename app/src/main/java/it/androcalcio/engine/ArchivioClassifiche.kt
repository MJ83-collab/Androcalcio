package it.androcalcio.engine

/**
 * Archivio delle classifiche finali (lavoro 97, 13/12, Marco: "la mia squadra non è salita in Serie A").
 * Prima di closeSeason (che non si tocca) il gioco fotografa le classifiche di tutti i campionati, calcolate
 * come le calcola closeSeason. Alla stagione dopo [controlla] confronta la foto con l'Albo d'oro e con il
 * campionato in cui è finita la tua squadra: se eri primo e qualcosa non torna, compare un avviso con i dati.
 */
object ArchivioClassifiche {
    const val PREFISSO = "classifica_finale_"
    const val CONTROLLATA = "classifica_controllata"
    private const val CAMPO = '\u001F'
    private const val VOCE = '\u001E'

    data class Riga(val id: Long, val nome: String, val pts: Int, val giocate: Int)
    data class Foto(
        val mioId: Long, val nazione: String, val campionato: String,
        /** Partite giocate dalla tua squadra con la chiave del suo campionato (coppe comprese). */
        val partiteMie: Int,
        /** Tua posizione come la vede la schermata Classifica (senza le partite di coppa); 0 = non trovata. */
        val posVista: Int,
        /** "nazione|campionato" → classifica (la tua completa, le altre solo le prime 3). */
        val leghe: Map<String, List<Riga>>
    ) {
        val mia get() = leghe["$nazione|$campionato"].orEmpty()
        val pos get() = mia.indexOfFirst { it.id == mioId } + 1
    }

    private fun pulito(s: String) = s.replace(CAMPO, ' ').replace(VOCE, ' ').replace('\n', ' ')

    fun encode(f: Foto): String = buildString {
        append(listOf("M", f.mioId, pulito(f.nazione), pulito(f.campionato), f.partiteMie, f.posVista).joinToString(CAMPO.toString()))
        f.leghe.forEach { (k, righe) ->
            append('\n').append("L").append(CAMPO).append(pulito(k)).append(CAMPO)
            append(righe.joinToString(VOCE.toString()) { r -> listOf(r.id, pulito(r.nome), r.pts, r.giocate).joinToString(CAMPO.toString()) })
        }
    }

    fun decode(s: String?): Foto? {
        if (s.isNullOrBlank()) return null
        val righe = s.split('\n')
        val m = righe.first().split(CAMPO)
        if (m.size < 6 || m[0] != "M") return null
        val leghe = LinkedHashMap<String, List<Riga>>()
        righe.drop(1).forEach { r ->
            val p = r.split(CAMPO, limit = 3)
            if (p.size == 3 && p[0] == "L") leghe[p[1]] = p[2].split(VOCE).mapNotNull { v ->
                val x = v.split(CAMPO)
                if (x.size < 4) null else Riga(x[0].toLongOrNull() ?: return@mapNotNull null, x[1], x[2].toIntOrNull() ?: 0, x[3].toIntOrNull() ?: 0)
            }
        }
        return Foto(m[1].toLongOrNull() ?: return null, m[2], m[3], m[4].toIntOrNull() ?: 0, m[5].toIntOrNull() ?: 0, leghe)
    }

    /**
     * Controllo della stagione [stagione]: [vincitoreAlbo] = campione del tuo campionato nell'Albo d'oro,
     * [campionatoOra] = dove gioca adesso la tua squadra, [massimaSerie] = il tuo campionato era già il più alto.
     * null = tutto in ordine (o non eri primo).
     */
    fun controlla(f: Foto, stagione: String, vincitoreAlbo: String?, campionatoOra: String, massimaSerie: Boolean): String? {
        val io = f.mia.firstOrNull { it.id == f.mioId }
        val primoVisto = f.posVista == 1
        if (f.pos != 1 && !primoVisto) return null
        val problemi = buildList {
            if (f.pos != 1) add("Nella classifica di fine stagione eri ${if (f.pos > 0) "${f.pos}º" else "assente"}, ma nella schermata Classifica eri 1º.")
            if (vincitoreAlbo != null && io != null && vincitoreAlbo != io.nome) add("L'Albo d'oro indica $vincitoreAlbo come campione.")
            if (!massimaSerie && campionatoOra == f.campionato) add("Sei rimasto in ${f.campionato}.")
        }
        if (problemi.isEmpty()) return null
        val dati = io?.let { "Dati salvati: ${it.pts} punti in ${it.giocate} partite, ${f.partiteMie} partite registrate." }
            ?: "Dati salvati: squadra non trovata in classifica, ${f.partiteMie} partite registrate."
        return (listOf("Controllo fine stagione $stagione (${f.campionato}).") + problemi +
            listOf(dati, "Manda uno screenshot di questo avviso a Claude.")).joinToString(" ")
    }
}
