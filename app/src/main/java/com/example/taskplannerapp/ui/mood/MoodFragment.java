package com.example.taskplannerapp.ui.mood;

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
import java.util.Locale; // Used for formatting
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MoodFragment extends Fragment {

    private TextView emojiHappy, emojiNeutral, emojiSad;
    // 🔥 NEW: References for the average display TextViews
    private TextView tvAverageResult, tvAverageLabel;
    private TaskRepository taskRepository;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mood, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        taskRepository = new TaskRepository(requireContext());

        // Mood selection buttons (IDs assumed correct)
        emojiHappy = view.findViewById(R.id.mood3);
        emojiNeutral = view.findViewById(R.id.mood2);
        emojiSad = view.findViewById(R.id.mood1);

        // 🔥 NEW: Find the result TextViews
        tvAverageResult = view.findViewById(R.id.averageMoodResult);
        tvAverageLabel = view.findViewById(R.id.averageMoodText);

        emojiHappy.setOnClickListener(v -> saveMood("😊"));
        emojiNeutral.setOnClickListener(v -> saveMood("😐"));
        emojiSad.setOnClickListener(v -> saveMood("😞"));

        loadLastWeekAverage();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }

    // Helper to normalize date (midnight)
    private long normalizeDate(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }


    private void saveMood(String moodEmoji) {
        // 🔥 FIX: Use the normalizeDate helper method
        final long dateMillis = normalizeDate(System.currentTimeMillis());

        if (taskRepository == null || getContext() == null) {
            return;
        }

        executorService.execute(() -> {
            taskRepository.saveMood(dateMillis, moodEmoji);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Mood saved!", Toast.LENGTH_SHORT).show();
                    loadLastWeekAverage(); // Recalculate average
                });
            }
        });
    }

    private void loadLastWeekAverage() {
        executorService.execute(() -> {
            int totalScore = 0;
            int count = 0;

            // Define the range: 7 days up to (but not including) today.
            long nowNormalized = normalizeDate(System.currentTimeMillis());

            // endRange: 1 millisecond before today's midnight (to include only past days)
            final long endRange = nowNormalized - 1;

            // startRange: 7 full days (7 * 24 * 3600 * 1000 ms) before today's midnight.
            final long startRange = nowNormalized - (7L * 24 * 60 * 60 * 1000);

            // Safety check
            if (taskRepository == null) return;

            // Cursor from TaskRepository's MOODS table query
            Cursor cursor = taskRepository.getLastWeekMoodsCursor(startRange, endRange);

            while (cursor.moveToNext()) {
                // 🔥 CRITICAL FIX: Read the COL_MOOD_EMOJI column from the MOODS table
                int columnIndex = cursor.getColumnIndexOrThrow(TaskDbHelper.COL_MOOD_EMOJI);
                String mood = cursor.getString(columnIndex);

                if (mood.equals("😞")) totalScore += 1;
                else if (mood.equals("😐")) totalScore += 2;
                else if (mood.equals("😊")) totalScore += 3;

                count++;
            }

            cursor.close();

            if (getActivity() != null) {
                final int finalTotal = totalScore;
                final int finalCount = count;
                getActivity().runOnUiThread(() -> {
                    showAverage(finalTotal, finalCount);
                });
            }
        });
    }

    private void showAverage(int total, int count) {
        // Use the member variables initialized in onViewCreated
        if (tvAverageResult == null || tvAverageLabel == null) return;

        if (count == 0) {
            tvAverageResult.setText("—");
            tvAverageLabel.setText("Last Week Average Mood (No data):");
            return;
        }

        float avg = (float) total / count;
        String moodEmoji;
        String labelText;


        if (avg >= 2.5) {
            moodEmoji = "😊";
            labelText = "Last 7 days Avg Mood: Happy";
        } else if (avg >= 1.5) {
            moodEmoji = "😐";
            labelText = "Last 7 days Avg Mood: Neutral";
        } else {
            moodEmoji = "😞";
            labelText = " Last 7 days Avg Mood: Sad";
        }

        // Display results
        tvAverageResult.setText(moodEmoji);
        tvAverageLabel.setText(String.format(Locale.getDefault(), "%s (%d days)", labelText, count));
    }
}