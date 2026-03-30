package org.aristonis.dailytrack.app.utils.errors;

import androidx.annotation.StringRes;

/**
 * Matches an exception if its message contains a specific technical keyword.
 */
public class MessageContainsErrorItem implements ErrorItem {
    private final String keyword;
    private final int messageResId;

    public MessageContainsErrorItem(String keyword, @StringRes int messageResId) {
        this.keyword = keyword;
        this.messageResId = messageResId;
    }

    @Override
    public boolean matches(Exception e) {
        return e != null && e.getMessage() != null && e.getMessage().contains(keyword);
    }

    @Override
    public int getMessageResId() {
        return messageResId;
    }
}
