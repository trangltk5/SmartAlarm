
package com.example.smartalarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null
                || !AlarmScheduler.ACTION_ALARM_FIRE.equals(
                intent.getAction())) {
            return;
        }

        int alarmId = intent.getIntExtra(
                AlarmScheduler.EXTRA_ALARM_ID, -1);

        if (alarmId == -1) {
            return;
        }

        ArrayList<Alarm> alarms = AlarmStorage.loadAlarms(context);
        Alarm selectedAlarm = null;

        for (Alarm alarm : alarms) {
            if (alarm.getId() == alarmId) {
                selectedAlarm = alarm;
                break;
            }
        }

        if (selectedAlarm == null || !selectedAlarm.isEnabled()) {
            return;
        }

        // Báo thức một lần: tắt trạng thái sau khi kích hoạt.
        if ("ONCE".equals(selectedAlarm.getRepeatType())) {
            selectedAlarm.setEnabled(false);
            AlarmStorage.saveAlarms(context, alarms);
        } else {
            // Lên lịch lần kế tiếp đối với báo thức lặp.
            AlarmScheduler.schedule(context, selectedAlarm);
        }

        Intent serviceIntent = new Intent(context, AlarmService.class);
        serviceIntent.setAction(AlarmService.ACTION_START);
        serviceIntent.putExtra(
                AlarmScheduler.EXTRA_ALARM_ID, alarmId);

        try {
            ContextCompat.startForegroundService(context, serviceIntent);
        } catch (Exception e) {
            e.printStackTrace();
            try {
                context.startService(serviceIntent);
            } catch (Exception ignored) {
            }
        }
    }
}
