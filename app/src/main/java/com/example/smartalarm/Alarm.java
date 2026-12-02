package com.example.smartalarm;

import java.io.Serializable;
import java.util.ArrayList;

public class Alarm implements Serializable {

    private int id;
    private int hour;
    private int minute;
    private String label;
    private boolean enabled;
    private String repeatType;
    private ArrayList<Integer> repeatDays;
    private String ringtone;
    private boolean vibrate;
    private String gameType;
    private int gameRounds;

    public Alarm() {
        repeatDays = new ArrayList<>();
        label = "Báo thức";
        enabled = true;
        repeatType = "ONCE";
        ringtone = "";
        vibrate = true;
        gameType = "MATH";
        gameRounds = 3;
    }

    public Alarm(int id, int hour, int minute, String label) {
        this();
        this.id = id;
        this.hour = hour;
        this.minute = minute;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRepeatType() {
        return repeatType;
    }

    public void setRepeatType(String repeatType) {
        this.repeatType = repeatType;
    }

    public ArrayList<Integer> getRepeatDays() {
        return repeatDays;
    }

    public void setRepeatDays(ArrayList<Integer> repeatDays) {
        this.repeatDays = repeatDays;
    }

    public String getRingtone() {
        return ringtone;
    }

    public void setRingtone(String ringtone) {
        this.ringtone = ringtone;
    }

    public boolean isVibrate() {
        return vibrate;
    }

    public void setVibrate(boolean vibrate) {
        this.vibrate = vibrate;
    }

    public String getGameType() {
        return gameType;
    }

    public void setGameType(String gameType) {
        this.gameType = gameType;
    }

    public int getGameRounds() {
        return gameRounds;
    }

    public void setGameRounds(int gameRounds) {
        this.gameRounds = gameRounds;
    }
}
