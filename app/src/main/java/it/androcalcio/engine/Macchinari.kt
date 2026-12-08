package it.androcalcio.engine

/**
 * Macchinari del giardiniere (Marco 07/12): si comprano una volta e restano.
 * Alcuni tengono il prato migliore (punti di prato recuperati dopo ogni partita in casa),
 * altri accorciano i cantieri di stadio, centro e giovanili. Importi confermati da Marco (08/12).
 */
object Macchinari {
    const val KEY = "macchinari"

    data class Macchina(val id: String, val nome: String, val icona: String, val costo: Long,
                        val prato: Int = 0, val cantieriPct: Int = 0, val descr: String)

    val TUTTI = listOf(
        Macchina("tosaerba", "Tosaerba elicoidale", "🌱", 100_000, prato = 1, descr = "Taglio preciso e strisce perfette"),
        Macchina("carotatrice", "Arieggiatore e carotatrice", "🕳️", 150_000, prato = 1, descr = "Il terreno respira: il prato si rovina meno"),
        Macchina("irrigazione", "Irrigazione automatica", "💧", 200_000, prato = 1, descr = "Acqua giusta anche in estate"),
        Macchina("lampade", "Lampade di crescita", "💡", 400_000, prato = 2, descr = "L'erba ricresce anche d'inverno e all'ombra"),
        Macchina("riscaldamento", "Riscaldamento del terreno", "🔥", 550_000, prato = 2, descr = "Niente gelo né neve sul campo"),
        Macchina("escavatore", "Escavatore e betoniere", "🚜", 300_000, cantieriPct = 15, descr = "Cantieri più veloci del 15%"),
        Macchina("gru", "Gru da cantiere", "🏗️", 450_000, cantieriPct = 15, descr = "Cantieri più veloci di un altro 15%"),
        Macchina("prefabbricati", "Officina dei prefabbricati", "🧱", 650_000, cantieriPct = 10, descr = "Pezzi pronti: cantieri più veloci del 10%"),
    )
    private val BY_ID = TUTTI.associateBy { it.id }
    fun trova(id: String) = BY_ID[id]

    fun decode(s: String?): Set<String> = s.orEmpty().split(",").filter { it in BY_ID }.toSet()
    fun encode(ids: Set<String>) = ids.sorted().joinToString(",")

    /** Punti di prato in più recuperati dopo ogni partita in casa. */
    fun bonusPrato(possedute: Set<String>): Int = possedute.sumOf { trova(it)?.prato ?: 0 }

    /** Riduzione totale dei cantieri in % (al massimo 40%). */
    fun riduzione(possedute: Set<String>): Int = possedute.sumOf { trova(it)?.cantieriPct ?: 0 }.coerceAtMost(40)

    /** Giornate di un cantiere con i macchinari posseduti (almeno 1). */
    fun durata(giornate: Int, possedute: Set<String>): Int =
        Math.round(giornate * (100 - riduzione(possedute)) / 100.0).toInt().coerceAtLeast(1)
}
