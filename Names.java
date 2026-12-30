package iq.zaid.laqta;
import java.nio.charset.StandardCharsets;
class Names {
 static String stem(String name){int dot=name.lastIndexOf('.');return dot>0?name.substring(0,dot):name;}
 static String safe(String s){
  StringBuilder out=new StringBuilder(); int bytes=0;
  for(int i=0;i<s.length();){
   int cp=s.codePointAt(i);i+=Character.charCount(cp);
   if(Character.isISOControl(cp)||"\\/:*?\"<>|".indexOf(cp)>=0)cp=' ';
   if(cp>=0x202a&&cp<=0x202e||cp>=0x2066&&cp<=0x2069)continue;
   if(out.length()==0&&(cp=='.'||cp==' '))continue;
   String unit=new String(Character.toChars(cp));bytes+=unit.getBytes(StandardCharsets.UTF_8).length;
   if(bytes>230)break;
   out.append(unit);
  }
  return out.toString().replaceAll("[. ]+$","").trim();
 }
}
