package org.aristonis.dailytrack.app.utils.errors;

import androidx.annotation.StringRes;

/**
 * Factory class to create specific ErrorItem instances.
 */
public class ErrorFactory {

    /**
     * Creates a UniqueErrorItem with a specific message.
     */
    public static ErrorItem unique(@StringRes int messageResId) {
        return new UniqueErrorItem(messageResId);
    }

    // Future: add more methods like diskFull(), foreignKey(), etc.
}
