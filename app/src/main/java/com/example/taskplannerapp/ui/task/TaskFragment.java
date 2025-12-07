package com.example.taskplannerapp.ui.task;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskFragment extends Fragment {

    TextView tvSelectedDate;
    Button btnChooseDate;
    LinearLayout weekVerticalLayout;
    RecyclerView recyclerTasks;

    Calendar selectedCal;
    TaskRepository repo;
    TaskAdapter taskAdapter;
    List<Task> taskList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_task, container, false);

        tvSelectedDate = v.findViewById(R.id.tvSelectedDate);
        btnChooseDate = v.findViewById(R.id.btnChooseDate);
        weekVerticalLayout = v.findViewById(R.id.weekVerticalLayout);
        recyclerTasks = v.findViewById(R.id.recyclerTasks);

        selectedCal = Calendar.getInstance();
        repo = new TaskRepository(getContext());

        setupRecyclerView();
        updateSelectedDateText();
        generateWeekLayout();
        loadTasksForDate();

        btnChooseDate.setOnClickListener(view -> openDatePicker());

        return v;
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(getContext(), taskList, task -> {
            repo.deleteTask(task.getId());
            loadTasksForDate();
        });
        recyclerTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerTasks.setAdapter(taskAdapter);
    }

    private void openDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(getContext(),
                (view, year, month, day) -> {
                    selectedCal.set(year, month, day);
                    updateSelectedDateText();
                    generateWeekLayout();
                    loadTasksForDate();
                },
                selectedCal.get(Calendar.YEAR),
                selectedCal.get(Calendar.MONTH),
                selectedCal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void updateSelectedDateText() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy • EEEE", Locale.US);
        tvSelectedDate.setText(sdf.format(selectedCal.getTime()));
    }

    private void generateWeekLayout() {
        List<WeekDayVertical> weekDays = new ArrayList<>();
        Calendar cal = (Calendar) selectedCal.clone();

        // Go to Monday
        while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            cal.add(Calendar.DAY_OF_MONTH, -1);
        }

        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat sdfDay = new SimpleDateFormat("EEE", Locale.US);

        for (int i = 0; i < 7; i++) {
            weekDays.add(new WeekDayVertical(sdfDay.format(cal.getTime()), sdfDate.format(cal.getTime()), new ArrayList<>()));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        weekVerticalLayout.removeAllViews();
        VerticalWeekAdapter adapter = new VerticalWeekAdapter(weekDays, day -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date d = sdf.parse(day.getDate());
                selectedCal.setTime(d);
                updateSelectedDateText();
                loadTasksForDate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Create RecyclerView dynamically inside LinearLayout
        RecyclerView rv = new RecyclerView(getContext());
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);
        weekVerticalLayout.addView(rv);
    }

    private void loadTasksForDate() {
        taskList.clear();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String date = sdf.format(selectedCal.getTime());

        Cursor cursor = repo.getTasks(date);
        while (cursor.moveToNext()) {
            taskList.add(new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("details")),
                    cursor.getString(cursor.getColumnIndexOrThrow("time")),
                    cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("mood"))
            ));
        }
        cursor.close();
        taskAdapter.notifyDataSetChanged();
    }

    private void openAddTaskSheet() {
        AddTaskBottomSheet.show(getContext(), selectedCal.getTime(), repo, this::loadTasksForDate);
    }
}
