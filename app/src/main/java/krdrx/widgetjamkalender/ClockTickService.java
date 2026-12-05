package krdrx.widgetjamkalender;
import android.app.*;import android.appwidget.AppWidgetManager;import android.content.*;import android.os.*;
public class ClockTickService extends Service{
 static final String CH="clock_widget_tick"; Handler handler=new Handler(Looper.getMainLooper());
 Runnable tick=new Runnable(){public void run(){int[] ids=AppWidgetManager.getInstance(ClockTickService.this).getAppWidgetIds(new ComponentName(ClockTickService.this,ClockCalendarWidgetProvider.class));if(ids.length==0){stopSelf();return;}ClockCalendarWidgetProvider.updateAngles(ClockTickService.this);long now=System.currentTimeMillis();handler.postDelayed(this,1000-(now%1000));}};
 static void start(Context c){Intent i=new Intent(c,ClockTickService.class);if(Build.VERSION.SDK_INT>=26)c.startForegroundService(i);else c.startService(i);}
 static void stop(Context c){c.stopService(new Intent(c,ClockTickService.class));}
 public void onCreate(){super.onCreate();if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CH,"Widget jam aktif",NotificationManager.IMPORTANCE_LOW);getSystemService(NotificationManager.class).createNotificationChannel(ch);}Intent open=new Intent(this,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(this,4103,open,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CH):new Notification.Builder(this);startForeground(4103,b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Jam Kalender Krdrx").setContentText("Pembaruan widget aktif").setContentIntent(pi).setOngoing(true).build());}
 public int onStartCommand(Intent i,int f,int id){handler.removeCallbacks(tick);handler.post(tick);return START_STICKY;}
 public void onDestroy(){handler.removeCallbacks(tick);super.onDestroy();}public IBinder onBind(Intent i){return null;}
}
