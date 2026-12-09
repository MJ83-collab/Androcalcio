package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.hypot

/**
 * Posizioni per fase (Marco 09/12): sulla lavagna tattica trascini un tuo giocatore dove vuoi, in una fase
 * (difesa bassa, pressing, costruzione, attacco). Ogni fase ha le sue posizioni, salvate per modulo.
 *
 * Effetti, come nella realtà:
 * - in partita (2D, 3D, replay) i giocatori in quella fase vanno dove li hai messi ([spostamenti]);
 * - nel motore ogni scelta ha un guadagno e un rischio ([effetto]): più uomini avanti in attacco = più occasioni
 *   tue ma più contropiedi subiti; pressing più alto = più palla ma più spazio alle spalle; difesa bassa e stretta
 *   = meno gol subiti ma meno ripartenze; giocatori ammassati = meno linee di passaggio. Tetto ±6%.
 * Vale solo per la tua squadra: senza spostamenti (o con un altro modulo) nulla cambia.
 *
 * Coordinate della lavagna: 0..1, la tua squadra attacca verso destra.
 */
object PosizioniFase {
    /** Posizioni salvate: modulo -> fase -> posto (0..10) -> (x, y). */
    data class Piano(val mappa: Map<String, Map<Lavagna.Fase, Map<Int, Pair<Float, Float>>>> = emptyMap()) {
        fun di(f: Formation, fase: Lavagna.Fase): Map<Int, Pair<Float, Float>> = mappa[f.name]?.get(fase).orEmpty()
        fun vuoto(f: Formation) = mappa[f.name].orEmpty().values.all { it.isEmpty() }

        fun sposta(f: Formation, fase: Lavagna.Fase, posto: Int, x: Float, y: Float): Piano {
            val m = mappa[f.name].orEmpty().toMutableMap()
            m[fase] = m[fase].orEmpty() + (posto to (x.coerceIn(0.02f, 0.98f) to y.coerceIn(0.03f, 0.97f)))
            return Piano(mappa + (f.name to m))
        }

        fun ripristina(f: Formation, fase: Lavagna.Fase): Piano {
            val m = mappa[f.name].orEmpty() - fase
            return Piano(if (m.isEmpty()) mappa - f.name else mappa + (f.name to m))
        }

        /** Testo per le preferenze: "MODULO,FASE,posto,x,y" separati da ";". */
        fun codifica(): String = mappa.flatMap { (mod, fasi) -> fasi.flatMap { (fase, posti) ->
            posti.map { (i, p) -> "$mod,${fase.name},$i,${"%.4f".format(java.util.Locale.US, p.first)},${"%.4f".format(java.util.Locale.US, p.second)}" } } }
            .joinToString(";")

        companion object {
            fun decodifica(s: String?): Piano {
                if (s.isNullOrBlank()) return Piano()
                var p = Piano()
                for (voce in s.split(";")) {
                    val c = voce.split(",")
                    if (c.size < 5) continue
                    val f = Formation.values().firstOrNull { it.name == c[0] } ?: continue
                    val fase = Lavagna.Fase.values().firstOrNull { it.name == c[1] } ?: continue
                    val i = c[2].toIntOrNull()?.takeIf { it in 0..10 } ?: continue
                    val x = c[3].toFloatOrNull() ?: continue; val y = c[4].toFloatOrNull() ?: continue
                    p = p.sposta(f, fase, i, x, y)
                }
                return p
            }
        }
    }

    /** Posizioni della tua squadra (11) in una fase: quelle della lavagna, con i tuoi spostamenti. */
    fun mie(piano: Piano?, f: Formation, t: Cervello.Tattica, fase: Lavagna.Fase): List<Pair<Float, Float>> {
        val base = Lavagna.posizioni(f, t, fase).take(11)
        val mie = piano?.di(f, fase).orEmpty()
        return List(11) { i -> mie[i] ?: base[i] }
    }

