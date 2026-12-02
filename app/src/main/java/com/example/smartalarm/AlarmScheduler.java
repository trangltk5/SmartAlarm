
package com.example.smartalarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.ArrayList;
import java.util.Calendar;

public class AlarmScheduler {

    public static final String ACTION_ALARM_FIRE =
            "com.example.smartalarm.ACTION_ALARM_FIRE";

    public static final String EXTRA_ALARM_ID = "alarm_id";

    public static void schedule(Context context, Alarm alarm) {
        if (alarm == null || !alarm.isEnabled()) {
            return;
        }

        AlarmManager manager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (manager == null) {
            return;
        }

        // Tính thời điểm báo thức tiếp theo
        long triggerTime = getNextTriggerTime(alarm);

        // Tạo Intent gửi đến AlarmReceiver
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction(ACTION_ALARM_FIRE);
        intent.putExtra(EXTRA_ALARM_ID, alarm.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Android 12 trở lên cần kiểm tra quyền báo thức chính xác
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !manager.canScheduleExactAlarms()) {

            // Phương án thay thế nếu chưa cấp quyền báo thức chính xác
            manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
            return;
        }

        // Đặt báo thức chính xác
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
        } else {
            manager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
        }
    }

    public static void cancel(Context context, int alarmId) {
        AlarmManager manager = (AlarmManager)
                context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction(ACTION_ALARM_FIRE);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                alarmId,
                intent,
                PendingIntent.FLAG_NO_CREATE
                        | PendingIntent.FLAG_IMMUTABLE
        );

        if (manager != null && pendingIntent != null) {
            manager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static long getNextTriggerTime(Alarm alarm) {
        Calendar now = Calendar.getInstance();
        Calendar next = Calendar.getInstance();

        next.set(Calendar.HOUR_OF_DAY, alarm.getHour());
        next.set(Calendar.MINUTE, alarm.getMinute());
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        String repeat = alarm.getRepeatType();

        if ("ONCE".equals(repeat)) {
            if (!next.after(now)) {
                next.add(Calendar.DAY_OF_YEAR, 1);
            }
            return next.getTimeInMillis();
        }

        ArrayList<Integer> days = alarm.getRepeatDays();

        // Chọn lần xuất hiện gần nhất trong 7 ngày tới.
        for (int offset = 0; offset <= 7; offset++) {
            Calendar candidate = (Calendar) next.clone();
            candidate.add(Calendar.DAY_OF_YEAR, offset);

            int dayOfWeek = candidate.get(Calendar.DAY_OF_WEEK);

            // Chuyển Calendar: CN=1, T2=2... thành T2=1...CN=7.
            int dayNumber = (dayOfWeek + 5) % 7 + 1;

            if (days.contains(dayNumber)
                    && candidate.after(now)) {
                return candidate.getTimeInMillis();
            }
        }

        // Dự phòng nếu chưa tìm được ngày phù hợp.
        next.add(Calendar.DAY_OF_YEAR, 1);
        return next.getTimeInMillis();
    }
}
