package it.androcalcio.engine

/**
 * Comandi del controller (25/12, Marco: Luna e Xbox, modificabili, di partenza come FC 27 su Xbox, schema Classic).
 * Solo regole: chi legge il controller vero è `ui/Controller`.
 */
object Comandi {
    enum class Tasto(val nome: String) { A("A"), B("B"), X("X"), Y("Y"), LB("LB"), RB("RB"), LT("LT"), RT("RT"), L3("L3"), R3("R3"),
        SU("Croce su"), GIU("Croce giù"), SINISTRA("Croce sinistra"), DESTRA("Croce destra"), MENU("Menu"), VISTA("Vista") }

    enum class Fase(val nome: String) { ATTACCO("Quando attacchi"), DIFESA("Quando difendi"), PARTITA("Durante la partita") }

    /** [mod] tasto da tenere premuto insieme (null = nessuno). */
    data class Combo(val tasto: Tasto, val mod: Tasto? = null) { val nome get() = if (mod == null) tasto.nome else "${mod.nome} + ${tasto.nome}" }

    enum class Azione(val fase: Fase, val nome: String, val spiega: String, val base: Combo) {
        PASSAGGIO(Fase.ATTACCO, "Passaggio", "Tieni premuto per darlo più lungo.", Combo(Tasto.A)),
        CROSS(Fase.ATTACCO, "Passaggio alto o cross", "Tieni premuto per darlo più lungo.", Combo(Tasto.X)),
        FILTRANTE(Fase.ATTACCO, "Filtrante", "La palla va nello spazio davanti al compagno.", Combo(Tasto.Y)),
        TIRO(Fase.ATTACCO, "Tiro", "Tieni premuto per la potenza, leva per l'angolo.", Combo(Tasto.B)),
        SCATTO(Fase.ATTACCO, "Scatto", "Corri di più, ma allunghi la palla.", Combo(Tasto.RT)),
        CONTROLLATA(Fase.ATTACCO, "Scatto controllato", "Un po' più veloce, con la palla vicina.", Combo(Tasto.RB)),
        PROTEGGI(Fase.ATTACCO, "Proteggi la palla", "Vai piano e metti il corpo fra palla e avversario.", Combo(Tasto.LT)),
        SMARCA(Fase.ATTACCO, "Manda un compagno in profondità", "Parte il compagno avanzato più vicino.", Combo(Tasto.LB)),
        TESO(Fase.ATTACCO, "Passaggio teso", "Più veloce, più difficile da intercettare.", Combo(Tasto.A, Tasto.RB)),
        FILTRANTE_ALTO(Fase.ATTACCO, "Filtrante alto", "Scavalca la difesa.", Combo(Tasto.Y, Tasto.LB)),
        TIRO_GIRO(Fase.ATTACCO, "Tiro a giro", "Meglio dal limite, in diagonale.", Combo(Tasto.B, Tasto.RB)),
        PALLONETTO(Fase.ATTACCO, "Pallonetto", "Buono quando il portiere è uscito.", Combo(Tasto.B, Tasto.LB)),

        CONTIENI(Fase.DIFESA, "Contieni", "Tieni premuto: il tuo uomo accompagna la palla.", Combo(Tasto.A)),
        CONTRASTO(Fase.DIFESA, "Contrasto", "Da vicino, in piedi.", Combo(Tasto.B)),
        SCIVOLATA(Fase.DIFESA, "Scivolata", "Arriva più lontano; se sbagli resti a terra.", Combo(Tasto.X)),
        PORTIERE(Fase.DIFESA, "Portiere in uscita", "Tieni premuto: esce verso la palla.", Combo(Tasto.Y)),
        CAMBIA(Fase.DIFESA, "Cambia giocatore", "Anche con la leva destra, verso chi vuoi.", Combo(Tasto.LB)),
        RADDOPPIO(Fase.DIFESA, "Raddoppio di un compagno", "Tieni premuto: un compagno pressa con te.", Combo(Tasto.RB)),
        TEMPOREGGIA(Fase.DIFESA, "Temporeggia", "Passi di lato guardando la palla: contrasto più sicuro.", Combo(Tasto.LT)),
        SCATTO_DIF(Fase.DIFESA, "Scatto", "Corri di più.", Combo(Tasto.RT)),
        DURO(Fase.DIFESA, "Contrasto deciso", "Arriva un po' più lontano; se sbagli perdi più tempo.", Combo(Tasto.B, Tasto.RB)),

