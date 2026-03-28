package org.aristonis.dailytrack.app.utils.date;

/**
 * Immutable value object holding start/end timestamps.
 */
public class TimeRange {
    private final long startMillis;
    private final long endMillis;

    public TimeRange(long startMillis, long endMillis) {
        this.startMillis = startMillis;
        this.endMillis = endMillis;
    }

    public long getStartMillis() {
        return startMillis;
    }

    public long getEndMillis() {
        return endMillis;
    }
}
