package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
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
internal fun DrawScope.atleta(o: Omino3D, piedi: Offset, ppm: Float, s: Animazioni.Stato?, dirTuffo: Offset? = null) {
    val m = ppm
    // Ombra netta stile ISS: macchia scura un po' spostata in diagonale
    drawOval(Color(0xFF1C3A14).copy(alpha = 0.55f), Offset(piedi.x - 0.40f * m, piedi.y - 0.14f * m), Size(1.35f * m, 0.36f * m))
    val vel = (s?.vel ?: 0f)
    val corsa = min(1f, vel / 7f)
    val fase = s?.fase ?: 0f
    val verso = s?.verso ?: 1f
    val gesto = o.forza ?: s?.gesto ?: Animazioni.Gesto.NESSUNO
    val t = if (o.forza != null) o.forzaT else s?.t ?: 0f
    val busta = sin(PI.toFloat() * t.coerceIn(0f, 1f))          // 0 → 1 → 0 durante il gesto
    val pz = o.pose
    val portiere = o.ruolo == "P"
    // Corsa in profondità senza gesti: di schiena o di faccia, come gli sprite di ISS
    val frontale = s?.frontale ?: 0f
    if (frontale != 0f && pz == it.androcalcio.engine.Esultanza.Pose.FERMA && corsa > 0.15f &&
        (gesto == Animazioni.Gesto.NESSUNO)) { atletaFronte(o, piedi, m, fase, corsa, frontale > 0f); return }

    // Angoli (radianti dalla verticale, positivo = in avanti) di gambe e braccia
    val amp = 0.12f + 0.6f * corsa
    var gambaA = sin(fase) * amp;  var piegaA = 0.15f + corsa * 1.3f * max(0f, -sin(fase + 1.1f))
    var gambaB = -gambaA;          var piegaB = 0.15f + corsa * 1.3f * max(0f, sin(fase + 1.1f))
    var braccioA = -gambaA * 0.9f; var braccioB = -gambaB * 0.9f
    var gomito = 0.35f + 1.0f * corsa
    var inclina = 0.22f * corsa                                    // busto in avanti quando corre (come gli sprite di ISS)
    var rot = 0f; var alza = abs(sin(fase)) * 0.05f * corsa
    var angoloTuffo = 0f                                           // radianti: corpo steso lungo la linea di porta
    var schiaccia = 1f                                             // < 1 = in ginocchio
    when (gesto) {
        Animazioni.Gesto.CALCIO -> {
            // carica (gamba indietro e piegata), impatto, accompagnamento
            gambaA = when { t < 0.35f -> -0.7f * (t / 0.35f); t < 0.6f -> -0.7f + 2.2f * ((t - 0.35f) / 0.25f); else -> 1.5f - 1.2f * ((t - 0.6f) / 0.4f) }
            piegaA = when { t < 0.35f -> 1.5f * (t / 0.35f); t < 0.6f -> 1.5f * (1f - (t - 0.35f) / 0.25f); else -> 0.1f }
            gambaB = -0.15f; piegaB = 0.25f
            braccioA = 0.9f; braccioB = -0.9f; gomito = 0.3f; inclina = -0.12f * busta
        }
        Animazioni.Gesto.PASSAGGIO -> {
            // piatto: caricamento corto, gamba che accompagna bassa
            gambaA = when { t < 0.4f -> -0.4f * (t / 0.4f); t < 0.65f -> -0.4f + 1.3f * ((t - 0.4f) / 0.25f); else -> 0.9f - 0.8f * ((t - 0.65f) / 0.35f) }
            piegaA = when { t < 0.4f -> 0.9f * (t / 0.4f); else -> 0.2f }
            gambaB = -0.1f; piegaB = 0.2f
            braccioA = 0.5f; braccioB = -0.6f; gomito = 0.4f
        }
        Animazioni.Gesto.TESTA -> {
            // salto, busto che va indietro e poi colpisce in avanti
            alza = 0.45f * busta
            inclina = if (t < 0.5f) -0.25f * (t / 0.5f) else -0.25f + 0.75f * ((t - 0.5f) / 0.5f)
            gambaA = 0.25f; gambaB = -0.15f; piegaA = 0.9f * busta; piegaB = 1.2f * busta
            braccioA = 1.3f * busta; braccioB = -1.1f * busta; gomito = 0.5f
        }
        Animazioni.Gesto.SCIVOLATA -> {
            rot = -70f * busta; alza = -0.05f * busta
            gambaA = 1.4f * busta; piegaA = 0.05f; gambaB = 0.4f * busta; piegaB = 1.4f * busta
            braccioA = -1.2f * busta; braccioB = 1.6f * busta; gomito = 0.4f
        }
        Animazioni.Gesto.TUFFO -> if (o.forza != null && dirTuffo != null) {
            // Tuffo vero (scena del tiro): stacco, volo basso lungo la linea di porta, a terra, poi la reazione
            val tt = o.forzaT
            val t0 = kotlin.math.atan2(dirTuffo.x, -dirTuffo.y)
            val minimo = 0.96f   // almeno 55° di inclinazione: il portiere si stende, non resta in piedi
            val theta = if (abs(t0) < minimo) (if (t0 >= 0f) minimo else -minimo) else t0
            val stacco = it.androcalcio.engine.ScenaTiro.STACCO
            val atterra = it.androcalcio.engine.ScenaTiro.ATTERRA
            when {
                tt < stacco -> {   // piegato sulle gambe, pronto a spingere
                    gambaA = 0.25f; gambaB = -0.25f; piegaA = 1.0f; piegaB = 1.0f
                    braccioA = 1.0f; braccioB = 0.9f; gomito = 0.5f; inclina = 0.22f; alza = -0.12f
                }
                tt < atterra -> {
                    val f = (tt - stacco) / (atterra - stacco)
                    if (o.forzaAlto) { angoloTuffo = theta * 0.35f * sin(PI.toFloat() * f); alza = 0.85f * sin(PI.toFloat() * f) }
                    else { angoloTuffo = theta * min(1f, f * 1.8f); alza = 0.45f * sin(PI.toFloat() * f) }
                    braccioA = 2.95f; braccioB = 2.75f; gomito = 0.05f
                    gambaA = -0.1f; gambaB = 0.35f; piegaA = 0.2f; piegaB = 0.6f; inclina = 0f
                }
                tt < it.androcalcio.engine.ScenaTiro.REAZIONE -> if (o.forzaAlto) {
                    gambaA = 0.2f; gambaB = -0.2f; piegaA = 0.5f; piegaB = 0.5f; braccioA = 0.9f; braccioB = 0.7f; gomito = 0.6f
                } else {
                    angoloTuffo = theta; alza = 0f
                    gambaA = -0.1f; gambaB = 0.3f; piegaA = 0.2f; piegaB = 0.5f; inclina = 0f
                    if (o.forzaEsito == 1) { braccioA = 2.3f; braccioB = 2.1f; gomito = 1.9f }   // palla stretta al petto
                    else { braccioA = 2.9f; braccioB = 2.7f; gomito = 0.1f }
                }
                o.forzaEsito == 0 -> {   // gol: in ginocchio con le mani nei capelli
                    schiaccia = 0.74f; gambaA = 0.9f; gambaB = 0.7f; piegaA = 1.7f; piegaB = 1.7f
                    braccioA = 2.6f; braccioB = 2.5f; gomito = 2.0f; inclina = 0.28f
                }
                o.forzaEsito == 1 -> {   // parata: in piedi, pugno al cielo, saltella
                    braccioA = 3.1f; gomito = 0.05f; braccioB = -0.4f
                    gambaA = 0.1f; gambaB = -0.1f; piegaA = 0.3f; piegaB = 0.3f
                    alza = 0.12f * abs(sin(tt * 7f)); inclina = -0.08f
                }
                else -> { gambaA = 0.15f; gambaB = -0.15f; piegaA = 0.3f; piegaB = 0.3f; braccioA = 0.4f; braccioB = -0.4f; gomito = 1.4f }
            }
        } else {
            // tuffo senza scena (vecchio): breve e basso
            rot = 60f * busta * (if (o.forza != null) o.forzaLato else s?.lato ?: 1f) * verso; alza = 0.2f * busta
            braccioA = 2.9f * busta; braccioB = 2.7f * busta; gomito = 0.1f
            gambaA = -0.2f * busta; gambaB = 0.3f * busta; piegaA = 0.2f; piegaB = 0.5f
        }
        Animazioni.Gesto.PROTESTA -> {
            // Protesta in barriera (08/12): braccia larghe verso l'arbitro
            val scatto = abs(sin(t * 3f * PI.toFloat()))
            braccioA = 0.8f + 0.5f * scatto; braccioB = 0.8f + 0.5f * scatto; gomito = 0.5f; inclina = -0.1f * scatto
            gambaA = 0.05f; gambaB = -0.05f; piegaA = 0.15f; piegaB = 0.15f
        }
        Animazioni.Gesto.PRESA -> {
            // il portiere si piega e accoglie la palla al petto
            braccioA = 1.3f + 0.4f * busta; braccioB = 1.2f + 0.4f * busta; gomito = 1.5f * busta + 0.4f
            piegaA = 0.3f + 0.6f * busta; piegaB = 0.3f + 0.6f * busta; gambaA = 0.15f; gambaB = -0.15f; inclina = 0.3f * busta
        }
        else -> {}
    }
    val libero = gesto == Animazioni.Gesto.NESSUNO && pz == it.androcalcio.engine.Esultanza.Pose.FERMA
    // Portiere fermo: piegato, gambe larghe, braccia avanti (come in ISS)
    if (portiere && libero && corsa < 0.25f) {
        gambaA = 0.26f; gambaB = -0.26f; piegaA = 0.65f; piegaB = 0.65f; braccioA = 1.15f; braccioB = 0.95f; gomito = 0.55f; inclina = 0.22f; alza = -0.06f
    } else if (!portiere && libero && s?.marca == true) {
        // Addosso al portatore: busto in avanti, spalla contro spalla, un braccio che trattiene la maglia
        inclina = 0.30f; braccioA = 1.55f; gomito = 0.15f; braccioB = -0.5f; piegaA += 0.3f; piegaB += 0.3f
    } else if (!portiere && libero && s?.protegge == true) {
        // Protegge la palla col corpo: piegato sulla palla, braccio indietro che tiene lontano l'avversario
        inclina = 0.20f; braccioB = -1.35f; gomito = 0.3f
    } else if (!portiere && libero && o.attesa && corsa < 0.35f) {
        // Posizione d'attesa del difensore: gambe larghe, ginocchia piegate, pronto a scattare
        gambaA = 0.28f; gambaB = -0.28f; piegaA = 0.6f; piegaB = 0.6f; braccioA = 0.6f; braccioB = -0.35f; gomito = 0.7f
        inclina = 0.18f; alza = -0.05f
    }
    // Da fermo nessuno è una statua: respiro e braccia che si muovono appena
    if (libero && corsa < 0.1f) { val r = sin((s?.tempo ?: 0f) * 2.4f + (o.id % 7).toFloat()); alza += 0.012f * r; braccioA += 0.06f * r; braccioB -= 0.05f * r }

    val altezzaPose = pz.dy * 1.83f * m
    withTransform({
        translate(0f, -altezzaPose - alza * m)
        if (pz.rot != 0f) rotate(pz.rot, piedi)
        if (pz.sx != 1f || pz.sy != 1f) scale(pz.sx, pz.sy, piedi)
        if (angoloTuffo != 0f) rotate(angoloTuffo * 180f / PI.toFloat(), piedi)
        if (schiaccia != 1f) scale(1f, schiaccia, piedi)
        if (rot != 0f) rotate(rot * verso, Offset(piedi.x, piedi.y - 0.5f * m))
        scale(verso, 1f, piedi)                                    // guarda dove corre
    }) {
        fun p(x: Float, y: Float) = Offset(piedi.x + x * m, piedi.y - y * m)
        val anca = p(inclina * 0.2f, 0.95f)
        val spalla = p(inclina * 0.55f + 0.02f, 1.45f)
        val testa = p(inclina * 0.65f + 0.04f, 1.68f)
        fun punta(da: Offset, ang: Float, l: Float) = Offset(da.x + sin(ang) * l * m, da.y + cos(ang) * l * m)
        val spessore = 0.022f * m

        fun segmento(a: Offset, b: Offset, w: Float, col: Color) {
            drawLine(Contorno, a, b, w * m + spessore * 2, StrokeCap.Round)
            drawLine(col, a, b, w * m, StrokeCap.Round)
        }
        fun gamba(ang: Float, piega: Float, lontana: Boolean) {
            val k = if (lontana) 0.78f else 1f
            val anc = Offset(anca.x + (if (lontana) -0.04f else 0.04f) * m, anca.y)
            val ginocchio = punta(anc, ang, 0.46f)
            val caviglia = punta(ginocchio, ang - piega, 0.45f)
            segmento(anc, ginocchio, 0.21f, scuro(o.pelle, k))                       // coscia
            segmento(ginocchio, caviglia, 0.16f, scuro(o.maglia, k))                 // calzettone
            val scarpa = punta(caviglia, ang - piega + 1.45f, 0.17f)                  // il piede punta in avanti
            segmento(caviglia, scarpa, 0.10f, scuro(o.scarpe, k))
        }
        fun braccio(ang: Float, lontano: Boolean) {
            val k = if (lontano) 0.78f else 1f
            val sp = Offset(spalla.x, spalla.y + 0.04f * m)
            val g = punta(sp, ang, 0.29f)
            val mano = punta(g, ang + gomito, 0.27f)
            segmento(sp, g, 0.15f, scuro(o.maglia, k))                                // manica
            segmento(g, mano, 0.10f, scuro(if (portiere) o.guanti else o.pelle, k))
            drawCircle(scuro(if (portiere) o.guanti else o.pelle, k), 0.055f * m, mano)
        }
        // Lato lontano, poi corpo, poi lato vicino
        braccio(braccioB, true)
        gamba(gambaB, piegaB, true)
        // Calzoncini e busto
        val pantaloncini = Path().apply {
            moveTo(anca.x - 0.22f * m, anca.y - 0.08f * m); lineTo(anca.x + 0.23f * m, anca.y - 0.08f * m)
            lineTo(anca.x + 0.26f * m, anca.y + 0.24f * m); lineTo(anca.x - 0.24f * m, anca.y + 0.24f * m); close()
        }
        drawPath(pantaloncini, o.calzoncini); drawPath(pantaloncini, Contorno, style = Stroke(width = spessore))
        val busto = Path().apply {
            moveTo(spalla.x - 0.25f * m, spalla.y - 0.02f * m); lineTo(spalla.x + 0.24f * m, spalla.y - 0.02f * m)
            lineTo(anca.x + 0.22f * m, anca.y - 0.06f * m); lineTo(anca.x - 0.22f * m, anca.y - 0.06f * m); close()
        }
        drawPath(busto, o.maglia)
        // Volume come negli sprite di ISS: lato in ombra e riflesso di luce sulla spalla
        drawLine(scuro(o.maglia, 0.78f), Offset(spalla.x + 0.17f * m, spalla.y + 0.04f * m), Offset(anca.x + 0.15f * m, anca.y - 0.10f * m), 0.10f * m)
        drawLine(Color.White.copy(alpha = 0.22f), Offset(spalla.x - 0.12f * m, spalla.y + 0.06f * m), Offset(spalla.x + 0.06f * m, spalla.y + 0.06f * m), 0.06f * m, StrokeCap.Round)
        drawPath(busto, Contorno, style = Stroke(width = spessore))
        // Numero sulla schiena (lato del busto verso la telecamera): una fascia del colore del numero
        drawLine(o.numero, Offset(spalla.x - 0.16f * m, spalla.y + 0.12f * m), Offset(anca.x - 0.16f * m, anca.y - 0.12f * m), 0.04f * m)
        gamba(gambaA, piegaA, false)
        // Collo e testa con capelli
        segmento(Offset(spalla.x, spalla.y), Offset(testa.x, testa.y + 0.08f * m), 0.08f, scuro(o.pelle, 0.9f))
        drawCircle(o.pelle, 0.13f * m, testa)
        drawCircle(Contorno, 0.13f * m, testa, style = Stroke(width = spessore))
        drawArc(o.capelli, 160f, 230f, true, Offset(testa.x - 0.14f * m, testa.y - 0.145f * m), Size(0.28f * m, 0.26f * m))
        drawCircle(Color(0xFF111111), 0.018f * m, Offset(testa.x + 0.06f * m, testa.y))   // occhio verso la direzione di corsa
        braccio(braccioA, false)
    }
}

