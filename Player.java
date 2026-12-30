package iq.zaid.laqta;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.net.Uri;
import android.os.*;
import android.widget.Toast;
import java.util.*;

public class Player extends Service {
 static class Song {
  final Uri uri; String title,filename; final String artist; final int duration;
  Song(Uri u,String t,String a,int d,String file){filename=file;uri=u; title=t;artist=a;duration=d;}
 }
 static Player current;
 static List<Song> pending;
 List<Song> queue;
 int index, duration;
 boolean ready,playing,resumeAfterFocus;
 MediaPlayer mp;
 MediaSession session;
 AudioManager audio;
 AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
 AudioFocusRequest focus;
 static final String CAMERA_PLAYBACK = "camera_playback";
 boolean cameraPlayback;
 final Handler modeHandler = new Handler(Looper.getMainLooper());
 final Runnable checkCall = new Runnable() {
  public void run() {
   if (!cameraPlayback || !playing) return;
   if (callActive()) {
    pause();
    return;
   }
   modeHandler.postDelayed(this, 750);
  }
 };

 boolean callActive() {
  int mode = audio.getMode();
  return mode == AudioManager.MODE_RINGTONE || mode == AudioManager.MODE_IN_CALL
    || mode == AudioManager.MODE_IN_COMMUNICATION || mode == AudioManager.MODE_CALL_SCREENING;
 }

 void setCameraPlayback(boolean enabled) {
  if (enabled == cameraPlayback) return;
  cameraPlayback = enabled;
  resumeAfterFocus = false;
  modeHandler.removeCallbacks(checkCall);
  if (enabled) {
   audio.abandonAudioFocusRequest(focus);
   if (playing) modeHandler.post(checkCall);
  } else if (playing && audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
   pause();
  }
 }
 BroadcastReceiver unplug=new BroadcastReceiver(){public void onReceive(Context c,Intent i){pause();}};
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  super.onCreate();current=this;
  audio=getSystemService(AudioManager.class);
  cameraPlayback = getSharedPreferences("playback", MODE_PRIVATE).getBoolean(CAMERA_PLAYBACK, false);
  focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs).setOnAudioFocusChangeListener(f->{
   if (cameraPlayback) return;
   if(f==AudioManager.AUDIOFOCUS_GAIN){if(resumeAfterFocus)play();}
   else if(f==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT){boolean was=playing;pause();resumeAfterFocus=was;}
   else if(f==AudioManager.AUDIOFOCUS_LOSS)pause();
  }).build();
  registerReceiver(unplug,new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("music","مشغّل الأغاني",NotificationManager.IMPORTANCE_LOW));
  session=new MediaSession(this,"Ztube");
  session.setCallback(new MediaSession.Callback(){
   public void onPlay(){play();}
   public void onPause(){pause();}
   public void onStop(){stopSelf();}
   public void onSkipToPrevious(){step(-1);}
   public void onSkipToNext(){step(1);}
   public void onSeekTo(long n){seek((int)n);}
  });
  session.setActive(true);
 }
 Song song(){return queue.get(index);}
 public int onStartCommand(Intent i,int flags,int id){
  String op=i==null?"":i.getAction();
  if("select".equals(op)&&pending!=null){queue=pending;pending=null;index=i.getIntExtra("index",0);load();}
  else if(queue==null||"stop".equals(op))stopSelf();
  else if("toggle".equals(op)){if(playing)pause();else play();}
  else if("next".equals(op))step(1);
  else if("prev".equals(op))step(-1);
  return START_NOT_STICKY;
 }
 void step(int delta){if(queue!=null){index=(index+delta+queue.size())%queue.size();load();}}
 void release(){modeHandler.removeCallbacks(checkCall);if(mp!=null){mp.release();mp=null;}ready=playing=resumeAfterFocus=false;}
 void error(){release();Toast.makeText(this,"تعذّر تشغيل الملف. اختَر أغنية أخرى.",Toast.LENGTH_SHORT).show();stopSelf();}
 void load(){
  release();duration=song().duration;publish();
  try{
   mp=new MediaPlayer();mp.setAudioAttributes(attrs);mp.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
   mp.setOnPreparedListener(p->{if(mp!=p)return;ready=true;duration=p.getDuration();play();});
   mp.setOnCompletionListener(p->{if(mp==p){if(index+1<queue.size())step(1);else{playing=false;p.seekTo(0);audio.abandonAudioFocusRequest(focus);publish();}}});
   mp.setOnErrorListener((p,w,e)->{if(mp==p)error();return true;});
   mp.setDataSource(this,song().uri);mp.prepareAsync();
  }catch(Exception e){error();}
 }
 void play(){
  if(!ready||playing)return;
  resumeAfterFocus=false;
  boolean canPlay = cameraPlayback ? !callActive()
     : audio.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
  if (canPlay) {
   mp.start();
   playing = true;
   modeHandler.removeCallbacks(checkCall);
   if (cameraPlayback) modeHandler.post(checkCall);
  }
  else Toast.makeText(this,"الصوت مشغول حالياً",Toast.LENGTH_SHORT).show();
  publish();
 }
 void pause(){modeHandler.removeCallbacks(checkCall);resumeAfterFocus=false;if(playing){mp.pause();playing=false;publish();}}
 void seek(int n){if(ready){mp.seekTo(n);updateState(n);}}
 int position(){return ready?mp.getCurrentPosition():0;}
 void updateState(int n){
  long actions=PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_SEEK_TO|PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_STOP;
  session.setPlaybackState(new PlaybackState.Builder().setActions(actions).setState(!ready?PlaybackState.STATE_BUFFERING:playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,n,playing?1f:0f).build());
 }
 PendingIntent command(String op){return PendingIntent.getService(this,0,new Intent(this,Player.class).setAction(op),PendingIntent.FLAG_IMMUTABLE);}
 void publish(){
  Song s=song();updateState(position());
  session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,s.title).putString(MediaMetadata.METADATA_KEY_ARTIST,s.artist).putLong(MediaMetadata.METADATA_KEY_DURATION,duration).build());
  PendingIntent launch=PendingIntent.getActivity(this,1,new Intent(this,Main.class).putExtra("songs",true),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  session.setSessionActivity(launch);
  Notification n=new Notification.Builder(this,"music").setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(s.title).setContentText(s.artist).setContentIntent(launch)
   .setVisibility(Notification.VISIBILITY_PUBLIC).setOnlyAlertOnce(true).setShowWhen(false).setOngoing(playing)
   .addAction(android.R.drawable.ic_media_previous,"السابق",command("prev"))
   .addAction(playing?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,playing?"إيقاف مؤقت":"تشغيل",command("toggle"))
   .addAction(android.R.drawable.ic_media_next,"التالي",command("next"))
   .addAction(android.R.drawable.ic_menu_close_clear_cancel,"إغلاق",command("stop"))
   .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2)).build();
  startForeground(18,n);
 }
 public void onDestroy(){current=null;release();audio.abandonAudioFocusRequest(focus);session.release();unregisterReceiver(unplug);stopForeground(true);super.onDestroy();}
}
