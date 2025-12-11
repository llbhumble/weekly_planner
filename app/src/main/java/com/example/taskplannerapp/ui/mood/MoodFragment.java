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
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MoodFragment extends Fragment {

    private TextView emojiHappy, emojiNeutral, emojiSad;
    private TaskRepository taskRepository;
    // Using an ExecutorService for better thread management than raw new Thread()
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mood, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // TaskDbHelper initialization is no longer needed directly here, as TaskRepository handles it.
        // taskRepository initialization
        taskRepository = new TaskRepository(requireContext());

        emojiHappy = view.findViewById(R.id.mood3);
        emojiNeutral = view.findViewById(R.id.mood2);
        emojiSad = view.findViewById(R.id.mood1);

        emojiHappy.setOnClickListener(v -> saveMood("😊"));
        emojiNeutral.setOnClickListener(v -> saveMood("😐"));
        emojiSad.setOnClickListener(v -> saveMood("😞"));

        // Load data on a background thread immediately
        loadLastWeekAverage();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Shut down the executor service when the fragment is destroyed
        executorService.shutdown();
    }


    private void saveMood(String moodEmoji) {
        // FIX: Initialize Calendar inside the method to avoid NullPointerException
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        final long dateMillis = calendar.getTimeInMillis();

        // Safety check
        if (taskRepository == null || getContext() == null) {
            return;
        }

        // Database WRITE operation on a background thread
        executorService.execute(() -> {
            // New dedicated saveMood method ensures we save to the moods table.
            taskRepository.saveMood(dateMillis, moodEmoji);

            // UI UPDATE (Return to Main Thread)
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Mood saved!", Toast.LENGTH_SHORT).show();
                    loadLastWeekAverage();
                });
            }
        });
    }

    private void loadLastWeekAverage() {
        // Database READ operation on a background thread
        executorService.execute(() -> {
            int total = 0;
            int count = 0;

            // Define the range to exclude the current day:
            Calendar todayCal = Calendar.getInstance();
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);

            // Upper bound: 1 millisecond before today's midnight (start of today)
            final long endRange = todayCal.getTimeInMillis() - 1;
            // Lower bound: Start of 7 days ago (to cover 7 full days)
            final long startRange = todayCal.getTimeInMillis() - (7L * 24 * 60 * 60 * 1000);

            // Use the repository method to get the cursor from the new MOODS table
            Cursor cursor = taskRepository.getLastWeekMoodsCursor(startRange, endRange);

            while (cursor.moveToNext()) {
                // Access the new column name (COL_MOOD_EMOJI)
                // Use getColumnIndexOrThrow for safer access
                int columnIndex = cursor.getColumnIndexOrThrow(TaskDbHelper.COL_MOOD);
                String mood = cursor.getString(columnIndex);

                if (mood.equals("😞")) total += 1;
                else if (mood.equals("😐")) total += 2;
                else if (mood.equals("😊")) total += 3;

                count++;
            }

            cursor.close();

            // Switch back to the main thread to update the UI
            if (getActivity() != null) {
                final int finalTotal = total;
                final int finalCount = count;
                getActivity().runOnUiThread(() -> {
                    showAverage(finalTotal, finalCount);
                });
            }
        });
    }

    private void showAverage(int total, int count) {
        // This method is now safely called on the main thread
        TextView emoji = requireView().findViewById(R.id.averageMoodResult);
        TextView label = requireView().findViewById(R.id.averageMoodText);

        if (count == 0) {
            emoji.setText("—");
            label.setText("Last Week Average Mood:");
            return;
        }

        float avg = (float) total / count;
        String moodEmoji;


        if (avg >= 2.5) {
            moodEmoji = "😊";

        } else if (avg >= 1.5) {
            moodEmoji = "😐";

        } else {
            moodEmoji = "😞";

        }

        emoji.setText(moodEmoji);
    }
}