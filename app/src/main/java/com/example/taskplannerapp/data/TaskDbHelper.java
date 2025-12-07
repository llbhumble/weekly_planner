package com.example.taskplannerapp.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class TaskDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "taskplanner.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_TASKS = "tasks";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESC = "description";
    public static final String COL_DATE = "date";
    public static final String COL_DONE = "isDone";
    public static final String COL_MOOD = "mood";

    public TaskDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String SQL_CREATE =
                "CREATE TABLE " + TABLE_TASKS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_TITLE + " TEXT NOT NULL, " +
                        COL_DESC + " TEXT, " +
                        COL_DATE + " TEXT NOT NULL, " +
                        COL_DONE + " INTEGER DEFAULT 0, " +
                        COL_MOOD + " TEXT" +
                        ");";

        db.execSQL(SQL_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }
}
