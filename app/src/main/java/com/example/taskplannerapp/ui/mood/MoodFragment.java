package com.example.taskplannerapp.ui.mood;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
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

public class MoodFragment extends Fragment {

    private TaskDbHelper dbHelper;
    private TextView emojiHappy, emojiNeutral, emojiSad;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mood, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new TaskDbHelper(requireContext());

        emojiHappy = view.findViewById(R.id.mood3);
        emojiNeutral = view.findViewById(R.id.mood2);
        emojiSad = view.findViewById(R.id.mood1);

        emojiHappy.setOnClickListener(v -> saveMood("😊"));
        emojiNeutral.setOnClickListener(v -> saveMood("😐"));
        emojiSad.setOnClickListener(v -> saveMood("😞"));

        loadLastWeekAverage();
    }

    private void saveMood(String moodEmoji) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_MOOD, moodEmoji);
        values.put(TaskDbHelper.COL_DATE, System.currentTimeMillis());
        values.put(TaskDbHelper.COL_TITLE, "mood");   // required column
        values.put(TaskDbHelper.COL_IS_DONE, 0);

        db.insert(TaskDbHelper.TABLE_TASKS, null, values);

        Toast.makeText(getContext(), "Mood saved!", Toast.LENGTH_SHORT).show();

        loadLastWeekAverage();
    }

    private void loadLastWeekAverage() {

        long now = System.currentTimeMillis();
        long weekAgo = now - (7L * 24 * 60 * 60 * 1000);

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                TaskDbHelper.TABLE_TASKS,
                new String[]{TaskDbHelper.COL_MOOD},
                TaskDbHelper.COL_DATE + " BETWEEN ? AND ? AND " + TaskDbHelper.COL_MOOD + " IS NOT NULL",
                new String[]{String.valueOf(weekAgo), String.valueOf(now)},
                null, null, null
        );

        int total = 0;
        int count = 0;

        while (cursor.moveToNext()) {
            String mood = cursor.getString(0);

            if (mood.equals("😞")) total += 1;
            else if (mood.equals("😐")) total += 2;
            else if (mood.equals("😊")) total += 3;

            count++;
        }

        cursor.close();

        showAverage(total, count);
    }

    private void showAverage(int total, int count) {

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
