package com.example.smartalarm;

import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AddEditAlarmActivity extends AppCompatActivity {

    private TimePicker timePicker;
    private EditText edtLabel;
    private RadioGroup rgRepeat;
    private RadioGroup rgGame;
    private CheckBox[] dayChecks;
    private Spinner spWeekday;
    private Spinner spRounds;
    private TextView tvRingtone;

    private String selectedRingtoneUri = "";
    private ActivityResultLauncher<Intent> ringtonePickerLauncher;

    private Alarm editingAlarm;
    private int editingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_alarm);

        timePicker = findViewById(R.id.timePicker);
        edtLabel = findViewById(R.id.edtLabel);
        rgRepeat = findViewById(R.id.rgRepeat);
        rgGame = findViewById(R.id.rgGame);

        spWeekday = findViewById(R.id.spWeekday);
        spRounds = findViewById(R.id.spRounds);
        tvRingtone = findViewById(R.id.tvRingtone);
        Button btnPickRingtone = findViewById(R.id.btnPickRingtone);

        ringtonePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getParcelableExtra(
                                RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
                        if (uri != null) {
                            selectedRingtoneUri = uri.toString();
                            updateRingtoneDisplay(uri);
                        } else {
                            selectedRingtoneUri = "";
                            updateRingtoneDisplay(null);
                        }
                    }
                }
        );

        btnPickRingtone.setOnClickListener(v -> {
            Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Chọn nhạc chuông báo thức");
            if (selectedRingtoneUri != null && !selectedRingtoneUri.isEmpty()) {
                intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(selectedRingtoneUri));
            } else {
                intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
            }
            ringtonePickerLauncher.launch(intent);
        });

        android.widget.ArrayAdapter<String> weekdayAdapter = new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"});
        weekdayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spWeekday.setAdapter(weekdayAdapter);

        android.widget.ArrayAdapter<String> roundsAdapter = new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"});
        roundsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRounds.setAdapter(roundsAdapter);

        View layoutWeekly = findViewById(R.id.layoutWeekly);
        View layoutDays = findViewById(R.id.layoutDays);

        rgRepeat.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbWeekly) {
                layoutWeekly.setVisibility(View.VISIBLE);
                layoutDays.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbCustom) {
                layoutWeekly.setVisibility(View.GONE);
                layoutDays.setVisibility(View.VISIBLE);
            } else {
                layoutWeekly.setVisibility(View.GONE);
                layoutDays.setVisibility(View.GONE);
            }
        });

        dayChecks = new CheckBox[]{
                findViewById(R.id.cbMon),
                findViewById(R.id.cbTue),
                findViewById(R.id.cbWed),
                findViewById(R.id.cbThu),
                findViewById(R.id.cbFri),
                findViewById(R.id.cbSat),
                findViewById(R.id.cbSun)
        };

        timePicker.setIs24HourView(true);

        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        int alarmId = getIntent().getIntExtra("alarm_id", -1);

        if (alarmId != -1) {
            editingId = alarmId;
            editingAlarm = findAlarmById(alarmId);

            if (editingAlarm != null) {
                loadAlarm(editingAlarm);
            }
        } else {
            spRounds.setSelection(2); // Mặc định 3 vòng
            updateRingtoneDisplay(null);
        }

        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveAlarm());
    }

    private void updateRingtoneDisplay(Uri uri) {
        if (uri == null) {
            tvRingtone.setText("Mặc định");
        } else {
            try {
                Ringtone ringtone = RingtoneManager.getRingtone(this, uri);
                String title = ringtone != null ? ringtone.getTitle(this) : "Đã chọn nhạc chuông";
                tvRingtone.setText(title);
            } catch (Exception e) {
                tvRingtone.setText("Đã chọn nhạc chuông");
            }
        }
    }

    private Alarm findAlarmById(int id) {
        ArrayList<Alarm> list = AlarmStorage.loadAlarms(this);

        for (Alarm alarm : list) {
            if (alarm.getId() == id) {
                return alarm;
            }
        }

        return null;
    }

    private void loadAlarm(Alarm alarm) {
        timePicker.setHour(alarm.getHour());
        timePicker.setMinute(alarm.getMinute());
        edtLabel.setText(alarm.getLabel());

        selectedRingtoneUri = alarm.getRingtone();
        if (selectedRingtoneUri != null && !selectedRingtoneUri.isEmpty()) {
            try {
                updateRingtoneDisplay(Uri.parse(selectedRingtoneUri));
            } catch (Exception e) {
                updateRingtoneDisplay(null);
            }
        } else {
            updateRingtoneDisplay(null);
        }

        String repeat = alarm.getRepeatType();
        View layoutWeekly = findViewById(R.id.layoutWeekly);
        View layoutDays = findViewById(R.id.layoutDays);

        if ("DAILY".equals(repeat)) {
            rgRepeat.check(R.id.rbDaily);
            layoutWeekly.setVisibility(View.GONE);
            layoutDays.setVisibility(View.GONE);
        } else if ("WEEKLY".equals(repeat)) {
            rgRepeat.check(R.id.rbWeekly);
            layoutWeekly.setVisibility(View.VISIBLE);
            layoutDays.setVisibility(View.GONE);
            if (!alarm.getRepeatDays().isEmpty()) {
                int day = alarm.getRepeatDays().get(0);
                if (day >= 1 && day <= 7) {
                    spWeekday.setSelection(day - 1);
                }
            }
        } else if ("CUSTOM".equals(repeat)) {
            rgRepeat.check(R.id.rbCustom);
            layoutWeekly.setVisibility(View.GONE);
            layoutDays.setVisibility(View.VISIBLE);
        } else {
            rgRepeat.check(R.id.rbOnce);
            layoutWeekly.setVisibility(View.GONE);
            layoutDays.setVisibility(View.GONE);
        }

        for (int i = 0; i < dayChecks.length; i++) {
            dayChecks[i].setChecked(
                    alarm.getRepeatDays().contains(i + 1));
        }

        if ("SEQUENCE".equals(alarm.getGameType())) {
            rgGame.check(R.id.rbGameSequence);
        } else {
            rgGame.check(R.id.rbGameMath);
        }

        int roundsPosition = alarm.getGameRounds() - 1;
        if (roundsPosition >= 0
                && roundsPosition < spRounds.getCount()) {
            spRounds.setSelection(roundsPosition);
        }

        androidx.appcompat.widget.SwitchCompat swVibrate = findViewById(R.id.swVibrate);
        swVibrate.setChecked(alarm.isVibrate());
    }

    private void saveAlarm() {
        if (editingAlarm == null) {
            editingAlarm = new Alarm();
            editingAlarm.setId(getNextId());
            editingAlarm.setEnabled(true);
        }

        editingAlarm.setHour(timePicker.getHour());
        editingAlarm.setMinute(timePicker.getMinute());

        String label = edtLabel.getText().toString().trim();

        if (label.isEmpty()) {
            label = "Báo thức";
        }

        editingAlarm.setLabel(label);

        int repeatId = rgRepeat.getCheckedRadioButtonId();

        if (repeatId == R.id.rbDaily) {
            editingAlarm.setRepeatType("DAILY");
        } else if (repeatId == R.id.rbWeekly) {
            editingAlarm.setRepeatType("WEEKLY");
        } else if (repeatId == R.id.rbCustom) {
            editingAlarm.setRepeatType("CUSTOM");
        } else {
            editingAlarm.setRepeatType("ONCE");
        }

        ArrayList<Integer> selectedDays = new ArrayList<>();

        for (int i = 0; i < dayChecks.length; i++) {
            if (dayChecks[i].isChecked()) {
                selectedDays.add(i + 1);
            }
        }

        if ("WEEKLY".equals(editingAlarm.getRepeatType())) {
            selectedDays.clear();
            selectedDays.add(spWeekday.getSelectedItemPosition() + 1);
        }

        if ("DAILY".equals(editingAlarm.getRepeatType())) {
            selectedDays.clear();

            for (int i = 1; i <= 7; i++) {
                selectedDays.add(i);
            }
        }

        if ("ONCE".equals(editingAlarm.getRepeatType())) {
            selectedDays.clear();
        }

        if ("CUSTOM".equals(editingAlarm.getRepeatType())
                && selectedDays.isEmpty()) {
            Toast.makeText(this,
                    "Bạn hãy chọn ít nhất một ngày lặp",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        editingAlarm.setRepeatDays(selectedDays);

        int gameId = rgGame.getCheckedRadioButtonId();

        if (gameId == R.id.rbGameSequence) {
            editingAlarm.setGameType("SEQUENCE");
        } else {
            editingAlarm.setGameType("MATH");
        }

        String roundsText = spRounds.getSelectedItem().toString();
        int rounds = 3;

        try {
            rounds = Integer.parseInt(roundsText);
        } catch (NumberFormatException ignored) {
            // Giữ giá trị mặc định nếu Spinner không chứa số.
        }

        editingAlarm.setGameRounds(rounds);
        editingAlarm.setRingtone(selectedRingtoneUri);

        androidx.appcompat.widget.SwitchCompat swVibrate = findViewById(R.id.swVibrate);
        editingAlarm.setVibrate(swVibrate.isChecked());

        ArrayList<Alarm> list = AlarmStorage.loadAlarms(this);

        if (editingId != -1) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId() == editingId) {
                    list.set(i, editingAlarm);
                    break;
                }
            }
        } else {
            list.add(editingAlarm);
        }

        AlarmStorage.saveAlarms(this, list);

        if (editingAlarm.isEnabled()) {
            AlarmScheduler.schedule(this, editingAlarm);
        } else {
            AlarmScheduler.cancel(this, editingAlarm.getId());
        }

        Toast.makeText(this, "Đã lưu báo thức",
                Toast.LENGTH_SHORT).show();

        finish();
    }

    private int getNextId() {
        ArrayList<Alarm> list = AlarmStorage.loadAlarms(this);
        int onMaxId = 0;

        for (Alarm alarm : list) {
            if (alarm.getId() > onMaxId) {
                onMaxId = alarm.getId();
            }
        }

        return onMaxId + 1;
    }
}
