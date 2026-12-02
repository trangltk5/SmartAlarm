package com.example.smartalarm;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;
import java.util.Locale;

public class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder> {

    public interface OnAlarmActionListener {
        void onEnabledChanged(Alarm alarm, boolean enabled);
        void onAlarmClicked(Alarm alarm);
    }

    private final ArrayList<Alarm> alarms;
    private final OnAlarmActionListener listener;

    public AlarmAdapter(ArrayList<Alarm> alarms,
                        OnAlarmActionListener listener) {
        this.alarms = alarms;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlarmViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_alarm, parent, false);

        return new AlarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull AlarmViewHolder holder, int position) {

        Alarm alarm = alarms.get(position);

        holder.tvTime.setText(String.format(
                Locale.getDefault(), "%02d:%02d",
                alarm.getHour(), alarm.getMinute()));

        holder.tvLabel.setText(alarm.getLabel());

        String repeatText;
        if ("DAILY".equals(alarm.getRepeatType())) {
            repeatText = "Hằng ngày";
        } else if ("WEEKLY".equals(alarm.getRepeatType())) {
            repeatText = "Theo ngày đã chọn";
        } else {
            repeatText = "Một lần";
        }

        holder.tvRepeat.setText(repeatText);

        holder.swEnabled.setOnCheckedChangeListener(null);
        holder.swEnabled.setChecked(alarm.isEnabled());

        holder.swEnabled.setOnCheckedChangeListener(
                (buttonView, checked) -> {
                    alarm.setEnabled(checked);
                    if (listener != null) {
                        listener.onEnabledChanged(alarm, checked);
                    }
                });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAlarmClicked(alarm);
            }
        });
    }

    @Override
    public int getItemCount() {
        return alarms.size();
    }

    static class AlarmViewHolder extends RecyclerView.ViewHolder {

        TextView tvTime;
        TextView tvLabel;
        TextView tvRepeat;
        TextView tvExtra;
        SwitchCompat swEnabled;

        public AlarmViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTime = itemView.findViewById(R.id.tvTime);
            tvLabel = itemView.findViewById(R.id.tvLabel);
            tvRepeat = itemView.findViewById(R.id.tvRepeat);
            tvExtra = itemView.findViewById(R.id.tvExtra);
            swEnabled = itemView.findViewById(R.id.swEnabled);
        }
    }
}
