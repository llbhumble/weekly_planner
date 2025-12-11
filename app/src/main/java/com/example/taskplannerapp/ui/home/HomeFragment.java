package com.example.taskplannerapp.ui.home;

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
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;
import com.example.taskplannerapp.ui.task.TaskAdapter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private Button selectDateBtn;
    private TextView selectedDateText;
    private RecyclerView taskRecyclerView;
    private TaskAdapter taskAdapter;
    private TaskRepository taskRepository;

    private long selectedDateMillis; // normalized (00:00 of the day)

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_home, container, false);

        selectDateBtn = root.findViewById(R.id.selectDateBtn);
        selectedDateText = root.findViewById(R.id.selectedDateText);
        taskRecyclerView = root.findViewById(R.id.taskRecyclerView);

        // repository
        taskRepository = new TaskRepository(requireContext());

        // recycler + adapter
        taskRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        taskAdapter = new TaskAdapter(getContext(), new ArrayList<>(), taskRepository);
        taskRecyclerView.setAdapter(taskAdapter);

        // default -> today
        Calendar today = Calendar.getInstance();
        selectedDateMillis = normalizeDate(today);
        updateSelectedDateText(today);
        loadTasksForSelectedDate();

        selectDateBtn.setOnClickListener(v -> openDatePicker());

        return root;
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedCal = Calendar.getInstance();
                    selectedCal.set(year, month, dayOfMonth);
                    selectedDateMillis = normalizeDate(selectedCal);
                    updateSelectedDateText(selectedCal);
                    loadTasksForSelectedDate();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    // Normalize calendar -> 00:00:00.000 for DB matching
    private long normalizeDate(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private void updateSelectedDateText(Calendar c) {
        String formatted = c.get(Calendar.DAY_OF_MONTH) + "/" +
                (c.get(Calendar.MONTH) + 1) + "/" +
                c.get(Calendar.YEAR);
        selectedDateText.setText(formatted);
    }

    private void loadTasksForSelectedDate() {
        List<Task> tasks = taskRepository.getTasksForDate(selectedDateMillis);
        taskAdapter.updateTasks(tasks);
    }
}
