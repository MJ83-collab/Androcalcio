package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Palla libera (23/12 notte, richiesta di Marco): peso, aria, giro, attrito dell'erba e rimbalzi, passo dopo passo.
 * Appena calciata striscia (attrito forte) finché il giro raggiunge la velocità, poi rotola e rallenta piano.
 * Al rimbalzo perde energia e scambia giro con velocità. Prato e tempo ([PallaFisica.Terreno]) e vento contano davvero.
 * Solo scena: chi segna e chi para lo decide sempre il motore. Misure in metri: x 0..105, y 0..68, z = centro della palla.
 */
class PallaVera(var x: Float = 52.5f, var y: Float = 34f, var z: Float = RAGGIO) {
    var vx = 0f; var vy = 0f; var vz = 0f
    /** Giro (radianti al secondo). */
    var wx = 0f; var wy = 0f; var wz = 0f
    /** Quante volte ha toccato terra dal calcio. */
    var rimbalzi = 0

    val aTerra: Boolean get() = z <= RAGGIO + 1e-3f && abs(vz) < FERMO_Z
    val velocita: Float get() = hypot(vx, vy)

    fun copia(da: PallaVera) { x = da.x; y = da.y; z = da.z; vx = da.vx; vy = da.vy; vz = da.vz; wx = da.wx; wy = da.wy; wz = da.wz; rimbalzi = da.rimbalzi }

    /** Avanza di [dt] secondi, a passi di al massimo 1/120 di secondo. [campo]: rete, cartelloni e linee fermano la palla. */
    fun avanza(dt: Float, te: PallaFisica.Terreno, vento: Vento.Stato = Vento.CALMO, campo: Boolean = false) {
        if (dt <= 0f) return
        val n = ceil(dt / PASSO - 1e-3f).toInt().coerceAtLeast(1)
        repeat(n) { passo(dt / n, te, vento, campo) }
    }

    private fun passo(h: Float, te: PallaFisica.Terreno, vento: Vento.Stato, campo: Boolean) {
        val xPrima = x
        if (aTerra) {
            z = RAGGIO; vz = 0f
            // velocità del punto che tocca l'erba: v + w x (0,0,-R)
            val sx = vx - wy * RAGGIO; val sy = vy + wx * RAGGIO; val s = hypot(sx, sy)
            if (s > 0.12f) {
                val a = min(STRISCIA * te.attrito, s / h / 3.5f); val fx = -sx / s * a; val fy = -sy / s * a
                vx += fx * h; vy += fy * h
                wy -= fx * INERZIA * h; wx += fy * INERZIA * h
            } else {
                val v = velocita; val k = if (v < 1e-4f) 0f else max(0f, 1f - ROTOLA * te.attrito * h / v)
                vx *= k; vy *= k; wx = -vy / RAGGIO; wy = vx / RAGGIO
            }
            wz *= 1f - 0.8f * h
        } else {
            val soffio = when { vento.calmo -> 0f; vento.forza >= 2 -> 8f; else -> 3f }
            val ax = vx - vento.lungo * soffio; val ay = vy - vento.largo * soffio
            val sp = sqrt(ax * ax + ay * ay + vz * vz)
            // sopra i 17 m/s l'aria frena meno (la palla "si stacca")
            val u = ((sp - 9f) / 8f).coerceIn(0f, 1f); val cd = 0.0145f + (0.0065f - 0.0145f) * u * u * (3f - 2f * u)
            val mx = wy * vz - wz * vy; val my = wz * vx - wx * vz; val mz = wx * vy - wy * vx
            vx += (-ax * sp * cd + mx * MAGNUS) * h; vy += (-ay * sp * cd + my * MAGNUS) * h; vz += (-G - vz * sp * cd + mz * MAGNUS) * h
            val k = 1f - 0.12f * h; wx *= k; wy *= k; wz *= k
        }
        x += vx * h; y += vy * h; z += vz * h
        if (z < RAGGIO) {
            z = RAGGIO
            if (vz < -FERMO_Z) {
                rimbalzi++
                val colpo = (1f + te.rimbalzo) * -vz
                val sx = vx - wy * RAGGIO; val sy = vy + wx * RAGGIO; val s = hypot(sx, sy)
                if (s > 1e-4f) {
                    // prato che "tiene" poco (bagnato): la palla schizza via; prato pesante: la morde
                    val presa = (0.55f * (0.80f / te.presa)).coerceIn(0.35f, 0.9f)
                    val a = min(presa * colpo, s / 3.5f); val fx = -sx / s * a; val fy = -sy / s * a
                    vx += fx; vy += fy; wy -= fx * INERZIA; wx += fy * INERZIA
                }
                vz = -vz * te.rimbalzo
                if (vz < FERMO_Z) vz = 0f
            } else vz = 0f
        }
        if (campo) ostacoli(xPrima, h)
    }

