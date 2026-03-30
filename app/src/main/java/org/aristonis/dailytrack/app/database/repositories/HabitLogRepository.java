package org.aristonis.dailytrack.app.database.repositories;

import android.os.Handler;
import android.os.Looper;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.common.OperationResult;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;
import org.aristonis.dailytrack.app.database.entities.HabitLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for managing {@link HabitLog} entities.
 * Handles persistence and retrieval of habit tracking logs.
 */
public class HabitLogRepository {
    private final HabitLogDao dao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;

    public HabitLogRepository(AppDatabase database, TaskScheduler taskScheduler) {
        this.dao = database.habitLogDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Creates a new habit log asynchronously.
     * @param habitId ID of the habit being logged.
     * @param startTimestamp Start time of the habit activity.
     * @param durationSeconds Duration of the activity in seconds.
     * @param callback Completion callback.
     */
    public void create(int habitId, long startTimestamp, int durationSeconds, ResultCallback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
           try {
               HabitLog log = new HabitLog(habitId, startTimestamp, durationSeconds);
               dao.insert(log);
               mainHandler.post(()-> callback.onResult(new OperationResult<>(null)));
           }catch (Exception e){
               mainHandler.post(()-> callback.onResult(new OperationResult<>(e)));
           }
        });
    }

    /**
     * Deletes a habit log entry asynchronously.
     * @param log The log entry to delete.
     * @param callback Completion callback.
     */
    public void delete(HabitLog log, ResultCallback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try{
                dao.delete(log);
                mainHandler.post(()-> callback.onResult(new OperationResult<>(null)));
            }catch (Exception e){
                mainHandler.post(()-> callback.onResult(new OperationResult<>(e)));
            }
        });
    }

    /**
     * Retrieves all logs for a specific habit.
     */
    public List<HabitLog> getLogsForHabit(int habitId) {
        return dao.getLogsForHabit(habitId);
    }

    /**
     * Retrieves logs for multiple habits.
     */
    public List<HabitLog> getLogsForHabits(List<Integer> habitIds) {
        return dao.getLogsForHabits(habitIds);
    }

    /**
     * Retrieves logs for multiple habits within a specific time range.
     */
    public List<HabitLog> getLogsForHabitsByTimeRange(List<Integer> habitIds, long start, long end) {
        return dao.getLogsForHabitsByTimeRange(habitIds, start, end);
    }

    /**
     * Calculates the total duration logged for a habit within a time period.
     */
    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return dao.getDurationForPeriod(habitId, periodStart, periodEnd);
    }


    /**
     * Returns a map of habit IDs to the count of logs within a time range.
     */
    public Map<Integer, Integer> getCountLogsForHabitsByTimeRange(List<Integer> habitIds, long start, long end) {
        Map<Long, Integer> rawResult = dao.getCountLogsForHabitsByTimeRange(habitIds, start, end);
        Map<Integer, Integer> result = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : rawResult.entrySet()) {
            result.put(entry.getKey().intValue(), entry.getValue());
        }
        return result;
    }

    /**
     * Returns the count of logs for a specific habit within a time range.
     */
    public int getCountForHabitByTimeRange(int habitId, long start, long end) {
        return dao.getCountForHabitByTimeRange(habitId, start, end);
    }

}
