package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.engine.ClipScout
import it.androcalcio.ui.components.Omino3D
import it.androcalcio.ui.components.Text

/**
 * Clip 3D dell'osservatore (miglioria 2, 07/12): 6 secondi in loop con il punto forte del giocatore,
 * come un filmato portato dallo scout. Si apre dal tasto ▶ nei rapporti del Centro scouting.
 */
@Composable
fun ClipScoutDialog(p: Player, maglia: Color, onChiudi: () -> Unit) {
    val (ab, valore) = remember(p.id) { ClipScout.abilita(p) }
    val t by produceState(0f) { val t0 = System.nanoTime(); while (true) withFrameNanos { value = (it - t0) / 1e9f } }
    val f = ClipScout.fotogramma(ab, t)
    val avversario = if (maglia.red > 0.6f && maglia.green < 0.4f) Color(0xFF1E5BD8) else Color(0xFFD32F2F)
    val pelle = Color(0xFFE8B98F); val capelli = Color(0xFF3A2A1A)
    fun attore(a: ClipScout.Attore, col: Color, casa: Boolean, id: Long, ruolo: String, num: Int, esito: Int = 0) =
        Omino3D(a.x, a.y, col, Color.White, Color(0xFF1A1A1A), pelle, capelli, casa = casa, mio = id == 1L, id = id,
            nome = if (id == 1L) p.name.substringAfterLast(' ') else "", ruolo = ruolo, num = num,
            forza = a.gesto, forzaT = a.k, forzaLato = a.lato, forzaEsito = esito)
    val portiereIo = ab == ClipScout.Abilita.PARATA
    val omini = listOf(
        attore(f.io, if (portiereIo) Color(0xFF2E7D32) else maglia, true, 1L, if (portiereIo) "P" else p.role, if (p.numero > 0) p.numero else 10, esito = 1),
        attore(f.rivale, avversario, false, 2L, "", 9),
        attore(f.portiere, if (f.portiere.x > 0.9f) Color(0xFFFFD21F) else maglia, f.portiere.x <= 0.9f, 3L, if (f.portiere.x > 0.9f || f.portiere.x < 0.1f) "P" else "", 1),
        attore(f.compagno, maglia, true, 4L, "", 7)
    )
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("🎬 Clip dell'osservatore", fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${p.name} · ${p.role} · ${p.age} anni", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Punto forte: ${ab.nome} (${ab.sigla} $valore)", fontSize = 13.sp)
                Box(Modifier.fillMaxWidth().aspectRatio(1.35f)) {
                    it.androcalcio.ui.components.Campo3D(omini, Offset(0.3f, 0.15f), f.bx, f.by, f.bz, Modifier.fillMaxWidth().aspectRatio(1.35f),
                        riempi = true, reteCasaAttacca = true, rete = f.rete,
                        focus = Offset(((f.io.x + f.bx) / 2f).coerceIn(0.5f, 0.93f), 0.52f), zoom = 1.05f, proporzioniIss = false)
                    f.scritta?.let {
                        Text(it, Modifier.align(Alignment.TopCenter).padding(top = 8.dp).background(Color(0xCC000000)).padding(horizontal = 8.dp, vertical = 2.dp),
                            color = Color(0xFFFFE23D), fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
                Text("Il filmato si ripete. Tocca fuori o Chiudi per tornare ai rapporti.", fontSize = 11.sp)
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Chiudi") } }
    )
}