    /** Rete gonfiata dalla palla, pali laterali della rete, cartelloni a bordo campo. */
    private fun ostacoli(xPrima: Float, h: Float) {
        val lato = if (x > L / 2) 1f else -1f
        val oltre = if (lato > 0f) x - L else -x
        val dentro = abs(y - W / 2) < PORTA_MEZZA && z < PORTA_ALTA
        val eraDentro = (if (lato > 0f) xPrima - L else -xPrima) > 0f
        if (oltre > 0f && dentro) {
            val fondo = 0.92f + 0.95f * ((2.3f - z) / 2f).coerceIn(0f, 1f)
            val p = oltre + RAGGIO - fondo
            if (p > 0f) {
                vx += lato * (-p * 380f - lato * vx * 11f) * h; vy -= vy * 8f * h; vz -= vz * 4f * h
                if (lato * vx < -0.7f) vx = -0.7f * lato      // la rete assorbe quasi tutto
                if (p > 0.45f) { x = if (lato > 0f) L + fondo + 0.45f - RAGGIO else -(fondo + 0.45f - RAGGIO); vx = 0f }
            }
            val m = PORTA_MEZZA - RAGGIO
            if (abs(y - W / 2) > m) { y = W / 2 + m * (if (y > W / 2) 1f else -1f); vy *= -0.2f }
            if (z > PORTA_ALTA - RAGGIO && eraDentro) { z = PORTA_ALTA - RAGGIO; vz = min(vz, 0f) * 0.2f }
        } else if (oltre > BORDO) { x = if (lato > 0f) L + BORDO else -BORDO; vx *= -0.12f; vy *= 0.5f }
        if (y < -BORDO) { y = -BORDO; vy *= -0.12f; vx *= 0.5f } else if (y > W + BORDO) { y = W + BORDO; vy *= -0.12f; vx *= 0.5f }
    }

    /** Calcio: parte da dov'è e fra [tau] secondi passa da ([tx], [ty], [tz]). [curva]: spinta di lato del giro (m/s²). false = fuori portata. */
    fun calcia(tx: Float, ty: Float, tz: Float, tau: Float, te: PallaFisica.Terreno, vento: Vento.Stato = Vento.CALMO, curva: Float = 0f): Boolean {
        val dx = tx - x; val dy = ty - y; val d = hypot(dx, dy).coerceAtLeast(0.01f); val v = d / tau
        val gz = if (curva == 0f) 0f else (curva / (MAGNUS * v.coerceAtLeast(4f))).coerceIn(-160f, 160f)
        var ax = dx / tau; var ay = dy / tau; var az = (tz - z) / tau + 0.5f * G * tau
        val prova = PallaVera(); var err = 0f
        for (i in 0 until 16) {
            prova.copia(this); prova.vx = ax; prova.vy = ay; prova.vz = az; prova.rimbalzi = 0
            prova.sottogiro(gz)
            prova.volo(tau, te, vento)
            val ex = tx - prova.x; val ey = ty - prova.y; val ez = tz - prova.z
            err = sqrt(ex * ex + ey * ey + ez * ez); if (err < 0.03f) break
            ax += ex / tau * 0.9f; ay += ey / tau * 0.9f; az += ez / tau * 0.9f
        }
        vx = ax; vy = ay; vz = az; sottogiro(gz); rimbalzi = 0
        if (vz > 0f && z <= RAGGIO) z = RAGGIO + 0.002f
        return err < 0.6f
    }

