package krdrx.widgetjamkalender;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;

public class ClockCalendarWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) renderWidget(context, manager, id);
        ClockTickService.start(context);
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        renderWidget(context, manager, id);
    }

    @Override public void onEnabled(Context context) { ClockTickService.start(context); }

    @Override public void onDisabled(Context context) { ClockTickService.stop(context); }

    @Override public void onDeleted(Context context, int[] appWidgetIds) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int remaining = manager.getAppWidgetIds(new ComponentName(context, ClockCalendarWidgetProvider.class)).length;
        if (remaining == 0) ClockTickService.stop(context);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (Intent.ACTION_DATE_CHANGED.equals(intent.getAction())
                || Intent.ACTION_TIME_CHANGED.equals(intent.getAction())
                || Intent.ACTION_TIMEZONE_CHANGED.equals(intent.getAction())) {
            updateAll(context);
        }
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ClockCalendarWidgetProvider.class));
        for (int id : ids) renderWidget(context, manager, id);
    }

    static void renderWidget(Context context, AppWidgetManager manager, int id) {
        Bundle options = manager.getAppWidgetOptions(id);
        float density = context.getResources().getDisplayMetrics().density;
        int widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        int heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 150);
        int width = Math.max(1, Math.round(widthDp * density));
        int height = Math.max(1, Math.round(heightDp * density));
        int clockWidth = Math.max(1, Math.round(width * 0.44f));

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_loading);
        views.setImageViewBitmap(R.id.clock_face, ClockWidgetRenderer.drawFace(clockWidth, height));
        views.setImageViewBitmap(R.id.hour_hand, ClockWidgetRenderer.drawHand(clockWidth, height, 0.52f, 0.31f, 7, 0xFFFFFFFF));
        views.setImageViewBitmap(R.id.minute_hand, ClockWidgetRenderer.drawHand(clockWidth, height, 0.52f, 0.44f, 5, 0xFFFFFFFF));
        views.setImageViewBitmap(R.id.second_hand, ClockWidgetRenderer.drawHand(clockWidth, height, 0.52f, 0.49f, 2, 0xFFFFC107));
        views.setImageViewBitmap(R.id.calendar_image, ClockWidgetRenderer.drawCalendar(width - clockWidth, height));
        ClockWidgetRenderer.applyAngles(views);
        manager.updateAppWidget(id, views);
    }

    static void updateAngles(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ClockCalendarWidgetProvider.class));
        if (ids.length == 0) return;
        android.content.ComponentName provider = new ComponentName(context, ClockCalendarWidgetProvider.class);
        for (int id : ids) {
            RemoteViews partial = new RemoteViews(context.getPackageName(), R.layout.widget_loading);
            ClockWidgetRenderer.applyAngles(partial);
            manager.partiallyUpdateAppWidget(id, partial);
        }
    }
}
