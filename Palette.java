package iq.zaid.laqta;
final class Palette {
 static final String[] names={"أبيض","أحمر","أخضر","أسود","بنفسجي","أصفر"};
 static final int[] colors={0xffffffff,0xffbd2038,0xff08764d,0xff060607,0xff7034bc,0xffffd332};
 static final int[] deep={0xff424751,0xffa11730,0xff056341,0xff111114,0xff5e299f,0xff745000};
 static final int[] light={0xffffffff,0xffffa3aa,0xff7ce5b0,0xffe4e4ea,0xffd4b4ff,0xffffdf59};
 final int id,accent,onAccent,body,card,ink,secondary,highlight,edge,player,track;
 final boolean night;
 Palette(int choice,boolean dark){
  id=choice>=0&&choice<6?choice:4;night=dark;
  accent=colors[id];onAccent=id==0||id==5?0xff191620:0xffffffff;
  ink=dark?0xfff8f8fb:0xff191923;secondary=dark?light[id]:deep[id];
  body=dark?0xff0d0d12:mix(0xfff4f5f8,accent,5);
  card=dark?0xff202027:0xffffffff;
  highlight=mix(card,accent,dark?14:10);
  edge=dark?0xff797a86:0xffa1a2ae;
  player=dark?mix(0xff111116,accent,20):accent;
  track=dark?light[id]:onAccent;
 }
 static int mix(int a,int b,int pct){
  int v=0xff000000;
  for(int shift=0;shift<=16;shift+=8)v|=((((a>>shift)&255)*(100-pct)+((b>>shift)&255)*pct)/100)<<shift;
  return v;
 }
}
