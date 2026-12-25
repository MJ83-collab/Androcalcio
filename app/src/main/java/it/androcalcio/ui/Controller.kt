package it.androcalcio.ui

import android.content.Context
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Window
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.dp
import it.androcalcio.engine.Comandi
import it.androcalcio.engine.Comandi.Tasto
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Controller via Bluetooth o cavo (Luna, Xbox e gli altri che Android riconosce come gamepad). Traduce tasti, grilletti e leve;
 * chi è a schermo si mette in ascolto. Le regole e i comandi di partenza sono in engine/Comandi.
 */
object Controller {
    /** Nome dell'ultimo controller usato; [inUso] = si sta giocando col controller (un tocco sullo schermo torna ai tasti a video). */
    var nome by mutableStateOf<String?>(null); private set
    var inUso by mutableStateOf(false)
    var mappa by mutableStateOf(Comandi.FC27); private set
    /** Leve -1..1: x a destra, y in giù. */
    var lx = 0f; private set
    var ly = 0f; private set
    var rx = 0f; private set
    var ry = 0f; private set

    /** Chi ascolta: l'ultimo arrivato per primo. [tutto] = prende ogni comando (giocata, scelta del tasto): i menu sotto stanno fermi. */
    class Ascolto(val tutto: Boolean, val su: (Tasto, Boolean) -> Boolean)
    private val ascolti = ArrayList<Ascolto>()
    fun ascolta(a: Ascolto) { ascolti += a }
    fun smetti(a: Ascolto) { ascolti -= a }
    private val giu = HashSet<Tasto>()

    fun carica(ctx: Context) { mappa = Comandi.decode(ctx.getSharedPreferences("androcalcio", 0).getString("comandi_pad", null)) }
    fun imposta(ctx: Context, m: Map<Comandi.Azione, Comandi.Combo>) { mappa = m; ctx.getSharedPreferences("androcalcio", 0).edit().putString("comandi_pad", Comandi.encode(m)).apply() }

    /** Controller collegati adesso. */
    fun collegati(): List<String> = InputDevice.getDeviceIds().toList().mapNotNull { InputDevice.getDevice(it) }
        .filter { !it.isVirtual && (it.sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD || it.sources and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK) }.map { it.name }.distinct()

    private fun traduci(k: Int): Tasto? = when (k) {
        KeyEvent.KEYCODE_BUTTON_A -> Tasto.A; KeyEvent.KEYCODE_BUTTON_B -> Tasto.B; KeyEvent.KEYCODE_BUTTON_X -> Tasto.X; KeyEvent.KEYCODE_BUTTON_Y -> Tasto.Y
        KeyEvent.KEYCODE_BUTTON_L1 -> Tasto.LB; KeyEvent.KEYCODE_BUTTON_R1 -> Tasto.RB; KeyEvent.KEYCODE_BUTTON_L2 -> Tasto.LT; KeyEvent.KEYCODE_BUTTON_R2 -> Tasto.RT
        KeyEvent.KEYCODE_BUTTON_THUMBL -> Tasto.L3; KeyEvent.KEYCODE_BUTTON_THUMBR -> Tasto.R3
        KeyEvent.KEYCODE_BUTTON_START -> Tasto.MENU; KeyEvent.KEYCODE_BUTTON_SELECT -> Tasto.VISTA
        KeyEvent.KEYCODE_DPAD_UP -> Tasto.SU; KeyEvent.KEYCODE_DPAD_DOWN -> Tasto.GIU; KeyEvent.KEYCODE_DPAD_LEFT -> Tasto.SINISTRA; KeyEvent.KEYCODE_DPAD_RIGHT -> Tasto.DESTRA
        else -> null
    }

    private fun manda(t: Tasto, premuto: Boolean): Boolean {
        if (premuto == (t in giu)) return ascolti.lastOrNull()?.tutto == true      // grilletti: alcuni controller li mandano due volte, come tasto e come leva
        if (premuto) giu += t else giu -= t
        for (a in ascolti.toList().asReversed()) { if (a.su(t, premuto) || a.tutto) return true }
        return false
    }

    /** true = usato qui, non va ai menu. */
    fun tasto(ev: KeyEvent): Boolean {
        val daPad = ev.isFromSource(InputDevice.SOURCE_GAMEPAD) || ev.isFromSource(InputDevice.SOURCE_JOYSTICK) || KeyEvent.isGamepadButton(ev.keyCode)
        val t = traduci(ev.keyCode) ?: return false
        if (!daPad && ev.device?.let { it.sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD } != true) return false
        nome = ev.device?.name ?: nome; inUso = true
        return when (ev.action) {
            KeyEvent.ACTION_DOWN -> if (ev.repeatCount > 0) ascolti.lastOrNull()?.tutto == true else manda(t, true)
            KeyEvent.ACTION_UP -> manda(t, false)
            else -> false
        }
    }