    /** È calciata da sotto: gira un po' all'indietro (al massimo 14 rad/s, circa 2 m/s² di sostegno). */
    private fun sottogiro(gz: Float) { val v = velocita.coerceAtLeast(0.01f); val g = min(0.08f * v / RAGGIO, 14f); wx = vy / v * g; wy = -vx / v * g; wz = gz }

    /** Solo volo, senza terra: serve a trovare la spinta giusta. */
    private fun volo(tau: Float, te: PallaFisica.Terreno, vento: Vento.Stato) {
        z += 100f; avanza(tau, te, vento); z -= 100f
    }

    /** Rasoterra: cerca la spinta giusta provando la palla vera, attrito compreso. */
    fun rasoterra(tx: Float, ty: Float, tau: Float, te: PallaFisica.Terreno) {
        val dx = tx - x; val dy = ty - y; z = RAGGIO; vz = 0f; wz = 0f; rimbalzi = 0
        var ax = dx / tau * 1.15f; var ay = dy / tau * 1.15f
        val prova = PallaVera()
        for (i in 0 until 10) {
            prova.x = x; prova.y = y; prova.z = RAGGIO; prova.vx = ax; prova.vy = ay; prova.vz = 0f
            prova.wx = -ay / RAGGIO * 0.55f; prova.wy = ax / RAGGIO * 0.55f; prova.wz = 0f
            prova.avanza(tau, te)
            val ex = tx - prova.x; val ey = ty - prova.y
            if (hypot(ex, ey) < 0.02f) break
            ax += ex / tau; ay += ey / tau
        }
        vx = ax; vy = ay; wx = -ay / RAGGIO * 0.55f; wy = ax / RAGGIO * 0.55f
    }

    companion object {
        const val RAGGIO = 0.11f
        const val G = 9.81f
        const val L = Falso3D.LUNGHEZZA
        const val W = Falso3D.LARGHEZZA
        /** Attrito (m/s²): appena calciata striscia, poi rotola. */
        const val STRISCIA = 4.8f
        const val ROTOLA = 1.9f
        private const val PASSO = 1f / 120f
        private const val FERMO_Z = 0.30f
        private const val MAGNUS = 0.0055f
        private const val INERZIA = 1.5f / RAGGIO           // sfera cava: 1/(2/3 R)
        private const val PORTA_MEZZA = 3.66f
        private const val PORTA_ALTA = 2.44f
        /** Metri oltre la linea dove stanno i cartelloni. */
        private const val BORDO = 4f
    }
}

/** Scelte di chi calcia e di chi corre sulla palla (solo scena). */
object Lancio {
    /** Secondi di un passaggio rasoterra lungo [m] metri. [v]: velocità chiesta (1 = normale). I corti vanno più piano dei lunghi. */
    fun tempoRasoterra(m: Float, v: Float = 1f): Float = (m / ((11f + 0.45f * m).coerceIn(12f, 23f) * v.coerceIn(0.5f, 1.6f))).coerceAtLeast(0.22f)

    /** Secondi di volo per arrivare a [picco] (1 = 6 metri). Il tetto resta 6 metri: più su uscirebbe dall'inquadratura. */
    fun tempoAlto(picco: Float): Float = sqrt(8f * 6f * picco.coerceIn(0.05f, 0.97f) / PallaVera.G)

    /** Dove mirare: il punto voluto se il compagno ci arriva in tempo, altrimenti un punto della sua corsa verso di lì. */
    fun mira(rx: Float, ry: Float, vx: Float, vy: Float, tempo: Float, corsa: Float = CORSA): Pair<Float, Float> {
        val d = hypot(vx - rx, vy - ry); val k = if (d < 0.01f) 0f else min(1f, max(0f, tempo - 0.25f) * corsa / d)
        return rx + (vx - rx) * k to ry + (vy - ry) * k
    }

    /**
     * Errore del passaggio in metri (avanti, di lato): piedi buoni sbagliano poco, i lanci lunghi sbagliano di più.
     * [a], [b] numeri a caso 0..1; [qualita] 1..99.
     */
    fun errore(m: Float, qualita: Int, alto: Boolean, a: Float, b: Float): Pair<Float, Float> {
        val q = 1f - qualita.coerceIn(1, 99) / 99f
        val ampio = m * (0.02f + 0.11f * q) * (if (alto) 1.35f else 1f)
        return (a * 2f - 1f) * ampio.coerceAtMost(4f) to (b * 2f - 1f) * ampio.coerceAtMost(4f) * 0.7f
    }

