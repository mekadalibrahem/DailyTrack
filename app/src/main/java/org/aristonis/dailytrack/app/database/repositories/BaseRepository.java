package org.aristonis.dailytrack.app.database.repositories;

import android.os.Handler;
import android.os.Looper;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.common.OperationResult;
import org.aristonis.dailytrack.app.database.common.ResultCallback;

import java.util.concurrent.Callable;

/**
 * Base class for all repositories.
 * Centralizes threading (via TaskScheduler) and error handling for asynchronous operations.
 */
public abstract class BaseRepository {
    protected final TaskScheduler taskScheduler;
    protected final Handler mainHandler;

    protected BaseRepository(TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Executes a database operation asynchronously and returns the result via callback.
     *
     * @param operation The DAO operation to execute (as a Callable).
     * @param callback  The callback to receive the OperationResult on the main thread.
     * @param <T>       The type of the result.
     */
    protected <T> void executeAsync(Callable<T> operation, ResultCallback<T> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try {
                T result = operation.call();
                mainHandler.post(() -> callback.onResult(new OperationResult<>(result)));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onResult(new OperationResult<>(e)));
            }
        });
    }

    /**
     * Executes a database operation that returns no value (Void) asynchronously.
     *
     * @param operation A Runnable containing the DAO operation.
     * @param callback  The callback to signal completion or error on the main thread.
     */
    protected void executeAsyncVoid(Runnable operation, ResultCallback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try {
                operation.run();
                mainHandler.post(() -> callback.onResult(new OperationResult<>(null)));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onResult(new OperationResult<>(e)));
            }
        });
    }
}
