package it.androcalcio.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** Altezza (dp) sotto cui un telefono steso ha poco spazio in verticale. */
private const val ALTEZZA_COMODA = 470

/** Telefono in orizzontale (26/12, foto di Marco): largo ma basso. I tablet no. */
@Composable
internal fun schermoBasso(): Boolean = LocalConfiguration.current.let { it.orientation == Configuration.ORIENTATION_LANDSCAPE && it.screenHeightDp < ALTEZZA_COMODA }

/** Col telefono steso tutto si disegna un po' più piccolo: ogni schermata guadagna circa un quinto di spazio in altezza. */
@Composable
internal fun AdattaSchermo(contenuto: @Composable () -> Unit) {
    val c = LocalConfiguration.current; val d = LocalDensity.current
    val k = if (schermoBasso()) (c.screenHeightDp / ALTEZZA_COMODA.toFloat()).coerceIn(0.80f, 1f) else 1f
    CompositionLocalProvider(LocalDensity provides if (k == 1f) d else Density(d.density * k, d.fontScale.coerceAtMost(1.15f))) { contenuto() }
}
