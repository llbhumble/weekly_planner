package com.example.taskplannerapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TaskRepository {

    private final TaskDbHelper dbHelper;

    public TaskRepository(Context context) {
        dbHelper = new TaskDbHelper(context);
    }
    private long normalizeDate(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);

        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        return c.getTimeInMillis();
    }
    public void insertTask(Task task) { // Changed return type from long to void

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_TITLE, task.getTitle());
        values.put(TaskDbHelper.COL_DETAILS, task.getDetails());
        values.put(TaskDbHelper.COL_TIME, task.getTime());
        values.put(TaskDbHelper.COL_IS_DONE, task.isDone() ? 1 : 0);

        long normalizedDate = normalizeDate(task.getDateMillis());
        values.put(TaskDbHelper.COL_DATE, normalizedDate);

        values.put(TaskDbHelper.COL_MOOD, task.getMood());
        long newRowId = db.insert(TaskDbHelper.TABLE_TASKS, null, values);
        if (newRowId > 0) {
            task.setId(newRowId);
        }
    }
public List<Task> getTasksForDate(long dateMillis) {
        long normalizedDate = normalizeDate(dateMillis);

        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                TaskDbHelper.TABLE_TASKS,
                null,
                TaskDbHelper.COL_DATE + "=?",
                new String[]{String.valueOf(normalizedDate)},
                null, null,
                TaskDbHelper.COL_TIME + " ASC"
        );

        // Uses the correct Task constructor to create objects from the database row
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



    public void saveMood(long dateMillis, String moodEmoji) {

        long normalized = normalizeDate(dateMillis);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(TaskDbHelper.COL_DATE, normalized);
        values.put(TaskDbHelper.COL_MOOD_EMOJI, moodEmoji);

        // Uses CONFLICT_REPLACE to ensure only one mood is saved per day
        db.insertWithOnConflict(
                TaskDbHelper.TABLE_MOODS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }
    public boolean hasMoodForDate(long dateMillis) {

        long normalized = normalizeDate(dateMillis);

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                TaskDbHelper.TABLE_MOODS,
                new String[]{ TaskDbHelper.COL_DATE },
                TaskDbHelper.COL_DATE + "=?",
                new String[]{ String.valueOf(normalized) },
                null,
                null,
                null
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }
    public Cursor getLastWeekMoodsCursor(long weekAgo, long now) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                TaskDbHelper.TABLE_MOODS,
                // Only selecting the necessary column (COL_MOOD_EMOJI)
                new String[]{TaskDbHelper.COL_MOOD_EMOJI},
                TaskDbHelper.COL_DATE + " BETWEEN ? AND ?",
                new String[]{String.valueOf(weekAgo), String.valueOf(now)},
                null, null, null
        );
    }

    // --------------------------------------------------------------
    // UPDATE DONE STATE
    // --------------------------------------------------------------
    public void setTaskDone(long id, boolean done) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COL_IS_DONE, done ? 1 : 0);

        db.update(
                TaskDbHelper.TABLE_TASKS,
                values,
                TaskDbHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    // --------------------------------------------------------------
    // DELETE
    // --------------------------------------------------------------
    public void deleteTask(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                TaskDbHelper.TABLE_TASKS,
                TaskDbHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
    public Cursor getTasksBetweenDates(long start, long end) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        return db.query(
                TaskDbHelper.TABLE_TASKS,
                null,
                TaskDbHelper.COL_DATE + " BETWEEN ? AND ?",
                new String[]{String.valueOf(start), String.valueOf(end)},
                null, null, null
        );
    }

}