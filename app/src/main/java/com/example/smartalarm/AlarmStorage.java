
package com.example.smartalarm;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class AlarmStorage {

    private static final String PREF_NAME = "SmartAlarmPrefs";
    private static final String KEY_ALARMS = "alarms";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE
        );
    }

    public static void saveAlarms(Context context, ArrayList<Alarm> alarms) {
        JSONArray jsonArray = new JSONArray();

        try {
            for (Alarm alarm : alarms) {
                JSONObject object = new JSONObject();

                object.put("id", alarm.getId());
                object.put("hour", alarm.getHour());
                object.put("minute", alarm.getMinute());
                object.put("label", alarm.getLabel());
                object.put("enabled", alarm.isEnabled());
                object.put("repeatType", alarm.getRepeatType());
                object.put("ringtone", alarm.getRingtone());
                object.put("vibrate", alarm.isVibrate());
                object.put("gameType", alarm.getGameType());
                object.put("gameRounds", alarm.getGameRounds());

                JSONArray days = new JSONArray();
                for (int day : alarm.getRepeatDays()) {
                    days.put(day);
                }
                object.put("repeatDays", days);

                jsonArray.put(object);
            }

            getPrefs(context).edit()
                    .putString(KEY_ALARMS, jsonArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Alarm> loadAlarms(Context context) {
        ArrayList<Alarm> alarms = new ArrayList<>();

        String data = getPrefs(context).getString(KEY_ALARMS, "[]");

        try {
            JSONArray jsonArray = new JSONArray(data);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.getJSONObject(i);

                Alarm alarm = new Alarm();

                alarm.setId(object.optInt("id"));
                alarm.setHour(object.optInt("hour"));
                alarm.setMinute(object.optInt("minute"));
                alarm.setLabel(object.optString("label", "Báo thức"));
                alarm.setEnabled(object.optBoolean("enabled", true));
                alarm.setRepeatType(object.optString("repeatType", "ONCE"));
                alarm.setRingtone(object.optString("ringtone", ""));
                alarm.setVibrate(object.optBoolean("vibrate", true));
                String gameType = object.optString("gameType", "MATH");
                alarm.setGameType(gameType);
                int rounds = object.optInt("gameRounds", "SEQUENCE".equals(gameType) ? 1 : 3);
                if ("MATH".equals(gameType) && rounds < 3) {
                    rounds = 3;
                }
                alarm.setGameRounds(rounds);

                ArrayList<Integer> days = new ArrayList<>();
                JSONArray dayArray = object.optJSONArray("repeatDays");

                if (dayArray != null) {
                    for (int j = 0; j < dayArray.length(); j++) {
                        days.add(dayArray.optInt(j));
                    }
                }

                alarm.setRepeatDays(days);
                alarms.add(alarm);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return alarms;
    }
}
