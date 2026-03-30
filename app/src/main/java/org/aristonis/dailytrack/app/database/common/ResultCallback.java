package org.aristonis.dailytrack.app.database.common;

public interface ResultCallback<T> {
    void onResult(OperationResult<T> result);
}
