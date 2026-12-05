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
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;

import java.util.Calendar;

public class ClockCalendarWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "krdrx.widgetjamkalender.REFRESH";
    private static final String ACTION_EXACT_PERMISSION = "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED";
    private static final int YELLOW = Color.rgb(255, 193, 7);
    private static final String[] MONTHS = {"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
    private static final String[] DAYS = {"M","S","S","R","K","J","S"};
    private static final int BASE_W = 1536;
    private static final int BASE_H = 768;

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        updateAll(context);
        schedule(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        updateOne(context, manager, id);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent == null ? null : intent.getAction();

        if (ACTION_REFRESH.equals(action)) {
            updateAll(context);
            schedule(context);
        } else if (Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)
                || ACTION_EXACT_PERMISSION.equals(action)) {
            updateAll(context);
            schedule(context);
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

        PendingIntent pending = alarmIntent(context);
        alarm.cancel(pending);

        if (Build.VERSION.SDK_INT >= 31 && !alarm.canScheduleExactAlarms()) {
            // Safe fallback until the user grants exact-alarm access.
            alarm.setInexactRepeating(AlarmManager.RTC, System.currentTimeMillis() + 60000L,
                    60000L, pending);
            return;
        }

        Calendar next = Calendar.getInstance();
        next.set(Calendar.MILLISECOND, 0);
        next.add(Calendar.SECOND, 1);
        long triggerAt = next.getTimeInMillis();

        if (Build.VERSION.SDK_INT >= 23) {
            alarm.setExact(AlarmManager.RTC, triggerAt, pending);
        } else {
            alarm.setExact(AlarmManager.RTC, triggerAt, pending);
        }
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
        Bundle options = manager.getAppWidgetOptions(id);
        float density = context.getResources().getDisplayMetrics().density;
        int widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320);
        int heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160);
        int width = Math.max(320, Math.round(widthDp * density));
        int height = Math.max(160, Math.round(heightDp * density));

        Bitmap bitmap = drawWidget(width, height);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_loading);
        views.setImageViewBitmap(R.id.widget_image, bitmap);
        views.setOnClickPendingIntent(R.id.widget_image, alarmIntent(context));
        manager.updateAppWidget(id, views);
    }

    private static Bitmap drawWidget(int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.BLACK);

        // Preserve the 2:1 design ratio instead of stretching the clock into an oval.
        float scale = Math.min(width / (float) BASE_W, height / (float) BASE_H);
        float offsetX = (width - BASE_W * scale) / 2f;
        float offsetY = (height - BASE_H * scale) / 2f;
        canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.BLACK);
        canvas.drawRoundRect(new RectF(0, 0, BASE_W, BASE_H), 76, 76, p);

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
        int second = now.get(Calendar.SECOND);
        int minute = now.get(Calendar.MINUTE);
        int hour = now.get(Calendar.HOUR);
        double secAngle = Math.PI * (second / 30.0) - Math.PI / 2;
        double minAngle = Math.PI * ((minute + second / 60.0) / 30.0) - Math.PI / 2;
        double hourAngle = Math.PI * ((hour + minute / 60.0) / 6.0) - Math.PI / 2;

        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Color.WHITE);
        p.setStrokeWidth(25);
        canvas.drawLine(cx, cy, cx+(float)Math.cos(hourAngle)*145, cy+(float)Math.sin(hourAngle)*145, p);
        p.setStrokeWidth(18);
        canvas.drawLine(cx, cy, cx+(float)Math.cos(minAngle)*225, cy+(float)Math.sin(minAngle)*225, p);
        p.setColor(YELLOW);
        p.setStrokeWidth(7);
        canvas.drawLine(cx, cy, cx+(float)Math.cos(secAngle)*260, cy+(float)Math.sin(secAngle)*260, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, 13, p);
        p.setColor(YELLOW);
        canvas.drawCircle(cx, cy, 7, p);

        // Calendar uses the device's current local date and timezone.
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(48);
        p.setColor(YELLOW);
        canvas.drawText(MONTHS[now.get(Calendar.MONTH)], 830, 96, p);

        p.setTextSize(44);
        p.setColor(Color.LTGRAY);
        float col = 90, startX = 855, headerY = 180;
        p.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 7; i++) canvas.drawText(DAYS[i], startX + i * col, headerY, p);

        Calendar first = (Calendar) now.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int offset = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        int max = now.getActualMaximum(Calendar.DAY_OF_MONTH);
        float gridY = 270, rowH = 84;
        p.setTextSize(45);

        for (int day = 1; day <= max; day++) {
            int index = offset + day - 1;
            int row = index / 7;
            int column = index % 7;
            float x = startX + column * col;
            float y = gridY + row * rowH;

            if (day == now.get(Calendar.DAY_OF_MONTH)) {
                p.setColor(YELLOW);
                canvas.drawCircle(x, y - 14, 36, p);
                p.setColor(Color.BLACK);
                p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
            } else {
                p.setColor(Color.LTGRAY);
                p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            }
            canvas.drawText(String.valueOf(day), x, y, p);
        }

        p.setColor(Color.DKGRAY);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(8);
        canvas.drawArc(new RectF(1435, 55, 1490, 110), 45, 275, false, p);
        p.setStyle(Paint.Style.FILL);

        canvas.restore();
        return bitmap;
    }
}
