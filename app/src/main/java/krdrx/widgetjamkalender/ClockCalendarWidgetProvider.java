package krdrx.widgetjamkalender;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.RemoteViews;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class ClockCalendarWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "krdrx.widgetjamkalender.REFRESH";
    private static final int YELLOW = Color.rgb(255, 193, 7);
    private static final String[] MONTHS = {"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
    private static final String[] DAYS = {"M","S","S","R","K","J","S"};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(context, manager, id);
        schedule(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent == null ? null : intent.getAction();
        if (ACTION_REFRESH.equals(action) ||
                Intent.ACTION_TIME_CHANGED.equals(action) ||
                Intent.ACTION_DATE_CHANGED.equals(action) ||
                Intent.ACTION_TIMEZONE_CHANGED.equals(action) ||
                Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            updateAll(context);
            if (Intent.ACTION_TIMEZONE_CHANGED.equals(action) || Intent.ACTION_BOOT_COMPLETED.equals(action)) schedule(context);
        }
    }

    @Override
    public void onEnabled(Context context) {
        schedule(context);
    }

    @Override
    public void onDisabled(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm != null) alarm.cancel(alarmIntent(context));
    }

    static void schedule(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;
        alarm.setInexactRepeating(AlarmManager.RTC, System.currentTimeMillis() + 60000L,
                60000L, alarmIntent(context));
    }

    private static PendingIntent alarmIntent(Context context) {
        Intent intent = new Intent(context, ClockCalendarWidgetProvider.class);
        intent.setAction(ACTION_REFRESH);
        return PendingIntent.getBroadcast(context, 4102, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ClockCalendarWidgetProvider.class));
        for (int id : ids) updateOne(context, manager, id);
    }

    private static void updateOne(Context context, AppWidgetManager manager, int id) {
        android.os.Bundle options = manager.getAppWidgetOptions(id);
        float density = context.getResources().getDisplayMetrics().density;
        int width = Math.max(320, (int)(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320) * density));
        int height = Math.max(160, (int)(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160) * density));
        Bitmap bitmap = drawWidget(width, height);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_loading);
        views.setImageViewBitmap(R.id.widget_image, bitmap);
        views.setOnClickPendingIntent(R.id.widget_image, alarmIntent(context));
        manager.updateAppWidget(id, views);
    }

    private static Bitmap drawWidget(int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        float sx = width / 1536f, sy = height / 768f;
        canvas.save();
        canvas.scale(sx, sy);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.BLACK);
        canvas.drawRoundRect(new RectF(0, 0, 1536, 768), 76, 76, p);

        // Jam analog
        float cx = 375, cy = 384, radius = 285;
        p.setColor(Color.rgb(31,31,31));
        canvas.drawCircle(cx, cy, radius, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(7);
        p.setColor(Color.rgb(75,75,75));
        canvas.drawCircle(cx, cy, radius, p);
        p.setStyle(Paint.Style.FILL);

        for (int i = 0; i < 60; i++) {
            double a = Math.PI * i / 30.0 - Math.PI / 2;
            float outer = radius - 10;
            float inner = radius - (i % 5 == 0 ? 34 : 22);
            p.setStrokeWidth(i % 5 == 0 ? 8 : 5);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(i % 5 == 0 ? Color.LTGRAY : Color.rgb(100,100,100));
            canvas.drawLine(cx + (float)Math.cos(a)*inner, cy + (float)Math.sin(a)*inner,
                    cx + (float)Math.cos(a)*outer, cy + (float)Math.sin(a)*outer, p);
        }

        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(66);
        p.setColor(Color.LTGRAY);
        for (int n = 1; n <= 12; n++) {
            double a = Math.PI * n / 6.0 - Math.PI / 2;
            canvas.drawText(String.valueOf(n), cx + (float)Math.cos(a)*218,
                    cy + (float)Math.sin(a)*218 + 22, p);
        }

        Calendar now = Calendar.getInstance();
        double secAngle = Math.PI * (now.get(Calendar.SECOND) / 30.0) - Math.PI / 2;
        double minAngle = Math.PI * ((now.get(Calendar.MINUTE) + now.get(Calendar.SECOND)/60.0) / 30.0) - Math.PI / 2;
        double hourAngle = Math.PI * ((now.get(Calendar.HOUR) + now.get(Calendar.MINUTE)/60.0) / 6.0) - Math.PI / 2;
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Color.WHITE); p.setStrokeWidth(25);
        canvas.drawLine(cx, cy, cx+(float)Math.cos(hourAngle)*145, cy+(float)Math.sin(hourAngle)*145, p);
        p.setStrokeWidth(18);
        canvas.drawLine(cx, cy, cx+(float)Math.cos(minAngle)*225, cy+(float)Math.sin(minAngle)*225, p);
        p.setColor(YELLOW); p.setStrokeWidth(7);
        canvas.drawLine(cx, cy, cx+(float)Math.cos(secAngle)*260, cy+(float)Math.sin(secAngle)*260, p);
        p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE); canvas.drawCircle(cx, cy, 13, p);
        p.setColor(YELLOW); canvas.drawCircle(cx, cy, 7, p);

        // Calendar panel
        float left = 830, right = 1460;
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(48); p.setColor(YELLOW);
        canvas.drawText(MONTHS[now.get(Calendar.MONTH)], left, 96, p);
        p.setTextSize(44); p.setColor(Color.LTGRAY);
        float col = 90, startX = 855, headerY = 180;
        p.setTextAlign(Paint.Align.CENTER);
        for (int i=0;i<7;i++) canvas.drawText(DAYS[i], startX+i*col, headerY, p);

        Calendar first = (Calendar) now.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int offset = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        int max = now.getActualMaximum(Calendar.DAY_OF_MONTH);
        float gridY = 270, rowH = 84;
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
        p.setTextSize(45);
        for (int day=1; day<=max; day++) {
            int index = offset + day - 1;
            int row = index / 7, c = index % 7;
            float x = startX + c*col, y = gridY + row*rowH;
            if (day == now.get(Calendar.DAY_OF_MONTH)) {
                p.setColor(YELLOW);
                canvas.drawCircle(x, y-14, 36, p);
                p.setColor(Color.BLACK);
                p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
            } else {
                p.setColor(Color.LTGRAY);
                p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            }
            canvas.drawText(String.valueOf(day), x, y, p);
        }

        // Refresh glyph
        p.setColor(Color.DKGRAY); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8);
        canvas.drawArc(new RectF(1435, 55, 1490, 110), 45, 275, false, p);
        p.setStyle(Paint.Style.FILL);
        canvas.restore();
        return bitmap;
    }
}
