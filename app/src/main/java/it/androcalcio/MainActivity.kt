package it.androcalcio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import it.androcalcio.ui.AndrocalcioApp
import it.androcalcio.ui.theme.AC
import it.androcalcio.ui.theme.AndrocalcioTheme

class MainActivity : ComponentActivity() {
    private val vm: AndrocalcioViewModel by viewModels()

    /** In background la partita live si ferma da sola: niente CPU né batteria consumate a schermo spento. */
    override fun onStop() {
        super.onStop()
        vm.setLivePaused(true)
    }

    /** Controller (25/12): prima chi è a schermo, poi i menu. A = tocca la voce scelta. */
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (it.androcalcio.ui.Controller.tasto(event)) return true
        if (event.keyCode == android.view.KeyEvent.KEYCODE_BUTTON_A) {
            super.dispatchKeyEvent(android.view.KeyEvent(event.downTime, event.eventTime, event.action, android.view.KeyEvent.KEYCODE_DPAD_CENTER, event.repeatCount)); return true
        }
        return super.dispatchKeyEvent(event)
    }
    override fun dispatchGenericMotionEvent(ev: android.view.MotionEvent): Boolean = it.androcalcio.ui.Controller.movimento(ev) || super.dispatchGenericMotionEvent(ev)
    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean { it.androcalcio.ui.Controller.inUso = false; return super.dispatchTouchEvent(ev) }

    /** Schermo intero: barre di sistema nascoste (in alto ora e batteria, in basso tasti e icone); si vedono un momento trascinando dal bordo. */
    private fun schermoIntero() {
        // Il contenuto arriva fino ai bordi dello schermo (anche sotto la barra delle app dei tablet) e si estende sotto l'eventuale notch
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars())
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) schermoIntero()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        it.androcalcio.ui.UltimoErrore.installa(this)
        // v0.7: una volta sola si torna al tema PC Calcio 7; poi la scelta in Opzioni vale (manga resta disponibile)
        val pr = getSharedPreferences("androcalcio", 0)
        if (!pr.getBoolean("tema_v07", false)) pr.edit().putInt("tema_scelto", AC.PREFERENZA_PREDEFINITA).putBoolean("tema_nero", false).putBoolean("tema_v07", true).apply()
        AC.tema = AC.daPreferenza(pr.getInt("tema_scelto", if (pr.getBoolean("tema_nero", false)) 1 else AC.PREFERENZA_PREDEFINITA))
        it.androcalcio.ui.Vista3D.carica(this)
        it.androcalcio.ui.StilePartita.carica(this)
        it.androcalcio.ui.Cappellino.carica(this)
        it.androcalcio.ui.Telecamera.carica(this)
        it.androcalcio.ui.Lingua.carica(this)
        it.androcalcio.ui.Grafica.carica(this)
        it.androcalcio.ui.EffettiScelti.carica(this)
        it.androcalcio.ui.Controller.carica(this)
        schermoIntero()
        setContent {
            AndrocalcioTheme {
                // Schermo intero, ma niente sotto il foro della fotocamera dei telefoni (sui tablet di solito non c'è)
                androidx.compose.foundation.layout.Box(
                    androidx.compose.ui.Modifier.windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.displayCutout)
                ) {
                    val base = androidx.compose.foundation.LocalIndication.current
                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.LocalIndication provides
                        ((base as? androidx.compose.foundation.IndicationNodeFactory)?.let { b -> it.androcalcio.ui.BordoController(b) } ?: base)) { it.androcalcio.ui.AdattaSchermo { AndrocalcioApp() } }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) it.androcalcio.ui.components.Officina83K.svuota()
    }
}
