package com.example.taskplannerapp.ui.task;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.taskplannerapp.R;
import com.example.taskplannerapp.data.TaskRepository;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddTaskBottomSheet {

    public static void show(Context context, Date selectedDate, TaskRepository repo, Runnable onSaved) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = View.inflate(context, R.layout.bottom_sheet_add_task, null);

        EditText etTitle = view.findViewById(R.id.etTaskTitle);
        EditText etDetail = view.findViewById(R.id.etTaskDetail);
        EditText etTime = view.findViewById(R.id.etTaskTime);
        Button btnSave = view.findViewById(R.id.btnSaveTask);

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String details = etDetail.getText().toString();
            String time = etTime.getText().toString();

            if (title.isEmpty()) {
                Toast.makeText(context, "Title required", Toast.LENGTH_SHORT).show();
                return;
            }

            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            repo.addTask(title, details, time, df.format(selectedDate), null);

            dialog.dismiss();
            onSaved.run();
        });

        dialog.setContentView(view);
        dialog.show();
    }
}
