package com.example.taskplannerapp.data;

public class Task {
    private int id;
    private String title;
    private String details;
    private String time;
    private String date;  // yyyy-MM-dd
    private String mood;  // optional

    public Task(int id, String title, String details, String time, String date, String mood) {
        this.id = id;
        this.title = title;
        this.details = details;
        this.time = time;
        this.date = date;
        this.mood = mood;
    }

    // Getters and setters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDetails() { return details; }
    public String getTime() { return time; }
    public String getDate() { return date; }
    public String getMood() { return mood; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDetails(String details) { this.details = details; }
    public void setTime(String time) { this.time = time; }
    public void setDate(String date) { this.date = date; }
    public void setMood(String mood) { this.mood = mood; }
}
