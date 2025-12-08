package com.example.taskplannerapp.utils;

import com.example.taskplannerapp.ui.task.WeekDayVertical;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class WeekUtils {

    private static final SimpleDateFormat DAY_NAME = new SimpleDateFormat("EEE");
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd MMM");

    /**
     * Returns the current week (Mon–Sun)
     */
    public static List<WeekDayVertical> getCurrentWeek() {
        Calendar today = Calendar.getInstance();
        return getWeekForDate(today);
    }

    /**
     * Returns a week (Mon–Sun) for a given selected date
     */
    public static List<WeekDayVertical> getWeekForDate(Calendar selected) {

        List<WeekDayVertical> list = new ArrayList<>();
        Calendar cal = (Calendar) selected.clone();

        // Adjust start to Monday
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK); // Sunday = 1
        int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dayOfWeek);

        cal.add(Calendar.DAY_OF_MONTH, mondayOffset);

        // Build 7 days
        for (int i = 0; i < 7; i++) {
            long dateMillis = cal.getTimeInMillis();

            String dayName = DAY_NAME.format(cal.getTime());
            String dateString = DATE_FORMAT.format(cal.getTime());
            boolean selectedDay = (dateMillis == selected.getTimeInMillis());

            list.add(new WeekDayVertical(dayName, dateString, dateMillis, selectedDay));

            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        return list;
    }

    /**
     * Finds today's element in a week list
     */
    public static WeekDayVertical getToday(List<WeekDayVertical> weekList) {
        long todayMillis = Calendar.getInstance().getTimeInMillis();

        for (WeekDayVertical w : weekList) {
            if (isSameDay(w.getDateMillis(), todayMillis)) {
                return w;
            }
        }
        return null;
    }

    private static boolean isSameDay(long t1, long t2) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTimeInMillis(t1);
        c2.setTimeInMillis(t2);

        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }
}
