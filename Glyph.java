package iq.zaid.laqta;
import android.graphics.*;
import android.graphics.drawable.Drawable;
class Glyph extends Drawable {
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 final String name;
 final int size;
 Glyph(Main a,String n,int dp,int color){size=a.d(dp);name=n;p.setColor(color);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
 public int getIntrinsicWidth(){return size;}
 public int getIntrinsicHeight(){return size;}
 public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
 public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 void line(Canvas c,float x,float y,float x2,float y2){c.drawLine(x,y,x2,y2,p);}
 public void draw(Canvas c){
  Rect r=getBounds();c.save();c.translate(r.left,r.top);c.scale(r.width()/24f,r.height()/24f);p.setStrokeWidth(2);p.setStyle(Paint.Style.STROKE);
  switch(name){
   case "wave":p.setStrokeWidth(3);for(int i=0;i<5;i++){int h=new int[]{3,7,10,5,2}[i];line(c,2+i*5,12-h,2+i*5,12+h);}break;
   case "gear":c.drawCircle(12,12,7.3f,p);c.drawCircle(12,12,2.5f,p);p.setStrokeWidth(3);for(int i=0;i<8;i++){line(c,12,3,12,4);c.rotate(45,12,12);}break;
   case "search":c.drawCircle(10,10,6.8f,p);line(c,15,15,21,21);break;
   case "more":p.setStyle(Paint.Style.FILL);for(int i=5;i<=19;i+=7)c.drawCircle(12,i,1.8f,p);break;
   case "close":line(c,6,6,18,18);line(c,18,6,6,18);break;
   case "pause":p.setStrokeWidth(4);line(c,8,5,8,19);line(c,16,5,16,19);break;
   default:
    if(name.equals("prev"))c.scale(-1,1,12,12);
    if(!name.equals("play")){line(c,19,5,19,19);c.translate(-2,0);}
    Path path=new Path();path.moveTo(7,5);path.lineTo(18,12);path.lineTo(7,19);path.close();p.setStyle(Paint.Style.FILL_AND_STROKE);c.drawPath(path,p);
  }c.restore();
 }
}
