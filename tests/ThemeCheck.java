package iq.zaid.laqta;
class ThemeCheck {
 static double lin(int n){double v=(n&255)/255.;return v<0.04045?v/12.92:Math.pow((v+.055)/1.055,2.4);}
 static double l(int c){return .2126*lin(c>>16)+.7152*lin(c>>8)+.0722*lin(c)+.05;}
 static double check(int a,int b){double v=l(a)/l(b);return Math.max(v,1/v);}
 public static void main(String[] args){
  for(int id=0;id<6;id++)for(boolean dark:new boolean[]{false,true}){
   Palette p=new Palette(id,dark);
   double min=check(p.accent,p.onAccent);
   for(int bg:new int[]{p.card,p.body,p.highlight})for(int fg:new int[]{p.ink,p.secondary})min=Math.min(min,check(bg,fg));
   min=Math.min(min,check(p.track,p.player));
   min=Math.min(min,check(p.track,Palette.mix(p.player,p.night?0xff000000:p.onAccent,7)));
   System.out.printf("%d %b %.2f%n",id,dark,min);assert min>=4.5;
  }
 }
}