    /**
     * Spostamenti da aggiungere in partita, per fase e posto: [dx] e [dy] in coordinate del campo, già per chi
     * attacca verso destra (gli ospiti li girano). null = nessuno spostamento per quel modulo.
     */
    class Spostamenti(val dx: Array<FloatArray>, val dy: Array<FloatArray>)

    fun spostamenti(piano: Piano?, f: Formation, t: Cervello.Tattica): Spostamenti? {
        if (piano == null || piano.vuoto(f)) return null
        val n = Lavagna.Fase.values().size
        val dx = Array(n) { FloatArray(11) }; val dy = Array(n) { FloatArray(11) }
        for (fase in Lavagna.Fase.values()) {
            val mie = piano.di(f, fase)
            if (mie.isEmpty()) continue
            val base = Lavagna.posizioni(f, t, fase)
            for ((i, p) in mie) { dx[fase.ordinal][i] = p.first - base[i].first; dy[fase.ordinal][i] = p.second - base[i].second }
        }
        return Spostamenti(dx, dy)
    }

    /**
     * Fase della squadra in partita: con la palla nella propria metà = costruzione, oltre = attacco;
     * senza palla nella propria metà = difesa bassa, oltre = pressing. [casa]: la casa attacca a destra.
     * [spinta]: +1 attacca la casa, -1 gli ospiti. null = gioco fermo o incerto.
     */
    fun faseInPartita(casa: Boolean, pallaX: Float, spinta: Float): Lavagna.Fase? {
        val mia = (if (casa) 1f else -1f) * spinta
        if (abs(mia) < 0.3f) return null
        val avanti = if (casa) pallaX > 0.5f else pallaX < 0.5f
        return if (mia > 0f) (if (avanti) Lavagna.Fase.ATTACCO else Lavagna.Fase.COSTRUZIONE)
            else (if (avanti) Lavagna.Fase.PRESSING else Lavagna.Fase.DIFESA)
    }

    /**
     * Aggiunge in partita gli spostamenti della fase ai 22 bersagli [x], [y] (modificati sul posto).
     * [casa]: la tua squadra è quella di casa (posti 0..10) o gli ospiti (11..21, attaccano a sinistra).
     */
    fun applica(x: FloatArray, y: FloatArray, s: Spostamenti?, casa: Boolean, pallaX: Float, spinta: Float) {
        if (s == null || x.size < 22 || y.size < 22) return
        val fase = faseInPartita(casa, pallaX, spinta) ?: return
        val peso = ((abs(spinta) - 0.3f) / 0.7f).coerceIn(0f, 1f)
        val da = if (casa) 0 else 11
        for (i in 0 until 11) {
            val ddx = s.dx[fase.ordinal][i]; val ddy = s.dy[fase.ordinal][i]
            if (ddx == 0f && ddy == 0f) continue
            x[da + i] = (x[da + i] + (if (casa) ddx else -ddx) * peso).coerceIn(0.03f, 0.97f)
            y[da + i] = (y[da + i] + ddy * peso).coerceIn(0.03f, 0.97f)
        }
    }

    /** Effetto sul motore: [attacco] moltiplica le tue occasioni, [subito] quelle degli avversari, [possesso] il tuo possesso. */
    data class Effetto(val attacco: Double = 1.0, val subito: Double = 1.0, val possesso: Double = 1.0) {
        val neutro get() = this == NEUTRO
        companion object { val NEUTRO = Effetto() }
    }

    const val TETTO = 0.06

