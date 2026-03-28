package org.aristonis.dailytrack.app.utils.date;

public final class DateTimeUtils {
    public static final long MILLIS_PER_SECOND = 1000L;
    public static final long MILLIS_PER_MINUTE = 60L * MILLIS_PER_SECOND;
    public static final long MILLIS_PER_HOUR = 60L * MILLIS_PER_MINUTE;
    public static final long MILLIS_PER_DAY = 24L * MILLIS_PER_HOUR;
    public static final long MILLIS_PER_WEEK = 7L * MILLIS_PER_DAY;

    private DateTimeUtils() {
    }

    public static long getStartOfDayMillis(long timestamp) {
        return timestamp - (timestamp % MILLIS_PER_DAY);
    }

    public static long getEndOfDayMillis(long timestamp) {
        return getStartOfDayMillis(timestamp) + MILLIS_PER_DAY - 1;
    }

    public static long getStartOfWeekMillis(long timestamp) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(getStartOfDayMillis(timestamp));
        cal.setFirstDayOfWeek(java.util.Calendar.MONDAY);
        cal.set(java.util.Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static long getStartOfMonthMillis(long timestamp) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(getStartOfDayMillis(timestamp));
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static boolean isSameDay(long timestamp1, long timestamp2) {
        return getStartOfDayMillis(timestamp1) == getStartOfDayMillis(timestamp2);
    }
}
