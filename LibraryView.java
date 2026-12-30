package iq.zaid.laqta;
import android.content.*;
import android.os.*;
import android.provider.MediaStore;
import android.database.Cursor;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;

class LibraryView {
 TextView settings,brand;
 Glyph playIcon,pauseIcon;
 void actions(Player.Song s){
  android.app.Dialog d=new android.app.Dialog(a);
  d.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout content=column();content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);content.setBackground(a.bg(a.white));pad(content,16,14);
  TextView caption=text(content,17,a.navy);caption.setText(s.title);caption.setMaxLines(2);caption.setEllipsize(TextUtils.TruncateAt.END);caption.setTypeface(null,1);pad(caption,0,8);
  String[] opts={"إعادة التسمية","حذف من الهاتف","إلغاء"};
  for(int i=0;i<3;i++){
   final int n=i;TextView item=text(content,16,i==1?(a.theme.night?0xffffa4aa:0xffab1332):a.teal);
   item.setText(opts[i]);item.setMinHeight(a.d(52));if(i==0)item.setBackground(a.bg(a.pale));
   item.setOnClickListener(v->{d.dismiss();if(n==0)rename(s);if(n==1)confirm(s);});
  }
  d.setContentView(content);Window w=d.getWindow();w.setGravity(Gravity.BOTTOM);w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));d.show();w.setLayout(Math.min(a.d(440),root.getWidth()-a.d(18)),-2);
 }
 LinearLayout buttons;
 ImageButton close;
 android.graphics.drawable.GradientDrawable back;
 void settingsDialog(){
  hideKeys();
  android.app.Dialog dialog=new android.app.Dialog(a);
  dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
  ScrollView sc=new ScrollView(a);LinearLayout content=column();sc.addView(content);content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);pad(content,18,18);
  TextView heading=text(content,21,a.navy);heading.setText("إعدادات التطبيق");heading.setTypeface(null,1);
  TextView hint=text(content,14,a.teal);hint.setText("لون التطبيق ومشغّل الأغاني");pad(hint,0,10);
  TextView[] tiles=new TextView[6];
  Switch night=new Switch(a);night.setText("الوضع الليلي");night.setTextSize(17);night.setChecked(a.theme.night);night.setSwitchPadding(a.d(12));
  SharedPreferences playback = a.getSharedPreferences("playback", Context.MODE_PRIVATE);
  Switch camera = new Switch(a);
  camera.setText("استمرار الصوت أثناء التصوير");
  camera.setTextSize(16);
  camera.setSwitchPadding(a.d(10));
  camera.setChecked(playback.getBoolean(Player.CAMERA_PLAYBACK, false));
  TextView guidance = new TextView(a);
  guidance.setText("شغّل الصوت من مكبّر الهاتف حتى يلتقطه مايك الكاميرا. قد يتداخل الصوت مع التطبيقات الأخرى أثناء تفعيل الخيار.");
  guidance.setTextSize(13);
  pad(guidance, 0, 10);
  TextView done=new TextView(a);done.setGravity(Gravity.CENTER);done.setTextSize(17);done.setTypeface(null,1);done.setText("تم");done.setOnClickListener(v->dialog.dismiss());
  TextView credit=text(content,14,a.teal);credit.setText("إعداد زيد خالد الصفار  \u2066@2026\u2069");pad(credit,0,14);
  Runnable paint=()->{
   Palette p=a.theme;
   camera.setTextColor(p.ink);
   guidance.setTextColor(p.secondary);
   camera.setThumbTintList(android.content.res.ColorStateList.valueOf(camera.isChecked()?p.secondary:0xffffffff));
   camera.setTrackTintList(android.content.res.ColorStateList.valueOf(camera.isChecked()?Palette.mix(p.body,p.secondary,45):p.edge));
   credit.setTextColor(p.secondary);content.setBackground(a.bg(p.body));heading.setTextColor(p.ink);hint.setTextColor(p.secondary);night.setTextColor(p.ink);
   night.setThumbTintList(android.content.res.ColorStateList.valueOf(p.night?p.secondary:0xffffffff));
   night.setTrackTintList(android.content.res.ColorStateList.valueOf(p.night?Palette.mix(p.body,p.secondary,45):p.edge));
   for(int i=0;i<6;i++){
    Palette c=new Palette(i,false);TextView t=tiles[i];
    android.graphics.drawable.GradientDrawable bg=a.bg(c.accent);
    bg.setStroke(a.d(p.id==i?3:1),p.id==i?p.ink:p.edge);
    t.setBackground(bg);t.setTextColor(c.onAccent);t.setSelected(i==p.id);
    t.setText((i==p.id?"✓  ":"")+Palette.names[i]);
   }
   a.style(done,true);
  };
  for(int r=0;r<3;r++){
   LinearLayout pair=new LinearLayout(a);pad(pair,0,3);content.addView(pair,-1,-2);
   for(int j=0;j<2;j++){
    final int id=r*2+j;
    tiles[id]=a.button(pair,Palette.names[id],0,v->{apply(id,night.isChecked());paint.run();});
   }
  }
  content.removeView(credit);content.addView(night,-1,a.d(62));content.addView(camera,-1,a.d(54));
  content.addView(guidance,-1,-2);
  camera.setOnCheckedChangeListener((button, enabled) -> {
   playback.edit().putBoolean(Player.CAMERA_PLAYBACK, enabled).apply();
   if (Player.current != null) Player.current.setCameraPlayback(enabled);
   paint.run();
  });
  content.addView(done,-1,a.d(50));content.addView(credit,-1,-2);
  night.setOnCheckedChangeListener((v,on)->{apply(a.theme.id,on);paint.run();});
  paint.run();dialog.setContentView(sc);
  dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
  dialog.show();dialog.getWindow().setLayout(Math.min(a.d(390),root.getWidth()-a.d(28)),-2);
 }
 void apply(int id,boolean dark){
  a.getPreferences(0).edit().putInt("theme",id).putBoolean("night",dark).apply();
  a.recolor(new Palette(id,dark));
 }
 void recolor(){
  Palette p=a.theme;
  root.setBackgroundColor(p.body);downloads.setBackgroundColor(p.body);
  brand.setTextColor(p.ink);brand.setCompoundDrawablesWithIntrinsicBounds(new Glyph(a,"wave",24,p.secondary),null,null,null);
  settings.setCompoundDrawablesWithIntrinsicBounds(null,null,new Glyph(a,"gear",21,p.secondary),null);
  search.setCompoundDrawablesWithIntrinsicBounds(null,null,new Glyph(a,"search",19,p.secondary),null);search.setCompoundDrawablePadding(a.d(10));
  a.style(settings,false);a.style(songs,music);a.style(home,!music);
  a.style(every,!favoritesOnly);a.style(liked,favoritesOnly);
  a.style(allow,true);info.setTextColor(p.secondary);
  search.setBackground(a.bg(p.card));search.setTextColor(p.ink);search.setHintTextColor(p.secondary);
  back.setColors(new int[]{p.player,Palette.mix(p.player,p.night?0xff000000:p.onAccent,7),p.player});
  back.setStroke(a.d(1),p.edge);
  title.setTextColor(p.track);singer.setTextColor(p.track);time.setTextColor(p.track);close.setColorFilter(p.track);
  for(int i=0;i<buttons.getChildCount();i++)((ImageButton)buttons.getChildAt(i)).setColorFilter(p.track);
  android.graphics.drawable.GradientDrawable shape=a.bg(p.night?p.accent:p.onAccent);
  shape.setCornerRadius(a.d(30));shape.setStroke(a.d(1),p.track);toggle.setBackground(shape);toggle.setColorFilter(p.night?p.onAccent:p.accent);
  bar.setProgressTintList(android.content.res.ColorStateList.valueOf(p.track));bar.setThumbTintList(android.content.res.ColorStateList.valueOf(p.track));
  bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Palette.mix(p.player,p.track,30)));
  vinyl.tint(p);adapter.notifyDataSetChanged();
 }

 final Main a;
 TextView every,liked;
 boolean favoritesOnly;
 Set<String> favorites;
 Uri editUri;
 String newName;
 void rename(Player.Song s){
  if(editUri!=null)return;
  String filename=s.filename;
  String base=Names.stem(filename),suffix=filename.substring(base.length());
  EditText field=new EditText(a);field.setSingleLine();field.setText(base);field.selectAll();field.setTextColor(a.navy);field.setBackground(a.bg(a.white));pad(field,10,12);
  LinearLayout holder=column();pad(holder,22,6);holder.addView(field,-1,-2);
  android.app.AlertDialog d=new android.app.AlertDialog.Builder(a).setTitle("إعادة تسمية الأغنية")
    .setMessage("سيتغيّر اسم الملف على الهاتف مع الاحتفاظ بصيغته "+suffix)
    .setView(holder).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",null).create();
  d.show();
  d.getButton(-1).setOnClickListener(v->{
   String x=field.getText().toString().trim();
   if(!suffix.isEmpty()&&x.toLowerCase(Locale.ROOT).endsWith(suffix.toLowerCase(Locale.ROOT)))x=x.substring(0,x.length()-suffix.length());
   if(x.equals(base)){d.dismiss();return;}
   if(x.isEmpty()||!x.equals(Names.safe(x))){field.setError("اختر اسماً أقصر دون رموز محظورة أو نقطة في الطرفين");return;}
   editUri=s.uri;newName=x+suffix;d.dismiss();updateName(false);
  });
 }
 void renameError(){editUri=null;newName=null;Toast.makeText(a,"تعذّر تغيير الاسم. تحقق من صلاحية تعديل الملف.",Toast.LENGTH_LONG).show();}
 void authorize(android.app.PendingIntent pi){
  try{a.startIntentSenderForResult(pi.getIntentSender(),73,null,0,0,0);}
  catch(Exception ex){renameError();}
 }
 void updateName(boolean retry){
  Uri target=editUri;String desired=newName;
  new Thread(()->{
   ContentResolver cr=a.getContentResolver();
   ContentValues values=new ContentValues();values.put("_display_name",desired);
   try{
    if(cr.update(target,values,null,null)!=1){a.runOnUiThread(this::renameError);return;}
   }catch(SecurityException e){
    a.runOnUiThread(()->{
     if(retry){renameError();return;}
     try{
      if(Build.VERSION.SDK_INT>=30)authorize(MediaStore.createWriteRequest(cr,Collections.singletonList(target)));
      else if(e instanceof android.app.RecoverableSecurityException)authorize(((android.app.RecoverableSecurityException)e).getUserAction().getActionIntent());
      else renameError();
     }catch(Exception ex){renameError();}
    });return;
   }catch(Exception ex){a.runOnUiThread(this::renameError);return;}
   String actual=desired;
   try(Cursor c=cr.query(target,new String[]{"_display_name"},null,null,null)){if(c!=null&&c.moveToFirst())actual=c.getString(0);}catch(Exception ignored){}
   final String name=actual;
   a.getPreferences(0).edit().putString("name:"+target,name).apply();
   a.runOnUiThread(()->{
    editUri=null;newName=null;
    Player p=Player.current;
    if(p!=null&&p.queue!=null){
     for(Player.Song song:p.queue)if(song.uri.equals(target)){song.title=Names.stem(name);song.filename=name;}
     if(p.song().uri.equals(target))p.publish();
    }
    Toast.makeText(a,"تم حفظ الاسم • "+name,Toast.LENGTH_SHORT).show();scan();refresh();
   });
  }).start();
 }
 Vinyl vinyl;
 TextView singer;
 Uri deleting;
 void choose(boolean fav){
  favoritesOnly=fav;
  a.style(every,!fav);a.style(liked,fav);
  filter();list.setSelection(0);
 }
 void saveLikes(){a.getPreferences(0).edit().putStringSet("liked",new HashSet<>(favorites)).apply();}
 void heart(Player.Song s){
  String key=s.uri.toString();
  if(!favorites.add(key))favorites.remove(key);
  saveLikes();filter();
 }
 void confirm(Player.Song s){
  if(deleting!=null)return;
  new android.app.AlertDialog.Builder(a).setTitle("حذف الأغنية من الهاتف؟")
   .setMessage(s.title+"\n"+s.artist+"  •  "+clock(s.duration)+"\n\nسيُحذف الملف نهائياً من ذاكرة الهاتف ويختفي من التطبيقات الأخرى.")
   .setNegativeButton("إلغاء",null).setPositiveButton("حذف من الهاتف",(dialog,n)->{
    deleting=s.uri;
    if(Build.VERSION.SDK_INT>=30){
     try{request(MediaStore.createDeleteRequest(a.getContentResolver(),Collections.singletonList(deleting)),71);}
     catch(Exception e){failed();}
    }else removeLegacy(false);
   }).show();
 }
 void request(android.app.PendingIntent pi,int code){
  try{a.startIntentSenderForResult(pi.getIntentSender(),code,null,0,0,0);}
  catch(Exception e){failed();}
 }
 void removeLegacy(boolean retry){
  Uri target=deleting;
  new Thread(()->{
   try{
    int count=a.getContentResolver().delete(target,null,null);
    a.runOnUiThread(()->{if(count==1)removed();else failed();});
   }catch(android.app.RecoverableSecurityException e){
    a.runOnUiThread(()->{if(retry)failed();else request(e.getUserAction().getActionIntent(),72);});
   }catch(Exception e){a.runOnUiThread(this::failed);}
  }).start();
 }
 void result(int code,int status){
  if(code==73){if(status==android.app.Activity.RESULT_OK&&editUri!=null&&newName!=null)updateName(true);else{editUri=null;newName=null;}return;}
  if(deleting==null||(code!=71&&code!=72))return;
  if(status!=android.app.Activity.RESULT_OK){deleting=null;return;}
  if(code==72)removeLegacy(true);else removed();
 }
 void failed(){deleting=null;Toast.makeText(a,"تعذّر حذف الملف من الهاتف",Toast.LENGTH_SHORT).show();scan();}
 void removed(){
  Uri u=deleting;deleting=null;
  if(u==null)return;
  a.getPreferences(0).edit().remove("name:"+u).apply();favorites.remove(u.toString());saveLikes();
  Player p=Player.current;
  if(p!=null&&p.queue!=null){
   for(int i=0;i<p.queue.size();i++)if(p.queue.get(i).uri.equals(u)){
    if(i==p.index){p.release();a.stopService(new Intent(a,Player.class));}
    else{p.queue.remove(i);if(i<p.index)p.index--;}
    break;
   }
  }
  if(a.saved!=null&&ContentUris.parseId(a.saved)==ContentUris.parseId(u)){a.saved=null;a.open.setVisibility(8);a.state.setText("حُذف الملف من الهاتف");}
  all.removeIf(s->s.uri.equals(u));filter();scan();
  Toast.makeText(a,"حُذفت الأغنية من الهاتف",Toast.LENGTH_SHORT).show();
 }
 boolean music,drag;
 final String permission=Build.VERSION.SDK_INT>=33?"android.permission.READ_MEDIA_AUDIO":"android.permission.READ_EXTERNAL_STORAGE";
 LinearLayout root,page,panel;
 ScrollView downloads;
 TextView songs,home,info,allow,title,time;
 ImageButton toggle;
 SeekBar bar;
 EditText search;
 ListView list;
 int generation;
 ArrayList<Player.Song> all=new ArrayList<>(),shown=new ArrayList<>();
 LinearLayout column(){LinearLayout l=new LinearLayout(a);l.setOrientation(1);return l;}
 TextView text(LinearLayout parent,int size,int color){
  TextView t=new TextView(a);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);parent.addView(t,-1,-2);return t;
 }
 void pad(View v,int h,int y){v.setPadding(a.d(h),a.d(y),a.d(h),a.d(y));}
 void flex(LinearLayout p,View v){p.addView(v,new LinearLayout.LayoutParams(-1,0,1));}
 ImageButton control(LinearLayout row,int icon,String desc,View.OnClickListener cb){
  ImageButton v=new ImageButton(a);v.setContentDescription(desc);v.setImageResource(icon);v.setColorFilter(a.white);v.setBackgroundColor(0);v.setOnClickListener(cb);a.add(row,v,48,0);return v;
 }
 LibraryView(Main activity,ScrollView scroll){
  a=activity;downloads=scroll;root=column();root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);root.setBackgroundColor(0xfff2f6fa);
  root.setOnApplyWindowInsetsListener((v,w)->{v.setPadding(w.getSystemWindowInsetLeft(),w.getSystemWindowInsetTop(),w.getSystemWindowInsetRight(),w.getSystemWindowInsetBottom());return w;});
  LinearLayout mast=new LinearLayout(a);mast.setGravity(Gravity.CENTER_VERTICAL);mast.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);pad(mast,16,3);root.addView(mast,-1,-2);
  brand=new TextView(a);brand.setText("Ztube");brand.setTypeface(android.graphics.Typeface.create("sans-serif-black",1));brand.setTextSize(25);brand.setLetterSpacing(-0.035f);brand.setCompoundDrawablePadding(a.d(9));brand.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);mast.addView(brand,new LinearLayout.LayoutParams(0,a.d(50),1));
  settings=new TextView(a);settings.setText("الإعدادات");settings.setTextSize(14);settings.setCompoundDrawablePadding(a.d(7));pad(settings,12,0);settings.setGravity(Gravity.CENTER);settings.setOnClickListener(v->settingsDialog());mast.addView(settings,-2,a.d(48));
  LinearLayout tabs=new LinearLayout(a);tabs.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);pad(tabs,12,3);root.addView(tabs,-1,-2);
  songs=a.button(tabs,"♫  الأغاني",0,v->show(true));home=a.button(tabs,"التحميل",0,v->show(false));
  songs.setText("الأغاني");
  flex(root,scroll);page=column();pad(page,14,0);flex(root,page);
  favorites=new HashSet<>(a.getPreferences(0).getStringSet("liked",Collections.emptySet()));
  LinearLayout sections=new LinearLayout(a);page.addView(sections,-1,-2);pad(sections,0,6);
  every=a.button(sections,"كل الأغاني",0,v->choose(false));liked=a.button(sections,"♥ المفضلة",0,v->choose(true));
  search=new EditText(a);search.setHint("ابحث عن أغنية أو فنان");search.setTextSize(16);search.setTextColor(a.navy);search.setHintTextColor(0xff66768a);search.setSingleLine();search.setBackground(a.bg(a.white));pad(search,14,0);page.addView(search,-1,a.d(50));
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int x,int y,int z){}public void onTextChanged(CharSequence s,int x,int y,int z){}public void afterTextChanged(Editable e){filter();}});
  info=text(page,14,a.teal);pad(info,0,8);info.setOnClickListener(v->scan());
  allow=text(page,16,a.white);allow.setBackground(a.bg(a.teal));pad(allow,8,14);allow.setText("السماح بقراءة الأغاني");
  allow.setOnClickListener(v->{if(!a.shouldShowRequestPermissionRationale(permission)&&a.getPreferences(0).getBoolean("asked",false))a.startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+a.getPackageName())));else ask();});
  list=new ListView(a);list.setDivider(new android.graphics.drawable.ColorDrawable(0));list.setDividerHeight(a.d(7));list.setFastScrollEnabled(true);flex(page,list);list.setAdapter(adapter);
  list.setOnItemLongClickListener((parent,v,i,id)->{actions(shown.get(i));return true;});
  list.setOnItemClickListener((p,v,i,id)->{Player.pending=new ArrayList<>(shown);a.startForegroundService(new Intent(a,Player.class).setAction("select").putExtra("index",i));hideKeys();});
  panel=column();
  back=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xff522291,0xff2d164e,0xff170e2e});
  float curve=a.d(26);back.setCornerRadii(new float[]{curve,curve,curve,curve,curve,curve,curve,curve});
  panel.setBackground(back);pad(panel,14,10);panel.setElevation(a.d(5));LinearLayout.LayoutParams card=new LinearLayout.LayoutParams(-1,-2);card.setMargins(a.d(9),a.d(5),a.d(9),a.d(10));root.addView(panel,card);
  LinearLayout head=new LinearLayout(a);head.setGravity(Gravity.CENTER_VERTICAL);panel.addView(head,-1,-2);
  vinyl=new Vinyl(a);head.addView(vinyl,a.d(80),a.d(80));
  LinearLayout meta=column();pad(meta,12,0);head.addView(meta,new LinearLayout.LayoutParams(0,-2,1));
  title=text(meta,17,a.white);title.setSingleLine();title.setEllipsize(TextUtils.TruncateAt.MARQUEE);title.setSelected(true);title.setMarqueeRepeatLimit(-1);title.setTypeface(null,1);
  singer=text(meta,13,0xffd8c3ff);singer.setSingleLine();singer.setEllipsize(TextUtils.TruncateAt.END);
  time=text(meta,13,0xfff1e7ff);time.setTextDirection(View.TEXT_DIRECTION_LTR);
  close=new ImageButton(a);close.setContentDescription("إغلاق المشغّل");close.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);close.setColorFilter(0xffe6d8ff);close.setBackgroundColor(0);close.setOnClickListener(v->a.stopService(new Intent(a,Player.class)));head.addView(close,a.d(48),a.d(48));
  bar=new SeekBar(a);bar.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);panel.addView(bar,-1,a.d(36));
  bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffc795ff));bar.setThumbTintList(android.content.res.ColorStateList.valueOf(0xfff7eaff));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff665282));
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar s){drag=true;}
   public void onStopTrackingTouch(SeekBar s){drag=false;if(Player.current!=null)Player.current.seek(s.getProgress());}
   public void onProgressChanged(SeekBar s,int p,boolean user){time.setText(clock(p)+"   /   "+clock(s.getMax()));}
  });
  buttons=new LinearLayout(a);buttons.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);panel.addView(buttons,-1,-2);
  control(buttons,android.R.drawable.ic_media_previous,"السابق",v->{if(Player.current!=null)Player.current.step(-1);});
  toggle=control(buttons,android.R.drawable.ic_media_play,"تشغيل",v->{Player p=Player.current;if(p!=null){if(p.playing)p.pause();else p.play();refresh();}});
  control(buttons,android.R.drawable.ic_media_next,"التالي",v->{if(Player.current!=null)Player.current.step(1);});
  android.graphics.drawable.GradientDrawable pill=a.bg(0xffa46af5);pill.setCornerRadius(a.d(30));toggle.setBackground(pill);
  pad(buttons,22,0);
  playIcon=new Glyph(a,"play",27,a.white);pauseIcon=new Glyph(a,"pause",26,a.white);
  ((ImageButton)buttons.getChildAt(0)).setImageDrawable(new Glyph(a,"prev",25,a.white));
  ((ImageButton)buttons.getChildAt(2)).setImageDrawable(new Glyph(a,"next",25,a.white));
  close.setImageDrawable(new Glyph(a,"close",22,a.white));
  panel.setVisibility(8);a.setContentView(root);choose(false);show(false);
 }
 void hideKeys(){a.getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(root.getWindowToken(),0);root.clearFocus();}
 void show(boolean on){
  music=on;hideKeys();page.setVisibility(on?0:8);downloads.setVisibility(on?8:0);
  a.style(songs,on);a.style(home,!on);
  if(on){scan();if(!granted()&&!a.getPreferences(0).getBoolean("asked",false))ask();}
 }
 boolean granted(){return a.checkSelfPermission(permission)==0;}
 void ask(){a.getPreferences(0).edit().putBoolean("asked",true).apply();a.requestPermissions(new String[]{permission},42);}
 void scan(){
  int ticket=++generation;
  boolean ok=granted();allow.setVisibility(ok?8:0);
  if(!ok){all.clear();filter();return;}
  info.setText("جارٍ قراءة الأغاني…");
  new Thread(()->{
   ArrayList<Player.Song> result=new ArrayList<>();
   Uri base=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
   try(Cursor c=a.getContentResolver().query(base,new String[]{"_id","title","artist","duration","_display_name","volume_name"},"is_music!=0 OR (is_ringtone=0 AND is_alarm=0 AND is_notification=0)",null,"title COLLATE NOCASE ASC")){
    if(c!=null)while(c.moveToNext()){
     String t=c.getString(1),artist=c.getString(2);
     if(TextUtils.isEmpty(t)||"<unknown>".equals(t))t=c.getString(4);
     if(TextUtils.isEmpty(artist)||"<unknown>".equals(artist))artist="ملف صوتي";
     Uri uri=ContentUris.withAppendedId(MediaStore.Audio.Media.getContentUri(c.getString(5)),c.getLong(0));
     String filename=c.getString(4);
     if(filename==null)filename=t==null?"بدون عنوان":t;
     if(filename.equals(a.getPreferences(0).getString("name:"+uri,null)))t=Names.stem(filename);
     result.add(new Player.Song(uri,t==null?"بدون عنوان":t,artist,c.getInt(3),filename));
    }
   }catch(Exception e){a.runOnUiThread(()->{if(ticket==generation)info.setText("تعذرت القراءة • اضغط لإعادة المحاولة");});return;}
   a.runOnUiThread(()->{if(ticket==generation&&!a.isDestroyed()){all=result;filter();}});
  }).start();
 }
 void filter(){
  String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);shown.clear();
  for(Player.Song s:all)if((!favoritesOnly||favorites.contains(s.uri.toString()))&&(q.isEmpty()||(s.title+" "+s.artist).toLowerCase(Locale.ROOT).contains(q)))shown.add(s);
  adapter.notifyDataSetChanged();
  info.setText(!granted()?"اسمح بالوصول للصوتيات لعرض أغاني هاتفك":all.isEmpty()?"لا توجد صوتيات • اضغط للتحديث":shown.isEmpty()?(favoritesOnly&&q.isEmpty()?"اضغط على ♡ بجانب أغنية لإضافتها هنا":"لا توجد نتائج"):"عدد المقاطع  "+shown.size()+"   •   تحديث");
 }
 static String clock(int ms){int s=Math.max(0,ms)/1000;return s/60+":"+(s%60<10?"0":"")+s%60;}
 Uri last;
 BaseAdapter adapter=new BaseAdapter(){
  public int getCount(){return shown.size();}
  public Player.Song getItem(int i){return shown.get(i);}
  public long getItemId(int i){return i;}
  public View getView(int i,View old,ViewGroup parent){
   LinearLayout row=(LinearLayout)old;
   if(row==null){
    row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);pad(row,8,9);
    LinearLayout details=column();pad(details,6,0);row.addView(details,new LinearLayout.LayoutParams(0,-2,1));
    for(int j=0;j<2;j++){TextView t=text(details,j==0?16:13,j==0?a.navy:a.teal);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setGravity(Gravity.RIGHT);}
    TextView heart=new TextView(a);heart.setGravity(Gravity.CENTER);heart.setTextSize(26);heart.setFocusable(false);row.addView(heart,a.d(48),a.d(48));
    ImageButton more=new ImageButton(a);more.setImageDrawable(new Glyph(a,"more",22,a.white));more.setBackgroundColor(0);more.setFocusable(false);row.addView(more,a.d(48),a.d(48));
   }
   Player.Song s=getItem(i);boolean active=s.uri.equals(last);row.setBackground(a.bg(active?a.pale:a.white));
   LinearLayout details=(LinearLayout)row.getChildAt(0);
   ((TextView)details.getChildAt(0)).setTextColor(a.navy);((TextView)details.getChildAt(1)).setTextColor(a.teal);
   ((ImageButton)row.getChildAt(2)).setColorFilter(a.teal);((TextView)details.getChildAt(0)).setTypeface(null,active?1:0);
   if(active)((android.graphics.drawable.GradientDrawable)row.getBackground()).setStroke(a.d(1),a.teal);
   ((TextView)details.getChildAt(0)).setText((active?"♫  ":"")+s.title);
   ((TextView)details.getChildAt(1)).setText(s.artist+"   •   "+clock(s.duration));
   TextView mark=(TextView)row.getChildAt(1);boolean fav=favorites.contains(s.uri.toString());
   mark.setText(fav?"♥":"♡");mark.setTextColor(fav?a.teal:a.navy);
   mark.setContentDescription((fav?"إزالة من المفضلة ":"إضافة للمفضلة ")+s.title);mark.setOnClickListener(v->heart(s));
   View more=row.getChildAt(2);more.setContentDescription("خيارات "+s.title);more.setOnClickListener(v->actions(s));
   return row;

  }
 };
 void refresh(){
  Player p=Player.current;Uri u=p==null||p.queue==null?null:p.song().uri;
  if(!Objects.equals(last,u)){last=u;adapter.notifyDataSetChanged();}
  vinyl.spin(u!=null&&p.playing);panel.setVisibility(u==null?8:0);if(u==null)return;
  if(!TextUtils.equals(title.getText(),p.song().title))title.setText(p.song().title);singer.setText(p.song().artist);toggle.setImageDrawable(p.playing?pauseIcon:playIcon);toggle.setContentDescription(p.playing?"إيقاف مؤقت":"تشغيل");
  if(!drag){bar.setMax(Math.max(1,p.duration));bar.setProgress(p.position());time.setText(clock(bar.getProgress())+"   /   "+clock(p.duration));}
 }
 Runnable tick=new Runnable(){public void run(){refresh();root.postDelayed(this,500);}};
 void resume(){if(music)scan();root.removeCallbacks(tick);root.post(tick);}
 void pause(){vinyl.spin(false);root.removeCallbacks(tick);}
}
