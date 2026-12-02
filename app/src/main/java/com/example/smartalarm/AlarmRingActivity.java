
package com.example.smartalarm;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AlarmRingActivity extends AppCompatActivity {

    private Alarm alarm;
    private int progress = 0;

    private TextView tvRingLabel;
    private TextView tvProgress;
    private TextView tvQuestion;
    private LinearLayout panelMath;
    private LinearLayout panelSequence;
    private GridLayout gridSequence;
    private final Button[] answerButtons = new Button[4];

    private MathQuestion question;
    private int nextNumber = 1;

    private AlarmService alarmService;
    private boolean bound = false;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            AlarmService.LocalBinder binder =
                    (AlarmService.LocalBinder) service;

            alarmService = binder.getService();
            bound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            alarmService = null;
            bound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        showOverLockScreen();
        setContentView(R.layout.activity_alarm_ring);

        int alarmId = getIntent().getIntExtra(
                AlarmScheduler.EXTRA_ALARM_ID, -1);

        alarm = findAlarm(alarmId);

        if (alarm == null) {
            alarm = new Alarm();
            alarm.setLabel("Báo thức");
        }

        if ("MATH".equals(alarm.getGameType()) && alarm.getGameRounds() < 3) {
            alarm.setGameRounds(3);
        }

        tvRingLabel = findViewById(R.id.tvRingLabel);
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        panelMath = findViewById(R.id.panelMath);
        panelSequence = findViewById(R.id.panelSequence);
        gridSequence = findViewById(R.id.gridSequence);

        answerButtons[0] = findViewById(R.id.btnAnswer1);
        answerButtons[1] = findViewById(R.id.btnAnswer2);
        answerButtons[2] = findViewById(R.id.btnAnswer3);
        answerButtons[3] = findViewById(R.id.btnAnswer4);

        tvRingLabel.setText(
                alarm.getLabel() == null || alarm.getLabel().isEmpty()
                        ? "Đã đến giờ báo thức"
                        : alarm.getLabel()
        );

        getOnBackPressedDispatcher().addCallback(
                this, new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        Toast.makeText(
                                AlarmRingActivity.this,
                                "Hãy hoàn thành mini game để tắt chuông!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        if ("SEQUENCE".equals(alarm.getGameType())) {
            panelMath.setVisibility(View.GONE);
            panelSequence.setVisibility(View.VISIBLE);
            newSequenceRound();
        } else {
            panelMath.setVisibility(View.VISIBLE);
            panelSequence.setVisibility(View.GONE);

            for (int i = 0; i < answerButtons.length; i++) {
                final int index = i;
                answerButtons[i].setOnClickListener(
                        v -> onAnswer(index));
            }

            newMathQuestion();
        }

        updateProgress();
    }

    private Alarm findAlarm(int id) {
        for (Alarm item : AlarmStorage.loadAlarms(this)) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    private void showOverLockScreen() {
        if (android.os.Build.VERSION.SDK_INT
                >= android.os.Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            );
        }

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onStart() {
        super.onStart();

        Intent intent = new Intent(this, AlarmService.class);
        bound = bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        if (bound) {
            unbindService(connection);
            bound = false;
        }

        super.onStop();
    }

    private void newMathQuestion() {
        question = MathQuestion.random();
        tvQuestion.setText(question.text);

        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setText(
                    String.valueOf(question.options.get(i)));
            answerButtons[i].setEnabled(true);
        }
    }

    private void onAnswer(int index) {
        if (question.options.get(index) == question.answer) {
            progress++;

            if (progress >= alarm.getGameRounds()) {
                onGameWon();
                return;
            }

            Toast.makeText(this, "Chính xác!",
                    Toast.LENGTH_SHORT).show();

        } else {
            progress = 0;

            Toast.makeText(this,
                    "Chưa đúng! Hãy tính lại từ đầu.",
                    Toast.LENGTH_SHORT).show();
        }

        updateProgress();
        newMathQuestion();
    }

    private void newSequenceRound() {
        nextNumber = 1;

        List<Integer> numbers = new ArrayList<>();

        for (int i = 1; i <= 9; i++) {
            numbers.add(i);
        }

        Collections.shuffle(numbers);

        for (int i = 0; i < gridSequence.getChildCount(); i++) {
            View child = gridSequence.getChildAt(i);

            if (!(child instanceof Button)) {
                continue;
            }

            Button button = (Button) child;
            int value = numbers.get(i);

            button.setText(String.valueOf(value));
            button.setEnabled(true);
            button.setAlpha(1f);
            button.setOnClickListener(
                    v -> onSequenceTap(button, value));
        }

        tvQuestion.setText(
                "Chạm các số theo thứ tự từ 1 đến 9");
        updateProgress();
    }

    private void onSequenceTap(Button button, int value) {
        if (value == nextNumber) {
            button.setEnabled(false);
            button.setAlpha(0.35f);
            nextNumber++;

            if (nextNumber > 9) {
                progress++;

                if (progress >= alarm.getGameRounds()) {
                    onGameWon();
                    return;
                }

                newSequenceRound();
            } else {
                updateProgress();
            }

        } else {
            Toast.makeText(this,
                    "Sai thứ tự! Hãy làm lại vòng này.",
                    Toast.LENGTH_SHORT).show();

            newSequenceRound();
        }
    }

    private void updateProgress() {
        String unit = "SEQUENCE".equals(alarm.getGameType())
                ? "Vòng "
                : "Câu ";

        tvProgress.setText(
                unit + Math.min(progress + 1, alarm.getGameRounds())
                        + "/" + alarm.getGameRounds());
    }

    private void onGameWon() {
        if (bound && alarmService != null) {
            alarmService.stopAlarm();
        } else {
            stopService(new Intent(this, AlarmService.class));
        }

        Toast.makeText(this,
                "Đã tắt báo thức. Chúc bạn một ngày tốt lành!",
                Toast.LENGTH_LONG).show();

        finish();
    }
}
