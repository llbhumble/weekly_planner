package com.example.taskplannerapp.data;

import android.content.Context;
import android.database.Cursor;

public class TaskRepository {
    private TaskDbHelper dbHelper;

    public TaskRepository(Context context) {
        dbHelper = new TaskDbHelper(context);
    }

    public long addTask(String title, String details, String time, String date, String mood) {
        return dbHelper.insertTask(title, details, time, date, mood);
    }

    public Cursor getTasks(String date) {
        return dbHelper.getTasksByDate(date);
    }

    public void deleteTask(int id) {
        dbHelper.deleteTask(id);
    }
}
