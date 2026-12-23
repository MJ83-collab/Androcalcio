package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Abitudini sui rigori (lavoro 96, 10/12, punto 7 di Marco: Analista video).
 * Ogni rigorista ha un lato preferito per tirare e ogni portiere un lato preferito per tuffarsi.
 * Il lato si ricava dal giocatore (id, o nome se l'id è 0): niente campi nuovi nel database, i salvataggi restano validi.
 * Il computer usa il lato preferito [QUOTA] volte su 100 (scelta di Marco: 60).
 * L'analista video scopre le abitudini: più è bravo, più ci prende ([precisione]).
 * Quando sul rigore "decide il computer", i tuoi seguono l'analista [USO_AUTO] volte su 100 (effetto piccolo).
 * Lati: 0 sinistra, 1 centro, 2 destra. Vale solo per le partite della tua squadra: le partite tra squadre del computer non cambiano.
 */
object AbitudiniRigori {
    const val QUOTA = 0.60
    const val USO_AUTO = 0.35

    private fun seme(p: Player): Int = if (p.id != 0L) p.id.hashCode() else p.name.hashCode()
    private fun cento(p: Player, a: Int, b: Int) = Math.floorMod(seme(p) * a + b, 100)

    /** Lato preferito del rigorista: sinistra 45%, centro 15%, destra 40%. */
    fun latoTiro(p: Player): Int = cento(p, 31, 7).let { if (it < 45) 0 else if (it < 60) 1 else 2 }

    /** Lato preferito del portiere: sinistra 46%, centro 8%, destra 46%. */
    fun latoTuffo(p: Player): Int = cento(p, 17, 3).let { if (it < 46) 0 else if (it < 54) 1 else 2 }

    /** Scelta del computer: il lato preferito con probabilità [QUOTA], altrimenti uno degli altri due. Un solo numero [r] in 0..1. */
    fun scelta(pref: Int, r: Double): Int {
        if (r < QUOTA) return pref
        val altri = (0..2).filter { it != pref }
        return altri[((r - QUOTA) / (1 - QUOTA) * 2).toInt().coerceIn(0, 1)]
    }

    /** Quante volte su 100 l'analista ci prende: da 55 (scarso) a 95 (bravissimo). null = nessun analista. */
    fun precisione(skill: Int): Int? = if (skill < 0) null else (55 + 40 * skill.coerceIn(0, 99) / 99)

    /** Il lato che l'analista riferisce: quello vero se ci prende, altrimenti un altro. Fisso per giocatore e analista. */
    private fun letto(vero: Int, p: Player, skill: Int): Int? {
        val pr = precisione(skill) ?: return null
        val h = cento(p, 13, skill * 7 + 11)
        return if (h < pr) vero else (vero + 1 + h % 2) % 3
    }

    fun tiroLetto(p: Player, skill: Int): Int? = letto(latoTiro(p), p, skill)
    fun tuffoLetto(p: Player, skill: Int): Int? = letto(latoTuffo(p), p, skill)

    /** Dove tirare contro un portiere che si tuffa di solito da [tuffo]: dalla parte opposta. */
    fun contrario(tuffo: Int): Int = if (tuffo == 0) 2 else 0

    /** Scelta automatica della tua squadra: segue l'analista [USO_AUTO] volte su 100, altrimenti [casuale]. Senza analista non estrae numeri in più. */
    fun sceltaMia(consiglio: Int?, r: () -> Double, casuale: () -> Int): Int =
        if (consiglio != null && r() < USO_AUTO) consiglio else casuale()

    /** Aiuto sulla schermata del rigore quando tira l'avversario. */
    fun aiutoTiro(tiratore: Player, skill: Int): String? = tiroLetto(tiratore, skill)?.let {
        "Analista: ${tiratore.name} calcia spesso ${SerieRigori.nomeLato(it)} (attendibile al ${precisione(skill)}%)."
    }

    /** Aiuto sulla schermata del rigore quando tiri tu. */
    fun aiutoTuffo(portiere: Player?, skill: Int): String? = portiere?.let { gk -> tuffoLetto(gk, skill)?.let {
        "Analista: il loro portiere ${gk.name} si tuffa spesso ${SerieRigori.nomeLato(it)} (attendibile al ${precisione(skill)}%)."
    } }

    /** Rigorista probabile: il migliore per rigori (ri) tra i giocatori di movimento. */
    fun rigorista(xi: List<Player>): Player? = xi.filter { it.role != "P" }.maxByOrNull { it.ri }
    fun portiere(xi: List<Player>): Player? = xi.firstOrNull { it.role == "P" }

    /** Righe per il report dell'analista sull'avversario. */
    fun righeReport(xi: List<Player>, skill: Int): List<String> {
        val pr = precisione(skill) ?: return emptyList()
        val out = ArrayList<String>()
        rigorista(xi)?.let { p -> tiroLetto(p, skill)?.let { out += "Rigori: ${p.name} di solito calcia ${SerieRigori.nomeLato(it)} (attendibile al $pr%)" } }
        portiere(xi)?.let { p -> tuffoLetto(p, skill)?.let { out += "Rigori: il portiere ${p.name} di solito si tuffa ${SerieRigori.nomeLato(it)} (attendibile al $pr%)" } }
        return out
    }

    /** Consiglio del vice allenatore sui rigori (solo con l'analista). */
    fun consiglioVice(xi: List<Player>, skill: Int): String? {
        if (precisione(skill) == null) return null
        val p = rigorista(xi) ?: return null
        val t = tiroLetto(p, skill) ?: return null
        val gk = portiere(xi)?.let { g -> tuffoLetto(g, skill)?.let { g to it } }
        return if (gk != null)
            "Rigori (dall'analista): ${p.name} calcia spesso ${SerieRigori.nomeLato(t)}, il loro portiere ${gk.first.name} si tuffa spesso ${SerieRigori.nomeLato(gk.second)}. Se decide il computer, i nostri ne tengono conto."
        else "Rigori (dall'analista): ${p.name} calcia spesso ${SerieRigori.nomeLato(t)}. Se decide il computer, i nostri ne tengono conto."
    }
}
