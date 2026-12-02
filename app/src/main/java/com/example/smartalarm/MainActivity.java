package com.example.smartalarm;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.appcompat.app.AlertDialog;


public class MainActivity extends AppCompatActivity {

    private TextView tvEmpty;
    private RecyclerView rvAlarms;
    private FloatingActionButton fabAdd;

    private ArrayList<Alarm> alarms;
    private AlarmAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvEmpty = findViewById(R.id.tvEmpty);
        rvAlarms = findViewById(R.id.rvAlarms);
        fabAdd = findViewById(R.id.fabAdd);

        alarms = AlarmStorage.loadAlarms(this);

        rvAlarms.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AlarmAdapter(
                alarms,
                new AlarmAdapter.OnAlarmActionListener() {
                    @Override
                    public void onEnabledChanged(
                            Alarm alarm, boolean enabled) {
                        AlarmStorage.saveAlarms(
                                MainActivity.this, alarms);

                        if (enabled) {
                            AlarmScheduler.schedule(MainActivity.this, alarm);
                        } else {
                            AlarmScheduler.cancel(MainActivity.this, alarm.getId());
                        }
                    }

                    @Override
                    public void onAlarmClicked(Alarm alarm) {
                        Intent intent = new Intent(
                                MainActivity.this,
                                AddEditAlarmActivity.class);

                        intent.putExtra("alarm_id", alarm.getId());

                        startActivity(intent);
                    }
                });

        rvAlarms.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEditAlarmActivity.class);

            startActivity(intent);
        });

        updateEmptyView();
        checkAlarmPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (alarms != null && adapter != null) {
            alarms.clear();
            alarms.addAll(AlarmStorage.loadAlarms(this));
            adapter.notifyDataSetChanged();
            updateEmptyView();
        }
    }

    private void updateEmptyView() {
        boolean isEmpty = alarms.isEmpty();

        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvAlarms.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void checkAlarmPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{
                                android.Manifest.permission.POST_NOTIFICATIONS
                        },
                        100
                );
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager manager = getSystemService(AlarmManager.class);

            if (manager != null && !manager.canScheduleExactAlarms()) {
                new AlertDialog.Builder(this)
                        .setTitle("Cần cấp quyền báo thức")
                        .setMessage(
                                "Hãy cho phép SmartAlarm đặt báo thức chính xác "
                                        + "để chuông reo gần đúng giờ đã chọn.")
                        .setPositiveButton("Mở cài đặt", (dialog, which) -> {
                            Intent intent = new Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:" + getPackageName())
                            );
                            startActivity(intent);
                        })
                        .setNegativeButton("Để sau", null)
                        .show();
            }
        }

        if (Build.VERSION.SDK_INT >= 34) {
            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null && !manager.canUseFullScreenIntent()) {
                new AlertDialog.Builder(this)
                        .setTitle("Quyền hiển thị toàn màn hình")
                        .setMessage(
                                "Nếu muốn màn hình mini game tự hiện khi khóa máy, "
                                        + "hãy cho phép SmartAlarm hiển thị toàn màn hình.")
                        .setPositiveButton("Mở cài đặt", (dialog, which) -> {
                            Intent intent = new Intent(
                                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                    Uri.parse("package:" + getPackageName())
                            );
                            startActivity(intent);
                        })
                        .setNegativeButton("Để sau", null)
                        .show();
            }
        }
    }

}
