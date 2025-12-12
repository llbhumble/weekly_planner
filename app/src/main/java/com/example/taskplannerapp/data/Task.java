package com.example.taskplannerapp.data;

public class Task {

    private long id;
    private String title;
    private String details;
    private String time;
    private boolean isDone;
    private long dateMillis; // Normalized date (midnight)
    private String mood; // Task-specific mood

    // ----------------------------------------------------
    // FULL CONSTRUCTOR (Used when reading from the database)
    // ----------------------------------------------------
    public Task(long id, String title, String details, String time, boolean isDone, long dateMillis, String mood) {
        this.id = id;
        this.title = title;
        this.details = details;
        this.time = time;
        this.isDone = isDone;
        this.dateMillis = dateMillis;
        this.mood = mood;
    }

    // ----------------------------------------------------
    // CONSTRUCTOR for NEW Task (ID is 0 before insertion)
    // ----------------------------------------------------
    public Task(String title, String details, String time, boolean isDone, long dateMillis, String mood) {
        this(0, title, details, time, isDone, dateMillis, mood);
    }

    // ----------------------------------------------------
    // GETTERS
    // ----------------------------------------------------
    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDetails() {
        return details;
    }

    public String getTime() {
        return time;
    }

    public boolean isDone() {
        return isDone;
    }

    public long getDateMillis() {
        return dateMillis;
    }

    public String getMood() {
        return mood;
    }

    // ----------------------------------------------------
    // SETTERS
    // ----------------------------------------------------

    /**
     * 🔥 REQUIRED ADDITION: Sets the primary key ID.
     * This is called by TaskRepository.insertTask() after the database generates the ID.
     * @param id The auto-generated row ID from SQLite.
     */
    public void setId(long id) {
        this.id = id;
    }

    // Other Setters required for Task Update/Edit flow
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setDone(boolean done) {
        isDone = done;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }
}