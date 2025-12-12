package com.example.taskplannerapp.ui.task;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.app.TimePickerDialog;
import android.widget.Toast;

import java.util.Calendar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.Task;
import com.example.taskplannerapp.data.TaskRepository;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddTaskBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_DATE = "arg_date";

    private long dateMillis;
    private TaskRepository repo;
    private Runnable onSavedCallback;

    private EditText etTitle, etDetails, etTime;
    private TextView tvSelectedDate;
    private Button btnSave;

    // ---------------------------------------------------
    //   CREATE INSTANCE OF BOTTOM SHEET (SAFE METHOD)
    // ---------------------------------------------------
    public static AddTaskBottomSheet newInstance(long dateMillis,
                                                 TaskRepository repo,
                                                 Runnable callback) {

        AddTaskBottomSheet sheet = new AddTaskBottomSheet();

        Bundle args = new Bundle();
        args.putLong(ARG_DATE, dateMillis);
        sheet.setArguments(args);

        sheet.repo = repo;
        sheet.onSavedCallback = callback;

        return sheet;
    }

    // ---------------------------------------------------
    // FORCE MATERIAL SLIDE-UP STYLE
    // ---------------------------------------------------
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dateMillis = getArguments().getLong(ARG_DATE);

        // This FIXES slide-up animation
        setStyle(STYLE_NORMAL, R.style.AppBottomSheetTheme);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.bottom_sheet_add_task,
                container,
                false
        );

        etTitle   = view.findViewById(R.id.etTaskTitle);
        etDetails = view.findViewById(R.id.etTaskDetails);
        etTime    = view.findViewById(R.id.etTaskTime);

        etTime.setFocusable(false);
        etTime.setOnClickListener(v -> openTimePicker());

        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        long displayDate = (dateMillis == 0) ? System.currentTimeMillis() : dateMillis;

        tvSelectedDate.setText(
                new java.text.SimpleDateFormat("dd MMM yyyy").format(displayDate)
        );



        btnSave = view.findViewById(R.id.btnSaveTask);
        btnSave.setOnClickListener(v -> saveTask());

        return view;
    }
    private void openTimePicker() {
        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                getContext(),
                (view, hourOfDay, minuteOfHour) -> {
                    // Format time: 09:05
                    String formatted = String.format("%02d:%02d", hourOfDay, minuteOfHour);
                    etTime.setText(formatted);
                },
                hour,
                minute,
                true // 24 hour format
        );
        dialog.show();
    }

    private void saveTask() {
        String title   = etTitle.getText().toString().trim();
        String details = etDetails.getText().toString().trim();
        String time    = etTime.getText().toString().trim();

        Toast.makeText(requireContext(), "New task saved!", Toast.LENGTH_SHORT).show();


        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title required");
            return;
        }

        Task task = new Task(title, details, time, false, dateMillis, "");
        repo.insertTask(task);

        if (onSavedCallback != null) onSavedCallback.run();

        dismiss();
    }
}
