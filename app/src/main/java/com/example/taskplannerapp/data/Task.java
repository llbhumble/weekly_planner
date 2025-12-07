package com.example.taskplannerapp.data;

public class Task {
    private int id;
    private String title;
    private String description;
    private String date; // YYYY-MM-DD
    private boolean isDone;
    private String mood; // daily mood

    public Task(int id, String title, String description, String date, boolean isDone, String mood) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.isDone = isDone;
        this.mood = mood;
    }

    public Task(String title, String description, String date, boolean isDone, String mood) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.isDone = isDone;
        this.mood = mood;
    }

    // GETTERS
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public boolean isDone() { return isDone; }
    public String getMood() { return mood; }

    // SETTERS
    public void setDone(boolean done) { isDone = done; }
    public void setMood(String mood) { this.mood = mood; }
}
