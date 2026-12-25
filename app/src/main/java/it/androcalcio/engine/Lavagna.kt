package it.androcalcio.engine

/**
 * Lavagna tattica animata (miglioria 6, 07/12): come si muove la squadra nelle quattro fasi di gioco con il modulo
 * e le istruzioni scelte. Usa lo stesso cervello della partita (Cervello.applica), quindi la lavagna mostra davvero
 * quello che i giocatori faranno in campo. Avversario di riferimento: 4-4-2 equilibrato.
 * La tua squadra attacca verso destra; coordinate 0..1.
 */
object Lavagna {
    enum class Fase(val nome: String, val spiega: String, val bx: Float, val by: Float, val spinta: Float) {
        DIFESA("Difesa bassa", "Palla agli avversari vicino alla tua area: la squadra si abbassa e stringe verso la palla.", 0.22f, 0.35f, -1f),
        PRESSING("Pressing", "Palla agli avversari nella loro metà: chi è vicino va a pressare, la linea sale.", 0.72f, 0.6f, -1f),
        COSTRUZIONE("Costruzione", "Palla tua nella tua metà: la squadra si allarga per dare linee di passaggio.", 0.3f, 0.5f, 1f),
        ATTACCO("Attacco", "Palla tua nella trequarti: terzini e attaccanti salgono, la difesa resta alta.", 0.78f, 0.3f, 1f)
    }

    /** Posizioni base dal modulo (come la partita): [casa] attacca verso destra. Il portiere è il primo. */
    private fun base(f: Formation, casa: Boolean, t: Cervello.Tattica, fase: Fase): List<Pair<Float, Float>> {
        val att = maxOf((if (casa) 1f else -1f) * fase.spinta, 0f)
        val dif = maxOf(-(if (casa) 1f else -1f) * fase.spinta, 0f)
        return f.coords().mapIndexed { i, (prof, ny) ->
            val portiere = i == 0
            val linea = if (portiere || prof >= 0.3f || !casa) 0f else t.linea * 0.045f
            val rel = if (portiere) prof + 0.02f * att
                else prof + (0.04f + 0.35f * prof) * att - 0.10f * prof * dif + linea + if (casa) t.mentalita * 0.02f else 0f
            val x = (if (casa) rel else 1f - rel) + (fase.bx - 0.5f) * 0.30f * (if (portiere) 0.15f else 1f)
            val largo = if (casa && !portiere) (ny - 0.5f) * t.ampiezza * 0.18f * att else 0f
            val y = ny + largo + (fase.by - ny) * (if (portiere) 0.25f else 0.12f + 0.2f * dif)
            x.coerceIn(0.03f, 0.97f) to y.coerceIn(0.04f, 0.96f)
        }
    }

    /**
     * Le 22 posizioni (0..10 la tua squadra, 11..21 l'avversario) in una fase. Con [piano] i tuoi giocatori stanno
     * dove li hai trascinati (PosizioniFase, Marco 09/12).
     */
    fun posizioni(f: Formation, t: Cervello.Tattica, fase: Fase, piano: PosizioniFase.Piano? = null,
                  squadra: Interpretazione.Squadra? = null): List<Pair<Float, Float>> {
        val base = posizioniBase(f, t, fase, squadra)
        val mie = piano?.di(f, fase).orEmpty()
        return if (mie.isEmpty()) base else List(22) { i -> mie[i] ?: base[i] }
    }

    private fun posizioniBase(f: Formation, t: Cervello.Tattica, fase: Fase, squadra: Interpretazione.Squadra?): List<Pair<Float, Float>> {
        val mia = base(f, true, t, fase); val loro = base(Formation.F442, false, Cervello.Tattica.NORMALE, fase)
        val x = FloatArray(22) { if (it < 11) mia.getOrNull(it)?.first ?: 0.5f else loro.getOrNull(it - 11)?.first ?: 0.5f }
        val y = FloatArray(22) { if (it < 11) mia.getOrNull(it)?.second ?: 0.5f else loro.getOrNull(it - 11)?.second ?: 0.5f }
        val rep = IntArray(22)
        Cervello.reparti(f.lines).forEachIndexed { i, v -> rep[i] = v }
        Cervello.reparti(Formation.F442.lines).forEachIndexed { i, v -> rep[11 + i] = v }
        Cervello.applica(x, y, rep, fase.bx, fase.by, fase.spinta, tatCasa = t)
        // 25/12: stile, compiti e istruzioni al singolo, come in partita
        squadra?.let { Interpretazione.applica(x, y, rep, fase.bx, fase.by, fase.spinta, it, null, 0f) }
        distanzia(x, y)
        return List(22) { x[it].coerceIn(0.02f, 0.98f) to y[it].coerceIn(0.03f, 0.97f) }
    }

