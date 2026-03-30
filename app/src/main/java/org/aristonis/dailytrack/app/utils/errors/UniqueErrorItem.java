package org.aristonis.dailytrack.app.utils.errors;

import androidx.annotation.StringRes;

/**
 * Specifically matches UNIQUE constraint violations in SQLite.
 */
public class UniqueErrorItem implements ErrorItem {
    private final int messageResId;

    public UniqueErrorItem(@StringRes int messageResId) {
        this.messageResId = messageResId;
    }

    @Override
    public boolean matches(Exception e) {
        return e != null && e.getMessage() != null && e.getMessage().toUpperCase().contains("UNIQUE");
    }

    @Override
    public int getMessageResId() {
        return messageResId;
    }
}
