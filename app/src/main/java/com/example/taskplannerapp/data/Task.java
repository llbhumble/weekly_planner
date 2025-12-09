package com.example.taskplannerapp.data;



public class Task {

    private long id;
    private String title;
    private String details;
    private String time;
    private boolean isDone;
    private long dateMillis;
    private String mood;

    public Task(long id, String title, String details, String time,
                boolean isDone, long dateMillis, String mood) {
        this.id = id;
        this.title = title;
        this.details = details;
        this.time = time;
        this.isDone = isDone;
        this.dateMillis = dateMillis;
        this.mood = mood;
    }

    public Task(String title, String details, String time,
                boolean isDone, long dateMillis, String mood) {
        this(-1, title, details, time, isDone, dateMillis, mood);
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDetails() { return details; }
    public String getTime() { return time; }
    public boolean isDone() { return isDone; }
    public long getDateMillis() { return dateMillis; }
    public String getMood() { return mood; }

    public void setDone(boolean done) { this.isDone = done; }
}
