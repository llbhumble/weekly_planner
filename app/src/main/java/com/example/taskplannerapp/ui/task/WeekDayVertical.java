package com.example.taskplannerapp.ui.task;

public class WeekDayVertical {

    private String dayName;
    private String dateString;
    private long dateMillis;
    private boolean isSelected;


    public WeekDayVertical(String dayName, String dateString, long dateMillis, boolean isSelected) {
        this.dayName = dayName;
        this.dateString = dateString;
        this.dateMillis = dateMillis;
        this.isSelected = isSelected;
    }

    public String getDayName() {
        return dayName;
    }

    public String getDateString() {
        return dateString;
    }

    public long getDateMillis() {
        return dateMillis;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
