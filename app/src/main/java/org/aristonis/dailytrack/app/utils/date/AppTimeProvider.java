package org.aristonis.dailytrack.app.utils.date;

import android.icu.util.TimeZone;

public class AppTimeProvider {
    private final TimeZone utcTimeZone;

    public AppTimeProvider() {
        this(TimeZone.getTimeZone("UTC"));
    }

    public AppTimeProvider(TimeZone timeZone) {
        this.utcTimeZone = timeZone;
    }

    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    public TimeZone getUtcTimeZone() {
        return utcTimeZone;
    }
}
