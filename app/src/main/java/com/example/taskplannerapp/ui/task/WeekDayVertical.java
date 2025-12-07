package com.example.taskplannerapp.ui.task;

import java.util.List;
import com.example.taskplannerapp.data.Task;

public class WeekDayVertical {
    private String dayName;
    private String date;  // yyyy-MM-dd
    private List<Task> tasks;

    public WeekDayVertical(String dayName, String date, List<Task> tasks) {
        this.dayName = dayName;
        this.date = date;
        this.tasks = tasks;
    }

    public String getDayName() { return dayName; }
    public String getDate() { return date; }
    public List<Task> getTasks() { return tasks; }

    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
}
