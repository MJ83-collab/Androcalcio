package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import it.androcalcio.engine.Animazioni
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val Contorno = Color(0xFF15171C)
private fun scuro(c: Color, k: Float = 0.72f) = Color(c.red * k, c.green * k, c.blue * k, c.alpha)

/**
 * Giocatore articolato con le proporzioni di PES (lavoro 14b): alto 1,83 m, visto di lato dalla telecamera,
 * con corsa, calcio, scivolata e tuffo da [Animazioni]. [ppm] = pixel per metro nel punto dei piedi.
 */
internal fun DrawScope.atleta(o: Omino3D, piedi: Offset, ppm: Float, s: Animazioni.Stato?) {
    val m = ppm
    // Ombra a terra
    drawOval(Color.Black.copy(alpha = 0.30f), Offset(piedi.x - 0.45f * m, piedi.y - 0.09f * m), Size(0.9f * m, 0.2f * m))
    val vel = (s?.vel ?: 0f)
    val corsa = min(1f, vel / 7f)
    val fase = s?.fase ?: 0f
    val verso = s?.verso ?: 1f
    val gesto = o.forza ?: s?.gesto ?: Animazioni.Gesto.NESSUNO
    val t = if (o.forza != null) o.forzaT else s?.t ?: 0f
    val busta = sin(PI.toFloat() * t.coerceIn(0f, 1f))          // 0 → 1 → 0 durante il gesto
    val pz = o.pose
    val portiere = o.ruolo == "P"

    // Angoli (radianti dalla verticale, positivo = in avanti) di gambe e braccia
    val amp = 0.12f + 0.6f * corsa
    var gambaA = sin(fase) * amp;  var piegaA = 0.15f + corsa * 1.3f * max(0f, -sin(fase + 1.1f))
    var gambaB = -gambaA;          var piegaB = 0.15f + corsa * 1.3f * max(0f, sin(fase + 1.1f))
    var braccioA = -gambaA * 0.9f; var braccioB = -gambaB * 0.9f
    var gomito = 0.35f + 1.0f * corsa
    var inclina = 0.10f * corsa                                    // busto in avanti quando corre
    var rot = 0f; var alza = abs(sin(fase)) * 0.05f * corsa
    when (gesto) {
        Animazioni.Gesto.CALCIO -> {
            // carica (gamba indietro e piegata), impatto, accompagnamento
            gambaA = when { t < 0.35f -> -0.7f * (t / 0.35f); t < 0.6f -> -0.7f + 2.2f * ((t - 0.35f) / 0.25f); else -> 1.5f - 1.2f * ((t - 0.6f) / 0.4f) }
            piegaA = when { t < 0.35f -> 1.5f * (t / 0.35f); t < 0.6f -> 1.5f * (1f - (t - 0.35f) / 0.25f); else -> 0.1f }
            gambaB = -0.15f; piegaB = 0.25f
            braccioA = 0.9f; braccioB = -0.9f; gomito = 0.3f; inclina = -0.12f * busta
        }
        Animazioni.Gesto.SCIVOLATA -> {
            rot = -70f * busta; alza = -0.05f * busta
            gambaA = 1.4f * busta; piegaA = 0.05f; gambaB = 0.4f * busta; piegaB = 1.4f * busta
            braccioA = -1.2f * busta; braccioB = 1.6f * busta; gomito = 0.4f
        }
        Animazioni.Gesto.TUFFO -> {
            rot = 80f * busta * (if (o.forza != null) o.forzaLato else s?.lato ?: 1f) * verso; alza = 0.45f * busta
            braccioA = 2.9f * busta; braccioB = 2.7f * busta; gomito = 0.1f
            gambaA = -0.2f * busta; gambaB = 0.3f * busta; piegaA = 0.2f; piegaB = 0.5f
        }
        else -> {}
    }
    // Portiere fermo: posizione d'attesa a gambe larghe e braccia aperte
    if (portiere && gesto == Animazioni.Gesto.NESSUNO && corsa < 0.2f) {
        gambaA = 0.22f; gambaB = -0.22f; piegaA = 0.4f; piegaB = 0.4f; braccioA = 0.7f; braccioB = -0.4f; gomito = 0.6f; inclina = 0.12f
    }

    val altezzaPose = pz.dy * 1.83f * m
    withTransform({
        translate(0f, -altezzaPose - alza * m)
        if (pz.rot != 0f) rotate(pz.rot, piedi)
        if (pz.sx != 1f || pz.sy != 1f) scale(pz.sx, pz.sy, piedi)
        if (rot != 0f) rotate(rot * verso, Offset(piedi.x, piedi.y - 0.5f * m))
        scale(verso, 1f, piedi)                                    // guarda dove corre
    }) {
        fun p(x: Float, y: Float) = Offset(piedi.x + x * m, piedi.y - y * m)
        val anca = p(inclina * 0.2f, 0.95f)
        val spalla = p(inclina * 0.55f + 0.02f, 1.45f)
        val testa = p(inclina * 0.65f + 0.04f, 1.68f)
        fun punta(da: Offset, ang: Float, l: Float) = Offset(da.x + sin(ang) * l * m, da.y + cos(ang) * l * m)
        val spessore = 0.035f * m

        fun segmento(a: Offset, b: Offset, w: Float, col: Color) {
            drawLine(Contorno, a, b, w * m + spessore * 2, StrokeCap.Round)
            drawLine(col, a, b, w * m, StrokeCap.Round)
        }
        fun gamba(ang: Float, piega: Float, lontana: Boolean) {
            val k = if (lontana) 0.78f else 1f
            val anc = Offset(anca.x + (if (lontana) -0.04f else 0.04f) * m, anca.y)
            val ginocchio = punta(anc, ang, 0.46f)
            val caviglia = punta(ginocchio, ang - piega, 0.45f)
            segmento(anc, ginocchio, 0.18f, scuro(o.pelle, k))                       // coscia
            segmento(ginocchio, caviglia, 0.13f, scuro(o.maglia, k))                 // calzettone
            val scarpa = punta(caviglia, ang - piega + 1.45f, 0.17f)                  // il piede punta in avanti
            segmento(caviglia, scarpa, 0.08f, scuro(o.scarpe, k))
        }
        fun braccio(ang: Float, lontano: Boolean) {
            val k = if (lontano) 0.78f else 1f
            val sp = Offset(spalla.x, spalla.y + 0.04f * m)
            val g = punta(sp, ang, 0.29f)
            val mano = punta(g, ang + gomito, 0.27f)
            segmento(sp, g, 0.125f, scuro(o.maglia, k))                               // manica
            segmento(g, mano, 0.09f, scuro(if (portiere) o.guanti else o.pelle, k))
            drawCircle(scuro(if (portiere) o.guanti else o.pelle, k), 0.055f * m, mano)
        }
        // Lato lontano, poi corpo, poi lato vicino
        braccio(braccioB, true)
        gamba(gambaB, piegaB, true)
        // Calzoncini e busto
        val pantaloncini = Path().apply {
            moveTo(anca.x - 0.18f * m, anca.y - 0.08f * m); lineTo(anca.x + 0.19f * m, anca.y - 0.08f * m)
            lineTo(anca.x + 0.22f * m, anca.y + 0.20f * m); lineTo(anca.x - 0.20f * m, anca.y + 0.20f * m); close()
        }
        drawPath(pantaloncini, o.calzoncini); drawPath(pantaloncini, Contorno, style = Stroke(width = spessore))
        val busto = Path().apply {
            moveTo(spalla.x - 0.20f * m, spalla.y - 0.02f * m); lineTo(spalla.x + 0.19f * m, spalla.y - 0.02f * m)
            lineTo(anca.x + 0.18f * m, anca.y - 0.06f * m); lineTo(anca.x - 0.18f * m, anca.y - 0.06f * m); close()
        }
        drawPath(busto, o.maglia); drawPath(busto, Contorno, style = Stroke(width = spessore))
        // Numero sulla schiena (lato del busto verso la telecamera): una fascia del colore del numero
        drawLine(o.numero, Offset(spalla.x - 0.16f * m, spalla.y + 0.12f * m), Offset(anca.x - 0.16f * m, anca.y - 0.12f * m), 0.04f * m)
        gamba(gambaA, piegaA, false)
        // Collo e testa con capelli
        segmento(Offset(spalla.x, spalla.y), Offset(testa.x, testa.y + 0.08f * m), 0.08f, scuro(o.pelle, 0.9f))
        drawCircle(o.pelle, 0.115f * m, testa)
        drawCircle(Contorno, 0.115f * m, testa, style = Stroke(width = spessore))
        drawArc(o.capelli, 160f, 230f, true, Offset(testa.x - 0.125f * m, testa.y - 0.13f * m), Size(0.25f * m, 0.24f * m))
        drawCircle(Color(0xFF111111), 0.018f * m, Offset(testa.x + 0.06f * m, testa.y))   // occhio verso la direzione di corsa
        braccio(braccioA, false)
    }
}
