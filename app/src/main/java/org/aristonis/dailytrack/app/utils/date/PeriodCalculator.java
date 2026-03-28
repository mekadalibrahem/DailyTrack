package org.aristonis.dailytrack.app.utils.date;

import android.icu.util.Calendar;
import android.icu.util.TimeZone;

public class PeriodCalculator {
    private final AppTimeProvider timeProvider;

    public PeriodCalculator(AppTimeProvider timeProvider) {
        this.timeProvider = timeProvider;
    }
    public TimeRange calculateRange(PeriodType periodType) {
        long now = timeProvider.currentTimeMillis();
        TimeZone timeZone = timeProvider.getUtcTimeZone();

        Calendar calendar = Calendar.getInstance(timeZone);
        calendar.setTimeInMillis(now);

        switch (periodType) {
            case TODAY:
                return calculateDayRange(calendar);
            case WEEK:
                return calculateWeekRange(calendar);
            case MONTH:
                return calculateMonthRange(calendar);
            case YEAR:
                return calculateYearRange(calendar);
            default:
                return calculateDayRange(calendar);
        }
    }

    private TimeRange calculateDayRange(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long start = calendar.getTimeInMillis();
        long end = start + 24 * 60 * 60 * 1000;
        return new TimeRange(start, end);
    }

    private TimeRange calculateWeekRange(Calendar calendar) {
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long start = calendar.getTimeInMillis();
        long end = start + 7 * 24 * 60 * 60 * 1000;
        return new TimeRange(start, end);
    }

    private TimeRange calculateMonthRange(Calendar calendar) {
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long start = calendar.getTimeInMillis();
        calendar.add(Calendar.MONTH, 1);
        long end = calendar.getTimeInMillis();
        return new TimeRange(start, end);
    }

    private TimeRange calculateYearRange(Calendar calendar) {
        calendar.set(Calendar.DAY_OF_YEAR, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long start = calendar.getTimeInMillis();
        calendar.add(Calendar.YEAR, 1);
        long end = calendar.getTimeInMillis();
        return new TimeRange(start, end);
    }
}
