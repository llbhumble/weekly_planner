package com.example.taskplannerapp.ui.analytics;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.TaskDbHelper;
import com.example.taskplannerapp.data.TaskRepository;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AnalyticsFragment extends Fragment {

    private TextView tvDonePercent, tvUndonePercent, tvWeekLabel;
    private ProgressBar progressDone, progressUndone;

    private TaskRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_analytics, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        repository = new TaskRepository(requireContext());

        tvDonePercent = view.findViewById(R.id.tvDonePercent);
        tvUndonePercent = view.findViewById(R.id.tvUndonePercent);
        tvWeekLabel = view.findViewById(R.id.tvWeekLabel);

        progressDone = view.findViewById(R.id.progressDone);
        progressUndone = view.findViewById(R.id.progressUndone);

        loadLastWeekAnalytics();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    // --------------------------------------------------
    // CORE LOGIC
    // --------------------------------------------------
    private void loadLastWeekAnalytics() {
        executor.execute(() -> {

            long[] range = getLastWeekRange();
            long start = range[0];
            long end = range[1];

            int done = 0;
            int undone = 0;

            Cursor cursor = repository.getTasksBetweenDates(start, end);

            while (cursor.moveToNext()) {
                int isDone = cursor.getInt(
                        cursor.getColumnIndexOrThrow(TaskDbHelper.COL_IS_DONE)
                );
                if (isDone == 1) done++;
                else undone++;
            }
            cursor.close();

            int total = done + undone;

            int finalDone = done;
            int finalUndone = undone;
            requireActivity().runOnUiThread(() ->
                    showResult(finalDone, finalUndone, total, start, end)
            );
        });
    }

    // --------------------------------------------------
    // UI UPDATE
    // --------------------------------------------------
    private void showResult(int done, int undone, int total,
                            long start, long end) {

        if (total == 0) {
            tvDonePercent.setText("0%");
            tvUndonePercent.setText("0%");
            progressDone.setProgress(0);
            progressUndone.setProgress(0);
            tvWeekLabel.setText("Last week (No data)");
            return;
        }

        int donePercent = (done * 100) / total;
        int undonePercent = 100 - donePercent;

        tvDonePercent.setText(donePercent + "%");
        tvUndonePercent.setText(undonePercent + "%");

        progressDone.setProgress(donePercent);
        progressUndone.setProgress(undonePercent);

        tvWeekLabel.setText("Last Week Task Completion");
    }

    // --------------------------------------------------
    // DATE RANGE: LAST COMPLETED WEEK (Mon–Sun)
    // --------------------------------------------------
    private long[] getLastWeekRange() {
        Calendar cal = Calendar.getInstance();

        // Go to start of current week (Monday)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        normalize(cal);

        // Move back 1 week
        cal.add(Calendar.WEEK_OF_YEAR, -1);
        long start = cal.getTimeInMillis();

        // End = Sunday 23:59:59
        cal.add(Calendar.DAY_OF_MONTH, 6);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);

        long end = cal.getTimeInMillis();

        return new long[]{start, end};
    }

    private void normalize(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }
}
