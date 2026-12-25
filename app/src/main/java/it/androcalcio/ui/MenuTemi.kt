package it.androcalcio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.ui.components.PcIconBadge
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.maiuscolo
import it.androcalcio.ui.theme.AC

/**
 * Menu laterale per temi (24/12, richiesta di Marco): ogni tema ha il suo colore e si apre con un tocco; dentro, le voci in ordine alfabetico.
 * Una schermata nuova va messa in un tema: se manca, finisce da sola in GIOCO (e il test MenuTemiTest lo segnala).
 */
enum class Tema(val label: String, val colore: Color, val voci: List<Screen>) {
    SQUADRA("Squadra", Color(0xFF2E9E57), listOf(Screen.ROSA, Screen.TATTICA, Screen.ALLENAMENTO)),
    PARTITE("Partite", Color(0xFFE07B12), listOf(Screen.PARTITA, Screen.AVVERSARIO, Screen.CALENDARIO, Screen.CAMPIONATI, Screen.EUROPA, Screen.SUDAMERICA, Screen.NAZIONALI)),
    MERCATO("Mercato e giovani", Color(0xFFC79A12), listOf(Screen.MERCATO, Screen.PRESTITI, Screen.ARCHIVIO, Screen.VIVAIO, Screen.SQUADRE)),
    STAFF("Staff", Color(0xFF8E5BC8), listOf(Screen.STAFF, Screen.PREPARATORI, Screen.FISIO, Screen.PSICOLOGO, Screen.ANALISTA, Screen.GIARDINIERE)),
    CLUB("Club", Color(0xFF2F7FE0), listOf(Screen.SOCIETA, Screen.DIRIGENZA, Screen.FINANZE, Screen.COMMERCIALE, Screen.OBIETTIVI, Screen.STADIO, Screen.STRUTTURE, Screen.MAGLIE, Screen.TIFOSERIE, Screen.PRO)),
    NOTIZIE("Notizie", Color(0xFFD0365E), listOf(Screen.POSTA, Screen.GIORNALE, Screen.RELAZIONI, Screen.STATISTICHE, Screen.ALBO)),
    GIOCO("Gioco", Color(0xFF6E8291), listOf(Screen.PROFILO, Screen.SALVATAGGI, Screen.OPZIONI, Screen.GUIDA, Screen.COMANDI, Screen.EDITOR, Screen.EDITOR_CARRIERA));

    companion object {
        fun di(s: Screen): Tema? = values().firstOrNull { s in it.voci }
        /** Schermate dimenticate: non devono mai sparire dal menu. */
        val senzaTema: List<Screen> get() = Screen.values().filter { it != Screen.HOME && di(it) == null }
    }
}

/** Ultimo tema aperto: il menu si richiude a ogni scelta, ma lo ricorda. */
private var ultimoTema by mutableStateOf<Tema?>(Tema.SQUADRA)

/** Voci in ordine alfabetico nella lingua scelta. */
internal fun inOrdineAlfabetico(voci: List<Screen>): List<Screen> {
    val ing = Lingua.inglese
    val c = java.text.Collator.getInstance(if (ing) java.util.Locale.ENGLISH else java.util.Locale.ITALIAN).apply { strength = java.text.Collator.PRIMARY }
    fun nome(s: Screen) = if (ing) Traduzioni.en(s.label) else s.label
    return voci.sortedWith { a, b -> c.compare(nome(a), nome(b)) }
}

@Composable
fun SideMenu(current: Screen, nascoste: Set<Screen> = emptySet(), onSelect: (Screen) -> Unit) {
    // si apre sul tema della schermata in cui sei; dalla Home, sull'ultimo usato
    var aperto by remember(current) { mutableStateOf(Tema.di(current) ?: ultimoTema) }
    val forma = RoundedCornerShape(6.dp)
    Column(
        Modifier.width(136.dp).fillMaxHeight().background(Brush.horizontalGradient(listOf(Color(0xFF10163F), Color(0xFF080C26))))
            .border(1.dp, Color(0xFF060A2A)).verticalScroll(rememberScrollState()).padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val casa = current == Screen.HOME
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(forma).background(Brush.verticalGradient(listOf(Color(0xFFF5F7FF), Color(0xFFC9D3F2))))
                .border(if (casa) 2.dp else 1.dp, if (casa) AC.Accent else Color(0xFF8FA0D8), forma).clickable { onSelect(Screen.HOME) }.padding(horizontal = 7.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PcIconBadge(Icons.Filled.Home, Screen.HOME.tint, size = 22.dp); Spacer(Modifier.width(7.dp))
            Text("HOME", color = Color(0xFF14205C), fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        Tema.values().forEach { t ->
            val voci = inOrdineAlfabetico((t.voci + if (t == Tema.GIOCO) Tema.senzaTema else emptyList()).filter { it !in nascoste })
            val su = aperto == t
            Column(Modifier.fillMaxWidth().clip(forma).background(lerp(t.colore, Color(0xFF080C26), 0.78f)).border(1.dp, t.colore.copy(alpha = if (su) 1f else 0.55f), forma)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 44.dp).background(Brush.verticalGradient(listOf(lerp(t.colore, Color.White, if (su) 0.14f else 0f), lerp(t.colore, Color.Black, if (su) 0.18f else 0.34f))))
                        .clickable { aperto = if (su) null else t; ultimoTema = aperto }.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(maiuscolo(t.label), Modifier.weight(1f), color = Color.White, fontSize = 12.sp, lineHeight = 13.sp, fontWeight = FontWeight.Black, maxLines = 2)
                    Text(if (su) "▾" else "▸", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                }
                AnimatedVisibility(su, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Column(Modifier.fillMaxWidth()) {
                        voci.forEachIndexed { i, sc ->
                            val qui = sc == current
                            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.07f)))
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 40.dp).background(if (qui) t.colore.copy(alpha = 0.55f) else Color.Transparent)
                                    .clickable { onSelect(sc) }.padding(horizontal = 6.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PcIconBadge(sc.icon, t.colore, size = 20.dp); Spacer(Modifier.width(6.dp))
                                Text(sc.label, color = if (qui) AC.Accent else Color.White, fontSize = 12.sp, lineHeight = 13.sp,
                                    fontWeight = if (qui) FontWeight.Black else FontWeight.SemiBold, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }
}
