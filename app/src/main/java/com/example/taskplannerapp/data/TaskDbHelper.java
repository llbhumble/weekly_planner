package com.example.taskplannerapp.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class TaskDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "tasks.db";
    // CRITICAL: Increment version to trigger onUpgrade and create the new table
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_TASKS = "tasks";

    // NEW TABLE CONSTANTS
    public static final String TABLE_MOODS = "moods";
    public static final String COL_MOOD_EMOJI = "mood_emoji";
    // COL_DATE is shared for filtering

    public static final String COL_ID = "_id";
    public static final String COL_TITLE = "title";
    public static final String COL_DETAILS = "details";
    public static final String COL_TIME = "time";
    public static final String COL_IS_DONE = "is_done";
    public static final String COL_DATE = "date_millis";
    public static final String COL_MOOD = "mood"; // Old column on tasks table

    public TaskDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Create the TASKS table (remains the same)
        String CREATE_TASKS_TABLE = "CREATE TABLE " + TABLE_TASKS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_DETAILS + " TEXT, "
                + COL_TIME + " TEXT, "
                + COL_IS_DONE + " INTEGER DEFAULT 0, "
                + COL_DATE + " INTEGER NOT NULL, "
                + COL_MOOD + " TEXT"
                + ");";

        // 2. Create the dedicated MOODS table
        String CREATE_MOODS_TABLE = "CREATE TABLE " + TABLE_MOODS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                // Ensures only one mood entry per day
                + COL_DATE + " INTEGER UNIQUE NOT NULL, "
                + COL_MOOD_EMOJI + " TEXT NOT NULL"
                + ");";

        db.execSQL(CREATE_TASKS_TABLE);
        db.execSQL(CREATE_MOODS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop the old tables. This will erase all data, but is necessary for a fresh start with the new schema.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOODS);
        onCreate(db);
    }
}