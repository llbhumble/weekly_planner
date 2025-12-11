package com.example.taskplannerapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    private final TaskDbHelper dbHelper;

    public TaskRepository(Context context) {
        dbHelper = new TaskDbHelper(context);
    }

    // --------------------------------------------------------------------
    // INSERT
    // --------------------------------------------------------------------
    public long insertTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_TITLE, task.getTitle());
        values.put(TaskDbHelper.COL_DETAILS, task.getDetails());
        values.put(TaskDbHelper.COL_TIME, task.getTime());
        values.put(TaskDbHelper.COL_IS_DONE, task.isDone() ? 1 : 0);
        values.put(TaskDbHelper.COL_DATE, task.getDateMillis());
        values.put(TaskDbHelper.COL_MOOD, task.getMood());

        return db.insert(TaskDbHelper.TABLE_TASKS, null, values);
    }

    // --------------------------------------------------------------------
    // SELECT by DATE
    // --------------------------------------------------------------------
    public List<Task> getTasksForDate(long dateMillis) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                TaskDbHelper.TABLE_TASKS,
                null,
                TaskDbHelper.COL_DATE + "=?",
                new String[]{String.valueOf(dateMillis)},
                null, null,
                TaskDbHelper.COL_TIME + " ASC"
        );

        while (cursor.moveToNext()) {
            list.add(new Task(
                    cursor.getLong(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_DETAILS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_TIME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_IS_DONE)) == 1,
                    cursor.getLong(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COL_MOOD))
            ));
        }
        cursor.close();
        return list;
    }
// Inside TaskRepository.java

// --------------------------------------------------------------------
// MOOD OPERATIONS (New Moods Table)
// --------------------------------------------------------------------

    // Inside TaskRepository.java

// --------------------------------------------------------------------
// MOOD OPERATIONS (New Moods Table)
// --------------------------------------------------------------------

    /**
     * Saves or updates the mood for a specific date (dateMillis should be midnight).
     * Uses insertWithOnConflict to handle the UNIQUE constraint on COL_DATE.
     */
    public void saveMood(long dateMillis, String moodEmoji) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_DATE, dateMillis);
        // FIX: Use the new column name for the moods table
        values.put(TaskDbHelper.COL_MOOD_EMOJI, moodEmoji);

        // This handles both INSERT (if date is new) and UPDATE (if date exists)
        // because COL_DATE is set to UNIQUE in TaskDbHelper
        db.insertWithOnConflict(
                TaskDbHelper.TABLE_MOODS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    /**
     * Executes the query to get mood data for the last week.
     */
    public Cursor getLastWeekMoodsCursor(long weekAgo, long now) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        return db.query(
                TaskDbHelper.TABLE_MOODS,
                new String[]{TaskDbHelper.COL_MOOD_EMOJI},
                TaskDbHelper.COL_DATE + " BETWEEN ? AND ?",
                new String[]{String.valueOf(weekAgo), String.valueOf(now)},
                null, null, null
        );
    }
    // ... (rest of your TaskRepository methods) --------------------------------------------------------------------
    // UPDATE done state
    // --------------------------------------------------------------------
    public void setTaskDone(long id, boolean done) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_IS_DONE, done ? 1 : 0);

        db.update(TaskDbHelper.TABLE_TASKS, values,
                TaskDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // --------------------------------------------------------------------
    // DELETE
    // --------------------------------------------------------------------
    public void deleteTask(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TaskDbHelper.TABLE_TASKS,
                TaskDbHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

}
