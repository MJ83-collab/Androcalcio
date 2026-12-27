package it.androcalcio.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player

/** Mezze stelle del potenziale stimato dal tuo staff per un giocatore (null = nessuna stima). Fornito dalla radice dell'app. */
val LocalPotenzialeStimato = compositionLocalOf<(Player) -> Int?> { { null } }

/**
 * Stelle di un giocatore: piene = abilità attuale, vuote fino al potenziale stimato dal tuo staff, oltre niente.
 * Il potenziale vero resta nascosto; senza stima (nessun rapporto o nessun vice) si vedono solo le piene.
 */
@Composable
fun StelleGiocatore(p: Player, dimensione: TextUnit = 12.sp, colore: Color, modifier: Modifier = Modifier) {
    val pot = LocalPotenzialeStimato.current(p)
    Stelle(((p.overall + 10) / 10).coerceIn(0, 10), dimensione, colore, modifier, vuoteFino = pot ?: 0)
}
