package it.androcalcio.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.R
import it.androcalcio.engine.BiagioScenette
import it.androcalcio.engine.Leccata
import it.androcalcio.ui.components.BiagioOra
import it.androcalcio.ui.components.BiagioRegia
import it.androcalcio.ui.components.BiagioScenetta
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Hud3D
import it.androcalcio.ui.components.Text

/**
 * Dopo l'intro e il titolo (23/12 sera, richiesta di Marco): una scenetta di Biagio a caso, nello stile scelto in Opzioni (retroHD o 83Kfake).
 * Alla fine Biagio corre verso lo schermo del telefono e gli dà una leccata. Un tocco la salta.
 */
@Composable
internal fun ScenettaBiagio(squadre: Pair<it.androcalcio.data.Team, it.androcalcio.data.Team>, onLeccata: () -> Unit,
    /** Intro 83Kfake: il campo c'è già (CampoIntro), qui si dice solo dove guardare. */ onFuoco: ((Offset) -> Unit)? = null, onFine: () -> Unit) {
    val guarda by rememberUpdatedState(onFuoco)
    val ctx = LocalContext.current
    val fine by rememberUpdatedState(onFine)
    val lecca by rememberUpdatedState(onLeccata)
    // Mai la stessa scenetta due avvii di fila
    val scena = remember {
        val p = ctx.getSharedPreferences("androcalcio", 0)
        val scelta = Leccata.scegli(p.getInt("intro_scenetta", -1), kotlin.random.Random.Default)
        p.edit().putInt("intro_scenetta", scelta).apply()
        BiagioScenette.TUTTE[scelta]
    }
    val regia = remember { BiagioRegia().also { r -> r.forza(scena, 0.5f, 0.98f) } }
    val moderno = StilePartita.in83K
    var ora by remember { mutableStateOf<BiagioOra?>(null) }
    var fuoco by remember { mutableStateOf(Offset(0.5f, 0.985f)) }
    var t by remember { mutableFloatStateOf(-1f) }             // secondi della leccata; sotto zero = scenetta
    var figure by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(moderno) {
        figure = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { BitmapFactory.decodeResource(ctx.resources, if (Cappellino.addosso) (if (moderno) R.drawable.leccata_hd else R.drawable.leccata_px) else (if (moderno) R.drawable.leccata_hd_b else R.drawable.leccata_px_b), BitmapFactory.Options().apply { inScaled = false })?.asImageBitmap() }.getOrNull()
        }
    }
    DisposableEffect(Unit) { if (onFuoco == null) BiagioScenetta.pronto = false; onDispose { BiagioScenetta.ora = null } }
    LaunchedEffect(Unit) {
        var prima = 0L; var attesa = 0f; var iniziata = false; var leccato = false; var finita = false
        while (!finita) withFrameNanos { ns ->
            val dt = if (prima == 0L) 0f else ((ns - prima) / 1e9f).coerceIn(0f, 0.05f); prima = ns
            if (t < 0f) {
                attesa += dt
                // 83Kfake: si aspetta che il motore sia partito, altrimenti si perde l'inizio
                if (!iniziata && StilePartita.in83K && !BiagioScenetta.pronto && attesa < 12f) return@withFrameNanos
                iniziata = true
                val b = regia.aggiorna(ns, 0.5f, 0.98f)
                if (b == null) t = 0f else {
                    ora = b; BiagioScenetta.ora = b
                    val k = 1f - Math.pow(0.02, dt.toDouble()).toFloat()
                    // si inquadra Biagio insieme all'uomo con cui recita, se è vicino (24/12: prima restava tagliato a metà)
                    val con = b.uomini.minByOrNull { kotlin.math.abs(it.x - b.x) }?.takeIf { kotlin.math.abs(it.x - b.x) * 105f < 4.5f }
                    val mira = if (con != null) (b.x + con.x) / 2f else b.x
                    fuoco = Offset(fuoco.x + (mira - fuoco.x) * k, 0.985f)
                    guarda?.invoke(fuoco)
                }
            } else {
                BiagioScenetta.ora = null; ora = null
                t += dt
                if (!leccato && t >= Leccata.TOCCO) { leccato = true; lecca() }
                if (t >= Leccata.DURATA) finita = true
            }
        }
        fine()
    }
    val hud = remember { Hud3D(squadre.first, squadre.second, 0, 0, "", "", stemmi = false) }
    Box((if (onFuoco == null) Modifier.fillMaxSize().background(Color.Black) else Modifier.fillMaxSize()).clickable(remember { MutableInteractionSource() }, null) { fine() }, contentAlignment = Alignment.Center) {
        if (onFuoco == null) Campo3D(emptyList(), Offset(-0.9f, 0.4f), fuoco.x, if (StilePartita.in83K) fuoco.y else 0.3f, 0f, Modifier.fillMaxSize(), riempi = true, hud = if (StilePartita.in83K) hud else null,
            focus = fuoco, zoom = 1.5f, proporzioniIss = false, scenetta = true)
        val f = figure
        if (t >= 0f && f != null) {
            val i = Leccata.figura(t)
            Canvas(Modifier.fillMaxSize().alpha(Leccata.visibile(t))) {
                val s = f.width / Leccata.COLONNE
                val lato = maxOf(size.height * 1.04f, size.width * 0.9f)      // sempre alta quanto lo schermo: il cappellino esce dal bordo del telefono, mai tagliato a meta' schermo (telefono dritto)
                drawImage(f, IntOffset(i % Leccata.COLONNE * s, i / Leccata.COLONNE * s), IntSize(s, s),
                    IntOffset(((size.width - lato) / 2f).toInt(), (size.height - lato * 0.99f).toInt()), IntSize(lato.toInt(), lato.toInt()),
                    filterQuality = if (moderno) FilterQuality.Medium else FilterQuality.None)
            }
            if (t in Leccata.TOCCO..(Leccata.TOCCO + 1.5f)) {
                val k = ((t - Leccata.TOCCO) / 0.2f).coerceIn(0f, 1f)
                Titolone("SLUUURP!", 46, Modifier.align(Alignment.TopCenter).padding(top = 26.dp).scale(1.8f - 0.8f * k).alpha(((Leccata.TOCCO + 1.5f - t) / 0.3f).coerceIn(0f, 1f)))
            }
        }
        // Tasto vero (24/12): grande e ben visibile; anche un tocco in un punto qualsiasi salta
        Text("SALTA ▸", Modifier.align(Alignment.BottomEnd).padding(start = 20.dp, end = 20.dp, bottom = 48.dp)
            .background(Color(0xE6FFE23D), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .clickable { fine() }.padding(horizontal = 26.dp, vertical = 12.dp), color = Color(0xFF14161C), fontSize = 17.sp, fontWeight = FontWeight.Black)
    }
}
