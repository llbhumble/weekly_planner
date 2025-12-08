package com.example.taskplannerapp.data;

public class Task {
    private long id;
    private String title;
    private String details;
    private String time;
    private boolean isDone;
    private long dateMillis;
    private String mood;

    // Full constructor
    public Task(long id, String title, String details, String time, boolean isDone, long dateMillis, String mood) {
        this.id = id;
        this.title = title;
        this.details = details;
        this.time = time;
        this.isDone = isDone;
        this.dateMillis = dateMillis;
        this.mood = mood;
    }

    // Convenience constructor for inserts (id = 0)
    public Task(String title, String details, String time, boolean isDone, long dateMillis, String mood) {
        this(0, title, details, time, isDone, dateMillis, mood);
    }

    // Getters / setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public boolean isDone() { return isDone; }
    public void setDone(boolean done) { isDone = done; }

    public long getDateMillis() { return dateMillis; }
    public void setDateMillis(long dateMillis) { this.dateMillis = dateMillis; }

    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }
}
