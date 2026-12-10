package it.androcalcio.engine

/**
 * Affari chiusi a mercato chiuso (Marco 10/12): il giocatore firma subito, arriva il primo giorno di mercato aperto
 * e si paga all'arrivo (scelta B). Se all'arrivo mancano i soldi, l'affare salta.
 */
object AccordiMercato {
    const val PREFISSO = "accordo_"
    fun chiave(id: Long) = PREFISSO + id

    data class Accordo(val venditore: Long, val compratore: Long, val ingaggio: Long, val anni: Int, val prezzo: Long, val nome: String)

    fun encode(a: Accordo) = "${a.venditore}|${a.compratore}|${a.ingaggio}|${a.anni}|${a.prezzo}|${a.nome}"

    fun decode(s: String?): Accordo? {
        val p = s.orEmpty().split("|", limit = 6)
        if (p.size != 6) return null
        return Accordo(p[0].toLongOrNull() ?: return null, p[1].toLongOrNull() ?: return null, p[2].toLongOrNull() ?: return null,
            p[3].toIntOrNull() ?: return null, p[4].toLongOrNull() ?: return null, p[5])
    }

    /**
     * Il giocatore è ancora quello dell'accordo e può arrivare? Il nome serve perché l'ID di un ritirato passa a un giovane.
     * Se nel frattempo è rimasto svincolato arriva lo stesso (senza pagare il club).
     */
    fun ancoraValido(a: Accordo, nome: String, squadra: Long, miaSquadra: Long): Boolean =
        a.compratore == miaSquadra && nome == a.nome && (squadra == a.venditore || squadra == Market.SVINCOLATO_ID)
}
