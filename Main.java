package iq.zaid.laqta;
import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.provider.MediaStore;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.system.Os;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;

public class Main extends Activity {
 LibraryView library;
 protected void onResume(){super.onResume();library.resume();}
 protected void onPause(){library.pause();super.onPause();}
 public void onBackPressed(){if(!library.music)library.show(true);else if(library.favoritesOnly)library.choose(false);else super.onBackPressed();}
 public void onRequestPermissionsResult(int n,String[] p,int[] r){super.onRequestPermissionsResult(n,p,r);if(n==42)library.scan();}
 Palette theme;
 void style(TextView v,boolean active){
  GradientDrawable shape=bg(active?theme.accent:theme.card);
  if(active)shape.setStroke(d(2),theme.id==0||theme.id==3?theme.edge:theme.accent);
  v.setBackground(shape);v.setTextColor(active?theme.onAccent:theme.secondary);
 }
 void recolor(Palette p){
  theme=p;navy=p.ink;white=p.card;teal=p.secondary;pale=p.highlight;
  int flags=p.night?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
  getWindow().getDecorView().setSystemUiVisibility(flags);
  getWindow().setStatusBarColor(p.body);getWindow().setNavigationBarColor(p.body);
  for(int i=0;i<box.getChildCount();i++){
   View v=box.getChildAt(i);
   if(v instanceof TextView)((TextView)v).setTextColor("accent".equals(v.getTag())?teal:navy);
  }
  input.setBackground(bg(white));input.setHintTextColor(teal);
  for(TextView t:new TextView[]{paste,open}){t.setBackground(bg(pale));t.setTextColor(teal);}
  style(go,true);select(selected);library.recolor();
 }
 int navy=0xff102641, teal=0xff007568, pale=0xffe1f5ef, white=0xffffffff;
 LinearLayout box; EditText input; TextView state,go,open,paste;
 TextView[] choices=new TextView[4]; String[] formats={"MP4","MKV","MP3","M4A"};
 int selected; volatile boolean busy,cancel; volatile Process job; Uri saved; String mime;
 int d(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(16));return g;}
 void add(LinearLayout root,View v,int h,int margin){
 LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(root==box?-1:0,h<0?h:d(h),root==box?0:1);
 p.topMargin=d(margin);if(root!=box)p.setMargins(d(2),0,d(2),0);root.addView(v,p);}
 TextView label(String s,int size,int color,int gap){
 TextView t=new TextView(this);if(color==teal)t.setTag("accent");t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);add(box,t,-2,gap);return t;}
 TextView button(LinearLayout root,String s,int gap,View.OnClickListener action){
 TextView t=new TextView(this);t.setText(s);t.setTextSize(16);t.setTypeface(null,1);t.setGravity(Gravity.CENTER);t.setBackground(bg(pale));t.setTextColor(teal);t.setOnClickListener(action);add(root,t,54,gap);return t;}
 void select(int n){selected=n;for(int i=0;i<4;i++){style(choices[i],i==n);}}
 public void onCreate(Bundle b){
 super.onCreate(b);theme=new Palette(getPreferences(0).getInt("theme",4),getPreferences(0).getBoolean("night",false)); ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xfff2f6fa);scroll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
 getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
 box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(d(20),d(22),d(20),d(28));scroll.addView(box);library=new LibraryView(this,scroll);
 label("تنزيل جديد",25,navy,0).setTypeface(null,1);
 label("الصق رابط المقطع، ثم اختر الصيغة",15,teal,3);
 
 input=new EditText(this);input.setBackground(bg(white));input.setPadding(d(14),0,d(14),0);input.setHint("ألصق الرابط هنا");input.setTextColor(navy);input.setHintTextColor(0xff637589);input.setSingleLine();input.setTextDirection(View.TEXT_DIRECTION_LTR);input.setTextSize(16);input.setInputType(17);add(box,input,62,18);
 paste=button(box,"لصق من الحافظة",8,v->{ClipboardManager c=getSystemService(ClipboardManager.class);ClipData clip=c.getPrimaryClip();if(clip!=null&&clip.getItemCount()>0)fill(clip.getItemAt(0).getText());else state.setText("الحافظة فارغة");});
 label("فيديو  MP4 أو MKV     •     صوت  MP3 أو M4A",14,navy,24);
 LinearLayout row=new LinearLayout(this);add(box,row,54,10);
 for(int i=0;i<4;i++){final int n=i;choices[i]=button(row,formats[i],0,v->{if(!busy)select(n);});}select(0);
 go=button(box,"تحميل المقطع",20,v->{if(busy){cancel=true;Process p=job;if(p!=null)p.destroy();go.setText("جارٍ الإلغاء…");}else start();});go.setBackground(bg(teal));go.setTextColor(white);
 state=label("يُحفظ الملف في التنزيلات ضمن مجلد Ztube",15,navy,14);
 open=button(box,"فتح الملف",8,v->{try{startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(saved,mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}catch(Exception e){state.setText("افتح الملف من مجلد التنزيلات بمشغّل متوافق.");}});open.setVisibility(View.GONE);
 label("إنستغرام • فيسبوك • يوتيوب • تيك توك • إكس • سناب Spotlight",14,teal,26);
 label("للمقاطع العامة المسموح لك بحفظها. قد تقيّد المنصة التحميل دون حساب.",14,0xff536578,8);
 label("إعداد زيد خالد الصفار  \u2066@2026\u2069",14,teal,18).setGravity(Gravity.CENTER);
 recolor(theme);
 if(b!=null){library.deleting=b.getParcelable("deleting");library.editUri=b.getParcelable("rename");library.newName=b.getString("name");library.show(b.getBoolean("music",true));library.choose(b.getBoolean("fav"));}
 else share(getIntent());
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putParcelable("deleting",library.deleting);b.putParcelable("rename",library.editUri);b.putString("name",library.newName);b.putBoolean("music",library.music);b.putBoolean("fav",library.favoritesOnly);}
 protected void onActivityResult(int code,int status,Intent data){super.onActivityResult(code,status,data);library.result(code,status);}
 void share(Intent i){if(!Intent.ACTION_SEND.equals(i.getAction()))library.show(true);if(Intent.ACTION_SEND.equals(i.getAction()))library.show(false);if(!busy&&Intent.ACTION_SEND.equals(i.getAction()))fill(i.getCharSequenceExtra(Intent.EXTRA_TEXT));}
 protected void onNewIntent(Intent i){super.onNewIntent(i);share(i);}
 static String link(String s){
 Matcher m=Pattern.compile("(?i)https?://[^\\s<>\\\"،]+").matcher(s);
 while(m.find()){String x=m.group().replaceFirst("[.,!?)]+$","");try{
 java.net.URI u=new java.net.URI(x);String h=u.getHost().toLowerCase(Locale.US);
 if(u.getUserInfo()!=null||u.getPort()!=-1||u.getPath().length()<2)continue;
 for(String a:"instagram.com instagr.am facebook.com fb.watch fb.com fb.me youtube.com youtu.be tiktok.com snapchat.com snap.com x.com twitter.com t.co".split(" "))if(h.equals(a)||h.endsWith("."+a))return x.replaceFirst("(?i)^http:","https:");
 }catch(Exception ignored){}}
 return "";}
 void fill(CharSequence s){String x=link(String.valueOf(s));input.setText(x);state.setText(x.isEmpty()?"لم أجد رابط مقطع من المنصات المدعومة.":"اختر الصيغة واضغط تحميل.");open.setVisibility(View.GONE);}
 void start(){
 String x=link(input.getText().toString());if(x.isEmpty()){state.setText("أدخل رابط مشاركة كامل يبدأ بـ https://");return;}
 busy=true;cancel=false;input.setEnabled(false);paste.setEnabled(false);open.setVisibility(View.GONE);go.setText("إلغاء التحميل");state.setText("جارٍ تجهيز التحميل…");getWindow().addFlags(128);
 String fmt=formats[selected].toLowerCase(Locale.US);
 new Thread(()->{String result;
 try{download(x,fmt);result="تم الحفظ في التنزيلات / Ztube";}
 catch(Exception e){result=cancel?"أُلغي التحميل":e instanceof Failure?e.getMessage():"تعذّر تجهيز الملف. تحقق من المساحة المتاحة وأعد المحاولة.";}
 final String note=result;runOnUiThread(()->{if(saved!=null&&library.music)library.scan();busy=false;go.setText("تحميل المقطع");input.setEnabled(true);paste.setEnabled(true);state.setText(note);open.setVisibility(saved==null?View.GONE:View.VISIBLE);getWindow().clearFlags(128);});
 }).start();}
 static class Failure extends IOException{Failure(String s){super(s);}}
 void check()throws IOException{if(cancel)throw new IOException();}
 void copy(InputStream in,OutputStream out)throws IOException{byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1){check();out.write(buf,0,n);}}
 void clear(File f){File[] kids=f.listFiles();if(kids!=null)for(File k:kids)clear(k);f.delete();}
 void init(File base)throws Exception{
 if(new File(base,"ready").exists())return;
 clear(base);base.mkdirs();
 for(String name:new String[]{"python","ffmpeg"}){
 File dir=new File(base,name);
 try(ZipInputStream z=new ZipInputStream(getAssets().open("lib"+name+".zip.so"))){
 ZipEntry e;while((e=z.getNextEntry())!=null){File f=new File(dir,e.getName());if(!f.getCanonicalPath().startsWith(dir.getCanonicalPath()+"/"))throw new IOException();
 if(e.isDirectory()){f.mkdirs();continue;}f.getParentFile().mkdirs();try(OutputStream o=new FileOutputStream(f)){copy(z,o);}}}
 try(BufferedReader r=new BufferedReader(new InputStreamReader(getAssets().open(name+".links")))){String l;while((l=r.readLine())!=null){String[] t=l.split(" ",2);File f=new File(dir,t[0]);f.delete();Os.symlink(t[1],f.getPath());}}
 }
 try(InputStream in=getAssets().open("yt-dlp");OutputStream o=new FileOutputStream(new File(base,"yt-dlp"))){copy(in,o);}
 new File(base,"ready").createNewFile();}
 void status(String s){runOnUiThread(()->state.setText(s));}
 void download(String url,String fmt)throws Exception{
 saved=null;File base=new File(getFilesDir(),"runtime1"),tmp=new File(getCacheDir(),"work");clear(tmp);tmp.mkdirs();
 try{
 init(base);check();status("جارٍ قراءة رابط المقطع…");
 String bin=getApplicationInfo().nativeLibraryDir+"/",home=base+"/python/usr";
 List<String> a=new ArrayList<>(Arrays.asList(bin+"libpython.so",base+"/yt-dlp","--ignore-config","--no-playlist","--playlist-items","1","--no-cache-dir","--socket-timeout","20","--retries","2","--no-colors","--newline","--progress","--progress-delta","0.5","--js-runtimes","quickjs:"+bin+"libqjs.so","--ffmpeg-location",bin+"libffmpeg.so","-o",tmp+"/clip.%(ext)s"));
 if(fmt.startsWith("mp3")||fmt.equals("m4a"))Collections.addAll(a,"-f","ba/b","-x","--audio-format",fmt,"--audio-quality","192K");
 else Collections.addAll(a,"-t",fmt,"-f","bv*+ba/b");
 Collections.addAll(a,"--no-simulate","--print-to-file","before_dl:%(title)j",tmp+"/title.json","--",url);
 ProcessBuilder pb=new ProcessBuilder(a).directory(tmp).redirectErrorStream(true);
 Map<String,String> env=pb.environment();env.put("LD_LIBRARY_PATH",home+"/lib:"+base+"/ffmpeg/usr/lib:"+bin);env.put("PYTHONHOME",home);env.put("SSL_CERT_FILE",home+"/etc/tls/cert.pem");env.put("HOME",base.getPath());env.put("TMPDIR",tmp.getPath());env.put("PYTHONUTF8","1");env.put("PYTHONDONTWRITEBYTECODE","1");
 job=pb.start();if(cancel)job.destroy();StringBuilder log=new StringBuilder();Pattern percent=Pattern.compile("[0-9.]+%");
 try(BufferedReader r=new BufferedReader(new InputStreamReader(job.getInputStream()))){String l;while((l=r.readLine())!=null){check();log.append(l);if(log.length()>16000)log.delete(0,8000);Matcher m=percent.matcher(l);if(l.startsWith("[download]")&&m.find())status("جارٍ التحميل  "+m.group());else if(l.matches("^\\[(ExtractAudio|Merger|VideoRemuxer).*"))status("جارٍ تحويل الملف…");}}
 int code=job.waitFor();job=null;check();File file=new File(tmp,"clip."+fmt);
 if(code!=0||file.length()==0){String s=log.toString().toLowerCase(Locale.US);
 throw new Failure(s.matches(".*(login|log in|sign in|private|cookies).*")?"المنصة تطلب تسجيل دخول أو تقيّد الوصول لهذا المقطع.":s.contains("unsupported url")?"الرابط غير مدعوم. جرّب رابط المقطع الأصلي.":s.contains("timed out")?"انتهت مهلة الاتصال. تحقق من الإنترنت.":"تعذّر تحميل المقطع. جرّب رابطاً عاماً آخر أو صيغة أخرى.");}
 status("جارٍ الحفظ…");mime=fmt.equals("mp3")?"audio/mpeg":fmt.equals("m4a")?"audio/mp4":fmt.equals("mkv")?"video/x-matroska":"video/mp4";
 String original="";
 try(BufferedReader reader=new BufferedReader(new InputStreamReader(new FileInputStream(new File(tmp,"title.json")),"UTF-8"))){
  Object value=new org.json.JSONTokener(reader.readLine()).nextValue();
  if(value instanceof String)original=Names.safe((String)value);
 }catch(Exception ignored){}
 if(original.isEmpty()||original.equals("NA"))original=(mime.startsWith("audio")?"صوت ":"فيديو ")+new java.text.SimpleDateFormat("yyyy-MM-dd HH-mm-ss",Locale.US).format(new Date());
 ContentResolver cr=getContentResolver();ContentValues cv=new ContentValues();cv.put("_display_name",original+"."+fmt);cv.put("mime_type",mime);cv.put("relative_path","Download/Ztube");cv.put("is_pending",1);
 Uri u=cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);if(u==null)throw new IOException();
 try{try(InputStream in=new FileInputStream(file);OutputStream out=cr.openOutputStream(u)){copy(in,out);}check();cv.clear();cv.put("is_pending",0);if(cr.update(u,cv,null,null)!=1)throw new IOException();saved=u;}finally{if(saved==null)cr.delete(u,null,null);}
 }finally{if(job!=null)job.destroy();job=null;clear(tmp);}
 }
}