    fun effetto(piano: Piano?, f: Formation, t: Cervello.Tattica): Effetto {
        if (piano == null || piano.vuoto(f)) return Effetto.NEUTRO
        val rep = Cervello.reparti(f.lines)
        val L = Falso3D.LUNGHEZZA; val W = Falso3D.LARGHEZZA
        fun base(fase: Lavagna.Fase) = Lavagna.posizioni(f, t, fase).take(11)
        fun mia(fase: Lavagna.Fase) = mie(piano, f, t, fase)
        fun lim(v: Double) = v.coerceIn(-1.0, 1.0)
        /** Avanzamento medio in metri (positivo = verso la porta avversaria) dei posti scelti, diviso 10 m. */
        fun avanti(fase: Lavagna.Fase, chi: (Int) -> Boolean): Double {
            val b = base(fase); val m = mia(fase)
            val posti = (1..10).filter(chi)
            if (posti.isEmpty()) return 0.0
            return lim(posti.map { ((m[it].first - b[it].first) * L).toDouble() }.average() / 10.0)
        }
        /** Allargamento della squadra (scarto medio dal centro, in metri) rispetto alla lavagna, diviso 8 m. */
        fun largo(fase: Lavagna.Fase): Double {
            val b = base(fase); val m = mia(fase)
            fun scarto(l: List<Pair<Float, Float>>) = (1..10).map { abs(l[it].second - 0.5f) * W }.average()
            return lim((scarto(m) - scarto(b)) / 8.0)
        }
        /** Coppie di compagni a meno di 4,5 m in più rispetto alla lavagna, in tutte le fasi. */
        fun ammassati(): Int = Lavagna.Fase.values().sumOf { fase ->
            fun conta(l: List<Pair<Float, Float>>): Int {
                var n = 0
                for (a in 1..10) for (b in a + 1..10)
                    if (hypot((l[a].first - l[b].first) * L, (l[a].second - l[b].second) * W) < 4.5f) n++
                return n
            }
            (conta(mia(fase)) - conta(base(fase))).coerceAtLeast(0)
        }

        // Attacco: difensori e terzini che salgono, centrocampo e punte più dentro
        val spintaAtt = avanti(Lavagna.Fase.ATTACCO) { rep[it] == Cervello.DIF } + 0.5 * avanti(Lavagna.Fase.ATTACCO) { rep[it] != Cervello.DIF }
        // Costruzione e attacco: squadra più larga = più linee di passaggio ma più buchi in mezzo
        val ampiezza = (largo(Lavagna.Fase.COSTRUZIONE) + largo(Lavagna.Fase.ATTACCO)) / 2
        // Pressing: blocco più alto
        val pressAlto = avanti(Lavagna.Fase.PRESSING) { true }
        // Difesa bassa: linea più alta = più rischio in profondità, ma ripartenze più vicine
        val lineaDif = avanti(Lavagna.Fase.DIFESA) { rep[it] == Cervello.DIF }
        // Difesa bassa: squadra più larga senza palla = più spazi tra le linee
        val largaDif = largo(Lavagna.Fase.DIFESA)
        val affollo = (ammassati() * 0.01).coerceAtMost(0.04)

        val attacco = 1.0 + 0.035 * spintaAtt + 0.015 * ampiezza + 0.01 * lineaDif + 0.01 * pressAlto - affollo
        val subito = 1.0 + 0.03 * spintaAtt + 0.015 * ampiezza + 0.025 * pressAlto + 0.02 * lineaDif + 0.02 * largaDif
        val possesso = 1.0 + 0.03 * pressAlto + 0.02 * ampiezza - affollo
        fun tetto(v: Double) = v.coerceIn(1.0 - TETTO, 1.0 + TETTO)
        return Effetto(tetto(attacco), tetto(subito), tetto(possesso))
    }

    /** Riassunto per la lavagna: "Occasioni +3% · Gol subiti +2% · Possesso +1%". Vuoto se neutro. */
    fun riassunto(e: Effetto): String {
        if (e.neutro) return ""
        fun pc(v: Double): String { val n = Math.round((v - 1.0) * 100).toInt(); return if (n > 0) "+$n%" else "$n%" }
        return "Occasioni ${pc(e.attacco)} · Gol subiti ${pc(e.subito)} · Possesso ${pc(e.possesso)}"
    }
}
