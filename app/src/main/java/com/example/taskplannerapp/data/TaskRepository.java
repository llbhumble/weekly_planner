package com.example.taskplannerapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    private TaskDbHelper dbHelper;

    public TaskRepository(Context context) {
        dbHelper = new TaskDbHelper(context);
    }

    // --- ADD TASK ---
    public void addTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_TITLE, task.getTitle());
        values.put(TaskDbHelper.COL_DESC, task.getDescription());
        values.put(TaskDbHelper.COL_DATE, task.getDate());
        values.put(TaskDbHelper.COL_DONE, task.isDone() ? 1 : 0);
        values.put(TaskDbHelper.COL_MOOD, task.getMood());

        db.insert(TaskDbHelper.TABLE_TASKS, null, values);
        db.close();
    }

    // --- UPDATE TASK ---
    public void updateTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_TITLE, task.getTitle());
        values.put(TaskDbHelper.COL_DESC, task.getDescription());
        values.put(TaskDbHelper.COL_DATE, task.getDate());
        values.put(TaskDbHelper.COL_DONE, task.isDone() ? 1 : 0);
        values.put(TaskDbHelper.COL_MOOD, task.getMood());

        db.update(TaskDbHelper.TABLE_TASKS, values, "id=?",
                new String[]{String.valueOf(task.getId())});

        db.close();
    }

    // --- DELETE TASK ---
    public void deleteTask(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TaskDbHelper.TABLE_TASKS, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // --- GET TASKS BY DATE (YYYY-MM-DD) ---
    public List<Task> getTasksByDate(String date) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(TaskDbHelper.TABLE_TASKS,
                null,
                "date=?",
                new String[]{date},
                null, null, null);

        while (cursor.moveToNext()) {
            list.add(parseCursor(cursor));
        }
        cursor.close();
        db.close();
        return list;
    }

    // --- GET WEEKLY TASKS (7 dates) ---
    public List<Task> getTasksByDates(List<String> dates) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        for (String date : dates) {
            Cursor cursor = db.query(TaskDbHelper.TABLE_TASKS,
                    null,
                    "date=?",
                    new String[]{date},
                    null, null, null);

            while (cursor.moveToNext()) {
                list.add(parseCursor(cursor));
            }
            cursor.close();
        }

        db.close();
        return list;
    }

    private Task parseCursor(Cursor cursor) {
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_DESC)),
                cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_DATE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_DONE)) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_MOOD))
        );
    }
}