    /** Sulla lavagna i cerchi non si coprono (Marco 09/12: 2 sopra 8, 5 sopra 9 nel 3-5-2): compagni a 0,05 di distanza. */
    private fun distanzia(x: FloatArray, y: FloatArray) {
        repeat(6) {
            for (a in 0 until 22) for (b in a + 1 until 22) {
                if ((a < 11) != (b < 11)) continue
                val dx = x[b] - x[a]; val dy = (y[b] - y[a]) / 1.5f
                val d = kotlin.math.hypot(dx, dy)
                if (d < 0.05f) {
                    val s = (0.05f - d) / 2f
                    val ux = if (d < 1e-4f) 0f else dx / d; val uy = if (d < 1e-4f) 1f else dy / d
                    x[a] -= ux * s; x[b] += ux * s; y[a] -= uy * s * 1.5f; y[b] += uy * s * 1.5f
                }
            }
        }
    }

    /**
     * Fotogramma animato al secondo [tempo]: ogni fase resta ferma 1,6 s, poi i giocatori scivolano verso la
     * successiva in 1,4 s. Ritorna la fase corrente, le posizioni e la palla.
     */
    data class Quadro(val fase: Fase, val pos: List<Pair<Float, Float>>, val bx: Float, val by: Float)

    const val FERMO = 1.6f
    const val PASSAGGIO = 1.4f

    fun quadro(f: Formation, t: Cervello.Tattica, tempo: Float, fasi: List<Fase> = Fase.values().toList(),
               piano: PosizioniFase.Piano? = null, squadra: Interpretazione.Squadra? = null): Quadro {
        val ciclo = (FERMO + PASSAGGIO) * fasi.size
        val u = ((tempo % ciclo) + ciclo) % ciclo
        val i = (u / (FERMO + PASSAGGIO)).toInt().coerceIn(0, fasi.lastIndex)
        val dentro = u - i * (FERMO + PASSAGGIO)
        val a = fasi[i]; val b = fasi[(i + 1) % fasi.size]
        val pa = posizioni(f, t, a, piano, squadra)
        if (dentro < FERMO) return Quadro(a, pa, a.bx, a.by)
        val k = ((dentro - FERMO) / PASSAGGIO).let { it * it * (3 - 2 * it) }
        val pb = posizioni(f, t, b, piano, squadra)
        return Quadro(if (k < 0.5f) a else b, List(22) { j -> (pa[j].first + (pb[j].first - pa[j].first) * k) to (pa[j].second + (pb[j].second - pa[j].second) * k) },
            a.bx + (b.bx - a.bx) * k, a.by + (b.by - a.by) * k)
    }

    /** Movimenti principali (frecce di gesso): da DIFESA ad ATTACCO, solo chi si sposta più di 12 metri. */
    fun frecce(f: Formation, t: Cervello.Tattica, piano: PosizioniFase.Piano? = null, squadra: Interpretazione.Squadra? = null): List<Pair<Pair<Float, Float>, Pair<Float, Float>>> {
        val da = posizioni(f, t, Fase.DIFESA, piano, squadra); val a = posizioni(f, t, Fase.ATTACCO, piano, squadra)
        return (1 until 11).mapNotNull { i ->
            val d = kotlin.math.hypot((a[i].first - da[i].first) * Falso3D.LUNGHEZZA, (a[i].second - da[i].second) * Falso3D.LARGHEZZA)
            if (d > 12f) da[i] to a[i] else null
        }
    }
}
