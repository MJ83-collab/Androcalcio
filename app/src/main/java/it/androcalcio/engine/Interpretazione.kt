package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * La tattica del mister vista in campo (24/12, richiesta di Marco): passaggi, corse e posizioni seguono le istruzioni scelte.
 * Quanto le seguono dipende da [grado]: qualità adatte allo stile, intesa con i compagni vicini, posto giusto, complessità dello stile.
 * Chi interpreta male sbaglia posizione e ogni tanto fa di testa sua. Vale per tutte e due le squadre. Solo conti, niente disegno.
 */
object Interpretazione {
    /** Che cosa chiede il mister, in numeri da -1 a 1 (0 = niente di speciale). */
    data class Idee(
        val passaggi: Float = 0f,       // -1 molto corti, +1 molto diretti
        val creativita: Float = 0f,
        val fasce: Float = 0f,          // +1 sulle fasce, -1 per vie centrali
        val ritmo: Float = 0f,
        val costruzione: Float = 0f,    // -1 il portiere parte dai centrali, +1 rinvii lunghi
        val mentalita: Float = 0f,
        val contropiede: Boolean = false, val contropressing: Boolean = false,
        val blocco: Boolean = false,    // squadra bassa e chiusa
        val totale: Boolean = false     // i ruoli si scambiano
    )
    /** [gradi] nell'ordine dei posti in campo (0 = portiere). */
    class Squadra(val idee: Idee, val gradi: FloatArray,
        /** Movimento di ogni posto, dal compito e dalle istruzioni al singolo (vedi [MovimentiRuolo]). */
        val mosse: List<MovimentiRuolo.Mossa> = emptyList(),
        /** Marcatura a uomo: posto dell'avversario da seguire, -1 = nessuno. */
        val marca: IntArray = IntArray(0),
        val istr: List<Set<IstrGiocatore>> = emptyList(),
        private val ids: List<Long> = emptyList(),
        /** Giocate fatte come chiede il mister, per giocatore: (seguite, totali). */
        private val conto: MutableMap<Long, IntArray>? = null) {
        val grado = gradi.average().toFloat()
        fun segna(posto: Int, seguita: Boolean) { val id = ids.getOrNull(posto) ?: return; conto?.getOrPut(id) { IntArray(2) }?.let { if (seguita) it[0]++; it[1]++ } }
        /** La stessa squadra come la vorrebbe il mister, senza errori: per la lavagna. */
        fun perfetta() = Squadra(idee, FloatArray(11) { 1f }, mosse)
    }

    /** Intesa quando non si sa nulla (amichevoli). */
    const val INTESA_IGNOTA = 45

    fun idee(piano: PianoTattico?, pressing: Pressing, linea: DefLine, ampiezza: Ampiezza, fasce: Fasce, ritmo: Ritmo, mentalita: Mentality, contropiede: Boolean): Idee = Idee(
        (piano?.passaggi?.livello ?: 0) / 2f, (piano?.creativita?.livello ?: 0).toFloat(),
        (when (fasce) { Fasce.LATERALE -> 1f; Fasce.CENTRALE -> -1f; Fasce.MISTO -> 0f } + when (ampiezza) { Ampiezza.LARGA -> 0.4f; Ampiezza.STRETTA -> -0.6f; Ampiezza.NORMALE -> 0f }).coerceIn(-1f, 1f),
        when (ritmo) { Ritmo.LENTO -> -1f; Ritmo.NORMALE -> 0f; Ritmo.VELOCE -> 1f }, (piano?.costruzione?.livello ?: 0).toFloat(),
        when (mentalita) { Mentality.DIFENSIVA -> -1f; Mentality.EQUILIBRATA -> 0f; Mentality.OFFENSIVA -> 1f },
        contropiede, piano?.contropressing == true, linea == DefLine.BASSA && pressing != Pressing.ALTO, piano?.stile == StileTattico.CALCIO_TOTALE)

