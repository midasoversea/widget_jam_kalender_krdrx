package krdrx.widgetjamkalender;

import android.app.Activity;
import android.app.AlarmManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showInstructions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        ClockCalendarWidgetProvider.updateAll(this);
        ClockCalendarWidgetProvider.schedule(this);
    }

    private void showInstructions() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.rgb(18, 18, 18));

        TextView title = new TextView(this);
        title.setText("Jam Kalender Krdrx");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("Tambahkan widget dari layar utama:\n\nTekan lama layar utama → Widget → Jam Kalender Krdrx.\n\nUntuk gerakan jarum detik setiap satu detik, izinkan akses alarm presisi jika diminta.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(16);
        info.setGravity(Gravity.CENTER);
        info.setPadding(8, 24, 8, 8);
        root.addView(info);

        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager alarm = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarm != null && !alarm.canScheduleExactAlarms()) {
                TextView permission = new TextView(this);
                permission.setText("IZINKAN ALARM PRESISI");
                permission.setTextColor(Color.BLACK);
                permission.setTextSize(15);
                permission.setGravity(Gravity.CENTER);
                permission.setPadding(18, 16, 18, 16);
                permission.setBackgroundColor(Color.rgb(255, 193, 7));
                permission.setOnClickListener(v -> {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.topMargin = 24;
                root.addView(permission, params);
            }
        }
        setContentView(root);
    }
}
