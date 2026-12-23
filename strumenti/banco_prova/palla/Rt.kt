package androidx.compose.runtime
import kotlin.reflect.KProperty
class S<T>(var value:T){ operator fun getValue(a:Any?,p:KProperty<*>)=value; operator fun setValue(a:Any?,p:KProperty<*>,v:T){value=v} }
fun <T> mutableStateOf(v:T)=S(v)
fun mutableFloatStateOf(v:Float)=S(v)
