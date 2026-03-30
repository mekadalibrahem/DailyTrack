package org.aristonis.dailytrack.app.utils.errors;

import androidx.annotation.StringRes;

/**
 * Interface for specific error matching strategies.
 */
public interface ErrorItem {
    /**
     * Checks if the exception matches this specific error type.
     */
    boolean matches(Exception e);

    /**
     * Returns the string resource ID for this error.
     */
    @StringRes
    int getMessageResId();
}
