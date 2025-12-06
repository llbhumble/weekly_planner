package com.example.taskplannerapp.ui.home;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskplannerapp.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private TextView tvMonth;
    private ImageButton btnPrev, btnNext;
    private RecyclerView recyclerView;

    private Calendar calendar;
    private WeekAdapter adapter;
    private List<WeekDay> weekDays;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvMonth = view.findViewById(R.id.tv_month);
        btnPrev = view.findViewById(R.id.btn_prev_week);
        btnNext = view.findViewById(R.id.btn_next_week);
        recyclerView = view.findViewById(R.id.recycler_week_days);

        calendar = Calendar.getInstance();
        weekDays = new ArrayList<>();

        setupRecycler();
        loadWeek();

        btnPrev.setOnClickListener(v -> changeWeek(-7));
        btnNext.setOnClickListener(v -> changeWeek(7));

        tvMonth.setOnClickListener(v -> openMonthPicker());

        return view;
    }

    private void setupRecycler() {
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        adapter = new WeekAdapter(weekDays, calendar);
        recyclerView.setAdapter(adapter);
    }

    private void loadWeek() {
        weekDays.clear();

        Calendar temp = (Calendar) calendar.clone();
        int dayOfWeek = temp.get(Calendar.DAY_OF_WEEK);

        temp.add(Calendar.DAY_OF_MONTH, -(dayOfWeek - Calendar.MONDAY));

        for (int i = 0; i < 7; i++) {
            String dayName = getDayName(i);
            String date = String.valueOf(temp.get(Calendar.DAY_OF_MONTH));

            weekDays.add(new WeekDay(dayName, date, new ArrayList<>()));
            temp.add(Calendar.DAY_OF_MONTH, 1);
        }

        tvMonth.setText(getMonthYearString());

        adapter.notifyDataSetChanged();
    }

    private String getMonthYearString() {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        return months[calendar.get(Calendar.MONTH)] + " " + calendar.get(Calendar.YEAR);
    }

    private String getDayName(int index) {
        String[] names = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        return names[index];
    }

    private void changeWeek(int amount) {
        calendar.add(Calendar.DAY_OF_MONTH, amount);
        loadWeek();
    }

    private void openMonthPicker() {
        new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    loadWeek();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }
}
