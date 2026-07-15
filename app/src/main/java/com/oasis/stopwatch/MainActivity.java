package com.oasis.stopwatch;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI elements
    private TextView tvTime;
    private MaterialButton btnStart, btnPause, btnLap, btnReset;
    private ListView listViewLaps;

    // Timing logic variables
    private Handler handler;
    private long startTime = 0L;
    private long timeBuff = 0L;
    private long updateTime = 0L;
    private boolean isRunning = false;

    // Lap functionality
    private ArrayList<String> lapsList;
    private LapAdapter lapAdapter;

    // Runnable to update time on UI thread
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRunning) {
                long millisecondTime = SystemClock.uptimeMillis() - startTime;
                updateTime = timeBuff + millisecondTime;
                updateTimerText(updateTime);
                handler.postDelayed(this, 10); // Update every 10 milliseconds
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        tvTime = findViewById(R.id.tvTime);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnLap = findViewById(R.id.btnLap);
        btnReset = findViewById(R.id.btnReset);
        listViewLaps = findViewById(R.id.listViewLaps);

        handler = new Handler(Looper.getMainLooper());
        lapsList = new ArrayList<>();
        lapAdapter = new LapAdapter(this, lapsList);
        listViewLaps.setAdapter(lapAdapter);

        // Restore state if recreated (e.g., orientation change)
        if (savedInstanceState != null) {
            isRunning = savedInstanceState.getBoolean("isRunning");
            startTime = savedInstanceState.getLong("startTime");
            timeBuff = savedInstanceState.getLong("timeBuff");
            updateTime = savedInstanceState.getLong("updateTime");
            ArrayList<String> restoredLaps = savedInstanceState.getStringArrayList("lapsList");
            if (restoredLaps != null) {
                lapsList.addAll(restoredLaps);
                lapAdapter.notifyDataSetChanged();
            }
            updateTimerText(updateTime);
        }

        // Set Click Listeners
        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnLap.setOnClickListener(v -> recordLap());
        btnReset.setOnClickListener(v -> resetTimer());

        updateButtonStates();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // If it was running, we resume the UI update handler
        if (isRunning) {
            handler.post(timerRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop UI thread handler calls to conserve resources when activity is not visible
        handler.removeCallbacks(timerRunnable);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("isRunning", isRunning);
        outState.putLong("startTime", startTime);
        outState.putLong("timeBuff", timeBuff);
        outState.putLong("updateTime", updateTime);
        outState.putStringArrayList("lapsList", lapsList);
    }

    private void startTimer() {
        if (!isRunning) {
            isRunning = true;
            startTime = SystemClock.uptimeMillis();
            handler.post(timerRunnable);
            updateButtonStates();
        }
    }

    private void pauseTimer() {
        if (isRunning) {
            isRunning = false;
            timeBuff += SystemClock.uptimeMillis() - startTime;
            handler.removeCallbacks(timerRunnable);
            updateButtonStates();
        }
    }

    private void resetTimer() {
        isRunning = false;
        startTime = 0L;
        timeBuff = 0L;
        updateTime = 0L;
        handler.removeCallbacks(timerRunnable);
        tvTime.setText("00:00:00.00");
        lapsList.clear();
        lapAdapter.notifyDataSetChanged();
        updateButtonStates();
    }

    private void recordLap() {
        if (isRunning || updateTime > 0) {
            int lapIndex = lapsList.size() + 1;
            String lapTimeStr = formatTime(updateTime);
            String lapEntry = String.format(Locale.getDefault(), "Lap %02d|%s", lapIndex, lapTimeStr);
            // Insert at the beginning of list so the newest lap is at the top
            lapsList.add(0, lapEntry);
            lapAdapter.notifyDataSetChanged();
        }
    }

    private void updateTimerText(long timeMs) {
        tvTime.setText(formatTime(timeMs));
    }

    private String formatTime(long timeMs) {
        int secs = (int) (timeMs / 1000);
        int mins = secs / 60;
        secs = secs % 60;
        int hours = mins / 60;
        mins = mins % 60;
        int milliseconds = (int) (timeMs % 1000);
        int centiseconds = milliseconds / 10;

        return String.format(Locale.getDefault(), "%02d:%02d:%02d.%02d", hours, mins, secs, centiseconds);
    }

    private void updateButtonStates() {
        if (isRunning) {
            // Running state
            setButtonActive(btnStart, false, R.color.btn_inactive, R.color.text_inactive);
            setButtonActive(btnPause, true, R.color.btn_active_stop, R.color.text_active);
            setButtonActive(btnLap, true, R.color.btn_active_lap, R.color.text_active);
            setButtonActive(btnReset, false, R.color.btn_inactive, R.color.text_inactive);
        } else if (updateTime > 0) {
            // Paused state
            setButtonActive(btnStart, true, R.color.btn_active_start, R.color.text_active);
            setButtonActive(btnPause, false, R.color.btn_inactive, R.color.text_inactive);
            setButtonActive(btnLap, false, R.color.btn_inactive, R.color.text_inactive);
            setButtonActive(btnReset, true, R.color.btn_active_reset, R.color.text_active);
        } else {
            // Idle / Reset state
            setButtonActive(btnStart, true, R.color.btn_active_start, R.color.text_active);
            setButtonActive(btnPause, false, R.color.btn_inactive, R.color.text_inactive);
            setButtonActive(btnLap, false, R.color.btn_inactive, R.color.text_inactive);
            setButtonActive(btnReset, false, R.color.btn_inactive, R.color.text_inactive);
        }
    }

    private void setButtonActive(MaterialButton button, boolean active, int bgColorRes, int textColorRes) {
        button.setEnabled(active);
        button.setBackgroundTintList(ContextCompat.getColorStateList(this, bgColorRes));
        button.setTextColor(ContextCompat.getColor(this, textColorRes));
    }

    // Custom adapter to inflate the formatted lap list items
    private static class LapAdapter extends ArrayAdapter<String> {

        public LapAdapter(Context context, ArrayList<String> laps) {
            super(context, 0, laps);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            String lapEntry = getItem(position);
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.lap_item, parent, false);
            }

            TextView tvLapNumber = convertView.findViewById(R.id.tvLapNumber);
            TextView tvLapTime = convertView.findViewById(R.id.tvLapTime);

            if (lapEntry != null && lapEntry.contains("|")) {
                String[] parts = lapEntry.split("\\|");
                if (parts.length == 2) {
                    tvLapNumber.setText(parts[0]);
                    tvLapTime.setText(parts[1]);
                }
            }

            return convertView;
        }
    }
}
