package it.androcalcio.engine

/** Resoconto dopo la partita come in Football Manager: cosa è andato bene, cosa no. Solo calcoli. */
object Resoconto {
    data class Numeri(
        val gf: Int, val gs: Int, val tiri: Int, val tiriSubiti: Int, val possesso: Int,
        val precisione: Int = 0, val duelli: Int = 0, val duelliVinti: Int = 0,
        val migliore: Pair<String, Double>? = null, val peggiore: Pair<String, Double>? = null,
        val cartellini: Int = 0, val espulsi: Int = 0, val infortunati: Int = 0
    )

    data class Esito(val pro: List<String>, val contro: List<String>)

    fun di(n: Numeri): Esito {
        val pro = mutableListOf<String>(); val contro = mutableListOf<String>()
        if (n.gf >= 2) pro += "Attacco efficace: ${n.gf} gol segnati."
        if (n.gf == 0) contro += "Nessun gol segnato."
        if (n.gs == 0) pro += "Porta inviolata."
        if (n.gs >= 2) contro += "Difesa in difficoltà: ${n.gs} gol subiti."
        if (n.tiri >= n.tiriSubiti + 4) pro += "Abbiamo creato di più: ${n.tiri} tiri contro ${n.tiriSubiti}."
        if (n.tiriSubiti >= n.tiri + 4) contro += "Abbiamo concesso troppo: ${n.tiriSubiti} tiri contro ${n.tiri}."
        if (n.possesso >= 55) pro += "Controllo del pallone: ${n.possesso}% di possesso."
        if (n.possesso <= 45) contro += "Poco pallone: ${n.possesso}% di possesso."
        if (n.precisione >= 82) pro += "Passaggi precisi: ${n.precisione}%."
        if (n.precisione in 1..72) contro += "Troppi passaggi sbagliati: precisione ${n.precisione}%."
        if (n.duelli >= 10) {
            val q = n.duelliVinti * 100 / n.duelli
            if (q >= 55) pro += "Duelli vinti: $q%."
            if (q <= 45) contro += "Duelli persi: vinti solo il $q%."
        }
        n.migliore?.takeIf { it.second >= 7.0 }?.let { pro += "${it.first} trascinatore: voto ${"%.1f".format(it.second)}." }
        n.peggiore?.takeIf { it.second < 5.5 }?.let { contro += "${it.first} in giornata no: voto ${"%.1f".format(it.second)}." }
        if (n.espulsi > 0) contro += "Espulsioni: ${n.espulsi}."
        if (n.cartellini >= 3) contro += "Troppi ammoniti: ${n.cartellini}."
        if (n.infortunati > 0) contro += "Infortunati in partita: ${n.infortunati}."
        return Esito(pro, contro)
    }
}
