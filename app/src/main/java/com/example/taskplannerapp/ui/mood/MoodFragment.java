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

    // --------------------------------------------------
    // MOOD CLICK HANDLER (CHECK IF ALREADY SAVED)
    // --------------------------------------------------
    private void onMoodClicked(String emoji) {
        long today = normalizeDate(System.currentTimeMillis());

        executor.execute(() -> {
            Cursor c = repository.getLastWeekMoodsCursor(today, today);

            boolean alreadySaved = c.moveToFirst();
            c.close();

            if (alreadySaved) {
                requireActivity().runOnUiThread(() ->
                        showConfirmDialog(emoji, today)
                );
            } else {
                saveMood(today, emoji);
            }
        });
    }

    // --------------------------------------------------
    // CONFIRM DIALOG
    // --------------------------------------------------
    private void showConfirmDialog(String emoji, long dateMillis) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Change Mood?")
                .setMessage("You already selected today's mood.\nDo you want to change it?")
                .setPositiveButton("Yes", (d, w) ->
                        saveMood(dateMillis, emoji))
                .setNegativeButton("No", null)
                .show();
    }

    // --------------------------------------------------
    // SAVE MOOD
    // --------------------------------------------------
    private void saveMood(long dateMillis, String emoji) {
        executor.execute(() -> {
            repository.saveMood(dateMillis, emoji);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), "Mood saved!", Toast.LENGTH_SHORT).show();
                loadLastWeekAverage();
            });
        });
    }

    // --------------------------------------------------
    // LOAD LAST WEEK AVERAGE
    // --------------------------------------------------
    private void loadLastWeekAverage() {
        executor.execute(() -> {
            int total = 0;
            int count = 0;

            long today = normalizeDate(System.currentTimeMillis());
            long start = today - (7L * 24 * 60 * 60 * 1000);

            Cursor cursor = repository.getLastWeekMoodsCursor(start, today - 1);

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

    // --------------------------------------------------
    // SHOW AVERAGE RESULT
    // --------------------------------------------------
    private void showAverage(int total, int count) {
        if (count == 0) {
            tvAverageResult.setText("—");
            tvAverageLabel.setText("Last 7 days mood (No data)");
            return;
        }

        float avg = (float) total / count;

        String emoji;
        String label;

        if (avg >= 2.5f) {
            emoji = "😊";
            label = "Happy";
        } else if (avg >= 1.5f) {
            emoji = "😐";
            label = "Neutral";
        } else {
            emoji = "😞";
            label = "Sad";
        }

        tvAverageResult.setText(emoji);
        tvAverageLabel.setText(
                String.format(Locale.getDefault(),
                        "Last 7 days Avg Mood: %s (%d days)", label, count)
        );
    }

    // --------------------------------------------------
    // DATE NORMALIZATION
    // --------------------------------------------------
    private long normalizeDate(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
