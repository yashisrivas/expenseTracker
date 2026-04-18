package com.expensetracker.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class DateUtils {
    public static String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String formatShortDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
    
    public static String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good Morning";
        else if (hour < 17) return "Good Afternoon";
        else return "Good Evening";
    }
    
    public static long getStartOfDay() {
        Calendar c = Calendar.getInstance();
        setTimeToZero(c);
        return c.getTimeInMillis();
    }
    
    public static long getStartOfWeek() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek());
        setTimeToZero(c);
        return c.getTimeInMillis();
    }
    
    public static long getStartOfLastWeek() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.WEEK_OF_YEAR, -1);
        c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek());
        setTimeToZero(c);
        return c.getTimeInMillis();
    }
    
    public static long getStartOfMonth() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        setTimeToZero(c);
        return c.getTimeInMillis();
    }
    
    public static long getStartOfLastMonth() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.MONTH, -1);
        c.set(Calendar.DAY_OF_MONTH, 1);
        setTimeToZero(c);
        return c.getTimeInMillis();
    }

    public static String getDayLabel(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    /**
     * Returns the day-of-year key for grouping expenses by day
     */
    public static int getDayOfYear(long timestamp) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(timestamp);
        return c.get(Calendar.DAY_OF_YEAR) + (c.get(Calendar.YEAR) * 1000);
    }
    
    private static void setTimeToZero(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }
}
