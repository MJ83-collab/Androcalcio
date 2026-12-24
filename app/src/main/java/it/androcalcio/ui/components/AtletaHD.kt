package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipPath
import it.androcalcio.engine.Maglie.Stile as StileMaglia
import it.androcalcio.engine.Maglie.Colletto as CollettoMaglia
import androidx.compose.ui.graphics.nativeCanvas
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Prospettiva
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Giocatore HD (07/12, richiesta di Marco): scheletro in 3D vero, proiettato dalla telecamera.
 * Il corpo gira in modo continuo (niente viste a scatti), i piedi restano a terra (il rimbalzo della corsa
 * nasce dalle gambe), braccia e gambe sono cilindri sfumati con luce dall'alto a sinistra.
 * [wx], [wy] = posizione nel campo in metri (centro campo = 0).
 */
internal fun DrawScope.atletaHD(o: Omino3D, wx: Float, wy: Float, cam: Prospettiva, s: Animazioni.Stato?, sera: Boolean = false) {
    if (giocatoreNuovo(o, wx, wy, cam, s, sera)) return   // corsa ed esultanza: figure nuove (23/12)
    val hd = it.androcalcio.ui.Grafica.livello >= 1
    val corsa = min(1f, (s?.vel ?: 0f) / 7f)
    val fase = s?.fase ?: 0f
    val gesto = o.forza ?: s?.gesto ?: Animazioni.Gesto.NESSUNO
    val t0 = (if (o.forza != null) o.forzaT else s?.t ?: 0f).coerceIn(0f, 1f)
    // Tempi del calcio (07/12): il piede tocca la palla a 0,6 del gesto. Se il calcio è rilevato dopo che la palla
    // è partita, si vede solo dall'impatto in poi; nella scena del tiro l'impatto è a 0,43 e si riallinea.
    val calcia = gesto == Animazioni.Gesto.CALCIO || gesto == Animazioni.Gesto.PASSAGGIO
    val t = if (calcia) it.androcalcio.engine.FigureHD.puntoCalcio(t0, o.forza != null) else t0
    val busta = sin(PI.toFloat() * t)
    val portiere = o.ruolo == "P"
    val ang = s?.ang ?: 0f
    val fx = cos(ang); val fy = sin(ang)          // avanti
    val lx = -fy; val ly = fx                     // sinistra

    // ---- Posa: angoli in radianti dalla verticale (positivo = in avanti) ----
    // Corsa come ISS (lavoro C): ginocchia più alte e braccia più ampie quando si scatta
    // 22/12: curve vere del passo (engine/Andatura): appoggio, spinta di punta, tallone verso il sedere, ginocchio alto
    val velP = s?.vel ?: 0f
    val cicloS = fase / (2f * PI.toFloat()); val cicloD = cicloS + 0.5f
    val passo = FloatArray(6)
    it.androcalcio.engine.Andatura.gamba(cicloS, velP, passo)
    var cosciaS = passo[0]; var ginS = passo[1]; val cavS = passo[2]
    it.androcalcio.engine.Andatura.gamba(cicloD, velP, passo)
    var cosciaD = passo[0]; var ginD = passo[1]; val cavD = passo[2]
    // Braccia opposte alle gambe: indietro il gomito si apre, avanti si chiude; fianchi e spalle ruotano in senso contrario
    val oscS = cos(2f * PI.toFloat() * (cicloS - 0.86f)); val oscB = (0.22f + 0.62f * corsa) * min(1f, velP / 0.6f)
    var braccioS = -oscS * oscB; var braccioD = oscS * oscB
    var gomitoS = 0.25f + 1.2f * corsa - 0.35f * oscS * corsa; var gomitoD = 0.25f + 1.2f * corsa + 0.35f * oscS * corsa
    var apriBr = 0.05f                            // braccia staccate dal corpo (metri)
    var apriG = 0f                                // gambe larghe (metri)
    var piega = 0.06f + 0.24f * corsa             // busto in avanti
    var salto = if (gesto == Animazioni.Gesto.NESSUNO) it.androcalcio.engine.Andatura.volo(cicloS, velP) else 0f
    var bassa = 0f                                // abbassa le anche (scivolata)
    var rollio = 0f                               // corpo che si inclina di lato (tuffo del portiere), + = verso sinistra
    when (gesto) {
        Animazioni.Gesto.TUFFO -> {
            // Tuffo del portiere: stacco, volo lungo la linea di porta, a terra, poi la reazione (tempi di ScenaTiro)
            val tt = if (o.forza != null) o.forzaT else (s?.t ?: 0f) * gesto.durata
            val lato = if (o.forza != null) o.forzaLato else s?.lato ?: 1f
            val verso = if (lato * ly >= 0f) 1f else -1f                 // +v = sinistra del portiere
            val stacco = it.androcalcio.engine.ScenaTiro.STACCO; val atterra = it.androcalcio.engine.ScenaTiro.ATTERRA
            when {
                tt < stacco -> { cosciaS = 0.25f; cosciaD = 0.25f; ginS = 1.0f; ginD = 1.0f; apriG = 0.14f; piega = 0.25f; braccioS = 1.0f; braccioD = 1.0f; apriBr = 0.15f }
                tt < atterra -> {
                    val f = (tt - stacco) / (atterra - stacco)
                    if (o.forzaAlto) { rollio = 0.5f * sin(PI.toFloat() * f) * verso; salto = 0.9f * sin(PI.toFloat() * f) }
                    else { rollio = 1.4f * min(1f, f * 1.8f) * verso; salto = 0.5f * sin(PI.toFloat() * f) }
                    braccioS = 2.95f; braccioD = 2.95f; gomitoS = 0.05f; gomitoD = 0.05f; apriBr = 0.12f
                    cosciaS = 0.1f; cosciaD = -0.15f; ginS = 0.25f; ginD = 0.5f; piega = 0f
                }
                tt < 1.35f -> if (o.forzaAlto && o.forzaStile != 0) {
                    cosciaS = 0.2f; cosciaD = 0.2f; ginS = 0.5f; ginD = 0.5f; braccioS = 0.9f; braccioD = 0.8f
                } else {
                    rollio = 1.45f * verso; piega = 0f
                    if (o.forzaEsito == 1) { braccioS = 1.3f; braccioD = 1.3f; gomitoS = 1.7f; gomitoD = 1.7f }   // palla al petto
                    else { braccioS = 2.9f; braccioD = 2.8f; gomitoS = 0.1f; gomitoD = 0.1f }
                    cosciaS = 0.1f; cosciaD = -0.1f; ginS = 0.3f; ginD = 0.6f
                }
                tt < 2.15f -> {   // si rialza davvero: gomito a terra, un ginocchio, in piedi (prima scattava su in un fotogramma)
                    val u = ((tt - 1.35f) / 0.8f).coerceIn(0f, 1f); val q = u * u * (3f - 2f * u); val inGin = sin(PI.toFloat() * u)
                    if (o.forzaEsito == 0) {   // gol subito: si tira su a sedere e resta lì, mani in testa
                        rollio = 1.45f * verso * (1f - q); bassa = 0.45f * q; piega = 0.45f * q; cosciaS = 0.1f + 1.2f * q; cosciaD = -0.1f + 1.3f * q
                        ginS = 0.3f + 1.9f * q; ginD = 0.6f + 1.5f * q; braccioS = 2.9f - 0.3f * q; braccioD = 2.8f - 0.2f * q; gomitoS = 0.1f + 2f * q; gomitoD = gomitoS; apriBr = 0.12f + 0.06f * q
                    } else {
                    rollio = 1.45f * verso * (1f - q); piega = 0.55f * inGin; bassa = 0.42f * inGin
                    cosciaS = 0.1f + 1.2f * inGin; ginS = 0.3f + 1.4f * inGin; cosciaD = -0.1f + 0.2f * inGin; ginD = 0.6f + 1.1f * inGin
                    braccioS = 1.3f - 0.8f * q; braccioD = 1.3f - 0.8f * q; gomitoS = 1.7f - 1.2f * q; gomitoD = 1.7f - 1.2f * q; apriBr = 0.1f + 0.1f * inGin
                    }
                }
                o.forzaEsito == 0 -> {   // gol: seduto, mani in testa
                    bassa = 0.45f; piega = 0.45f; cosciaS = 1.3f; cosciaD = 1.2f; ginS = 2.2f; ginD = 2.1f
                    braccioS = 2.6f; braccioD = 2.6f; gomitoS = 2.1f; gomitoD = 2.1f; apriBr = 0.18f
                }
                o.forzaEsito == 1 -> { braccioS = 3.1f; gomitoS = 0.05f; braccioD = -0.3f; salto = 0.12f * abs(sin(tt * 7f)); piega = -0.08f }
                else -> { braccioS = 0.4f; braccioD = 0.4f; gomitoS = 1.4f; gomitoD = 1.4f }
            }
            // Parate diverse (22/12): a una mano, di pugno, di piede
            if (tt in stacco..atterra) {
                val f = ((tt - stacco) / (atterra - stacco)).coerceIn(0f, 1f); val arco = sin(PI.toFloat() * f)
                when (o.forzaStile) {
                    1 -> { if (verso > 0f) { braccioD = 0.7f; gomitoD = 1.2f } else { braccioS = 0.7f; gomitoS = 1.2f }; salto += 0.18f * arco; cosciaS = 0.55f; ginS = 1.2f }
                    2 -> { rollio *= 0.35f; salto = max(salto, 0.55f * arco); braccioS = 2.3f; braccioD = 2.3f; gomitoS = 0.15f; gomitoD = 0.15f; apriBr = -0.06f; cosciaS = 0.7f; ginS = 1.3f; ginD = 0.7f }
                    4 -> { rollio = 0f; salto = 0f; bassa = 0.1f * arco; piega = 0.3f; braccioS = 1.25f; braccioD = 1.25f; gomitoS = 0.4f + 1.1f * f; gomitoD = gomitoS; apriBr = 0.03f; cosciaS = 0.25f; cosciaD = 0.25f; ginS = 0.7f; ginD = 0.7f }
                    3 -> { rollio = 0.35f * verso; salto = 0f; bassa = 0.38f * arco; apriG = 0.42f * arco; piega = 0.3f; braccioS = 1.2f; braccioD = 1.2f; apriBr = 0.34f; ginS = 0.4f; ginD = 0.4f }
                }
            }
        }
        Animazioni.Gesto.CALCIO -> {
            cosciaD = when { t < 0.35f -> -0.8f * (t / 0.35f); t < 0.6f -> -0.8f + 2.3f * ((t - 0.35f) / 0.25f); else -> 1.5f - 1.2f * ((t - 0.6f) / 0.4f) }
            ginD = when { t < 0.35f -> 1.6f * (t / 0.35f); t < 0.6f -> 1.6f * (1f - (t - 0.35f) / 0.25f); else -> 0.15f }
            cosciaS = -0.12f; ginS = 0.3f
            braccioS = 0.8f; braccioD = -0.7f; gomitoS = 0.4f; gomitoD = 0.4f; apriBr = 0.22f * busta + 0.05f; piega = 0.08f - 0.2f * busta
        }
        Animazioni.Gesto.PASSAGGIO -> {
            cosciaD = when { t < 0.4f -> -0.45f * (t / 0.4f); t < 0.65f -> -0.45f + 1.35f * ((t - 0.4f) / 0.25f); else -> 0.9f - 0.8f * ((t - 0.65f) / 0.35f) }
            ginD = if (t < 0.4f) 1.0f * (t / 0.4f) else 0.25f
            cosciaS = -0.08f; ginS = 0.25f; braccioS = 0.5f; braccioD = -0.4f; apriBr = 0.15f; piega = 0.1f
        }
        Animazioni.Gesto.TESTA -> {
            salto = 0.5f * busta
            piega = if (t < 0.5f) -0.3f * (t / 0.5f) else -0.3f + 0.8f * ((t - 0.5f) / 0.5f)
            cosciaS = 0.3f; cosciaD = -0.1f; ginS = 1.0f * busta; ginD = 1.3f * busta
            braccioS = 1.2f * busta; braccioD = 1.0f * busta; gomitoS = 0.6f; gomitoD = 0.6f; apriBr = 0.2f
        }
        Animazioni.Gesto.SCIVOLATA -> {
            // giù in un attimo, resta a terra mentre striscia, poi si rialza (prima andava su e giù come un'altalena)
            val busta = if (t < 0.24f) sin(t / 0.24f * PI.toFloat() / 2f) else if (t < 0.58f) 1f else cos(((t - 0.58f) / 0.42f).coerceIn(0f, 1f) * PI.toFloat() / 2f)
            bassa = 0.55f * busta; piega = -0.9f * busta
            cosciaD = 1.45f * busta; ginD = 0.05f; cosciaS = 1.32f * busta; ginS = 2.45f * busta      // la gamba sotto è piegata davvero: il bacino arriva a terra
            braccioS = -0.6f * busta; braccioD = 0.4f; apriBr = 0.3f * busta + 0.05f
            if (o.forzaStile == 1) { rollio = 0.45f * busta; cosciaS = 1.2f * busta; ginS = 2.4f * busta; braccioD = 1.3f * busta }   // scivolata sul fianco
        }
        Animazioni.Gesto.CONTROLLO -> {
            val lato = if (o.forza != null) o.forzaLato else s?.lato ?: 1f
            if (lato < 0f) {   // stop di petto: busto indietro, braccia larghe
                piega = -0.3f * busta; braccioS = 0.7f * busta + 0.2f; braccioD = 0.7f * busta + 0.2f; apriBr = 0.12f + 0.25f * busta
                cosciaS = 0.15f; cosciaD = 0.15f; ginS = 0.35f; ginD = 0.35f
            } else {           // stop col piede: gamba avanti che ammortizza, braccia aperte per l'equilibrio
                cosciaD = 0.55f * busta; ginD = 0.2f + 0.6f * busta; cosciaS = -0.05f; ginS = 0.3f
                braccioS = 0.5f * busta; braccioD = -0.3f * busta; apriBr = 0.08f + 0.18f * busta; piega = 0.12f
            }
        }
        Animazioni.Gesto.CONTRASTO -> {
            // Contrasto col piede da davanti (lavoro B): si abbassa e allunga la gamba sulla palla, braccia larghe per l'equilibrio
            bassa = 0.18f * busta; piega = 0.12f + 0.25f * busta
            cosciaD = 1.15f * busta; ginD = 0.1f + 0.3f * (1f - busta); cosciaS = -0.15f * busta; ginS = 0.35f + 0.5f * busta
            braccioS = 0.9f * busta; braccioD = -0.6f * busta; gomitoS = 0.3f; gomitoD = 0.3f; apriBr = 0.08f + 0.25f * busta
        }
        Animazioni.Gesto.SPALLATA -> {
            // Spallata: corrono affiancati, il corpo si inclina sull'avversario e la spalla spinge
            val lato = if (o.forza != null) o.forzaLato else s?.lato ?: 1f
            rollio = 0.32f * busta * lato; piega = 0.18f + 0.1f * busta
            braccioS = 0.25f + 0.4f * busta; braccioD = 0.25f; gomitoS = 0.9f; gomitoD = 0.9f; apriBr = 0.1f + 0.28f * busta
            apriG = 0.06f * busta
        }
        Animazioni.Gesto.INCIAMPO -> {
            // L'attaccante colpito inciampa: busto avanti, braccia avanti per attutire, a terra, poi si rialza
            val giu = when { t < 0.45f -> t / 0.45f; t < 0.75f -> 1f; else -> 1f - (t - 0.75f) / 0.25f }
            bassa = 0.5f * giu; piega = 0.2f + 1.0f * giu
            braccioS = 1.0f + 1.0f * giu; braccioD = 1.0f + 1.0f * giu; gomitoS = 0.3f; gomitoD = 0.3f; apriBr = 0.18f
            cosciaS = -0.3f * giu; cosciaD = -0.6f * giu; ginS = 0.6f * giu; ginD = 0.9f * giu
            when (o.forzaStile) {   // cadute diverse (22/12)
                1 -> { piega = 0.2f + 1.0f * giu; rollio = 1.5f * giu; braccioS = 1.6f; braccioD = 0.9f; ginS = 1.4f * giu; ginD = 1.1f * giu; cosciaS = 0.7f * giu }   // rotola su un fianco
                2 -> { bassa = 0.12f * busta; piega = 0.55f * busta; cosciaS = 0.9f * sin(t * 9f) * (1f - t); cosciaD = -cosciaS; ginS = 0.5f; ginD = 0.5f   // si salva mulinando le braccia
                    braccioS = 1.6f + 1.2f * sin(t * 14f); braccioD = 1.6f + 1.2f * cos(t * 14f); apriBr = 0.3f }
                3 -> { bassa = 0.62f * giu; piega = -0.55f * giu; cosciaS = 1.35f * giu; cosciaD = 1.2f * giu; ginS = 0.8f * giu; ginD = 1.1f * giu; braccioS = -0.8f * giu; braccioD = -0.7f * giu; apriBr = 0.22f }   // seduto all'indietro
            }
        }
        // ---- Tipi di gol (07/12): impatto con la palla a metà gesto (0,45-0,55) ----
        Animazioni.Gesto.ROVESCIATA -> {
            // Spalle alla porta: si stacca, il corpo va steso all'indietro, la gamba che calcia passa sopra la testa, poi cade sulla schiena
            val su = if (t < 0.75f) sin(PI.toFloat() * min(1f, t / 0.75f)) else 0f
            salto = 1.0f * su; piega = -1.55f * min(1f, t / 0.4f)
            cosciaD = if (t < 0.5f) 0.6f + 2.2f * (t / 0.5f) else 2.8f - 1.4f * ((t - 0.5f) / 0.5f); ginD = 0.15f
            cosciaS = if (t < 0.45f) 1.4f * (t / 0.45f) else 1.4f - 0.6f * ((t - 0.45f) / 0.55f); ginS = 0.6f
            braccioS = -1.3f; braccioD = -1.5f; gomitoS = 0.2f; gomitoD = 0.2f; apriBr = 0.32f
            if (t >= 0.75f) { bassa = 0.55f; salto = 0f }
        }
        Animazioni.Gesto.SFORBICIATA -> {
            // Di lato: il corpo si inclina quasi orizzontale e le gambe si incrociano in aria
            val lato = if (o.forza != null) o.forzaLato else s?.lato ?: 1f
            val su = if (t < 0.8f) sin(PI.toFloat() * min(1f, t / 0.8f)) else 0f
            salto = 0.75f * su; rollio = 1.25f * min(1f, t / 0.35f) * lato; piega = -0.2f
            cosciaD = if (t < 0.5f) -0.3f + 2.3f * (t / 0.5f) else 2.0f - 1.2f * ((t - 0.5f) / 0.5f); ginD = 0.2f
            cosciaS = 1.2f - 1.6f * min(1f, t / 0.5f); ginS = 0.5f
            braccioS = 1.6f; braccioD = -0.8f; apriBr = 0.3f
            if (t >= 0.8f) { bassa = 0.5f; salto = 0f }
        }
        Animazioni.Gesto.TUFFO_TESTA -> {
            // Tuffo di testa sul cross basso: corpo orizzontale in avanti, gambe tese dietro, poi a pancia in giù
            val volo = min(1f, t / 0.35f)
            salto = 0.55f * sin(PI.toFloat() * min(1f, t / 0.7f)); piega = 1.5f * volo
            cosciaS = -0.9f * volo; cosciaD = -1.1f * volo; ginS = 0.35f; ginD = 0.5f
            braccioS = -0.4f - 0.8f * volo; braccioD = -0.4f - 0.8f * volo; apriBr = 0.22f
            if (t >= 0.7f) { bassa = 0.6f; salto = 0f; braccioS = 1.4f; braccioD = 1.4f }
        }
        Animazioni.Gesto.VOLEE -> {
            // Tiro al volo: busto indietro, gamba alta e tesa, braccia larghe per l'equilibrio
            cosciaD = when { t < 0.3f -> -0.6f * (t / 0.3f); t < 0.55f -> -0.6f + 2.4f * ((t - 0.3f) / 0.25f); else -> 1.8f - 1.4f * ((t - 0.55f) / 0.45f) }
            ginD = if (t < 0.3f) 1.3f * (t / 0.3f) else 0.1f
            cosciaS = -0.1f; ginS = 0.4f; piega = -0.4f * busta; salto = 0.12f * busta
            braccioS = 1.5f * busta; braccioD = 1.1f * busta; apriBr = 0.3f
        }
        Animazioni.Gesto.TACCO -> {
            // Colpo di tacco: la gamba va indietro piegata e il tallone colpisce la palla
            cosciaD = -1.0f * busta; ginD = 0.2f + 1.5f * busta; cosciaS = 0.1f; ginS = 0.35f
            piega = 0.3f * busta; braccioS = 0.6f; braccioD = 0.4f; apriBr = 0.18f
        }
        Animazioni.Gesto.AFFONDO -> {   // allunga la gamba sulla palla, l'altra piegata, braccia larghe
            bassa = 0.34f * busta; piega = 0.15f + 0.35f * busta
            cosciaD = 1.25f * busta; ginD = 0.12f; cosciaS = 0.15f * busta; ginS = 0.4f + 1.3f * busta
            braccioS = 1.1f * busta; braccioD = -0.7f * busta; gomitoS = 0.35f; gomitoD = 0.35f; apriBr = 0.1f + 0.3f * busta
        }
        Animazioni.Gesto.MURO -> {   // di fianco, gamba alta, braccia dietro la schiena
            salto = 0.10f * busta; piega = -0.12f * busta; rollio = 0.16f * busta
            cosciaD = 1.0f * busta; ginD = 0.35f; cosciaS = -0.05f; ginS = 0.25f; apriG = 0.10f * busta
            braccioS = -0.55f * busta; braccioD = -0.55f * busta; gomitoS = 0.9f; gomitoD = 0.9f; apriBr = 0.02f
        }
        Animazioni.Gesto.PROTESTA -> {
            // Protesta in barriera (08/12): petto in fuori, braccia larghe a palmi aperti, piccoli scatti verso l'arbitro
            val scatto = abs(sin(t * 3f * PI.toFloat()))
            piega = -0.12f - 0.06f * scatto; cosciaS = 0.05f; cosciaD = -0.05f; ginS = 0.15f; ginD = 0.15f; apriG = 0.08f
            braccioS = 0.7f + 0.5f * scatto; braccioD = 0.7f + 0.5f * scatto; gomitoS = 0.5f; gomitoD = 0.5f; apriBr = 0.3f + 0.12f * scatto
        }
        Animazioni.Gesto.PRESA -> {
            cosciaS = 0.2f; cosciaD = 0.2f; ginS = 0.4f + 0.7f * busta; ginD = 0.4f + 0.7f * busta; piega = 0.35f * busta + 0.1f
            braccioS = 1.25f; braccioD = 1.25f; gomitoS = 1.2f * busta + 0.3f; gomitoD = gomitoS; apriBr = 0.08f
        }
        else -> {}
    }
    val libero = gesto == Animazioni.Gesto.NESSUNO && o.pose == it.androcalcio.engine.Esultanza.Pose.FERMA && !o.seduto && !o.braccia
    if (o.seduto) {   // in panchina: seduto, mani sulle ginocchia
        bassa = 0.45f; cosciaS = 1.5f; cosciaD = 1.45f; ginS = 1.5f; ginD = 1.4f; apriG = 0.08f; piega = 0.12f
        braccioS = 0.75f; braccioD = 0.7f; gomitoS = 0.55f; gomitoD = 0.6f; salto = 0f
    } else if (gesto == Animazioni.Gesto.NESSUNO && (o.braccia || o.pose.dy > 0.02f)) {   // esultanza: braccia al cielo che si agitano
        val a = sin((s?.tempo ?: 0f) * 9f + (o.id % 5)) * 0.22f
        braccioS = 2.65f + a; braccioD = 2.65f - a; gomitoS = 0.25f; gomitoD = 0.25f; apriBr = 0.17f
    }
    if (libero && portiere && corsa < 0.25f) {
        cosciaS = 0.25f; cosciaD = 0.25f; ginS = 0.75f; ginD = 0.75f; apriG = 0.14f; piega = 0.32f
        braccioS = 1.1f; braccioD = 1.1f; gomitoS = 0.5f; gomitoD = 0.5f; apriBr = 0.16f
    } else if (libero && s?.marca == true) {
        // Difensore in attesa come ISS (lavoro C): basso, gambe larghe, braccia aperte, passetti laterali
        val passetto = sin((s?.tempo ?: 0f) * 9f) * 0.12f * (1f - corsa)
        bassa = 0.1f; piega = 0.3f; apriG = 0.13f; ginS = max(ginS, 0.7f) + passetto; ginD = max(ginD, 0.7f) - passetto
        braccioS = 0.7f; braccioD = 0.6f; gomitoS = 0.5f; gomitoD = 0.5f; apriBr = 0.28f
    } else if (libero && s?.protegge == true) {
        piega = 0.22f; braccioD = -1.2f; gomitoD = 0.3f; apriBr = 0.15f
    } else if (libero && o.attesa && corsa < 0.35f) {
        cosciaS = 0.2f; cosciaD = 0.2f; ginS = 0.6f; ginD = 0.6f; apriG = 0.1f; piega = 0.2f; braccioS = 0.4f; braccioD = 0.3f; apriBr = 0.12f
    }
    if (libero && corsa < 0.1f) {   // respiro: nessuno è una statua
        val r = sin((s?.tempo ?: 0f) * 2.2f + (o.id % 7).toFloat())
        braccioS += 0.05f * r; braccioD -= 0.04f * r; piega += 0.01f * r
    }

    // Lavoro C: in curva il corpo si piega verso l'interno, in partenza in avanti, in frenata indietro
    if (gesto == Animazioni.Gesto.NESSUNO && s != null && o.pose == it.androcalcio.engine.Esultanza.Pose.FERMA) {
        rollio += (s.giro * 0.07f * corsa).coerceIn(-0.28f, 0.28f)
        piega += (s.acc * 0.025f).coerceIn(-0.14f, 0.18f)
    }
    // ---- Scheletro in coordinate locali (u avanti, v sinistra, z su), poi nel campo ----
    class P(var u: Float, var v: Float, var z: Float)
    val zAnca = 0.95f - bassa
    val inPasso = libero && velP > 0.3f
    val torsione = if (inPasso) oscS * (0.02f + 0.05f * corsa) else 0f   // fianchi avanti con la gamba, spalle al contrario
    fun gamba(lato: Float, th: Float, kn: Float, cavi: Float): Array<P> {
        val anca = P(lato * torsione, lato * (0.10f + apriG * 0.3f), zAnca)
        val gin = P(anca.u + 0.46f * sin(th), anca.v + lato * apriG * 0.5f, anca.z - 0.46f * cos(th))
        val b = th - kn
        val cav = P(gin.u + 0.45f * sin(b), gin.v + lato * apriG * 0.5f, gin.z - 0.45f * cos(b))
        val g = b + 1.45f + (if (inPasso) cavi else 0f)
        val punta = P(cav.u + 0.19f * sin(g), cav.v, cav.z - 0.19f * cos(g))
        return arrayOf(anca, gin, cav, punta)
    }
    val gS = gamba(1f, cosciaS, ginS, cavS); val gD = gamba(-1f, cosciaD, ginD, cavD)
    // Busto inclinato in avanti (rotazione intorno al bacino)
    fun busto(u: Float, v: Float, z: Float): P {
        val dz = z - 0.95f   // altezza sopra le anche in piedi: con le anche basse (scivolata, caduta) il busto scende con loro (22/12: si staccava)
        return P(u * cos(piega) + dz * sin(piega), v, zAnca + dz * cos(piega) - u * sin(piega))
    }
    val spS = busto(-torsione * 1.5f, 0.24f, 1.44f); val spD = busto(torsione * 1.5f, -0.24f, 1.44f)
    val collo = busto(0.01f, 0f, 1.52f); val testa = busto(0.03f, 0f, 1.68f)
    val vitaS = busto(0f, 0.18f, 1.02f); val vitaD = busto(0f, -0.18f, 1.02f)
    fun braccio(sp: P, lato: Float, a: Float, e: Float): Array<P> {
        val gom = P(sp.u + 0.29f * sin(a), sp.v + lato * apriBr, sp.z - 0.29f * cos(a))
        val b = a + e
        val mano = P(gom.u + 0.27f * sin(b), gom.v + lato * apriBr * 0.5f, gom.z - 0.27f * cos(b))
        return arrayOf(sp, gom, mano)
    }
    val bS = braccio(spS, 1f, braccioS, gomitoS); val bD = braccio(spD, -1f, braccioD, gomitoD)

    // Rollio (tuffo): il corpo ruota intorno ai piedi verso il lato del tuffo
    val cr = cos(rollio); val sr = sin(rollio)
    fun rv(p: P) = p.v * cr + p.z * sr
    fun rz(p: P) = p.z * cr - p.v * sr
    // Piedi a terra: il corpo si alza o si abbassa perché il punto più basso tocchi il prato
    val chiave = mutableListOf(gS[2], gD[2], gS[3], gD[3])
    if (abs(rollio) > 0.2f) chiave += listOf(spS, spD, testa, bS[2], bD[2], gS[1], gD[1], vitaS, vitaD)
    val alza = (if (abs(rollio) > 0.2f) 0.1f else 0.05f) - chiave.minOf { rz(it) } + salto

    // ---- Proiezione ----
    fun mondo(p: P) = Triple(wx + p.u * fx + rv(p) * lx, wy + p.u * fy + rv(p) * ly, rz(p) + alza)
    fun sc(p: P): Offset { val (a, b, c) = mondo(p); val q = cam.metri(a, b, c); return Offset(q.x, q.y) }
    fun pr(p: P): Float { val (a, b, c) = mondo(p); return cam.prof(a, b, c) }
    s?.let { q -> val (a, b, c) = mondo(bD[2]); val h = q.mano ?: FloatArray(3).also { n -> q.mano = n }; h[0] = a; h[1] = b; h[2] = c }
    val base = cam.metri(wx, wy, 0f)
    val m = base.pxMetro
    val piedi = Offset(base.x, base.y)

    // Ombra morbida (sotto i piedi, schiacciata; si stringe quando salta)
    val oh = 1f / (1f + salto * 1.5f)
    // Ombra come in ISS: macchia scura e netta, corta, spostata in diagonale (sole alto a sinistra)
    drawOval(Color(0xFF173A12).copy(alpha = 0.6f * oh), Offset(piedi.x - 0.28f * m, piedi.y - 0.16f * m), Size(0.95f * m, 0.32f * m))
    // Partita di sera (22/12): quattro ombre leggere, una per torre faro
    if (sera && hd) for (k in 0 until 4) {
        val dx = if (k % 2 == 0) -1.15f else 1.15f; val dy = if (k < 2) -0.95f else 0.95f
        val f = cam.metri(wx + dx * (1f + salto), wy + dy * (1f + salto), 0f)
        drawLine(Color(0xFF06140A).copy(alpha = 0.17f), piedi, Offset(f.x, f.y), 0.30f * m, androidx.compose.ui.graphics.StrokeCap.Round)
    }
    // Polvere ed erba che saltano nelle scivolate e nei tiri
    if (gesto == Animazioni.Gesto.SCIVOLATA || (gesto == Animazioni.Gesto.CALCIO && t in 0.35f..0.9f)) {
        val k = if (gesto == Animazioni.Gesto.CALCIO) (t - 0.35f) / 0.55f else t
        zolle(piedi, m, k, o.id)
    }

    val luce = Offset(-0.6f, -0.8f)               // luce dall'alto a sinistra dello schermo
    fun chiaro(c: Color, k: Float = 0.28f) = Color(c.red + (1 - c.red) * k, c.green + (1 - c.green) * k, c.blue + (1 - c.blue) * k, c.alpha)
    fun ombraC(c: Color, k: Float = 0.70f) = Color(c.red * k, c.green * k, c.blue * k, c.alpha)
    // Lavoro 98 (foto ISS di Marco): contorno scuro intorno a tutta la sagoma, disegnato prima del corpo
    val nero = Color(0xFF0E0F12)
    val kSagoma = maxOf(0.035f * m, 1.5f)
    var sagoma = false

    /** Cilindro sfumato da a a b con raggi ra e rb (metri). */
    fun cilindro(a: Offset, b: Offset, ra: Float, rb: Float, col: Color, polpa: Float = 0f) {
        val dx = b.x - a.x; val dy = b.y - a.y
        val l = hypot(dx, dy)
        val rA = ra * m * 1.25f; val rB = rb * m * 1.25f   // braccia e gambe più piene, come gli sprite ISS
        if (sagoma) {   // solo il contorno esterno, più spesso
            if (l < 0.5f) { drawCircle(nero, max(rA, rB) + kSagoma, a); return }
            val qx = -dy / l * 1f; val qy = dx / l
            val bordo = Path().apply {
                moveTo(a.x + qx * (rA + kSagoma), a.y + qy * (rA + kSagoma)); lineTo(b.x + qx * (rB + kSagoma), b.y + qy * (rB + kSagoma))
                lineTo(b.x - qx * (rB + kSagoma), b.y - qy * (rB + kSagoma)); lineTo(a.x - qx * (rA + kSagoma), a.y - qy * (rA + kSagoma)); close()
            }
            drawPath(bordo, nero); drawCircle(nero, rA + kSagoma, a); drawCircle(nero, rB + kSagoma, b)
            return
        }
        if (l < 0.5f) { drawCircle(col, max(rA, rB), a); return }
        var nx = -dy / l; var ny = dx / l
        if (nx * luce.x + ny * luce.y < 0f) { nx = -nx; ny = -ny }   // n punta verso la luce
        // 22/12: muscolo (rigonfiamento a un terzo) e tre toni netti da pixel art: più volume e niente sfumature da creare
        val gonfio = 1f + polpa
        fun striscia(k0: Float, k1: Float, c: Color) {   // fascia lungo l'arto tra k0 e k1 (−1 = lato in ombra, +1 = lato in luce)
            tracciato.reset()
            tracciato.moveTo(a.x + nx * rA * k0, a.y + ny * rA * k0)
            val mx = a.x + dx * 0.36f; val my = a.y + dy * 0.36f; val rM = (rA + (rB - rA) * 0.36f) * gonfio
            tracciato.lineTo(mx + nx * rM * k0, my + ny * rM * k0); tracciato.lineTo(b.x + nx * rB * k0, b.y + ny * rB * k0)
            tracciato.lineTo(b.x + nx * rB * k1, b.y + ny * rB * k1); tracciato.lineTo(mx + nx * rM * k1, my + ny * rM * k1)
            tracciato.lineTo(a.x + nx * rA * k1, a.y + ny * rA * k1); tracciato.close()
            drawPath(tracciato, c)
        }
        val k = 1f + max(0.02f * m, 1f) / max(rA, 0.5f)
        val bordo = Color(col.red * 0.30f, col.green * 0.28f, col.blue * 0.36f)   // contorno del colore del pezzo, non nero
        striscia(-k, k, bordo); drawCircle(bordo, rA * k, a); drawCircle(bordo, rB * k, b)
        striscia(-1f, 1f, col); drawCircle(col, rA, a); drawCircle(col, rB, b)
        if (hd) {
            striscia(-1f, -0.30f, ombraC(col, 0.66f)); drawCircle(ombraC(col, 0.66f), rB * 0.7f, Offset(b.x - nx * rB * 0.3f, b.y - ny * rB * 0.3f))
            striscia(0.35f, 0.82f, chiaro(col, 0.34f))
        }
    }

    // Fango (22/12): calzettoni e pantaloncini si scuriscono, sulla maglia restano le macchie
    val fango = Color(0xFF6B4A28); val sp = o.sporco.coerceIn(0f, 1f)
    fun sporca(c: Color, k: Float) = if (sp <= 0.03f) c else androidx.compose.ui.graphics.lerp(c, fango, (sp * k).coerceAtMost(0.75f))
    val pelle = o.pelle; val maglia = vivo(o.maglia); val pant = sporca(vivo(o.calzoncini), 0.45f); val calze = sporca(maglia, 0.7f)
    val manica = o.kit?.let { k -> if (k.stile == StileMaglia.MANICHE || k.stile == StileMaglia.SPALLE) vivo(Color(k.c2)) else maglia } ?: maglia
    val mani = if (portiere) vivo(o.guanti) else pelle
    val parti = ArrayList<Pair<Float, () -> Unit>>(16)
    fun lerp(a: P, b: P, k: Float) = P(a.u + (b.u - a.u) * k, a.v + (b.v - a.v) * k, a.z + (b.z - a.z) * k)
    for (g in listOf(gS, gD)) {
        val (anca, gin, cav, punta) = g
        val metaCoscia = lerp(anca, gin, 0.45f)
        parti += pr(lerp(anca, gin, 0.6f)) to { cilindro(sc(anca), sc(gin), 0.088f, 0.058f, pelle, 0.10f) }
        parti += (pr(metaCoscia) - 0.02f) to { cilindro(sc(anca), sc(metaCoscia), 0.105f, 0.108f, pant) }
        parti += pr(lerp(gin, cav, 0.5f)) to {
            cilindro(sc(gin), sc(cav), 0.058f, 0.040f, calze, 0.24f)   // polpaccio
            cilindro(sc(lerp(gin, cav, 0.08f)), sc(lerp(gin, cav, 0.2f)), 0.064f, 0.06f, chiaro(calze, 0.6f))   // risvolto del calzettone
        }
        parti += (pr(punta) - 0.01f) to { cilindro(sc(cav), sc(punta), 0.05f, 0.042f, o.scarpe) }
    }
    // Busto e bacino: un pezzo unico
    val centro = lerp(vitaS, spD, 0.5f)
    parti += pr(centro) to {
        val a = sc(spS); val b = sc(spD); val c = sc(vitaD); val d = sc(vitaS)
        val hS = sc(busto(0f, 0.16f, 0.88f)); val hD = sc(busto(0f, -0.16f, 0.88f))
        val sh = Path().apply { moveTo(d.x, d.y); lineTo(c.x, c.y); lineTo(hD.x, hD.y); lineTo(hS.x, hS.y); close() }
        val mezzoAlto0 = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f - 0.05f * m)
        val tor0 = Path().apply { moveTo(a.x, a.y); quadraticBezierTo(mezzoAlto0.x, mezzoAlto0.y, b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
        // Spessore del busto (24/12): di lato spalle e vita si allineano e il quadrilatero diventa una riga
        val petto = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f); val vita = Offset((c.x + d.x) / 2f, (c.y + d.y) / 2f)
        val fianchi = Offset((hS.x + hD.x) / 2f, (hS.y + hD.y) / 2f)
        val grosso = 0.22f * m
        if (sagoma) {
            val bordo = androidx.compose.ui.graphics.drawscope.Stroke(kSagoma * 2f, join = androidx.compose.ui.graphics.StrokeJoin.Round)
            drawLine(nero, petto, fianchi, grosso + kSagoma * 2f, androidx.compose.ui.graphics.StrokeCap.Round)
            drawPath(sh, nero); drawPath(sh, nero, style = bordo); drawPath(tor0, nero); drawPath(tor0, nero, style = bordo)
        } else {
        drawLine(pant, vita, fianchi, grosso, androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(maglia, petto, vita, grosso, androidx.compose.ui.graphics.StrokeCap.Round)
        drawPath(sh, if (hd) Brush.verticalGradient(listOf(pant, ombraC(pant, 0.75f)), d.y, hS.y) else Brush.linearGradient(listOf(pant, pant)))
        val mezzoAlto = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f - 0.05f * m)
        val tor = Path().apply {
            moveTo(a.x, a.y); quadraticBezierTo(mezzoAlto.x, mezzoAlto.y, b.x, b.y)
            lineTo(c.x, c.y); lineTo(d.x, d.y); close()
        }
        if (hd) {
            drawPath(tor, Color(maglia.red * 0.3f, maglia.green * 0.28f, maglia.blue * 0.36f), style = androidx.compose.ui.graphics.drawscope.Stroke(maxOf(0.03f * m, 2f)))
            drawPath(tor, maglia)
        } else drawPath(tor, maglia)
        o.kit?.let { k -> motivoMaglia(k, tor, a, b, c, d, hd) }
        if (hd) {   // volume del busto: fianco in ombra, spalla in luce, piega della maglia (toni netti)
            val primaSx = a.x + d.x <= b.x + c.x
            val sAlta = if (primaSx) a else b; val dAlta = if (primaSx) b else a; val sBassa = if (primaSx) d else c; val dBassa = if (primaSx) c else d
            fun tra(p: Offset, q: Offset, k: Float) = Offset(p.x + (q.x - p.x) * k, p.y + (q.y - p.y) * k)
            fun fetta(u0: Float, u1: Float, w0: Float, w1: Float, v0: Float, v1: Float, col: Color) {
                fun pt(u: Float, v: Float) = tra(tra(sAlta, dAlta, u), tra(sBassa, dBassa, u), v)
                tracciato.reset()
                val p0 = pt(u0, v0); val p1 = pt(u1, v0); val p2 = pt(w1, v1); val p3 = pt(w0, v1)
                tracciato.moveTo(p0.x, p0.y); tracciato.lineTo(p1.x, p1.y); tracciato.lineTo(p2.x, p2.y); tracciato.lineTo(p3.x, p3.y); tracciato.close()
                drawPath(tracciato, col)
            }
            fetta(0.70f, 1f, 0.58f, 1f, 0f, 1f, Color(0x4D0A0830))
            fetta(0.06f, 0.30f, 0.10f, 0.24f, 0.04f, 0.62f, Color(0x40FFF6DC))
            fetta(0.30f, 0.62f, 0.36f, 0.50f, 0.80f, 0.92f, Color(0x2E0A0830))
            if (sp > 0.12f) for (q in 0 until (2 + sp * 7).toInt()) {   // macchie di fango, sempre negli stessi punti per ogni giocatore
                val h = ((o.id * 31 + q * 57) % 97).toInt().let { if (it < 0) -it else it }
                val c0 = tra(tra(sAlta, dAlta, 0.12f + (h % 10) * 0.08f), tra(sBassa, dBassa, 0.12f + (h % 10) * 0.08f), 0.35f + (h / 10) * 0.065f)
                drawCircle(fango.copy(alpha = 0.85f), (0.022f + (h % 3) * 0.012f) * m, c0)
            }
        }
        // Numero sulla schiena quando il giocatore dà le spalle alla telecamera
        val schiena = fx * cam.avantiX + fy * cam.avantiY
        if (schiena > 0.3f && o.num > 0 && m > 6f) {
            // Numero a pixel (carattere 5×7), largo quanto la schiena vista dalla telecamera
            val cc = sc(busto(-0.12f, 0f, 1.2f))
            val testo = o.num.toString()
            val px = maxOf(1f, 0.042f * m * min(1f, schiena + 0.2f))
            val x0 = cc.x - testo.length * 6 * px / 2f; val y0 = cc.y - 3.5f * px
            testo.forEachIndexed { n, ch ->
                val g = PixelFont.glifo(ch)
                for (r in 0 until 7) for (c in 0 until 5) if (g[r][c] == '#')
                    drawRect(o.numero, Offset(x0 + (n * 6 + c) * px, y0 + r * px), Size(px, px))
            }
        }
        }
    }
    for ((lato, br) in listOf(1f to bS, -1f to bD)) {
        val (sp, gom, mano) = br
        parti += pr(lerp(sp, gom, 0.5f)) to {
            cilindro(sc(sp), sc(gom), 0.07f, 0.055f, pelle)
            cilindro(sc(sp), sc(lerp(sp, gom, 0.55f)), 0.08f, 0.07f, manica)   // manica
        }
        parti += pr(lerp(gom, mano, 0.5f)) to {
            cilindro(sc(gom), sc(mano), 0.05f, 0.04f, if (portiere) maglia else pelle)
            drawCircle(if (sagoma) nero else mani, (if (portiere) 0.065f else 0.045f) * m + (if (sagoma) kSagoma else 0f), sc(mano))
        }
    }
    // Testa: viso verso dove guarda, capelli dietro e sopra
    parti += (pr(testa) - 0.15f) to {
        val c0 = sc(testa); val kT = o.testa
        val c = Offset(c0.x, c0.y - 0.13f * m * (kT - 1f))      // il testone cresce verso l'alto, il collo resta al suo posto
        val avanti = sc(P(testa.u + 0.1f, testa.v, testa.z)).let { Offset((it.x - c0.x) * kT, (it.y - c0.y) * kT) }
        val faccia = -(fx * cam.avantiX + fy * cam.avantiY)          // > 0: guarda la telecamera
        cilindro(sc(collo), c, 0.05f, 0.05f, ombraC(pelle, 0.85f))
        val r = 0.14f * m * kT   // testa un po' grande, come in ISS
        if (sagoma) drawCircle(nero, r * 1.12f + kSagoma, Offset(c.x, c.y - 0.02f * m)) else {
        val capelliC = Offset(c.x - avanti.x * 0.35f, c.y - avanti.y * 0.35f - 0.025f * m)
        val visoC = Offset(c.x + avanti.x * 0.42f, c.y + avanti.y * 0.42f + 0.012f * m)
        fun viso() {
            drawCircle(pelle, r * 0.96f, visoC)
            if (hd) {
                drawCircle(ombraC(pelle, 0.78f), r * 0.62f, Offset(visoC.x + r * 0.30f, visoC.y + r * 0.26f))
                drawCircle(pelle, r * 0.66f, Offset(visoC.x + r * 0.04f, visoC.y + r * 0.02f))
                drawCircle(chiaro(pelle, 0.3f), r * 0.32f, Offset(visoC.x - r * 0.34f, visoC.y - r * 0.18f))
            }
        }
        // Acconciature diverse (07/12): corti, rasati, lunghi, ricci, cresta
        val stile = ((o.id * 7 + o.num) % 5).toInt().let { if (it < 0) it + 5 else it }
        fun capelli() {
            val pen = o.capelli
            when (stile) {
                1 -> drawCircle(o.capelli.copy(alpha = 0.55f), r * 0.98f, Offset(capelliC.x, capelliC.y + 0.01f * m))        // rasati
                2 -> {                                                                                                         // lunghi fino al collo
                    drawCircle(pen, r * 1.04f, capelliC)
                    val giu = sc(P(testa.u - 0.09f, testa.v, testa.z - 0.2f))
                    cilindro(Offset(capelliC.x, capelliC.y + r * 0.2f), giu, 0.1f, 0.075f, o.capelli)
                }
                3 -> {                                                                                                         // ricci
                    drawCircle(pen, r * 1.22f, Offset(capelliC.x, capelliC.y - 0.02f * m))
                    for (i in 0 until 7) { val a = i * 0.9f; drawCircle(o.capelli, r * 0.32f, Offset(capelliC.x + cos(a) * r * 1.05f, capelliC.y - 0.02f * m + sin(a) * r * 1.0f)) }
                }
                4 -> {                                                                                                         // cresta
                    drawCircle(o.capelli.copy(alpha = 0.55f), r * 0.98f, capelliC)
                    drawOval(pen, Offset(capelliC.x - r * 0.3f, capelliC.y - r * 1.45f), Size(r * 0.6f, r * 1.5f))
                }
                else -> drawCircle(pen, r * 1.02f, capelliC)                                                                  // corti
            }
            if (hd && stile != 1) drawCircle(chiaro(o.capelli, 0.28f), r * 0.34f, Offset(capelliC.x - r * 0.42f, capelliC.y - r * 0.52f))   // riflesso
        }
        drawCircle(Color(0xFF0E0F12), r + 1f, c)
        if (faccia > -0.4f) { capelli(); viso() } else { viso(); capelli() }   // anche di profilo il viso resta davanti ai capelli
        // Occhi quando si vede il viso (anche di tre quarti)
        if (faccia > -0.2f && m > 8f) {
            val dl = sc(P(testa.u + 0.1f, testa.v + 0.04f, testa.z + 0.01f)); val dr = sc(P(testa.u + 0.1f, testa.v - 0.04f, testa.z + 0.01f))
            val sposta = Offset(0f, alza * 0f)
            fun occhio(p: Offset) = Offset(c.x + (p.x - c0.x) * kT, c.y + (p.y - c0.y) * kT)
            drawCircle(Color(0xFF1A1A1A), 0.016f * m * kT, occhio(dl) + sposta); drawCircle(Color(0xFF1A1A1A), 0.016f * m * kT, occhio(dr) + sposta)
        }
        }
    }

    // Lontano prima, vicino dopo; le esultanze (salti, capriole) muovono tutto il corpo
    parti.sortByDescending { it.first }
    val pz = o.pose
    withTransform({
        translate(0f, -pz.dy * 1.83f * m)
        if (pz.rot != 0f) rotate(pz.rot, piedi)
        if (pz.sx != 1f || pz.sy != 1f || o.corpo != 1f) scale(pz.sx * o.corpo, pz.sy * o.corpo, piedi)
    }) {
        // Prima la sagoma scura di tutto il corpo (contorno esterno), poi il corpo a colori
        if (hd) { sagoma = true; parti.forEach { it.second() }; sagoma = false }
        parti.forEach { it.second() }
    }
}

