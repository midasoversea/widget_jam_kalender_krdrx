package krdrx.widgetjamkalender;
import android.content.*;import android.appwidget.AppWidgetManager;
public class BootReceiver extends BroadcastReceiver{public void onReceive(Context c,Intent i){int n=AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,ClockCalendarWidgetProvider.class)).length;if(n>0)ClockTickService.start(c);ClockCalendarWidgetProvider.updateAll(c);}}