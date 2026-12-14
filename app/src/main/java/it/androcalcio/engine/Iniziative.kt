package it.androcalcio.engine

/**
 * Eventi del club: beneficenza, spot pubblicitari e giornate con le scuole. Si pagano o fanno incassare subito.
 * Per ogni categoria se ne può fare uno ogni [ATTESA] giorni. Stato: "categoria=giorno (epochDay);..."
 * (lavoro 114; i valori vecchi "stagione*100+giornata" sono letti e convertiti al volo).
 */
object Iniziative {
    const val KEY = "iniziative"
    const val ATTESA = 28

    enum class Categoria(val nome: String) { BENEFICENZA("Beneficenza"), SPOT("Spot pubblicitari"), SCUOLA("Scuole") }

    /** [soldi] negativo = costo, positivo = incasso (gli incassi crescono con la fama del club). */
    data class Evento(val id: String, val categoria: Categoria, val nome: String, val icona: String,
                      val soldi: Long, val tifosi: Int, val morale: Int)

    val TUTTI = listOf(
        Evento("cena", Categoria.BENEFICENZA, "Cena di beneficenza", "🍽️", -40_000, 4, 0),
        Evento("cuore", Categoria.BENEFICENZA, "Partita del cuore", "❤️", -80_000, 6, 2),
        Evento("asta", Categoria.BENEFICENZA, "Asta delle maglie", "👕", -5_000, 2, 0),
        Evento("spot_tv", Categoria.SPOT, "Spot per la TV locale", "📺", 150_000, 0, -1),
        Evento("spot_naz", Categoria.SPOT, "Spot nazionale con la squadra", "🎬", 600_000, 1, -3),
        Evento("social", Categoria.SPOT, "Campagna sui social", "📱", 60_000, 1, 0),
        Evento("scuola_giorno", Categoria.SCUOLA, "Un giorno con la squadra per le scuole", "🎒", -15_000, 4, 2),
        Evento("allen_aperto", Categoria.SCUOLA, "Allenamento aperto alle classi", "🏫", -8_000, 2, 1)
    )
    fun trova(id: String) = TUTTI.firstOrNull { it.id == id }

    fun soldi(e: Evento, fama: Double): Long = if (e.soldi <= 0) e.soldi else (e.soldi * fama / 1_000).toLong() * 1_000

    fun decode(s: String?): Map<Categoria, Int> = s.orEmpty().split(";").mapNotNull {
        val p = it.split("=")
        val c = Categoria.values().firstOrNull { c -> c.name == p[0] } ?: return@mapNotNull null
        c to (p.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null)
    }.toMap()

    fun encode(m: Map<Categoria, Int>) = m.entries.joinToString(";") { "${it.key.name}=${it.value}" }

    /** Giorni ancora da aspettare (0 = si può fare). Un segno nel futuro (nuova carriera) non blocca. */
    fun attesa(ultima: Int?, oggi: Long): Int {
        if (ultima == null) return 0
        val giorno = if (ultima >= 100_000) DateGiornate.data(ultima / 100, ultima % 100).toEpochDay() else ultima.toLong()
        val passati = oggi - giorno
        return if (passati < 0) 0 else (ATTESA - passati).coerceAtLeast(0L).toInt()
    }
}