        PAUSA(Fase.PARTITA, "Pausa", "Ferma e fa ripartire la partita.", Combo(Tasto.MENU)),
        TELECAMERA(Fase.PARTITA, "Cambia telecamera", "Passa alla telecamera dopo.", Combo(Tasto.VISTA))
    }

    /** Mappa intera: ogni azione ha la sua combinazione. */
    val FC27: Map<Azione, Combo> = Azione.values().associateWith { it.base }

    /**
     * Nuova combinazione per un'azione. Se nella stessa fase la usava un'altra azione, le due si scambiano: nessuna resta senza tasto e
     * nessun tasto fa due cose.
     */
    fun cambia(m: Map<Azione, Combo>, a: Azione, c: Combo): Map<Azione, Combo> {
        if (c.mod == c.tasto) return m
        val vecchia = m.getValue(a); val altra = m.entries.firstOrNull { it.key != a && it.key.fase == a.fase && it.value == c }?.key
        return m + (a to c) + (if (altra != null) mapOf(altra to vecchia) else emptyMap())
    }

    fun encode(m: Map<Azione, Combo>): String = m.entries.filter { it.value != it.key.base }.joinToString(";") { (a, c) -> "${a.name}=${c.tasto.name}" + (c.mod?.let { "+${it.name}" } ?: "") }
    /** Una riga rovinata o un'azione nuova non rompono nulla: valgono i comandi di partenza. */
    fun decode(s: String?): Map<Azione, Combo> {
        val out = FC27.toMutableMap()
        s.orEmpty().split(";").forEach { r -> val (n, v) = r.split("=").takeIf { it.size == 2 } ?: return@forEach
            val a = Azione.values().firstOrNull { it.name == n } ?: return@forEach; val p = v.split("+")
            val t = Tasto.values().firstOrNull { it.name == p[0] } ?: return@forEach; val mo = p.getOrNull(1)?.let { q -> Tasto.values().firstOrNull { it.name == q } ?: return@forEach }
            if (t != mo) out[a] = Combo(t, mo) }
        val doppi = Fase.values().any { f -> Azione.values().filter { it.fase == f }.map { out.getValue(it) }.let { l -> l.size != l.toSet().size } }
        return if (doppi) FC27 else out
    }

    /** Dai tasti premuti alle azioni: con un tasto di aiuto premuto vince la combinazione; rilasciando finisce proprio l'azione iniziata. */
    class Lettore(private val mappa: () -> Map<Azione, Combo>, private val fase: () -> Fase, private val esegui: (Azione, Boolean) -> Unit) {
        private val premuti = HashSet<Tasto>(); private val attive = HashMap<Tasto, Azione>()
        fun evento(t: Tasto, giu: Boolean) {
            if (giu) { if (!premuti.add(t)) return
                val possibili = mappa().entries.filter { (a, c) -> c.tasto == t && (a.fase == fase()) && (c.mod == null || c.mod in premuti) }
                val a = (possibili.firstOrNull { it.value.mod != null } ?: possibili.firstOrNull())?.key ?: return
                attive[t] = a; esegui(a, true)
            } else { premuti.remove(t); attive.remove(t)?.let { esegui(it, false) } }
        }
        fun rilasciaTutto() { premuti.toList().forEach { evento(it, false) } }
    }

    /** Leva con zona morta tonda: sotto 0,16 vale zero, poi cresce fino a 1 senza gradini. */
    fun leva(x: Float, y: Float, morta: Float = 0.16f): Pair<Float, Float> {
        val l = kotlin.math.hypot(x, y); if (l <= morta) return 0f to 0f
        val k = ((l - morta) / (1f - morta)).coerceAtMost(1f) / l; return x * k to y * k
    }
}