/** Terra ed erba che saltano nei tiri e nelle scivolate; [k] = avanzamento 0..1. */
internal fun DrawScope.zolle(piedi: Offset, m: Float, k: Float, id: Long) {
    for (i in 0 until 12) {
        val a = i * 2.4f + (id % 13)
        val d = k * m * (0.35f + 0.08f * (i % 5))
        val su = m * 0.55f * sin(PI.toFloat() * k) * (1 + i % 3) / 3f
        val c = if (i % 3 == 0) Color(0xFF8B6A3E) else if (i % 3 == 1) Color(0xFF2E7D32) else Color(0xFF66BB6A)
        val lato = maxOf(1.5f, 0.05f * m) * (1f - k * 0.5f)
        drawRect(c.copy(alpha = 1f - k * 0.7f), Offset(piedi.x + cos(a) * d, piedi.y + sin(a) * d * 0.35f - su), Size(lato, lato))
    }
}

/** Tracciato riusato per tutti gli arti (si disegna sempre sullo stesso filo). */
private val tracciato = Path()

/** Lavoro 98: colori più vivi come gli sprite di ISS (più saturi e un po' più luminosi; bianco, nero e grigi restano). */
internal fun vivo(c: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(android.graphics.Color.argb((c.alpha * 255).toInt(), (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt()), hsv)
    if (hsv[1] < 0.12f) return c
    hsv[1] = (hsv[1] * 1.25f).coerceAtMost(1f); hsv[2] = (hsv[2] * 1.08f + 0.03f).coerceAtMost(1f)
    return Color(android.graphics.Color.HSVToColor((c.alpha * 255).toInt(), hsv))
}


/**
 * Motivo della divisa del gioco sul busto (09/12): il busto è il quadrilatero a-b (spalle) e d-c (vita);
 * ogni forma è data in coordinate (u lungo le spalle, v dall'alto in basso) e ritagliata dentro [tor].
 */
private fun DrawScope.motivoMaglia(k: it.androcalcio.engine.Maglie.Kit, tor: Path, a: Offset, b: Offset, c: Offset, d: Offset, hd: Boolean) {
    val c2 = Color(k.c2); val c3 = Color(k.c3)
    fun pt(u: Float, v: Float): Offset {
        val top = Offset(a.x + (b.x - a.x) * u, a.y + (b.y - a.y) * u)
        val bot = Offset(d.x + (c.x - d.x) * u, d.y + (c.y - d.y) * u)
        return Offset(top.x + (bot.x - top.x) * v, top.y + (bot.y - top.y) * v)
    }
    fun forma(col: Color, vararg uv: Float) {
        val p = Path(); var i = 0
        while (i < uv.size) { val q = pt(uv[i], uv[i + 1]); if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y); i += 2 }
        p.close(); drawPath(p, col)
    }
    fun rett(col: Color, u0: Float, u1: Float, v0: Float, v1: Float) = forma(col, u0, v0, u1, v0, u1, v1, u0, v1)
    clipPath(tor) {
        if (k.stile == StileMaglia.SFUMATO) drawPath(tor, Brush.verticalGradient(listOf(Color.Transparent, c2.copy(alpha = 0.9f)), a.y, d.y))
        it.androcalcio.engine.Maglie.motivo(k.stile).forEach { fo ->
            val p = Path(); var i = 0
            while (i < fo.uv.size) { val q = pt(fo.uv[i], fo.uv[i + 1]); if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y); i += 2 }
            p.close(); drawPath(p, if (fo.colore == 3) c3 else c2)
        }
        // colletto del terzo colore
        val q1 = pt(0.36f, 0f); val q2 = pt(0.5f, if (k.colletto == CollettoMaglia.V) 0.16f else 0.06f); val q3 = pt(0.64f, 0f)
        val w = maxOf(1.5f, (b - a).getDistance() * 0.06f)
        drawLine(c3, q1, q2, w); drawLine(c3, q2, q3, w)
    }
}