/** Giocatore visto di schiena (con il numero) o di faccia, mentre corre verso il fondo o verso lo schermo. */
private fun DrawScope.atletaFronte(o: Omino3D, piedi: Offset, m: Float, fase: Float, corsa: Float, schiena: Boolean) {
    fun p(x: Float, y: Float) = Offset(piedi.x + x * m, piedi.y - y * m)
    val sp = 0.022f * m
    fun seg(a: Offset, b: Offset, w: Float, col: Color) {
        drawLine(Contorno, a, b, w * m + sp * 2, StrokeCap.Round); drawLine(col, a, b, w * m, StrokeCap.Round)
    }
    val rimbalzo = abs(sin(fase)) * 0.05f * corsa
    val alto = rimbalzo
    // Gambe: una si alza (ginocchio su, piede su) mentre l'altra spinge
    for (lato in listOf(-1f, 1f)) {
        val su = max(0f, sin(fase) * lato) * corsa
        val anca = p(0.11f * lato, 0.95f + alto)
        val ginocchio = p(0.12f * lato, 0.52f + 0.22f * su + alto)
        val piede = p(0.12f * lato, 0.06f + 0.34f * su + alto)
        seg(anca, ginocchio, 0.21f, o.pelle)
        seg(ginocchio, piede, 0.16f, o.maglia)
        drawOval(o.scarpe, Offset(piede.x - 0.08f * m, piede.y - 0.04f * m), Size(0.16f * m, 0.1f * m))
    }
    // Braccia che oscillano in avanti e indietro (si accorciano viste di fronte)
    for (lato in listOf(-1f, 1f)) {
        val sw = sin(fase) * lato * corsa
        val spalla = p(0.24f * lato, 1.43f + alto)
        val gomito = p(0.29f * lato, 1.17f + alto + 0.08f * abs(sw))
        val mano = p(0.27f * lato, 0.93f + alto + 0.25f * max(0f, if (schiena) -sw else sw))
        seg(spalla, gomito, 0.15f, o.maglia)
        seg(gomito, mano, 0.10f, if (o.ruolo == "P") o.guanti else o.pelle)
    }
    // Calzoncini e maglia
    val pant = Path().apply {
        val a = p(-0.21f, 1.0f + alto); moveTo(a.x, a.y)
        p(0.21f, 1.0f + alto).let { lineTo(it.x, it.y) }; p(0.23f, 0.74f + alto).let { lineTo(it.x, it.y) }
        p(-0.23f, 0.74f + alto).let { lineTo(it.x, it.y) }; close()
    }
    drawPath(pant, o.calzoncini); drawPath(pant, Contorno, style = Stroke(width = sp))
    val busto = Path().apply {
        val a = p(-0.24f, 1.47f + alto); moveTo(a.x, a.y)
        p(0.24f, 1.47f + alto).let { lineTo(it.x, it.y) }; p(0.20f, 0.96f + alto).let { lineTo(it.x, it.y) }
        p(-0.20f, 0.96f + alto).let { lineTo(it.x, it.y) }; close()
    }
    drawPath(busto, o.maglia); drawPath(busto, Contorno, style = Stroke(width = sp))
    if (schiena && o.num > 0) {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER
            textSize = 0.26f * m; typeface = android.graphics.Typeface.DEFAULT_BOLD
            color = android.graphics.Color.argb((o.numero.alpha * 255).toInt(), (o.numero.red * 255).toInt(), (o.numero.green * 255).toInt(), (o.numero.blue * 255).toInt())
        }
        val c = p(0f, 1.12f + alto)
        drawContext.canvas.nativeCanvas.drawText(o.num.toString(), c.x, c.y, paint)
    }
    // Collo e testa
    val testa = p(0f, 1.66f + alto)
    seg(p(0f, 1.47f + alto), Offset(testa.x, testa.y + 0.08f * m), 0.09f, scuro(o.pelle, 0.9f))
    drawCircle(o.pelle, 0.12f * m, testa)
    if (schiena) drawCircle(o.capelli, 0.118f * m, Offset(testa.x, testa.y - 0.01f * m))
    else {
        drawArc(o.capelli, 180f, 180f, true, Offset(testa.x - 0.125f * m, testa.y - 0.135f * m), Size(0.25f * m, 0.2f * m))
        drawCircle(Color(0xFF111111), 0.017f * m, Offset(testa.x - 0.045f * m, testa.y + 0.01f * m))
        drawCircle(Color(0xFF111111), 0.017f * m, Offset(testa.x + 0.045f * m, testa.y + 0.01f * m))
    }
    drawCircle(Contorno, 0.12f * m, testa, style = Stroke(width = sp))
}