    /** Qualità che servono a questo giocatore per giocare lo stile (1..99). */
    fun attitudine(stile: StileTattico?, p: Player): Int = if (p.role == "P") (p.gm * 2 + p.pa) / 3 else when (stile) {
        StileTattico.CONTROLLO_POSSESSO, StileTattico.TIKI_TAKA, StileTattico.TIKI_TAKA_VERTICALE -> (p.pa + p.qu + p.dr) / 3
        StileTattico.GEGENPRESS -> (p.re + p.ve + p.ag) / 3
        StileTattico.GIOCO_SULLE_FASCE -> if (p.role == "A") (p.fi + p.ve) / 2 else (p.ve + p.pa + p.re) / 3
        StileTattico.PALLA_LUNGA -> if (p.role == "A") (p.ag + p.re) / 2 else (p.pa + p.en) / 2
        StileTattico.CONTROPIEDE_FLUIDO -> (p.ve + p.re + p.dr) / 3
        StileTattico.CONTROPIEDE_DIRETTO -> (p.ve * 2 + p.re) / 3
        StileTattico.CATENACCIO, StileTattico.PARCHEGGIA_AUTOBUS -> if (p.role == "A") (p.ve + p.re) / 2 else (p.en + p.re) / 2
        StileTattico.CALCIO_TOTALE -> (p.pa + p.re + p.dr + p.ve) / 4
        StileTattico.GIOCO_STRETTO -> (p.pa + p.dr + p.qu) / 3
        StileTattico.TUTTI_ALL_ATTACCO -> (p.re + p.ve + p.fi) / 3
        StileTattico.EQUILIBRIO, StileTattico.TABULA_RASA, null -> (p.pa + p.en + p.qu) / 3
    }

    /** Intesa media (0..100) di [p] con i compagni vicini di reparto. */
    fun intesa(p: Player, xi: List<Player>, valori: Map<Pair<Long, Long>, Int>): Int {
        if (valori.isEmpty()) return INTESA_IGNOTA
        val v = xi.filter { it.id != p.id && Intesa.vicini(p.role, it.role) }.map { (valori[Intesa.coppia(p.id, it.id)] ?: 0).coerceIn(0, 100) }
        // contano i legami più forti: basta intendersi con chi ti sta accanto
        return if (v.isEmpty()) INTESA_IGNOTA else v.sortedDescending().take(4).average().toInt()
    }

    private val REPARTI = listOf("P", "D", "C", "A")

    /** Quanto bene un giocatore interpreta lo stile, 0,1..1. [reparto] = linea in cui è schierato (0 portiere .. 3 attacco), -1 se non si sa. */
    fun grado(stile: StileTattico?, p: Player, intesa: Int, reparto: Int = -1): Float {
        val bravura = ((attitudine(stile, p) - 35) / 55f).coerceIn(0f, 1f)
        val difficile = when (stile?.complessita) { Complessita.ALTA -> 0.10f; Complessita.MEDIA -> 0.05f; else -> 0f }
        val r = TacticalRoles.assigned(p)
        val ruolo = if (r == p.pos || p.pos.isEmpty()) 1f else (0.55f + 0.45f * PianoTattico.affinita(p, r).toFloat())
        val mio = REPARTI.indexOf(p.role)
        val fuori = if (reparto < 0 || mio < 0) 1f else when (abs(mio - reparto)) { 0 -> 1f; 1 -> 0.88f; else -> 0.65f }   // un'ala messa in difesa fatica
        return ((0.15f + 0.50f * bravura + 0.35f * intesa / 100f) * ruolo * fuori - difficile).coerceIn(0.1f, 1f)
    }

    /** Gradi degli undici nell'ordine dei posti del modulo. */
    fun gradi(stile: StileTattico?, xi: List<Player>, f: Formation, valori: Map<Pair<Long, Long>, Int>): List<Pair<Player, Float>> {
        val posti = Lineup.perPosti(xi, f); val rep = if (posti.size == 11) Cervello.reparti(f.lines) else null
        return posti.mapIndexed { i, p -> p to grado(stile, p, intesa(p, xi, valori), rep?.getOrNull(i) ?: -1) }
    }

