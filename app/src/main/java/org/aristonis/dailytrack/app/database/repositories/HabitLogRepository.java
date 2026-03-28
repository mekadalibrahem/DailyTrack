package org.aristonis.dailytrack.app.database.repositories;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;
import org.aristonis.dailytrack.app.database.entities.HabitLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitLogRepository {
    private final HabitLogDao dao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;

    public HabitLogRepository(AppDatabase database, TaskScheduler taskScheduler) {
        this.dao = database.habitLogDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void create(int habitId, long startTimestamp, int durationSeconds, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            HabitLog log = new HabitLog(habitId, startTimestamp, durationSeconds);
            dao.insert(log);
            postResult(callback, null);
        });
    }

    public void delete(HabitLog log, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            dao.delete(log);
            postResult(callback, null);
        });
    }

    public List<HabitLog> getLogsForHabit(int habitId) {
        return dao.getLogsForHabit(habitId);
    }

    public List<HabitLog> getLogsForHabits(List<Integer> habitIds) {
        return dao.getLogsForHabits(habitIds);
    }

    public List<HabitLog> getLogsForHabitsByTimeRange(List<Integer> habitIds, long start, long end) {
        return dao.getLogsForHabitsByTimeRange(habitIds, start, end);
    }

    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return dao.getDurationForPeriod(habitId, periodStart, periodEnd);
    }

    private <T> void postResult(Callback<T> callback, T result) {
        if (callback != null) mainHandler.post(() -> callback.onComplete(result));
    }
    public Map<Integer, Integer> getCountLogsForHabitsByTimeRange(List<Integer> habitIds, long start, long end) {
        Map<Long, Integer> rawResult = dao.getCountLogsForHabitsByTimeRange(habitIds, start, end);
        Map<Integer, Integer> result = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : rawResult.entrySet()) {
            result.put(entry.getKey().intValue(), entry.getValue());
        }
        return result;
    }
    public int getCountForHabitByTimeRange(int habitId, long start, long end) {
        return dao.getCountForHabitByTimeRange(habitId, start, end);
    }
    public interface Callback<T> {
        void onComplete(T result);
    }
}