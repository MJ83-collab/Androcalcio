package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * L'occasione giocata da te (25/12 sera, riscritta: Marco vuole la stessa grafica della partita e comandi pronti come nei giochi di calcio di oggi).
 * Ventidue uomini in metri veri: chi comandi risponde subito alla leva, la palla rotola e rimbalza, i compagni si smarcano, i difensori scalano.
 * Tiro e passaggio si caricano tenendo premuto. Il risultato (0 gol, 1 parata, 2 fuori, 3 palla persa) va al motore: la probabilità di partenza
 * è la sua, tu la migliori o la peggiori con posizione, potenza e libertà. Solo conti: disegna `ui/AzioneGiocabile`.
 * Posti: 0-10 chi attacca, 11-21 chi difende; 0 e 11 i portieri. x 0..105, y 0..68.
 */
class Giocata(val casaAttacca: Boolean, val tuAttacchi: Boolean, tiratore: Player?, attaccano: List<Player>, difendono: List<Player>, private val pGoal: Double,
              yInizio: Float, private val caso: kotlin.random.Random = kotlin.random.Random.Default) {
    class Uomo(val chi: Player?, val posto: Int, var x: Float, var y: Float) {
        var vx = 0f; var vy = 0f
        /** Velocità massima di corsa (m/s) e scatto. */
        val passo = 5.9f + ((chi?.ve ?: 60) - 60) * 0.012f
        val scatto = 7.7f + ((chi?.ve ?: 60) - 60) * 0.024f
        var guarda = 0f                        // direzione del corpo, radianti (0 = verso x più grandi)
        var fermo = 0f                         // secondi a terra o sbilanciato
        var gesto = Animazioni.Gesto.NESSUNO; var gestoT = 0f
        var bx = 0f; var by = 0f               // posto di base
        val v get() = hypot(vx, vy)
    }

    val dir = if (casaAttacca) 1f else -1f
    val porta = if (casaAttacca) 105f else 0f
    val uomini: List<Uomo>
    var px = 0f; var py = 0f; var pz = 0f
    private var pvx = 0f; private var pvy = 0f; private var pvz = 0f
    /** Chi ha la palla (-1 = libera), a chi è destinata, chi comandi. */
    var possesso = -1; private set
    var destinato = -1; private set
    var scelto = 1; private set
    private var ultimo = -1; private var daCalcio = 9f; private var tocco = 0f
    // ---- comandi
    var levaX = 0f; var levaY = 0f; var scatta = false
    /** Tasto tenuto premuto: 'T' tiro, 'P' passaggio, 'F' filtrante; [carica] 0..1. */
    var tasto = ' '; private set
    var carica = 0f; private set
    var tempo = 0f; private set
    val massimo = 18f
    var fine: String? = null; private set
    private var fineT = 0f
    var esito = -1; private set
    var marcatore: Player? = null; private set
    var chiusa = false; private set
    /** Il tiro in corso, con la stessa scena della partita (portiere, tuffo, rete). */
    var tiro: ScenaTiro.Tiro? = null; private set
    private var altezzaFine = 0f
    private var tiraFra = -1f; private var potenza = 0f; private var tiraUtente = false
    /** Difensori che su questo passaggio non ci sono arrivati. */
    private val battuti = HashSet<Int>()
    private var pressione = 0f; private var pausaAI = 0.8f

    init {
        fun schiera(l: List<Player>, primo: Player?): List<Player?> {
            val por = l.firstOrNull { it.role == "P" }; val mov = l.filter { it !== por }
            val ord = mov.sortedBy { when (it.role) { "D" -> 0; "C" -> 1; else -> 2 } }
            val out = (listOf(por) + ord + List(11) { null }).take(11).toMutableList()
            // chi conclude gioca fra gli uomini avanzati
            val i = if (primo == null) -1 else out.indexOfFirst { it === primo }
            if (i in 1..7) { val t = out[9]; out[9] = out[i]; out[i] = t }
            return out
        }
        // metri dalla porta attaccata e larghezza: quattro dietro, tre in mezzo, tre davanti
        val a = arrayOf(98f to 34f, 58f to 10f, 62f to 26f, 62f to 42f, 58f to 58f, 42f to 20f, 45f to 36f, 41f to 50f, 25f to 11f, 24f to 34f, 25f to 57f)
        val d = arrayOf(4f to 34f, 21f to 14f, 18f to 27f, 18f to 41f, 21f to 54f, 32f to 16f, 30f to 29f, 30f to 40f, 33f to 53f, 50f to 27f, 50f to 42f)
        val la = schiera(attaccano, tiratore); val ld = schiera(difendono, null)
        fun nuovo(p: Player?, i: Int, q: Pair<Float, Float>, verso: Float) = Uomo(p, i, porta - dir * q.first, q.second).also { it.bx = it.x; it.by = it.y; it.guarda = if (verso > 0f) 0f else PI.toFloat() }
        uomini = la.mapIndexed { i, p -> nuovo(p, i, a[i], dir) } + ld.mapIndexed { i, p -> nuovo(p, 11 + i, d[i], -dir) }
        // si comincia con la palla sulla trequarti, al tiratore: si costruisce, non si tira subito
        val u = uomini[9]; u.y = (yInizio * 68f).coerceIn(18f, 50f); u.x = porta - dir * 33f
        possesso = 9; ultimo = 9; px = u.x + dir * 0.6f; py = u.y
        scelto = if (tuAttacchi) 9 else vicinoAllaPalla(11..21)
    }

    private fun d(a: Uomo, x: Float, y: Float) = hypot(a.x - x, a.y - y)
    private fun vicinoAllaPalla(chi: IntRange, tranne: Int = -1) = chi.filter { it % 11 != 0 && it != tranne }.minByOrNull { d(uomini[it], px, py) + uomini[it].fermo * 6f } ?: chi.first + 1
    val portiere get() = uomini[11]

    // ---------------------------------------------------------------- comandi
    /** Tasti tenuti premuti col controller (vedi [Comandi]). */
    private val tenuti = HashSet<Comandi.Azione>()
    private var variante = Comandi.Azione.TIRO
    private var taglio = -1; private var taglioT = 0f
    private fun tiene(a: Comandi.Azione) = a in tenuti

    /** Un'azione dal controller, premuta o rilasciata. */
    fun azione(a: Comandi.Azione, giu: Boolean) {
        if (giu) tenuti += a else tenuti -= a
        when (a) {
            Comandi.Azione.PASSAGGIO, Comandi.Azione.TESO -> carico('P', a, giu)
            Comandi.Azione.CROSS -> carico('C', a, giu)
            Comandi.Azione.FILTRANTE, Comandi.Azione.FILTRANTE_ALTO -> carico('F', a, giu)
            Comandi.Azione.TIRO, Comandi.Azione.TIRO_GIRO, Comandi.Azione.PALLONETTO -> carico('T', a, giu)
            Comandi.Azione.SCATTO, Comandi.Azione.SCATTO_DIF -> scatta = giu
            Comandi.Azione.SMARCA -> if (giu && tuAttacchi && fine == null) { (5..10).filter { it != possesso && it != destinato }.minByOrNull { d(uomini[it], px, py) - dir * uomini[it].x * 0.5f }?.let { taglio = it; taglioT = 2.4f } }
            Comandi.Azione.CONTRASTO -> if (giu) premi('P')
            Comandi.Azione.DURO -> if (giu && !tuAttacchi && fine == null && tiro == null) contrasta(true)
            Comandi.Azione.SCIVOLATA -> if (giu) premi('T')
            Comandi.Azione.CAMBIA -> if (giu) premi('F')
            else -> Unit
        }
    }
    private fun carico(t: Char, a: Comandi.Azione, giu: Boolean) { if (!tuAttacchi) return; if (giu) { premi(t); if (tasto == t) variante = a } else lascia(t) }

    /** Leva destra: in difesa sceglie l'uomo in quella direzione. */
    fun scegliVerso(x: Float, y: Float) {
        if (tuAttacchi || fine != null || tiro != null) return
        val u = uomini[scelto]; val l = hypot(x, y).coerceAtLeast(0.01f)
        (12..21).filter { it != scelto }.map { it to uomini[it] }.filter { (_, q) -> (q.x - u.x) * x + (q.y - u.y) * y > 0.5f * l * hypot(q.x - u.x, q.y - u.y) }.minByOrNull { (_, q) -> hypot(q.x - u.x, q.y - u.y) }?.let { scelto = it.first }
    }

    fun premi(t: Char) {
        if (fine != null || tiro != null || tiraFra >= 0f) return
        when (t) {
            'T', 'P', 'F', 'C' -> if (tuAttacchi) { if (tasto == ' ') { tasto = t; carica = 0f; variante = Comandi.Azione.TIRO } } else if (t == 'T') scivola() else if (t == 'P') contrasta() else scelto = vicinoAllaPalla(11..21, scelto)
            'L' -> { esito = -1; chiusa = true }
        }
    }
    fun lascia(t: Char) {
        if (tasto != t) return
        val c = carica; tasto = ' '; carica = 0f
        if (fine != null || possesso !in 0..10) return
        when (t) { 'T' -> preparaTiro(c, true); 'P' -> passa(c, false, false); 'F' -> passa(c, true, variante == Comandi.Azione.FILTRANTE_ALTO); 'C' -> passa(max(0.35f, c), false, true) }
        variante = Comandi.Azione.TIRO
    }

    /** Passaggio al compagno nella direzione della leva; tenendo premuto parte alto. Filtrante: nello spazio davanti a lui. */
    private fun passa(c: Float, filtrante: Boolean, alto: Boolean) {
        val o = uomini[possesso]
        val conLeva = hypot(levaX, levaY) > 0.25f
        val gx = if (conLeva) levaX else cos(o.guarda); val gy = if (conLeva) levaY else sin(o.guarda); val gl = hypot(gx, gy).coerceAtLeast(0.01f)
        val a = (1..10).filter { it != possesso }.minByOrNull { j ->
            val u = uomini[j]; val dx = u.x - o.x; val dy = u.y - o.y; val l = hypot(dx, dy).coerceAtLeast(0.5f)
            val ang = 1f - (dx * gx + dy * gy) / (l * gl)
            ang * 34f + abs(l - (8f + 22f * c)) * 0.35f + (if (chiuso(o, u)) 5f else 0f) + (if (filtrante && dir * dx < 0f) 12f else 0f)
        } ?: return
        lancia(a, alto || (c > 0.45f && variante != Comandi.Azione.TESO), filtrante, if (variante == Comandi.Azione.TESO) 1.28f else 1f)
    }
    private fun chiuso(da: Uomo, a: Uomo): Boolean { val l = d(da, a.x, a.y).coerceAtLeast(1f)
        return (12..21).any { k -> val q = uomini[k]; val t = (((q.x - da.x) * (a.x - da.x) + (q.y - da.y) * (a.y - da.y)) / (l * l)).coerceIn(0.1f, 0.95f); d(q, da.x + (a.x - da.x) * t, da.y + (a.y - da.y) * t) < 1.3f } }

    private fun lancia(a: Int, alto: Boolean, avanti: Boolean, forza: Float = 1f) {
        val o = uomini[possesso]; val u = uomini[a]
        var tx = u.x; var ty = u.y; val l0 = d(u, px, py)
        val v0 = if (alto) 17f else (11f + l0 * 0.45f).coerceAtMost(24f) * forza
        repeat(3) { val t = hypot(tx - px, ty - py) / v0
            tx = u.x + u.vx * t + (if (avanti) dir * min(9f, 3f + 5f * t) else 0f); ty = u.y + u.vy * t }
        tx = tx.coerceIn(1.5f, 103.5f); ty = ty.coerceIn(1.5f, 66.5f)
        val l = hypot(tx - px, ty - py).coerceAtLeast(0.5f)
        if (alto) { val t = l / 17f; pvx = (tx - px) / t; pvy = (ty - py) / t; pvz = 4.9f * t - 0.1f / t }
        else { val v = sqrt(v0 * v0 * 0.35f + 2f * ATTRITO * l) + 1.5f; pvx = (tx - px) / l * v; pvy = (ty - py) / l * v; pvz = 0f }
        gesto(o, Animazioni.Gesto.PASSAGGIO); o.guarda = atan2(ty - o.y, tx - o.x)
        ultimo = possesso; destinato = a; possesso = -1; daCalcio = 0f; pressione = 0f; battuti.clear()
        if (tuAttacchi) scelto = a
    }

    private var stileTiro = Comandi.Azione.TIRO
    private fun preparaTiro(c: Float, utente: Boolean) { stileTiro = if (utente) variante else Comandi.Azione.TIRO; potenza = if (c < 0.05f) 0.35f else c; tiraUtente = utente; tiraFra = 0.14f; val o = uomini[possesso]; gesto(o, Animazioni.Gesto.CALCIO); o.gestoT = 0.16f
        o.guarda = atan2(34f - o.y, porta - o.x) }

    /** Qualità 0,2..2,6 di una conclusione da qui: distanza, angolo, uomini davanti, potenza giusta. */
    fun qualita(o: Uomo, pot: Float): Float {
        val dist = hypot(porta - o.x, 34f - o.y).coerceAtLeast(3f)
        val angolo = (abs(porta - o.x) / dist).coerceIn(0.15f, 1f)
        val muro = (12..21).count { k -> val q = uomini[k]; val t = dir * (q.x - o.x); t in 0.3f..9f && abs(q.y - (o.y + (34f - o.y) * t / abs(porta - o.x).coerceAtLeast(1f))) < 0.9f }
        val addosso = (12..21).any { d(uomini[it], o.x, o.y) < 1.4f }
        val giusta = 1.15f - abs(pot - (0.35f + dist * 0.012f).coerceAtMost(0.8f)) * 0.9f
        return ((15f / dist) * (0.45f + 0.55f * angolo) * giusta * (if (muro > 0) 0.62f else 1f) * (if (muro > 1) 0.7f else 1f) * (if (addosso) 0.75f else 1f)).coerceIn(0.12f, 2.6f)
    }

    private fun calcia() {
        val o = uomini[possesso]; val lontano = hypot(porta - o.x, 34f - o.y); val giro = stileTiro == Comandi.Azione.TIRO_GIRO; val sotto = stileTiro == Comandi.Azione.PALLONETTO
        // a giro rende dal limite in diagonale; il pallonetto solo col portiere uscito, altrimenti è un regalo
        val f = qualita(o, potenza) * (if (giro) (if (lontano in 13f..25f && abs(o.y - 34f) > 4f) 1.22f else 0.85f) else if (sotto) (if (abs(porta - portiere.x) > 5f && lontano > 7f) 1.35f else 0.6f) else 1f)
        val pg = (pGoal * f * (if (tiraUtente) 1.15 else 1.0)).coerceIn(0.01, 0.85)
        val storto = if (tiraUtente && potenza > 0.92f) 0.72 else 0.45
        val r = caso.nextDouble()
        val es = if (r < pg) ScenaTiro.Esito.GOL else if (r < pg + (1 - pg) * (1 - storto)) ScenaTiro.Esito.PARATA else ScenaTiro.Esito.FUORI
        val lato = if (tiraUtente && abs(levaY) > 0.25f) sign(levaY) else if (caso.nextBoolean()) 1f else -1f
        val alto = sotto || potenza > 0.7f; val gk = portiere
        val aX = when (es) { ScenaTiro.Esito.GOL -> 1.012f; ScenaTiro.Esito.PARATA -> 0.955f; else -> 1.03f }.let { if (casaAttacca) it else 1f - it }
        val aY = when (es) { ScenaTiro.Esito.GOL -> 0.5f + lato * (0.030f + 0.012f * caso.nextFloat()); ScenaTiro.Esito.PARATA -> 0.5f + lato * (0.010f + 0.030f * caso.nextFloat()); else -> 0.5f + lato * (0.066f + 0.03f * caso.nextFloat()) }
        val metri = hypot(aX * 105f - px, aY * 68f - py); val volo = (metri / (if (sotto) 11f else if (giro) 15f + 9f * potenza else 17f + 13f * potenza)).coerceAtLeast(0.18f)
        val p = gk.chi?.let { Portieri.dati(it) } ?: Portieri.Dati()
        var t = ScenaTiro.Tiro(casaAttacca, es, px / 105f, py / 68f, aX, aY, 0f, volo, o.chi?.id ?: 0L, alto, if (sotto) TipoGol.Tipo.PALLONETTO else if (giro) TipoGol.Tipo.A_GIRO else TipoGol.Tipo.RASOTERRA, gkX = gk.x / 105f, gkY = gk.y / 68f, portiere = p)
        if (es == ScenaTiro.Esito.PARATA) t = t.copy(aY = Portieri.raggiungibile(t), tiratoreId = t.tiratoreId.takeIf { it != 0L } ?: 7L)
        // la palla finisce proprio dove sono le mani in quell'istante
        if (es == ScenaTiro.Esito.PARATA) { val q = t.copy(t = t.volo); t = if (Portieri.trattiene(q)) Portieri.pallaInMano(q).let { m -> t.copy(aX = m.first, aY = m.second) } else t.copy(aX = Portieri.posizione(q).first) }
        altezzaFine = Lancio.altezzaTiro(es, alto, caso.nextFloat(), if (es == ScenaTiro.Esito.PARATA) Portieri.mossa(t) else null)
        tiro = t; marcatore = o.chi; ultimo = possesso; possesso = -1; destinato = -1; tiraFra = -1f; tasto = ' '; carica = 0f
    }

    /** Contrasto in piedi: allunga il piede; se la palla è lì la prende quasi sempre. */
    private fun contrasta(duro: Boolean = false) {
        val u = uomini[scelto]; if (u.fermo > 0f) return
        gesto(u, Animazioni.Gesto.CONTRASTO); val k = d(u, px, py)
        if (k < (if (duro) 2.5f else 2.0f) && pz < 0.8f && caso.nextFloat() < (0.80f - 0.18f * k + (if (tiene(Comandi.Azione.TEMPOREGGIA)) 0.10f else 0f) + ((u.chi?.en ?: 60) - 60) * 0.004f)) { chiudi(3, "PALLA RECUPERATA!"); possesso = scelto; return }
        u.fermo = if (duro) 0.75f else 0.38f; spingi(u, if (duro) 4.8f else 3.5f)
    }
    private fun scivola() {
        val u = uomini[scelto]; if (u.fermo > 0f) return
        gesto(u, Animazioni.Gesto.SCIVOLATA); val k = d(u, px, py)
        u.guarda = atan2(py - u.y, px - u.x); spingi(u, 7.5f)
        if (k < 3.4f && pz < 0.6f && caso.nextFloat() < (0.72f - 0.10f * k + ((u.chi?.en ?: 60) - 60) * 0.004f)) { chiudi(3, "PALLA RECUPERATA!"); possesso = -1; pvx = u.vx * 1.2f; pvy = u.vy * 1.2f + 2f; return }
        u.fermo = 1.25f
    }
    private fun spingi(u: Uomo, v: Float) { val a = atan2(py - u.y, px - u.x); u.vx = cos(a) * v; u.vy = sin(a) * v }
    private fun gesto(u: Uomo, g: Animazioni.Gesto) { u.gesto = g; u.gestoT = 0f }

    private fun chiudi(es: Int, testo: String) { if (fine != null) return; esito = es; fine = testo; tasto = ' '; carica = 0f; tiraFra = -1f }

    // ---------------------------------------------------------------- un fotogramma
    fun passo(dt: Float) {
        if (chiusa) return
        for (u in uomini) { if (u.gesto != Animazioni.Gesto.NESSUNO) { u.gestoT += dt; if (u.gestoT > u.gesto.durata) u.gesto = Animazioni.Gesto.NESSUNO }; u.fermo = max(0f, u.fermo - dt) }
        val t = tiro
        if (t != null) { scenaTiro(t, dt); return }
        if (fine != null) { fineT += dt; if (fineT > 1.5f) chiusa = true }
        tempo += dt; daCalcio += dt; taglioT -= dt; if (taglioT <= 0f) taglio = -1
        if (tasto != ' ') carica = min(1f, carica + dt / 0.75f)
        if (fine == null && tempo > massimo) { if (possesso in 0..10 && tiraFra < 0f) { if (tuAttacchi) preparaTiro(0.5f, false) else preparaTiro(0.55f, false) } else if (possesso < 0) chiudi(2, "TEMPO SCADUTO") }
        if (tiraFra >= 0f) { tiraFra -= dt; if (tiraFra <= 0f && possesso in 0..10) { calcia(); return } }
        muoviAttacco(dt); muoviDifesa(dt); muoviPortieri(dt)
        separa(); palla(dt)
    }

    /** Leva: il corpo risponde subito. Cambia velocità a 36 m/s² (26/12: prima 26; da fermo a piena corsa in meno di due decimi), un po' meno in scatto con la palla. */
    private fun comanda(u: Uomo, dt: Float) {
        val l = hypot(levaX, levaY); val conPalla = possesso == u.posto
        val v = if (l < 0.12f || u.fermo > 0f) 0f else (if (tiene(Comandi.Azione.PROTEGGI) && conPalla) u.passo * 0.52f else if (tiene(Comandi.Azione.TEMPOREGGIA)) u.passo * (if (scatta) 0.95f else 0.66f)
            else if (scatta) u.scatto else if (tiene(Comandi.Azione.CONTROLLATA)) u.passo + (u.scatto - u.passo) * 0.55f else u.passo) * (if (conPalla) 0.93f else 1f) * min(1f, 0.35f + l * 0.75f)
        val a = if (conPalla && scatta) 28f else 36f
        accelera(u, if (l < 0.12f) 0f else levaX / l * v, if (l < 0.12f) 0f else levaY / l * v, a, dt)
        if (tiene(Comandi.Azione.TEMPOREGGIA)) gira(u, atan2(py - u.y, px - u.x), 14f, dt) else if (u.v > 0.8f) gira(u, atan2(u.vy, u.vx), 18f, dt)
    }
    private fun accelera(u: Uomo, tx: Float, ty: Float, a: Float, dt: Float) { val dx = tx - u.vx; val dy = ty - u.vy; val l = hypot(dx, dy); val k = if (l < a * dt) 1f else a * dt / l
        u.vx += dx * k; u.vy += dy * k; u.x = (u.x + u.vx * dt).coerceIn(-1f, 106f); u.y = (u.y + u.vy * dt).coerceIn(-1f, 69f) }
    private fun gira(u: Uomo, verso: Float, rapido: Float, dt: Float) { var q = verso - u.guarda; while (q > PI) q -= 2 * PI.toFloat(); while (q < -PI) q += 2 * PI.toFloat(); u.guarda += q.coerceIn(-rapido * dt, rapido * dt) }
    /** Uomo del computer: va al punto con partenze e frenate da uomo, rallentando all'arrivo. */
    private fun vai(u: Uomo, x: Float, y: Float, vmax: Float, dt: Float, guardaPalla: Boolean = false) {
        if (u.fermo > 0f) { accelera(u, 0f, 0f, 9f, dt); return }
        val dx = x - u.x; val dy = y - u.y; val l = hypot(dx, dy); val v = min(vmax, l * 2.2f)
        accelera(u, if (l < 0.15f) 0f else dx / l * v, if (l < 0.15f) 0f else dy / l * v, 11f, dt)
        gira(u, if (guardaPalla || u.v < 1f) atan2(py - u.y, px - u.x) else atan2(u.vy, u.vx), 8f, dt)
    }

    private fun lineaDifesa() = (12..15).map { dir * uomini[it].x }.max() * dir

    private fun muoviAttacco(dt: Float) {
        val chiHa = possesso
        val linea = lineaDifesa()
        for (i in 1..10) { val u = uomini[i]
            when {
                tuAttacchi && i == scelto && fine == null && !(possesso < 0 && destinato == i) && tiraFra < 0f -> comanda(u, dt)   // chi riceve va da solo sul pallone, poi lo comandi
                i == chiHa -> if (tiraFra >= 0f) vai(u, u.x + dir, u.y, 2f, dt) else if (fine == null) portaAI(u, dt) else vai(u, u.x, u.y, 2f, dt)
                possesso < 0 && i == destinato -> { val t = (d(u, px, py) / 14f).coerceAtMost(1.2f); vai(u, px + pvx * t * 0.8f, py + pvy * t * 0.8f, u.scatto, dt, true) }
                i == taglio -> vai(u, u.x + dir * 12f, u.y + (34f - u.y) * 0.12f, u.scatto, dt)            // mandato in profondità
                else -> {
                    // smarcamento: ognuno sale con la palla, gli avanzati restano in linea coi difensori e tagliano verso l'area
                    val sale = dir * (px - (porta - dir * 33f))
                    var tx = u.bx + dir * (sale * (if (i >= 8) 0.75f else 0.85f) + (if (i in 5..7) 4f else 0f)); var ty = u.by + (py - 34f) * 0.18f + 2.2f * sin(tempo * 0.9f + i * 1.7f)
                    if (i >= 8) { tx += dir * (3f + 2.5f * sin(tempo * 1.1f + i)); ty += (34f - ty) * (sale / 45f).coerceIn(0f, 0.45f) }
                    tx = dir * min(dir * tx, max(dir * linea - 0.4f, dir * px))                             // mai in fuorigioco
                    val vicino = d(u, px, py); if (vicino < 6f && chiHa >= 0) { ty += (if (u.y >= py) 1f else -1f) * (6f - vicino) }   // si allontana da chi porta palla
                    vai(u, tx.coerceIn(3f, 102f), ty.coerceIn(3f, 65f), if (i >= 8) u.scatto * 0.9f else u.passo, dt)
                }
            }
        }
        val o = uomini[0]; vai(o, o.bx, 34f + (py - 34f) * 0.1f, 4f, dt, true)
    }

    /** Chi attacca col computer (tu difendi): punta la porta, evita chi pressa, scarica se è chiuso, tira quando è in posizione. */
    private fun portaAI(u: Uomo, dt: Float) {
        pausaAI -= dt
        val dist = hypot(porta - u.x, 34f - u.y); val p = (12..21).minByOrNull { d(uomini[it], u.x, u.y) }!!; val q = uomini[p]; val dp = d(q, u.x, u.y)
        val scansa = if (dp < 5f && dir * (q.x - u.x) > -0.5f) (if (u.y >= q.y) 1f else -1f) * (5f - dp) else 0f
        vai(u, u.x + dir * 6f, u.y + (34f - u.y) * 0.25f + scansa * 1.6f, u.passo * (if (dp < 3f) 1.05f else 0.92f), dt)
        if (pausaAI < 0f) {
            if (dist < 21f && (qualita(u, 0.5f) > 0.55f || dist < 13f) && caso.nextFloat() < 0.55f) { preparaTiro(0.5f, false); return }
            if (dp < 3.2f || caso.nextFloat() < 0.25f) {
                val a = (5..10).filter { it != u.posto && !chiuso(u, uomini[it]) && dir * (uomini[it].x - u.x) > -8f }.maxByOrNull { j -> val w = uomini[j]; dir * w.x * 0.5f + (12..21).minOf { d(uomini[it], w.x, w.y) } * 2f - abs(w.y - 34f) * 0.2f }
                if (a != null) { lancia(a, false, false) }
            }
            pausaAI = 0.45f + 0.5f * caso.nextFloat()
        }
    }

    private fun muoviDifesa(dt: Float) {
        val dentro = (12..21).sortedBy { d(uomini[it], px, py) + uomini[it].fermo * 5f }
        val pressa = dentro.first { tuAttacchi || it != scelto }; val copre = dentro.firstOrNull { it != pressa && (tuAttacchi || it != scelto) } ?: pressa
        val attaccanti = (5..10).filter { it != possesso }.sortedBy { hypot(porta - uomini[it].x, 34f - uomini[it].y) }
        val presi = HashSet<Int>()
        for (i in 12..21) { val u = uomini[i]
            val gx = porta - px; val gy = 34f - py; val gl = hypot(gx, gy).coerceAtLeast(1f)
            when {
                !tuAttacchi && i == scelto && fine == null -> if (hypot(levaX, levaY) > 0.12f && !tiene(Comandi.Azione.CONTIENI)) { comanda(u, dt); if (d(u, px, py) < 6f && !scatta) gira(u, atan2(py - u.y, px - u.x), 14f, dt) }
                    else vai(u, px + gx / gl * 2.2f, py + gy / gl * 2.2f, if (tiene(Comandi.Azione.CONTIENI)) (if (scatta) u.scatto else u.passo * 1.05f) else u.passo * 0.8f, dt, true)       // senza leva accompagna l'azione
                fine != null -> vai(u, u.x, u.y, 2f, dt, true)
                i == pressa -> { val vic = d(u, px, py); val s = if (tuAttacchi) 0.6f else 0.5f
                    vai(u, px + gx / gl * (if (vic < 4f) 0.6f else 1.5f), py + gy / gl * (if (vic < 4f) 0.6f else 1.5f), u.passo + (u.scatto - u.passo) * s * (if (vic > 5f) 1f else 0.35f), dt, vic < 5f) }
                i == copre && tiene(Comandi.Azione.RADDOPPIO) -> vai(u, px, py, u.scatto, dt, d(u, px, py) < 5f)
                i == copre -> vai(u, px + gx / gl * 6f, py + gy / gl * 6f, u.passo, dt, true)
                else -> {
                    // tiene la linea, stringe verso la palla e prende l'uomo più vicino dalla parte della porta
                    val lin = dir * (porta - dir * max(11f, abs(porta - px) * 0.62f)); var tx = if (i <= 15) dir * max(lin, dir * u.bx - 6f) else u.bx + dir * max(0f, dir * (px - u.bx)) * 0.7f
                    var ty = u.by + (py - 34f) * 0.35f
                    val m = attaccanti.filter { it !in presi }.minByOrNull { d(uomini[it], u.x, u.y) }
                    if (m != null && d(uomini[m], u.x, u.y) < 9f) { presi += m; val w = uomini[m]; tx += (w.x + dir * 1.5f - tx) * 0.65f; ty += (w.y + sign(34f - w.y) * 1.0f - ty) * 0.65f }
                    vai(u, tx.coerceIn(2f, 103f), ty.coerceIn(3f, 65f), u.passo, dt, true)
                }
            }
        }
        // contrasto del computer: deve stare attaccato; più sei veloce e più allunghi la palla, più è facile
        if (fine == null && possesso in 0..10) {
            val o = uomini[possesso]; val u = uomini[dentro.first { tuAttacchi || it != scelto }]; val k = d(u, px, py)
            if (k < 1.15f && u.fermo <= 0f && tiraFra < 0f) { pressione += dt * (if (scatta && tuAttacchi) 1.35f else 0.9f) * (if (tuAttacchi) (if (tiene(Comandi.Azione.PROTEGGI)) 0.35f else if (tiene(Comandi.Azione.CONTROLLATA)) 0.85f else 1f) else if (tiene(Comandi.Azione.RADDOPPIO)) 0.8f else 0.45f) * (1f + ((u.chi?.en ?: 60) - (o.chi?.dr ?: 60)) * 0.006f)
                if (pressione > 0.60f) { pressione = 0f; if (caso.nextFloat() < 0.42f) { gesto(u, Animazioni.Gesto.CONTRASTO); chiudi(3, if (tuAttacchi) "PALLA PERSA" else "PALLA RECUPERATA!"); possesso = u.posto; daCalcio = 0f } else { gesto(u, Animazioni.Gesto.CONTRASTO); u.fermo = 0.8f } } }
            else pressione = max(0f, pressione - dt * 0.8f)
        }
    }

    private fun muoviPortieri(dt: Float) {
        val u = portiere; val dist = hypot(porta - px, 34f - py).coerceAtLeast(1f)
        if (!tuAttacchi && fine == null && tiene(Comandi.Azione.PORTIERE)) {       // uscita comandata: fino al limite dell'area
            vai(u, porta - dir * min(15.5f, abs(porta - px)), py.coerceIn(17f, 51f), 6.4f, dt, true)
            if (d(u, px, py) < 1.3f && pz < 2.2f) { chiudi(3, "USCITA DEL PORTIERE!"); possesso = 11 }
            return
        }
        val fuori = if (dist > 25f) 5.5f else if (dist > 12f) 4.4f else 3.2f
        vai(u, porta - dir * fuori, (34f + (py - 34f) * fuori / dist).coerceIn(31.4f, 36.6f), 4.2f, dt, true)
        u.guarda = atan2(py - u.y, px - u.x)
    }

    /** I corpi non si attraversano: si spostano a spalla, piano. */
    private fun separa() { for (a in 0 until 22) for (b in a + 1 until 22) { val p = uomini[a]; val q = uomini[b]; val dx = q.x - p.x; val dy = q.y - p.y; val l = hypot(dx, dy)
        if (l < 0.75f && l > 0.01f) { val s = min(0.03f, (0.75f - l) * 0.5f); p.x -= dx / l * s; p.y -= dy / l * s; q.x += dx / l * s; q.y += dy / l * s } } }

    /** Palla libera: gravità, rimbalzi, erba che la frena. */
    private fun libera(dt: Float) {
        val v = hypot(pvx, pvy); if (pz <= 0.02f && v > 0f) { val n = max(0f, v - ATTRITO * dt); pvx *= n / v; pvy *= n / v }
        pvz -= 9.81f * dt; px += pvx * dt; py += pvy * dt; pz += pvz * dt
        if (pz < 0f) { pz = 0f; if (pvz < -1.4f) { pvz = -pvz * 0.52f; pvx *= 0.8f; pvy *= 0.8f } else pvz = 0f }
    }

    private fun palla(dt: Float) {
        if (possesso >= 0) {
            // palla al piede: un tocco ogni due passi, più lungo in scatto; mai incollata e mai a salti
            val u = uomini[possesso]; val v = u.v; tocco = (tocco + dt * (0.9f + v * 0.22f)) % 1f
            val l = 0.48f + (0.10f + v * (if (tiene(Comandi.Azione.CONTROLLATA) || tiene(Comandi.Azione.PROTEGGI)) 0.035f else 0.075f)) * sin(PI.toFloat() * tocco); val a = if (v > 0.8f) atan2(u.vy, u.vx) else u.guarda
            val tx = u.x + cos(a) * l; val ty = u.y + sin(a) * l; val m = hypot(tx - px, ty - py); val k = min(1f, (v + 7f) * dt / m.coerceAtLeast(0.001f))
            pvx = (tx - px) * k / dt; pvy = (ty - py) * k / dt; px += (tx - px) * k; py += (ty - py) * k; pz = max(0f, pz - 3f * dt); pvz = 0f
        } else {
            libera(dt)
            if (fine == null && daCalcio > 0.12f && pz < 1.3f) {
                val chi = (0 until 22).filter { !(it == ultimo && daCalcio < 0.5f) && it !in battuti && uomini[it].fermo <= 0f }.minByOrNull { d(uomini[it], px, py) }
                if (chi != null) { val k = d(uomini[chi], px, py); val arrivo = if (chi == destinato) 1.15f else if (chi >= 11) 0.62f else 0.95f
                    if (k < arrivo) {
                        // un pallone veloce non lo prende chiunque passi di lì
                        if (chi > 11 && caso.nextFloat() > (1.25f - hypot(pvx, pvy) * 0.055f + ((uomini[chi].chi?.en ?: 60) - 60) * 0.004f)) battuti += chi
                        else if (chi >= 11) { chiudi(3, if (tuAttacchi) "INTERCETTATA" else "PALLA RECUPERATA!"); possesso = chi }
                        else { possesso = chi; destinato = -1; tocco = 0f; if (tuAttacchi) scelto = chi; pausaAI = 0.4f; if (uomini[chi].v < 1.2f) gesto(uomini[chi], Animazioni.Gesto.CONTROLLO) }
                    } }
            }
        }
        if (fine == null && (px < -0.3f || px > 105.3f || py < -0.3f || py > 68.3f)) chiudi(if (tuAttacchi) 3 else 2, "PALLA FUORI")
    }

    /** Il tiro: palla in volo, portiere con la stessa scena della partita, poi il verdetto. */
    private fun scenaTiro(t0: ScenaTiro.Tiro, dt: Float) {
        val t = t0.copy(t = t0.t + dt); tiro = t
        for (i in 1..21) if (i != 11) { val u = uomini[i]; vai(u, u.x, u.y, 2f, dt, true) }
        val gk = portiere; val g = Portieri.posizione(t); gk.x = g.first * 105f; gk.y = g.second * 68f; gk.vx = 0f; gk.vy = 0f; gk.guarda = Portieri.direzione(t)
        val k = t.t / t.volo; val z0 = 0.11f
        if (k <= 1f) { px = (t.daX + (t.aX - t.daX) * k) * 105f; py = (t.daY + (t.aY - t.daY) * k) * 68f; pz = z0 + (altezzaFine - z0) * k + 4.9f * t.volo * t.volo * k * (1f - k) }
        else when (t.esito) {
            ScenaTiro.Esito.PARATA -> if (!Portieri.trattiene(t)) {   // respinta: schizza via di lato, rimbalza e rotola come ogni pallone
                if (t0.t <= t0.volo) { pvx = -dir * 2.5f; pvy = Portieri.lato(t) * 7f; pvz = 2.6f }
                libera(dt)
            } else { val q = Portieri.pallaInMano(t)
                val m = min(1f, 0.25f + (t.t - t.volo) * 5f); px += (q.first * 105f - px) * m; py += (q.second * 68f - py) * m; pz += (q.third - pz) * m }
            ScenaTiro.Esito.GOL -> { val s = t.t - t.volo; px = porta + dir * min(1.6f, 1.26f + s * 2f); pz = max(0.11f, altezzaFine - 4.9f * s * s) }
            ScenaTiro.Esito.FUORI -> { val s = t.t - t.volo; val v = 18f; px = t.aX * 105f + dir * v * s * 0.8f; pz = max(0.11f, altezzaFine + 1.5f * s - 4.9f * s * s) }
        }
        if (k >= 1f && fine == null) when (t.esito) { ScenaTiro.Esito.GOL -> chiudi(0, "GOOOL!"); ScenaTiro.Esito.PARATA -> chiudi(1, "PARATA!"); else -> chiudi(2, "FUORI!") }
        if (t.t > t.volo + 1.9f) chiusa = true
    }

    private companion object { const val ATTRITO = 4.2f }
}
