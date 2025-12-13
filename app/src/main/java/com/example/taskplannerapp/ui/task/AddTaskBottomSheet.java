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

import java.text.SimpleDateFormat;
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
    private Runnable onSavedListener;

    // ---------------------------------------------------
    //   CREATE INSTANCE OF BOTTOM SHEET (SAFE METHOD)
    // ---------------------------------------------------
    public static AddTaskBottomSheet newInstance(long dateMillis) {
        AddTaskBottomSheet s = new AddTaskBottomSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_DATE, dateMillis);
        s.setArguments(b);
        return s;
    }

    public void setOnSavedListener(Runnable r) { this.onSavedListener = r; }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dateMillis = requireArguments().getLong(ARG_DATE);
        repo = new TaskRepository(requireContext());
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
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        btnSave = view.findViewById(R.id.btnSaveTask);

        etTime.setFocusable(false);
        etTime.setOnClickListener(v -> openTimePicker());


        long displayDate = (dateMillis == 0) ? System.currentTimeMillis() : dateMillis;

        tvSelectedDate.setText(
                new SimpleDateFormat("dd MMM yyyy").format(displayDate)
        );




        btnSave.setOnClickListener(v -> onSaveClicked());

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

    private void onSaveClicked() {
        String title = etTitle.getText().toString().trim();
        String details = etDetails.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title required");
            return;
        }

        // Create Task. TaskRepository.insertTask normalizes the date.
        Task task = new Task(title, details, time, false, dateMillis, "");
        repo.insertTask(task);


        if (onSavedListener != null) onSavedListener.run();

        dismiss();
    }
}
