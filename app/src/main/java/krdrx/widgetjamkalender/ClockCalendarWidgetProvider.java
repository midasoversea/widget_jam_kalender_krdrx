package krdrx.widgetjamkalender;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;

public class ClockCalendarWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) renderWidget(context, manager, id);
        ClockTickService.start(context);
    }
    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) { renderWidget(context, manager, id); }
    @Override public void onEnabled(Context context) { ClockTickService.start(context); }
    @Override public void onDisabled(Context context) { ClockTickService.stop(context); }
    @Override public void onDeleted(Context context, int[] appWidgetIds) {
        AppWidgetManager manager=AppWidgetManager.getInstance(context);
        if(manager.getAppWidgetIds(new ComponentName(context,ClockCalendarWidgetProvider.class)).length==0) ClockTickService.stop(context);
    }
    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context,intent);
        if(Intent.ACTION_DATE_CHANGED.equals(intent.getAction())||Intent.ACTION_TIME_CHANGED.equals(intent.getAction())||Intent.ACTION_TIMEZONE_CHANGED.equals(intent.getAction())) updateAll(context);
    }
    static void updateAll(Context context) {
        AppWidgetManager manager=AppWidgetManager.getInstance(context);
        for(int id:manager.getAppWidgetIds(new ComponentName(context,ClockCalendarWidgetProvider.class))) renderWidget(context,manager,id);
    }
    private static int[] dimensions(Context context,AppWidgetManager manager,int id) {
        Bundle o=manager.getAppWidgetOptions(id);float d=context.getResources().getDisplayMetrics().density;
        int wd=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250),hd=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,150);
        if(wd<=0) wd=250;if(hd<=0) hd=150;
        return new int[]{Math.max(1,Math.round(wd*d)),Math.max(1,Math.round(hd*d))};
    }
    private static int dialSize(int width,int height) {
        int clockColumn=Math.max(1,Math.round(width*.44f));
        return Math.max(1,Math.min(clockColumn,height));
    }
    private static void setHands(RemoteViews views,int dial) {
        float[] a=ClockWidgetRenderer.currentAngles();
        views.setImageViewBitmap(R.id.hour_hand,ClockWidgetRenderer.hand(dial,dial,.31f,0xFFFFFFFF,.07f,a[0]));
        views.setImageViewBitmap(R.id.minute_hand,ClockWidgetRenderer.hand(dial,dial,.44f,0xFFFFFFFF,.045f,a[1]));
        views.setImageViewBitmap(R.id.second_hand,ClockWidgetRenderer.hand(dial,dial,.49f,0xFFFFC107,.02f,a[2]));
    }
    static void renderWidget(Context context,AppWidgetManager manager,int id) {
        int[] size=dimensions(context,manager,id);int width=size[0],height=size[1],dial=dialSize(width,height);
        int clockColumn=Math.max(1,Math.round(width*.44f));
        RemoteViews v=new RemoteViews(context.getPackageName(),R.layout.widget_loading);
        v.setImageViewBitmap(R.id.clock_face,ClockWidgetRenderer.face(dial,dial));
        v.setImageViewBitmap(R.id.calendar_image,ClockWidgetRenderer.calendar(width-clockColumn,height));
        setHands(v,dial);
        manager.updateAppWidget(id,v);
    }
    static void updateAngles(Context context) {
        AppWidgetManager manager=AppWidgetManager.getInstance(context);
        for(int id:manager.getAppWidgetIds(new ComponentName(context,ClockCalendarWidgetProvider.class))) {
            int[] size=dimensions(context,manager,id);
            RemoteViews partial=new RemoteViews(context.getPackageName(),R.layout.widget_loading);
            setHands(partial,dialSize(size[0],size[1]));
            manager.partiallyUpdateAppWidget(id,partial);
        }
    }
}