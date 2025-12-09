package com.example.taskplannerapp.ui.home;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_home, container, false);

        selectDateBtn = root.findViewById(R.id.selectDateBtn);
        selectedDateText = root.findViewById(R.id.selectedDateText);
        taskRecyclerView = root.findViewById(R.id.taskRecyclerView);



        taskRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        taskRecyclerView.setAdapter(taskAdapter);

        selectDateBtn.setOnClickListener(v -> openDatePicker());

        return root;
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    selectedDateText.setText(date);

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }


}
