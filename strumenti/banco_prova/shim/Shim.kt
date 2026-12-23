@file:Suppress("UNUSED_PARAMETER","unused")
package androidx.compose.ui.geometry
data class Offset(val x:Float,val y:Float){ operator fun plus(o:Offset)=Offset(x+o.x,y+o.y); operator fun minus(o:Offset)=Offset(x-o.x,y-o.y); operator fun times(k:Float)=Offset(x*k,y*k); fun getDistance()=kotlin.math.hypot(x,y); companion object{val Zero=Offset(0f,0f)} }
data class Size(val width:Float,val height:Float){val minDimension get()=minOf(width,height); companion object{val Zero=Size(0f,0f)}}
data class CornerRadius(val x:Float,val y:Float=x)
