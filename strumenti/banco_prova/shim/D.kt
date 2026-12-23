@file:Suppress("UNUSED_PARAMETER","unused")
package androidx.compose.ui.graphics.drawscope
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import java.awt.*
import java.awt.geom.*
sealed class DrawStyle; object Fill:DrawStyle()
class Stroke(val width:Float=1f,val cap:StrokeCap=StrokeCap.Butt,val join:StrokeJoin=StrokeJoin.Miter,val pathEffect:Any?=null):DrawStyle()
class Ctx(val canvas:androidx.compose.ui.graphics.Canvas)
class Tr(val g:Graphics2D){fun translate(x:Float,y:Float){g.translate(x.toDouble(),y.toDouble())};fun rotate(d:Float,p:Offset){g.rotate(Math.toRadians(d.toDouble()),p.x.toDouble(),p.y.toDouble())};fun scale(x:Float,y:Float,p:Offset){g.translate(p.x.toDouble(),p.y.toDouble());g.scale(x.toDouble(),y.toDouble());g.translate(-p.x.toDouble(),-p.y.toDouble())}}
class DrawScope(val g:Graphics2D,val size:Size){
 val drawContext=Ctx(androidx.compose.ui.graphics.Canvas(android.graphics.Canvas(g))); val center=Offset(size.width/2,size.height/2)
 private fun sh(s:Shape,p:Paint,st:DrawStyle,a:Float=1f){g.paint=p;if(st is Stroke){g.stroke=BasicStroke(st.width,if(st.cap==StrokeCap.Round)1 else 0,if(st.join==StrokeJoin.Round)1 else 0);g.draw(s)}else g.fill(s)}
 fun drawRect(c:androidx.compose.ui.graphics.Color,topLeft:Offset=Offset.Zero,size:Size=this.size,alpha:Float=1f,style:DrawStyle=Fill)=sh(Rectangle2D.Float(topLeft.x,topLeft.y,size.width,size.height),c.awt(),style)
 fun drawRect(b:Brush,topLeft:Offset=Offset.Zero,size:Size=this.size,alpha:Float=1f,style:DrawStyle=Fill)=sh(Rectangle2D.Float(topLeft.x,topLeft.y,size.width,size.height),b.f(this.size.width,this.size.height),style)
 private fun el(c:Offset,r:Float)=Ellipse2D.Float(c.x-r,c.y-r,2*r,2*r)
 fun drawCircle(c:androidx.compose.ui.graphics.Color,radius:Float=size.minDimension/2,center:Offset=this.center,alpha:Float=1f,style:DrawStyle=Fill)=sh(el(center,radius),c.awt(),style)
 fun drawCircle(b:Brush,radius:Float=size.minDimension/2,center:Offset=this.center,alpha:Float=1f,style:DrawStyle=Fill)=sh(el(center,radius),b.f(size.width,size.height),style)
 fun drawOval(c:androidx.compose.ui.graphics.Color,topLeft:Offset=Offset.Zero,size:Size=this.size,alpha:Float=1f,style:DrawStyle=Fill)=sh(Ellipse2D.Float(topLeft.x,topLeft.y,size.width,size.height),c.awt(),style)
 fun drawLine(c:androidx.compose.ui.graphics.Color,start:Offset,end:Offset,strokeWidth:Float=1f,cap:StrokeCap=StrokeCap.Butt,pathEffect:Any?=null)=sh(Line2D.Float(start.x,start.y,end.x,end.y),c.awt(),Stroke(strokeWidth,cap))
 fun drawPath(p:Path,c:androidx.compose.ui.graphics.Color,alpha:Float=1f,style:DrawStyle=Fill)=sh(p.p,c.awt(),style)
 fun drawPath(p:Path,b:Brush,alpha:Float=1f,style:DrawStyle=Fill)=sh(p.p,b.f(size.width,size.height),style)
 fun drawImage(i:ImageBitmap,dstOffset:androidx.compose.ui.unit.IntOffset,dstSize:androidx.compose.ui.unit.IntSize,filterQuality:FilterQuality=FilterQuality.Low){g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,if(filterQuality==FilterQuality.None)RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR else RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(i.b,dstOffset.x,dstOffset.y,dstSize.width,dstSize.height,null)}
 fun drawPoints(l:List<Offset>,m:PointMode,c:androidx.compose.ui.graphics.Color,w:Float=1f,cap:StrokeCap=StrokeCap.Butt){g.paint=c.awt();l.forEach{g.fill(Rectangle2D.Float(it.x-w/2,it.y-w/2,w,w))}}
}
inline fun DrawScope.withTransform(t:Tr.()->Unit,f:DrawScope.()->Unit){val o=g.transform;Tr(g).t();f();g.transform=o}
inline fun DrawScope.translate(x:Float,y:Float,f:DrawScope.()->Unit){val o=g.transform;g.translate(x.toDouble(),y.toDouble());f();g.transform=o}
inline fun DrawScope.clipPath(p:Path,f:DrawScope.()->Unit){val o=g.clip;g.clip(p.p);f();g.clip=o}
