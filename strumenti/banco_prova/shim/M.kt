@file:Suppress("UNUSED_PARAMETER","unused")
package android.graphics
class Bitmap(val b:java.awt.image.BufferedImage){enum class Config{ARGB_8888};companion object{fun createBitmap(c:IntArray,w:Int,h:Int,k:Config):Bitmap{val b=java.awt.image.BufferedImage(w,h,2);b.setRGB(0,0,w,h,c,0,w);return Bitmap(b)}}}
