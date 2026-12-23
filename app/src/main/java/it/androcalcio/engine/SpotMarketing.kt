package it.androcalcio.engine

/**
 * Spot dei megaschermi scelti dal giocatore in Marketing (22/12): per ogni sponsor lo slogan e l'animazione.
 * Chiave [KEY] di `stato`: `nome|slogan|stile;...`. Chi non ha una scelta usa lo slogan legato al nome.
 */
object SpotMarketing {
    const val KEY = "spot_scelte"

    enum class Stile(val nome: String) { SALTELLO("Logo che salta"), SCORRE("Scritta che scorre"), ZOOM("Zoom lampeggiante") }

    data class Scelta(val slogan: Int, val stile: Stile)

    fun predefinita(sponsor: String) = Scelta(Math.floorMod(sponsor.hashCode(), Spettacolo.SLOGAN.size), Stile.SALTELLO)

    fun decode(s: String?): Map<String, Scelta> = s.orEmpty().split(";").mapNotNull { v ->
        val p = v.split("|")
        if (p.size != 3 || p[0].isBlank()) return@mapNotNull null
        val sl = p[1].toIntOrNull()?.takeIf { it in Spettacolo.SLOGAN.indices } ?: return@mapNotNull null
        val st = p[2].toIntOrNull()?.let { Stile.values().getOrNull(it) } ?: return@mapNotNull null
        p[0] to Scelta(sl, st)
    }.toMap()

    fun encode(m: Map<String, Scelta>): String =
        m.entries.joinToString(";") { (n, c) -> "${n.replace('|', ' ').replace(';', ' ')}|${c.slogan}|${c.stile.ordinal}" }

    fun di(m: Map<String, Scelta>, sponsor: String): Scelta = m[sponsor] ?: predefinita(sponsor)
}
