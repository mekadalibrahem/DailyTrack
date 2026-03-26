package org.aristonis.dailytrack.app;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
public class TaskScheduler {
    private final ExecutorService executor;
    public final static  int THREAD_POOL_NUMBER = 2;
    public TaskScheduler() {
        executor = Executors.newFixedThreadPool(THREAD_POOL_NUMBER);
    }
    public ExecutorService getExecutor() {
        return executor;
    }
}
