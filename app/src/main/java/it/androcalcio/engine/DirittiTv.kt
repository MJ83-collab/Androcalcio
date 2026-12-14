package it.androcalcio.engine

import kotlin.random.Random

/**
 * Diritti TV e streaming (richiesta di Marco 14/12): tratti tu, contratti di una stagione, con effetti su soldi,
 * tifosi, popolarità e orari. Un contratto TV e uno streaming, che prendono il posto della quota TV di fine stagione
 * ([Economia.premioStagione]): la TV vale l'80% della quota, lo streaming il 20%. Nomi inventati. Solo la tua squadra.
 */
object DirittiTv {
    const val KEY_CONTRATTI = "tv_contratti"
    const val KEY_OFFERTE = "tv_offerte"       // stagione§offerte
    const val KEY_CHIUSURA = "tv_chiusura"     // stagione|quota di fine stagione da togliere (intera)
    const val MESI = 10                        // agosto - maggio

    enum class Tipo(val nome: String, val peso: Double) { TV("Televisione", 0.8), STREAMING("Streaming", 0.2) }

    /** Orari chiesti dalle TV: [atmosfera] = punti in meno o in più nelle tue partite di campionato in casa. */
    enum class Orario(val testo: String, val soldi: Double, val tifosi: Int, val pop: Int, val atmosfera: Int) {
        NESSUNO("", 1.0, 0, 0, 0),
        DOMENICA_POMERIGGIO("domenica 15:00", 0.90, 2, 0, 1),
        SABATO_SERA("sabato 20:45", 1.00, 1, 2, 2),
        DOMENICA_SERA("domenica 20:45", 1.08, 0, 3, 1),
        LUNEDI_SERA("lunedì 20:45", 1.18, -4, 2, -3)
    }

    data class Offerta(
        val tipo: Tipo, val nome: String, val totale: Long, val tifosi: Int, val pop: Int, val orario: Orario,
        /** hai già chiesto di più */
        val trattata: Boolean = false
    )

    data class Contratto(
        val stagione: String, val tipo: Tipo, val nome: String, val totale: Long, val orario: Orario,
        /** mesi coperti (10 se firmi prima di agosto) e quanto è già stato pagato */
        val mesi: Int, val pagato: Long = 0
    ) {
        val rata get() = totale / mesi.coerceAtLeast(1)
        val residuo get() = (totale - pagato).coerceAtLeast(0)
    }

    private val TV = listOf("TeleCampo", "Canale Novanta", "Bandierina TV", "StadioUno", "Rete Traversa", "Tele Catenaccio", "Canale Rimessa")
    private val STREAM = listOf("GolFlix", "PallaPlay", "CurvaPiù", "Triplice Fischio Web", "Dribbling Now")

    /** Mesi di campionato ancora da pagare: agosto 10, maggio 1; in estate il contratto è intero. */
    fun mesiRimasti(mese: Int): Int = when (mese) {
        7 -> MESI; in 8..12 -> MESI - (mese - 8); in 1..5 -> 5 - mese + 1; else -> 1
    }

    /** 3 offerte TV e 2 streaming. [quota] = diritti TV che incasseresti a fine stagione, già ridotti ai [mesi] rimasti. */
    fun offerte(quota: Long, mesi: Int, rng: Random): List<Offerta> {
        val base = quota * mesi / MESI
        fun tondo(v: Double) = (v / 1_000).toLong() * 1_000
        val orari = Orario.values().filter { it != Orario.NESSUNO }.shuffled(rng)
        val tv = TV.shuffled(rng).take(3).mapIndexed { i, n ->
            val o = orari[i]
            Offerta(Tipo.TV, n, tondo(base * Tipo.TV.peso * o.soldi * (0.92 + rng.nextDouble() * 0.16)), o.tifosi, o.pop, o)
        }
        // streaming: o paga di più ma è a pagamento (tifosi giù), o è gratis per tutti (paga meno, popolarità su)
        val st = STREAM.shuffled(rng).take(2).mapIndexed { i, n ->
            val pagamento = i == 0
            Offerta(Tipo.STREAMING, n, tondo(base * Tipo.STREAMING.peso * (if (pagamento) 1.2 else 0.85) * (0.92 + rng.nextDouble() * 0.16)),
                if (pagamento) -2 else 2, if (pagamento) 1 else 4, Orario.NESSUNO)
        }
        return tv + st
    }

    /** "Chiedi di più": 65 volte su 100 +10%; altrimenti l'offerta viene ritirata (null). */
    fun tratta(o: Offerta, rng: Random): Offerta? =
        if (rng.nextInt(100) < 65) o.copy(totale = o.totale * 11 / 10 / 1_000 * 1_000, trattata = true) else null

    /** Quota di fine stagione da togliere: per ogni contratto, il suo peso per i mesi coperti. */
    fun daTogliere(quota: Long, contratti: List<Contratto>): Long =
        contratti.sumOf { (quota * it.tipo.peso * it.mesi / MESI).toLong() }

    fun encodeOfferte(stagione: String, l: List<Offerta>) = stagione + "§" + l.joinToString(";") {
        listOf(it.tipo.name, it.nome, it.totale, it.tifosi, it.pop, it.orario.name, if (it.trattata) 1 else 0).joinToString("|") }
    /** Offerte salvate per [stagione]; null se non ce ne sono ancora (una lista vuota = già tutte viste). */
    fun decodeOfferte(s: String?, stagione: String): List<Offerta>? {
        if (s == null || s.substringBefore("§") != stagione) return null
        return s.substringAfter("§").split(";").mapNotNull { r ->
            val p = r.split("|")
            if (p.size < 7) null else Offerta(Tipo.valueOf(p[0]), p[1], p[2].toLong(), p[3].toInt(), p[4].toInt(), Orario.valueOf(p[5]), p[6] == "1")
        }
    }
    fun encodeContratti(l: List<Contratto>) = l.joinToString(";") {
        listOf(it.stagione, it.tipo.name, it.nome, it.totale, it.orario.name, it.mesi, it.pagato).joinToString("|") }
    fun decodeContratti(s: String?): List<Contratto> = s.orEmpty().split(";").mapNotNull { r ->
        val p = r.split("|")
        if (p.size < 7) null else Contratto(p[0], Tipo.valueOf(p[1]), p[2], p[3].toLong(), Orario.valueOf(p[4]), p[5].toInt(), p[6].toLong())
    }

    /** Orario TV del contratto in corso, per il calendario e l'atmosfera. */
    @Volatile var orario: Orario = Orario.NESSUNO
    fun etichetta(): String = if (orario == Orario.NESSUNO) "" else "📺 In diretta: ${orario.testo}"
}