    /** Quanto la squadra interpreta lo stile, 0..100. */
    fun percento(stile: StileTattico?, xi: List<Player>, f: Formation, valori: Map<Pair<Long, Long>, Int>): Int =
        gradi(stile, xi, f, valori).map { it.second }.average().let { if (it.isNaN()) 50 else Math.round(it * 100).toInt() }

    fun squadra(piano: PianoTattico?, idee: Idee, xi: List<Player>, f: Formation, valori: Map<Pair<Long, Long>, Int>,
                istruzioni: Istruzioni.Dati? = null, avversari: List<Player> = emptyList(), conto: MutableMap<Long, IntArray>? = null): Squadra {
        val coppie = gradi(piano?.stile, xi, f, valori); val g = coppie.map { it.second }; val undici = coppie.map { it.first }
        val m = if (g.isEmpty()) 0.5f else g.average().toFloat()
        val lui = istruzioni?.marca.orEmpty()
        return Squadra(idee, FloatArray(11) { g.getOrNull(it) ?: m }, MovimentiRuolo.posti(piano, undici, f).map { it.mossa },
            if (lui.isEmpty()) IntArray(0) else IntArray(undici.size) { i -> lui[undici[i].id]?.let { id -> avversari.indexOfFirst { it.id == id } } ?: -1 },
            undici.map { piano?.istrGioc?.get(it.id).orEmpty() }, undici.map { it.id }, conto)
    }

    /** Peso sul risultato: al massimo ±2% su gioco e attacco. 1 = squadra nella media, o nessuno stile scelto. */
    fun effetto(piano: PianoTattico?, xi: List<Player>, f: Formation, valori: Map<Pair<Long, Long>, Int>): Double {
        val s = piano?.stile
        if (s == null || s == StileTattico.TABULA_RASA || valori.isEmpty()) return 1.0
        return 1.0 + (0.08 * (percento(s, xi, f, valori) / 100.0 - 0.55)).coerceIn(-0.02, 0.02)
    }

    private fun lim(v: Float) = v.coerceIn(0.03f, 0.97f)

