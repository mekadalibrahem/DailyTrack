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

    /**
     * Creates a MessageContainsErrorItem to match technical codes from the Service layer.
     */
    public static ErrorItem contains(String keyword, @StringRes int messageResId) {
        return new MessageContainsErrorItem(keyword, messageResId);
    }
}
