package com.example.taskplannerapp.ui.home;

public class Task {
    private String title;
    private boolean isDone;

    public Task(String title, boolean isDone) {
        this.title = title;
        this.isDone = isDone;
    }

    public String getTitle() { return title; }
    public boolean isDone() { return isDone; }
}
