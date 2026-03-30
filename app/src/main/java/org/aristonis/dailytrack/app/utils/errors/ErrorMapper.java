package org.aristonis.dailytrack.app.utils.errors;

import android.content.Context;
import androidx.annotation.StringRes;
import org.aristonis.dailytrack.R;

/**
 * Executes error matching strategies across a list of possible error items.
 */
public class ErrorMapper {

    /**
     * Resolves an error message using a list of matching strategies.
     *
     * @param context      Android context for accessing resources.
     * @param e            The caught exception.
     * @param defaultResId The fallback generic error message (e.g., R.string.error_msg_database_general).
     * @param items        Optional list of ErrorItem matching strategies.
     * @return A user-friendly error string.
     */
    public static String getMessage(Context context, Exception e, @StringRes int defaultResId, ErrorItem... items) {
        if (e == null || e.getMessage() == null) {
            return context.getString(defaultResId);
        }

        if (items != null) {
            for (ErrorItem item : items) {
                if (item != null && item.matches(e)) {
                    return context.getString(item.getMessageResId());
                }
            }
        }

        // Default fallback if no item matches
        return context.getString(defaultResId);
    }

    /**
     * Simplest overload for cases with no specific error checks.
     */
    public static String getMessage(Context context, Exception e, @StringRes int defaultResId) {
        return getMessage(context, e, defaultResId, (ErrorItem[]) null);
    }
}
