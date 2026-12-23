@file:Suppress("UNUSED_PARAMETER","unused")
package androidx.compose.ui.graphics
class ImageBitmap(val b:java.awt.image.BufferedImage){val width get()=b.width;val height get()=b.height}
enum class FilterQuality{None,Low,Medium,High}
fun android.graphics.Bitmap.asImageBitmap()=ImageBitmap(b)
