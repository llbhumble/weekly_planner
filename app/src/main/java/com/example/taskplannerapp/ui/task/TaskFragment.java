package com.example.taskplannerapp.ui.task;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;
import com.example.taskplannerapp.utils.WeekUtils;

import java.util.Calendar;
import java.util.List;

public class TaskFragment extends Fragment implements VerticalWeekAdapter.OnAddClickListener {

    private RecyclerView recyclerWeek;
    private VerticalWeekAdapter weekAdapter;
    private TaskRepository repo;
    private TextView tvSelectedDate;

    // currently selected date (used to produce the week containing this date)
    private Calendar selectedCal;

    public TaskFragment() { /* empty */ }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_task, container, false);
        recyclerWeek = root.findViewById(R.id.recycler_week_vertical);
        tvSelectedDate = root.findViewById(R.id.tvSelectedDate);
        View btnChooseDate = root.findViewById(R.id.btnChooseDate);

        repo = new TaskRepository(requireContext());
        selectedCal = Calendar.getInstance();

        recyclerWeek.setLayoutManager(new LinearLayoutManager(getContext()));
        // initial week build & adapter
        weekAdapter = new VerticalWeekAdapter(requireContext(), WeekUtils.getWeekForDate(selectedCal), repo, this);
        recyclerWeek.setAdapter(weekAdapter);

        // show the selected date text (full)
        updateSelectedDateText(selectedCal);

        // date picker
        if (btnChooseDate != null) {
            btnChooseDate.setOnClickListener(v -> openDatePicker());
        }

        return root;
    }

    private void openDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, y, m, d) -> {
                    selectedCal.set(y, m, d);
                    // rebuild week and refresh adapter
                    refreshWeek();
                    updateSelectedDateText(selectedCal);
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void updateSelectedDateText(Calendar c) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM yyyy • EEEE");
        tvSelectedDate.setText(sdf.format(c.getTime()));
    }

    private void refreshWeek() {
        List<WeekDayVertical> week = WeekUtils.getWeekForDate(selectedCal);
        weekAdapter.updateWeek(week);
    }

    // Interface from VerticalWeekAdapter: user wants to add a task to a particular day
    @Override
    public void onAddRequested(long dateMillis) {
        // open bottom sheet to add task for this day
        AddTaskBottomSheet sheet = AddTaskBottomSheet.newInstance(dateMillis);
        sheet.setOnSavedListener(() -> {
            // when saved, refresh the week (this will reload tasks for each day)
            refreshWeek();
        });
        sheet.show(getParentFragmentManager(), "AddTaskSheet");
    }
}
