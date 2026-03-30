package org.aristonis.dailytrack.app.database.common;

public class OperationResult<T> {
    private final T data;
    private final Exception error;

    public OperationResult(T data) { this.data = data; this.error = null; }
    public OperationResult(Exception error) { this.data = null; this.error = error; }

    public boolean isSuccess() { return error == null; }
    public T getData() { return data; }
    public Exception getError() { return error; }
}
