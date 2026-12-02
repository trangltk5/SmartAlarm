
package com.example.smartalarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

public class AlarmService extends Service {

    public static final String ACTION_START =
            "com.example.smartalarm.ACTION_START";

    private static final String CHANNEL_ID = "smart_alarm_channel";
    private static final int NOTIFICATION_ID = 1001;

    private MediaPlayer player;
    private Vibrator vibrator;
    private Alarm currentAlarm;

    private final IBinder binder = new LocalBinder();

    public class LocalBinder extends Binder {
        public AlarmService getService() {
            return AlarmService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();

        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_START.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        int alarmId = intent.getIntExtra(
                AlarmScheduler.EXTRA_ALARM_ID, -1);

        currentAlarm = findAlarm(alarmId);

        if (currentAlarm == null) {
            currentAlarm = new Alarm();
            currentAlarm.setLabel("Báo thức");
        }

        Notification notification = buildNotification(currentAlarm);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    ServiceCompat.startForeground(
                            this,
                            NOTIFICATION_ID,
                            notification,
                            android.content.pm.ServiceInfo
                                    .FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    );
                } catch (Exception ex) {
                    startForeground(NOTIFICATION_ID, notification);
                }
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            startRinging();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return START_NOT_STICKY;
    }

    private Alarm findAlarm(int id) {
        for (Alarm alarm : AlarmStorage.loadAlarms(this)) {
            if (alarm.getId() == id) {
                return alarm;
            }
        }
        return null;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public Alarm getCurrentAlarm() {
        return currentAlarm;
    }

    public void stopAlarm() {
        stopRinging();

        ServiceCompat.stopForeground(
                this, ServiceCompat.STOP_FOREGROUND_REMOVE);

        stopSelf();
    }

    private void startRinging() {
        stopRinging();

        Uri uri = null;

        if (currentAlarm != null
                && currentAlarm.getRingtone() != null
                && !currentAlarm.getRingtone().isEmpty()) {
            try {
                uri = Uri.parse(currentAlarm.getRingtone());
            } catch (Exception ignored) {
            }
        }

        if (uri == null) {
            uri = RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_ALARM);
        }

        if (uri == null) {
            uri = RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_RINGTONE);
        }

        try {
            player = new MediaPlayer();
            player.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(
                                    AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
            );
            player.setDataSource(this, uri);
            player.setLooping(true);
            player.prepare();
            player.start();

        } catch (Exception e) {
            e.printStackTrace();

            if (player != null) {
                player.release();
                player = null;
            }
        }

        if (currentAlarm != null
                && currentAlarm.isVibrate()
                && vibrator != null
                && vibrator.hasVibrator()) {

            long[] pattern = {0, 800, 600};

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                        VibrationEffect.createWaveform(pattern, 0));
            } else {
                vibrator.vibrate(pattern, 0);
            }
        }
    }

    private void stopRinging() {
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    player.stop();
                }
            } catch (Exception ignored) {
            }

            player.release();
            player = null;
        }

        if (vibrator != null) {
            vibrator.cancel();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Báo thức",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Thông báo báo thức đang reo");
            channel.setSound(null, null);

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification buildNotification(Alarm alarm) {
        Intent ringIntent = new Intent(this, AlarmRingActivity.class);
        ringIntent.putExtra(
                AlarmScheduler.EXTRA_ALARM_ID, alarm.getId());
        ringIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
        );

        PendingIntent ringPending = PendingIntent.getActivity(
                this,
                alarm.getId() + 20000,
                ringIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Báo thức đang reo")
                .setContentText(
                        alarm.getLabel() == null
                                ? "Hãy hoàn thành mini game để tắt chuông"
                                : alarm.getLabel())
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setOngoing(true)
                .setContentIntent(ringPending)
                .setFullScreenIntent(ringPending, true)
                .build();
    }

    @Override
    public void onDestroy() {
        stopRinging();
        super.onDestroy();
    }
}
