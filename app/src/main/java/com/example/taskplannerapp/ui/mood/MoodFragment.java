package com.example.taskplannerapp.ui.mood;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.TaskDbHelper;
import com.example.taskplannerapp.data.TaskRepository;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MoodFragment extends Fragment {

    private TextView emojiHappy, emojiNeutral, emojiSad;
    private TextView tvAverageResult, tvAverageLabel;

    private TaskRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_mood, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        repository = new TaskRepository(requireContext());

        emojiHappy = view.findViewById(R.id.mood3);
        emojiNeutral = view.findViewById(R.id.mood2);
        emojiSad = view.findViewById(R.id.mood1);

        tvAverageResult = view.findViewById(R.id.averageMoodResult);
        tvAverageLabel = view.findViewById(R.id.averageMoodText);

        emojiHappy.setOnClickListener(v -> onMoodClicked("😊"));
        emojiNeutral.setOnClickListener(v -> onMoodClicked("😐"));
        emojiSad.setOnClickListener(v -> onMoodClicked("😞"));

        loadLastWeekAverage();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    // ---------------------------
    // Mood input logic
    // ---------------------------

    private void onMoodClicked(String emoji) {
        long today = normalizeDate(System.currentTimeMillis());

        executor.execute(() -> {
            boolean exists = repository.hasMoodForDate(today);

            if (exists) {
                requireActivity().runOnUiThread(() ->
                        showConfirmDialog(today, emoji)
                );
            } else {
                saveMood(today, emoji);
            }
        });
    }

    private void showConfirmDialog(long date, String emoji) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Change Mood?")
                .setMessage("You already saved today's mood. Do you want to change it?")
                .setPositiveButton("Yes", (d, w) -> saveMood(date, emoji))
                .setNegativeButton("No", null)
                .show();
    }

    private void saveMood(long date, String emoji) {
        executor.execute(() -> {
            repository.saveMood(date, emoji);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), "Mood saved", Toast.LENGTH_SHORT).show();
                loadLastWeekAverage();
            });
        });
    }

    // ---------------------------
    // Average mood (LAST WEEK)
    // ---------------------------

    private void loadLastWeekAverage() {
        executor.execute(() -> {

            Calendar cal = Calendar.getInstance();
            normalizeCalendar(cal);

            // Move to start of THIS week
            cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

            // Move to LAST week
            cal.add(Calendar.WEEK_OF_YEAR, -1);
            long start = cal.getTimeInMillis();

            // End = Sunday of last week
            cal.add(Calendar.DAY_OF_WEEK, 6);
            long end = cal.getTimeInMillis() + (24 * 60 * 60 * 1000 - 1);

            Cursor cursor = repository.getLastWeekMoodsCursor(start, end);

            int total = 0;
            int count = 0;

            while (cursor.moveToNext()) {
                String mood = cursor.getString(
                        cursor.getColumnIndexOrThrow(TaskDbHelper.COL_MOOD_EMOJI)
                );

                if ("😞".equals(mood)) total += 1;
                else if ("😐".equals(mood)) total += 2;
                else if ("😊".equals(mood)) total += 3;

                count++;
            }
            cursor.close();

            int finalTotal = total;
            int finalCount = count;

            requireActivity().runOnUiThread(() ->
                    showAverage(finalTotal, finalCount)
            );
        });
    }

    private void showAverage(int total, int count) {
        if (count == 0) {
            tvAverageResult.setText("—");
            tvAverageLabel.setText("Last Week Avg Mood (No data)");
            return;
        }

        float avg = (float) total / count;

        String emoji;
        String label;

        if (avg >= 2.5) {
            emoji = "😊";
            label = "Last Week Avg Mood: Happy";
        } else if (avg >= 1.5) {
            emoji = "😐";
            label = "Last Week Avg Mood: Neutral";
        } else {
            emoji = "😞";
            label = "Last Week Avg Mood: Sad";
        }

        tvAverageResult.setText(emoji);
        tvAverageLabel.setText(
                String.format(Locale.getDefault(), "%s (%d days)", label, count)
        );
    }

    // ---------------------------
    // Helpers
    // ---------------------------

    private long normalizeDate(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        normalizeCalendar(c);
        return c.getTimeInMillis();
    }

    private void normalizeCalendar(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }
}
