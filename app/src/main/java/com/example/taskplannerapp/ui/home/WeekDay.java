package com.example.taskplannerapp.ui.home;

import com.example.taskplannerapp.data.Task;
import java.util.List;

public class WeekDay {
    private final String dayName; // Mon, Tue, ...
    private final String date;    // day of month
    private final List<Task> tasks;

    public WeekDay(String dayName, String date, List<Task> tasks) {
        this.dayName = dayName;
        this.date = date;
        this.tasks = tasks;
    }

    public String getDayName() { return dayName; }
    public String getDate() { return date; }
    public List<Task> getTasks() { return tasks; }
}
