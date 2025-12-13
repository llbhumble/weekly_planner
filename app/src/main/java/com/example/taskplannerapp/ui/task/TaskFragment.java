package com.example.taskplannerapp.ui.task;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.TaskRepository;
import com.example.taskplannerapp.utils.WeekUtils;

import java.util.Calendar;

public class TaskFragment extends Fragment {

    private TextView tvSelectedDate;
    private Button btnChooseDate;
    private RecyclerView recyclerWeekVertical;

    private VerticalWeekAdapter weekAdapter;
    private TaskRepository repository;

    private long selectedDateMillis;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_task, container, false);

        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        btnChooseDate = view.findViewById(R.id.btnChooseDate);
        recyclerWeekVertical = view.findViewById(R.id.recycler_week_vertical);

        repository = new TaskRepository(requireContext());

        recyclerWeekVertical.setLayoutManager(new LinearLayoutManager(getContext()));

        // Default → today
        Calendar today = Calendar.getInstance();
        selectedDateMillis = normalize(today);

        loadWeek(today);

        btnChooseDate.setOnClickListener(v -> openDatePicker());

        return view;
    }

    private void openDatePicker() {
        Calendar today = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    selectedDateMillis = normalize(selected);
                    loadWeek(selected);
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        );

        // ✅ DISABLE PAST DAYS (TASK PAGE ONLY)
        dialog.getDatePicker().setMinDate(normalize(Calendar.getInstance()));

        dialog.show();
    }

    private void loadWeek(Calendar baseDate) {
        weekAdapter = new VerticalWeekAdapter(
                WeekUtils.getWeekForDate(baseDate),
                repository,
                this::openAddTaskBottomSheet
        );

        recyclerWeekVertical.setAdapter(weekAdapter);
        updateHeader(baseDate);
    }

    private void updateHeader(Calendar c) {
        String text = c.get(Calendar.DAY_OF_MONTH) + " "
                + c.getDisplayName(Calendar.MONTH, Calendar.SHORT, getResources().getConfiguration().locale)
                + " " + c.get(Calendar.YEAR);

        tvSelectedDate.setText(text);
    }

    private void openAddTaskBottomSheet(long dateMillis) {
        AddTaskBottomSheet sheet = AddTaskBottomSheet.newInstance(dateMillis);
        sheet.setOnSavedListener(() -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(selectedDateMillis);
            loadWeek(c);
        });
        sheet.show(getParentFragmentManager(), "AddTask");
    }

    private long normalize(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
