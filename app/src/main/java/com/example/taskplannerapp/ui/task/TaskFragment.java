package com.example.taskplannerapp.ui.task;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.TaskRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TaskFragment extends Fragment implements VerticalWeekAdapter.OnDayClickListener {

    private RecyclerView recyclerWeek;
    private VerticalWeekAdapter adapter;
    private TaskRepository repo;
    private TextView tvSelectedDate;


    private Calendar selectedCal = Calendar.getInstance();
    private SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");

    private List<WeekDayVertical> weekList = new ArrayList<>();




    public TaskFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        repo = new TaskRepository(requireContext());
        recyclerWeek = view.findViewById(R.id.recycler_week_vertical);

        recyclerWeek.setLayoutManager(new LinearLayoutManager(getContext()));

        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);

        // Set default date (today)
        tvSelectedDate.setText(
                new java.text.SimpleDateFormat("dd MMM yyyy")
                        .format(selectedCal.getTime())
        );

        buildWeekData();

        adapter = new VerticalWeekAdapter(
                requireContext(),
                weekList,
                this      // OnDayClickListener
        );

        recyclerWeek.setAdapter(adapter);

        // DATE PICKER BUTTON
        View btnSelectDate = view.findViewById(R.id.btnChooseDate);
        if (btnSelectDate != null) {
            btnSelectDate.setOnClickListener(v -> openDatePicker());
        }

        // ADD TASK BUTTON (FloatingActionButton or normal button)
        View btnAdd = view.findViewById(R.id.btnSaveTask);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v ->
                    openAddTaskSheet(selectedCal.getTimeInMillis())
            );
        }
    }

    private void openAddTaskSheet(long dateMillis) {
        AddTaskBottomSheet.newInstance(
                dateMillis,
                repo,
                () -> {}   // optional callback
        ).show(getParentFragmentManager(), "AddTaskSheet");
    }

    // Inside TaskFragment.java

    // Inside TaskFragment.java

    private void openDatePicker() {
        // 1. Get today's date at midnight for disabling past dates
        final Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        DatePickerDialog dialog = new DatePickerDialog(
                getContext(),
                (v, year, month, dayOfMonth) -> {
                    // When a new date is selected:
                    selectedCal.set(year, month, dayOfMonth);

                    // 2. Trigger the comprehensive update method
                    updateWeekData();
                },
                selectedCal.get(Calendar.YEAR),
                selectedCal.get(Calendar.MONTH),
                selectedCal.get(Calendar.DAY_OF_MONTH)
        );

        // 3. Set the minimum date allowed (disables past days)
        dialog.getDatePicker().setMinDate(today.getTimeInMillis());

        dialog.show();
    }

    private void buildWeekData() {
        weekList.clear();
        Calendar cal = (Calendar) selectedCal.clone();

        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK); // Sun = 1
        int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dayOfWeek);
        cal.add(Calendar.DAY_OF_MONTH, mondayOffset);

        for (int i = 0; i < 7; i++) {
            long dateMillis = cal.getTimeInMillis();

            String dayName = new SimpleDateFormat("EEE").format(cal.getTime());
            String dateString = new SimpleDateFormat("dd MMM").format(cal.getTime());

            boolean selected = (dateMillis == selectedCal.getTimeInMillis());

            weekList.add(new WeekDayVertical(dayName, dateString, dateMillis, selected));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }
// Inside TaskFragment.java

    /** Wrapper method to generate week data and update the UI elements. */
    private void updateWeekData() {
        // 1. Rebuild the list of 7 days (including fetching tasks)
        buildWeekData();

        // 2. Update the vertical RecyclerView adapter
        adapter.updateWeek(weekList); // Call updateWeek to refresh the adapter

        // 3. Update the TextView header to reflect the selected date
        updateSelectedDateText();
    }

    private void updateSelectedDateText() {
        // Uses the selectedCal field which was updated by the DatePicker
        tvSelectedDate.setText(
                "Selected Date: " + sdf.format(selectedCal.getTime())
        );
    }
    @Override
    public void onDayClick(WeekDayVertical day) {

        selectedCal.setTimeInMillis(day.getDateMillis());
        buildWeekData();
        adapter.updateWeek(weekList);

        // 🔥 OPEN SLIDE-UP BOTTOM SHEET ON CLICK
        openAddTaskSheet(day.getDateMillis());
    }



    @Override
    public void onTaskSaved() {
        // 1. Reloads the week data (to update the selected day highlight/state)


        // 2. Shows the confirmation message to the user
        Toast.makeText(requireContext(), "New task saved!", Toast.LENGTH_SHORT).show();
    }
}