    /**
     * Ritocca i bersagli dei 22 giocatori dopo [Cervello.applica]. [spinta] +1 attacca la casa, -1 gli ospiti; [tempo] in secondi (movimenti lenti).
     */
    fun applica(x: FloatArray, y: FloatArray, reparto: IntArray, bx: Float, by: Float, spinta: Float, casa: Squadra?, ospiti: Squadra?, tempo: Float) {
        if (x.size < 22 || y.size < 22 || reparto.size < 22) return
        for (c in booleanArrayOf(true, false)) {
            val s = (if (c) casa else ospiti) ?: continue
            val d = s.idee; val da = if (c) 0 else 11; val avv = if (c) 11 else 0; val segno = if (c) 1f else -1f
            val att = max(segno * spinta, 0f); val dif = max(-segno * spinta, 0f)
            if (max(att, dif) < 0.3f) continue
            val miei = (1..10).map { da + it }; fun g(j: Int) = s.gradi[j - da]
            val vicini = miei.sortedBy { hypot(x[it] - bx, (y[it] - by) * 0.65f) }
            if (att >= 0.3f) {
                // ultimo uomo avversario: nessuno si butta in fuorigioco
                val linea = (1..10).map { x[avv + it] }.let { l -> if (c) l.max() else l.min() }
                // passaggi corti: i quattro più vicini vengono incontro, fino a una decina di metri
                if (d.passaggi < 0f) vicini.drop(1).take(4).forEach { j ->
                    val dx = (x[j] - bx) * 105f; val dy = (y[j] - by) * 68f; val m = hypot(dx, dy).coerceAtLeast(0.1f)
                    if (m > 9f) { val k = min(1f, 0.45f - 0.55f * d.passaggi) * 0.62f * g(j) * att * (1f - 9f / m); x[j] -= dx / 105f * k; y[j] -= dy / 68f * k }
                }
                for (j in miei) {
                    val k = g(j) * att; val esterno = abs(y[j] - 0.5f) > 0.22f; val lato = if (y[j] >= 0.5f) 1f else -1f
                    // lanci lunghi: la punta allunga la squadra
                    if (d.passaggi > 0f && reparto[j] == Cervello.ATT) x[j] += segno * 0.05f * d.passaggi * k
                    // fasce: esterni sulla linea; il terzino dal lato della palla si sovrappone. Vie centrali: si stringe
                    if (d.fasce > 0f && esterno) { y[j] += lato * 0.06f * d.fasce * k
                        if (reparto[j] == Cervello.DIF && (by - 0.5f) * lato > 0.05f) x[j] += segno * 0.12f * d.fasce * k }
                    if (d.fasce < 0f && reparto[j] != Cervello.DIF) y[j] += (0.5f - y[j]) * 0.30f * -d.fasce * k
                    if (d.mentalita > 0f && reparto[j] != Cervello.DIF) x[j] += segno * 0.025f * k
                    // calcio totale: difensori e centrocampisti si danno il cambio, piano
                    if (d.totale && (reparto[j] == Cervello.DIF || reparto[j] == Cervello.CEN)) {
                        val f = sin(tempo * 0.35f + (j % 5) * 1.26f); x[j] += segno * 0.09f * k * (if (reparto[j] == Cervello.DIF) max(0f, f) else -max(0f, -f)) }
                    // libertà di inventare: chi sta davanti gira per trovare spazio
                    if (d.creativita > 0f && reparto[j] != Cervello.DIF) { x[j] += 0.025f * k * sin(tempo * 0.5f + j * 2.1f); y[j] += 0.05f * k * sin(tempo * 0.37f + j * 1.3f) }
                    if (reparto[j] == Cervello.ATT) x[j] = if (c) min(x[j], max(linea - 0.005f, bx)) else max(x[j], min(linea + 0.005f, bx))
                }
            } else {
                // contropiede: i due più avanti non rientrano, pronti a partire
                if (d.contropiede) miei.filter { reparto[it] == Cervello.ATT }.ifEmpty { listOf(miei.maxByOrNull { segno * x[it] }!!) }.take(2).forEach { j ->
                    val alto = if (c) 0.52f else 0.48f; if (segno * (alto - x[j]) > 0f) x[j] += (alto - x[j]) * 0.6f * g(j) * dif }
                // contropressing: palla persa lontano dalla porta, i tre più vicini le vanno addosso
                if (d.contropressing && segno * (bx - 0.5f) > 0f) vicini.filter { reparto[it] != Cervello.DIF }.take(3).forEachIndexed { n, j ->
                    val k = (0.55f - 0.12f * n) * g(j) * dif; x[j] += (bx - segno * 0.02f - x[j]) * k; y[j] += (by + (n - 1) * 0.05f - y[j]) * k }
                // squadra chiusa davanti all'area
                if (d.blocco) miei.filter { reparto[it] == Cervello.DIF || reparto[it] == Cervello.CEN }.forEach { j ->
                    val k = g(j) * dif; x[j] -= segno * 0.045f * k; y[j] += (0.5f - y[j]) * 0.22f * k }
            }
            // i compiti e le istruzioni dei singoli (25/12); la marcatura a uomo viene dopo, vedi MovimentiRuolo.marcaAUomo
            val ultimo = (1..10).map { x[avv + it] }.let { l -> if (c) l.max() else l.min() }
            MovimentiRuolo.applica(x, y, da, segno, if (att >= 0.3f) att else 0f, if (att >= 0.3f) 0f else dif, bx, by, ultimo, s.mosse, s.gradi)
            // chi interpreta male sta qualche metro fuori posto (e cambia idea piano piano)
            for (j in miei) if (j != vicini[0]) { val e = (0.85f - g(j)).coerceIn(0f, 0.6f) * 0.075f
                x[j] += e * sin(tempo * 0.23f + j * 2.7f); y[j] += 1.4f * e * sin(tempo * 0.19f + j * 4.1f) }
            for (j in miei) { x[j] = lim(x[j]); y[j] = lim(y[j]) }
        }
    }

    /** Cosa fa chi ha la palla nel gioco continuo: la porta fino a ([metaX], [metaY]) per [durata] secondi, poi la dà verso ([miraX], [miraY]). */
    class Scelta(val metaX: Float, val metaY: Float, val durata: Float, val miraX: Float, val miraY: Float, val lungo: Boolean, val seguita: Boolean)