    fun movimento(ev: MotionEvent): Boolean {
        if (!ev.isFromSource(InputDevice.SOURCE_JOYSTICK) || ev.action != MotionEvent.ACTION_MOVE) return false
        val dev = ev.device
        fun asse(vararg a: Int) = a.maxByOrNull { abs(ev.getAxisValue(it)) }?.let { ev.getAxisValue(it) } ?: 0f
        fun c(asse: Int) = dev?.getMotionRange(asse, ev.source) != null
        val s = Comandi.leva(ev.getAxisValue(MotionEvent.AXIS_X), ev.getAxisValue(MotionEvent.AXIS_Y))
        // leva destra: Z e RZ quasi sempre; RX e RY su qualche controller
        val conZ = c(MotionEvent.AXIS_Z) && c(MotionEvent.AXIS_RZ)
        val d = if (conZ) Comandi.leva(ev.getAxisValue(MotionEvent.AXIS_Z), ev.getAxisValue(MotionEvent.AXIS_RZ), 0.25f) else Comandi.leva(ev.getAxisValue(MotionEvent.AXIS_RX), ev.getAxisValue(MotionEvent.AXIS_RY), 0.25f)
        lx = s.first; ly = s.second; rx = d.first; ry = d.second
        val lt = asse(MotionEvent.AXIS_LTRIGGER, MotionEvent.AXIS_BRAKE); val rt = asse(MotionEvent.AXIS_RTRIGGER, MotionEvent.AXIS_GAS)
        val hx = ev.getAxisValue(MotionEvent.AXIS_HAT_X); val hy = ev.getAxisValue(MotionEvent.AXIS_HAT_Y)
        if (abs(lx) + abs(ly) + abs(rx) + abs(ry) + lt + rt + abs(hx) + abs(hy) > 0.2f) { inUso = true; nome = dev?.name ?: nome }
        fun soglia(t: Tasto, v: Float) { if (v > 0.45f && t !in giu) manda(t, true) else if (v < 0.25f && t in giu) manda(t, false) }
        if (c(MotionEvent.AXIS_LTRIGGER) || c(MotionEvent.AXIS_BRAKE)) soglia(Tasto.LT, lt)
        if (c(MotionEvent.AXIS_RTRIGGER) || c(MotionEvent.AXIS_GAS)) soglia(Tasto.RT, rt)
        val tutto = ascolti.lastOrNull()?.tutto == true
        if (tutto && c(MotionEvent.AXIS_HAT_X)) { soglia(Tasto.DESTRA, hx); soglia(Tasto.SINISTRA, -hx); soglia(Tasto.GIU, hy); soglia(Tasto.SU, -hy) }
        return tutto      // altrimenti Android usa croce e leva per muoversi nei menu
    }

    /** Le finestre sopra la partita ricevono da sole tasti e leve: si aggancia anche lì. */
    class Finestra(private val sotto: Window.Callback) : Window.Callback by sotto {
        override fun dispatchKeyEvent(event: KeyEvent): Boolean = tasto(event) || sotto.dispatchKeyEvent(event)
        override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean = movimento(event) || sotto.dispatchGenericMotionEvent(event)
    }
}

/** Finché è a schermo, [su] riceve i tasti premuti e rilasciati (true = usato). */
@Composable
fun AscoltaController(tutto: Boolean = false, su: (Tasto, Boolean) -> Boolean) {
    val ora by rememberUpdatedState(su)
    DisposableEffect(tutto) { val a = Controller.Ascolto(tutto) { t, g -> ora(t, g) }; Controller.ascolta(a); onDispose { Controller.smetti(a) } }
}

/** Col controller nei menu la voce scelta ha un bordo giallo ben visibile; al tocco resta l'effetto di sempre. */
class BordoController(private val base: IndicationNodeFactory) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = Insieme(base.create(interactionSource), Bordo(interactionSource))
    override fun equals(other: Any?) = other is BordoController && other.base == base
    override fun hashCode() = base.hashCode() * 31 + 7
    private class Insieme(a: DelegatableNode, b: DelegatableNode) : DelegatingNode() { init { delegate(a); delegate(b) } }
    private class Bordo(private val s: InteractionSource) : Modifier.Node(), DrawModifierNode {
        private var acceso = false
        override fun onAttach() { coroutineScope.launch { var n = 0
            s.interactions.collect { i -> if (i is FocusInteraction.Focus) n++ else if (i is FocusInteraction.Unfocus) n--
                val v = n > 0; if (v != acceso) { acceso = v; invalidateDraw() } } } }
        override fun ContentDrawScope.draw() {
            drawContent()
            if (acceso && Controller.inUso) { val w = 3.dp.toPx(); drawRoundRect(Color(0xFFFFD600), Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(4.dp.toPx()), style = Stroke(w)) }
        }
    }
}
