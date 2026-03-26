package org.aristonis.dailytrack.app.utils.date;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateTimeFormater {

    private final String dateFormat;
    private final String timeFormat;
    private final Locale locale;

    public DateTimeFormater() {
        this("MMM dd, yyyy", "hh:mm a", Locale.getDefault());
    }

    public DateTimeFormater(String dateFormat, String timeFormat) {
        this(dateFormat, timeFormat, Locale.getDefault());
    }

    public DateTimeFormater(String dateFormat, String timeFormat, Locale locale) {
        this.dateFormat = dateFormat;
        this.timeFormat = timeFormat;
        this.locale = locale;
    }

    public String formatDate(long timeMillis) {
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat, locale);
        return formatter.format(new Date(timeMillis));
    }

    public String formatTime(long timeMillis) {
        SimpleDateFormat formatter = new SimpleDateFormat(timeFormat, locale);
        return formatter.format(new Date(timeMillis));
    }

    public String formatDateTime(long timeMillis) {
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat + " " + timeFormat, locale);
        return formatter.format(new Date(timeMillis));
    }

    public String formatDuration(long seconds) {
        if (seconds <= 0) return "0m";
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0 && minutes > 0) return hours + "h " + minutes + "m";
        if (hours > 0) return hours + "h";
        return minutes + "m";
    }
}