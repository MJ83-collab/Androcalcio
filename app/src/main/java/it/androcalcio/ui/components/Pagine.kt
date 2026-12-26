package it.androcalcio.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import it.androcalcio.engine.Sfoglio
import it.androcalcio.ui.theme.AC
import kotlinx.coroutines.launch

/**
 * Pagine da sfogliare a sinistra e a destra (26/12, richiesta di Marco), invece di una pagina sola che scorre in giù.
 * In alto le linguette (si toccano) e i puntini che dicono a che pagina sei. [linguetta] cambia l'aspetto delle linguette.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Pagine(
    titoli: List<String>, modifier: Modifier = Modifier, iniziale: Int = 0,
    acceso: Color = AC.Accent, spento: Color = AC.TextDim,
    /** Per saltare a una pagina da dentro un'altra: si scrive il numero, poi torna a -1. */
    salta: MutableIntState? = null,
    linguetta: @Composable (String, Boolean, () -> Unit) -> Unit = { t, scelta, tocco -> PcChip(selected = scelta, onClick = tocco, label = { Text(t) }) },
    pagina: @Composable (Int) -> Unit
) {
    val stato = rememberPagerState(initialPage = iniziale.coerceIn(0, (titoli.size - 1).coerceAtLeast(0))) { titoli.size }
    val lista = rememberLazyListState(); val scope = rememberCoroutineScope()
    LaunchedEffect(stato.currentPage) { lista.animateScrollToItem((stato.currentPage - 1).coerceAtLeast(0)) }
    if (salta != null) LaunchedEffect(salta.intValue) { val v = salta.intValue; if (v in titoli.indices) { stato.scrollToPage(v); salta.intValue = -1 } }
    Column(modifier.fillMaxSize()) {
        LazyRow(Modifier.fillMaxWidth(), state = lista, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(titoli) { i, t -> linguetta(t, stato.currentPage == i) { scope.launch { stato.animateScrollToPage(i) } } }
        }
        Puntini(titoli.size, stato.currentPage, acceso, spento)
        HorizontalPager(state = stato, modifier = Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.Top) { i -> pagina(i) }
    }
}

/** Una pagina che, se non ci sta tutta, scorre in giù. */
@Composable
fun PaginaScorrevole(contenuto: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { contenuto() }
}

/** I puntini delle pagine: quello acceso è la pagina di adesso. */
@Composable
fun Puntini(quanti: Int, scelto: Int, acceso: Color = AC.Accent, spento: Color = AC.TextDim) {
    if (quanti < 2) return
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        repeat(quanti) { i -> Box(Modifier.size(if (i == scelto) 9.dp else 6.dp).clip(RoundedCornerShape(2.dp)).background(if (i == scelto) acceso else spento.copy(alpha = 0.55f))) }
    }
}

/**
 * Per le schermate che hanno già le loro linguette: scorrendo col dito a sinistra si va alla linguetta dopo, a destra a quella prima.
 * [ordine] = i numeri delle linguette da sinistra a destra. Elenchi e cursori che scorrono di lato continuano a funzionare.
 */
fun Modifier.sfoglia(ordine: List<Int>, scelta: Int, onScelta: (Int) -> Unit): Modifier = this.pointerInput(ordine, scelta) {
    var strada = 0f
    detectHorizontalDragGestures(
        onDragStart = { strada = 0f }, onDragCancel = { strada = 0f },
        onDragEnd = { val nuova = Sfoglio.dopo(ordine, scelta, strada, 56.dp.toPx()); if (nuova != scelta) onScelta(nuova) }
    ) { _, quanto -> strada += quanto }
}
