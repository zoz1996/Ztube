package iq.zaid.laqta;
import android.graphics.*;
import android.view.*;
import android.animation.*;
import android.view.animation.LinearInterpolator;
class Vinyl extends View {
 final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
 final ObjectAnimator motor;
 Shader shine;
 Palette theme;
 void tint(Palette p){
  theme=p;int base=0xff141418;
  int hue=p.id==3?0xff919197:p.accent;
  shine=new SweepGradient(0,0,new int[]{base,Palette.mix(base,hue,65),base,0xff09090c,Palette.mix(base,hue,48),base,base},new float[]{0,.12f,.22f,.48f,.64f,.78f,1});
  invalidate();
 }
 Vinyl(Main a){
  super(a);tint(a.theme);motor=ObjectAnimator.ofFloat(this,"rotation",0,360);motor.setDuration(6800);motor.setInterpolator(new LinearInterpolator());motor.setRepeatCount(ValueAnimator.INFINITE);
  setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
 }
 void spin(boolean on){
  if(on){if(motor.isPaused())motor.resume();else if(!motor.isStarted())motor.start();}
  else if(motor.isRunning())motor.pause();
 }
 protected void onDetachedFromWindow(){motor.cancel();super.onDetachedFromWindow();}
 void circle(Canvas c,float r,int color){ink.setColor(color);c.drawCircle(0,0,r,ink);}
 protected void onDraw(Canvas c){
  float r=Math.min(getWidth(),getHeight())/2f;c.translate(getWidth()/2f,getHeight()/2f);c.scale(r/100,r/100);
  ink.setStyle(Paint.Style.FILL);circle(c,99,theme.track);ink.setShader(shine);c.drawCircle(0,0,95,ink);ink.setShader(null);
  ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(1.3f);for(int i=43;i<95;i+=6)circle(c,i,0x40ffffff);
  ink.setStyle(Paint.Style.FILL);circle(c,39,theme.onAccent);circle(c,34,theme.accent);
  ink.setColor(Palette.mix(theme.accent,theme.onAccent,50));c.drawArc(-34,-34,34,34,200,130,true,ink);circle(c,10,theme.onAccent);circle(c,5,theme.accent);
  ink.setColor(theme.onAccent);c.drawCircle(0,-22,4,ink);
 }
}