    /**
     * Prossima giocata. [grado] di chi ha la palla: più è alto, più spesso fa quello che vuole il mister e più il passaggio è preciso.
     * [appenaPresa] = palla appena riconquistata (contropiede). Mai dentro l'area avversaria: lì decide il motore.
     */
    fun scelta(r: java.util.Random, x: Float, y: Float, casa: Boolean, s: Squadra?, grado: Float, appenaPresa: Boolean, posto: Int = -1): Scelta {
        val dir = if (casa) 1f else -1f
        val segue = s != null && r.nextFloat() < 0.25f + 0.75f * grado
        // istruzioni al singolo: dribbla di più o di meno, passaggi rischiosi o sicuri
        val mie = if (segue) s!!.istr.getOrNull(posto).orEmpty() else emptySet()
        val rischio = if (IstrGiocatore.PASSAGGI_RISCHIOSI in mie) 0.5f else if (IstrGiocatore.PASSAGGI_SICURI in mie) -0.4f else 0f
        val dribbla = if (IstrGiocatore.DRIBBLA_DI_PIU in mie) 1.7f else if (IstrGiocatore.DRIBBLA_DI_MENO in mie) 0.5f else 1f
        val d = if (segue) s!!.idee else Idee(); val p = (d.passaggi + rischio).coerceIn(-1f, 1f)
        val via = appenaPresa && d.contropiede
        val porta = 0.03f + r.nextFloat() * 0.07f * (if (via) 2.2f else 1f - 0.45f * abs(p)) * dribbla
        val meta = (x + dir * porta).coerceIn(0.1f, 0.9f) to (y + (r.nextFloat() - 0.5f) * 0.14f).coerceIn(0.08f, 0.92f)
        val durata = (0.5f + r.nextFloat() * 0.8f) * (1f - 0.35f * d.ritmo) * (if (via) 1.3f else 1f) * dribbla
        // di base: in avanti 55%, in orizzontale 30%, indietro 15%
        val avanti = 0.55f + 0.18f * p + 0.08f * d.ritmo + 0.06f * d.mentalita + (if (via) 0.3f else 0f)
        val lato = avanti + 0.30f - 0.10f * p; val q = r.nextFloat()
        val lunghezza = if (p < 0f) 1f + 0.5f * p else 1f + 0.9f * p
        val daDietro = segue && dir * (x - 0.5f) < -0.32f && d.costruzione != 0f
        val dx = when {
            daDietro && d.costruzione > 0f -> dir * (0.30f + r.nextFloat() * 0.14f)
            daDietro -> dir * (0.03f + r.nextFloat() * 0.07f)
            q < avanti -> dir * (0.07f + r.nextFloat() * 0.15f) * lunghezza * (if (via) 1.35f else 1f)
            q < lato -> dir * (-0.03f + r.nextFloat() * 0.07f)
            else -> -dir * (0.06f + r.nextFloat() * 0.10f) * min(1f, lunghezza)
        }
        var my = y + (r.nextFloat() - 0.5f) * 0.45f * (if (p < 0f) 1f + 0.45f * p else 1f)
        if (d.fasce > 0f && r.nextFloat() < 0.65f * d.fasce) my = (if (r.nextFloat() < 0.75f == y >= 0.5f) 0.90f else 0.10f)      // sulla fascia vicina, ogni tanto cambia gioco
        else if (d.fasce < 0f) my += (0.5f - my) * 0.55f * -d.fasce
        // chi e' poco affiatato sbaglia la misura
        if (s != null) { val e = (1f - grado) * 0.09f; my += (r.nextFloat() - 0.5f) * 2f * e }
        val mx = (x + dx).let { if (casa) it.coerceIn(0.10f, 0.80f) else it.coerceIn(0.20f, 0.90f) }; my = my.coerceIn(0.08f, 0.92f)
        val lungo = hypot(mx - x, (my - y) * 0.55f) > (if (p > 0.4f) 0.24f else 0.30f)
        return Scelta(meta.first, meta.second, durata, mx, my, lungo, segue)
    }
}
