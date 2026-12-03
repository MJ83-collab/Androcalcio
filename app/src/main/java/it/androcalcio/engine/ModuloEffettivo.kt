package it.androcalcio.engine

/**
 * Modulo "vero" in campo (lavoro 13): conta i difensori, i centrocampisti e gli attaccanti dai ruoli con cui i titolari
 * scendono in campo (non dal modulo scelto). Se le linee coincidono con un modulo noto si usa il suo nome,
 * altrimenti la squadra è "Personalizzata". Dal lavoro 13 (schieramento personalizzato) lo usa anche il motore:
 * ogni giocatore conta nella linea in cui è schierato e i bonus/malus del modulo seguono le linee vere.
 */
object ModuloEffettivo {
    private val DIFESA = setOf("TD", "TS", "DC", "CS", "CD")
    private val ATTACCO = setOf("ES", "CA", "AD", "AS")

    /** Linea di un ruolo di campo: 'D', 'C', 'A' (il portiere e i codici vuoti non contano). */
    fun linea(codice: String): Char? = when {
        codice == "POR" || codice.isEmpty() -> null
        codice in DIFESA -> 'D'
        codice in ATTACCO -> 'A'
        else -> 'C'
    }

    /** (difensori, centrocampisti, attaccanti) dei ruoli dati. */
    fun conta(ruoli: List<String>): Triple<Int, Int, Int> {
        val l = ruoli.mapNotNull { linea(it) }
        return Triple(l.count { it == 'D' }, l.count { it == 'C' }, l.count { it == 'A' })
    }

    /** Linee vere di un modulo, dai suoi posti (il 4-2-3-1 ali ha le ali in attacco: 4-3-3 di fatto). */
    fun lineeDi(f: Formation): Triple<Int, Int, Int> =
        if (f.posti.isNotEmpty()) conta(f.posti)
        else Triple(f.lines.first(), f.lines.sum() - f.lines.first() - f.lines.last(), f.lines.last())

    /** Modulo che ha queste linee, o null. Fra più moduli con le stesse linee vince [scelto]. */
    fun trova(linee: Triple<Int, Int, Int>, scelto: Formation): Formation? {
        fun uguale(f: Formation) = lineeDi(f) == linee
        return if (uguale(scelto)) scelto else Formation.values().firstOrNull { uguale(it) }
    }

    /** Nome da mostrare: il modulo se coincide con uno noto, altrimenti "Personalizzata d-c-a". */
    fun nome(ruoli: List<String>, scelto: Formation): String {
        val l = conta(ruoli)
        if (l.first + l.second + l.third < 10) return scelto.label      // undici incompleto: niente da dire
        return trova(l, scelto)?.label ?: "Personalizzata ${l.first}-${l.second}-${l.third}"
    }

    /** Linea in cui il giocatore gioca questa partita: P, D, C, A (ruolo naturale se il codice manca). */
    fun lineaPartita(p: it.androcalcio.data.Player): String =
        if (p.role == "P") "P" else linea(TacticalRoles.assigned(p))?.toString() ?: p.role

    data class Mod(val atk: Double, val mid: Double, val def: Double)

    /**
     * Bonus/malus usati dal motore. Undici completo (10 di movimento): se le linee coincidono con un modulo noto
     * si usano i suoi valori, altrimenti si calcolano dalle linee (più attaccanti = più attacco e meno difesa...).
     * Undici incompleto (espulsioni) o lista parziale: valori del modulo scelto, come prima.
     */
    fun modificatori(ps: List<it.androcalcio.data.Player>, scelto: Formation): Mod {
        val l = ps.map { lineaPartita(it) }
        val d = l.count { it == "D" }; val c = l.count { it == "C" }; val a = l.count { it == "A" }
        if (d + c + a != scelto.lines.sum()) return Mod(scelto.atkMod, scelto.midMod, scelto.defMod)
        trova(Triple(d, c, a), scelto)?.let { return Mod(it.atkMod, it.midMod, it.defMod) }
        return calcola(d, c, a)
    }

    /** Valori di un modulo libero: il 4-4-2 vale 1,00 in tutto; limiti 0,85-1,15. */
    fun calcola(d: Int, c: Int, a: Int): Mod {
        fun lim(v: Double) = v.coerceIn(0.85, 1.15)
        return Mod(
            atk = lim(1.0 + 0.05 * (a - 2) + 0.03 * (4 - d)),
            mid = lim(1.0 + 0.045 * (c - 4)),
            def = lim(1.0 + 0.05 * (d - 4) - 0.02 * (a - 2)),
        )
    }
}