    /**
     * Dove andare incontro alla palla: il primo punto della sua strada raggiungibile in tempo con la palla ad altezza giusta.
     * null = non la prende nei prossimi [entro] secondi (allora si corre dove si fermerà).
     */
    fun incontro(p: PallaVera, px: Float, py: Float, te: PallaFisica.Terreno, vento: Vento.Stato, corsa: Float = CORSA, entro: Float = 3f, altezza: Float = 1.6f): Pair<Float, Float> {
        val b = PallaVera().also { it.copia(p) }
        var t = 0f
        while (t < entro) {
            if (b.z < altezza && hypot(b.x - px, b.y - py) <= corsa * t + CONTROLLO * 0.6f) return b.x to b.y
            b.avanza(0.05f, te, vento, campo = true); t += 0.05f
        }
        return b.x to b.y
    }

    /** Palla a portata di piede (o di petto) per chi sta in ([px], [py]). */
    fun prende(p: PallaVera, px: Float, py: Float, altezza: Float = 1.6f) = p.z < altezza && hypot(p.x - px, p.y - py) < CONTROLLO

    /** Altezza (metri) a cui arriva il tiro. [r] 0..1 fisso per il tiro. Sulla parata è dove arrivano le mani. */
    fun altezzaTiro(esito: ScenaTiro.Esito, alto: Boolean, r: Float, mossa: Portieri.Mossa?): Float = when (esito) {
        ScenaTiro.Esito.GOL -> if (alto) 1.1f + 1.0f * r else 0.2f + 1.1f * r * r
        ScenaTiro.Esito.FUORI -> if (alto) 1.6f + 2.4f * r else 0.3f + 1.4f * r
        ScenaTiro.Esito.PARATA -> when (mossa) {
            Portieri.Mossa.TUFFO_ALTO -> 1.7f; Portieri.Mossa.PUGNI -> 1.9f; Portieri.Mossa.PRESA -> 0.9f
            Portieri.Mossa.RIFLESSO -> 0.7f; Portieri.Mossa.UNA_MANO -> if (alto) 1.5f else 0.5f; else -> 0.35f
        }
    }

    /** Secondi del tiro: [m] metri a [v] m/s, ma un tiro alto o a scavalcare ha bisogno del tempo per salire e scendere. */
    fun tempoTiro(m: Float, v: Float, picco: Float, scavalca: Boolean): Float =
        max(m / v.coerceAtLeast(4f), if (picco <= 0f) 0f else tempoAlto(picco * (if (scavalca) 1f else 0.4f))).coerceAtLeast(0.12f)

    /** Spinta laterale (m/s²) di un colpo a giro lungo [m] metri e [tau] secondi. */
    fun giro(c: Effetto.Colpo, m: Float, tau: Float): Float {
        if (c.tipo != Effetto.Tipo.GIRO) return 0f
        val freccia = min(Effetto.APERTURA_GIRO * 0.65f * c.forza * m, 3.6f)
        return -c.verso * min(8f * freccia / (tau * tau), 14f)
    }

    /** Palla respinta dal portiere: via di lato e verso il fondo, più forte se il tiro era forte. */
    fun respinta(p: PallaVera, casa: Boolean, lato: Float) {
        val v = hypot(p.vx, p.vy).coerceIn(8f, 34f)
        p.vx = (if (casa) 1f else -1f) * v * 0.12f; p.vy = lato * v * 0.38f; p.vz = 1.5f + v * 0.07f
        p.wx = 0f; p.wy = 0f; p.wz = lato * 12f; p.rimbalzi = 0
    }

    /** Quanto resta di uno stacco dopo [t] secondi: la palla passa dolce dal volo ai piedi o alle mani. */
    fun sfuma(t: Float, tempo: Float = 0.10f): Float = exp(-t / tempo)

    /** Metri entro cui un giocatore controlla la palla. */
    const val CONTROLLO = 1.0f
    /** Corsa di chi va sulla palla (m/s). */
    const val CORSA = 6.5f
}
