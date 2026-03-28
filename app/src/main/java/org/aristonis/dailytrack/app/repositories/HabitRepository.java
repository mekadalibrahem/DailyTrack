package org.aristonis.dailytrack.app.repositories;


import android.os.Handler;
import android.os.Looper;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;

import java.util.List;

public class HabitRepository {
    private final HabitDao habitDao;
    private final HabitLogDao logDao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;
    private final AppTimeProvider timeProvider;

    public HabitRepository(AppDatabase database , TaskScheduler taskScheduler, AppTimeProvider timeProvider) {
        this.habitDao = database.habitDao();
        this.logDao = database.habitLogDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.timeProvider = timeProvider;
    }
    public void create(String name, Callback<Integer> callback) {
        taskScheduler.getExecutor().execute(() -> {
            Habit habit = new Habit(name, null);
            long id = habitDao.insert(habit);
            postResult(mainHandler, callback, (int) id);
        });
    }
    public void create(String name, Integer categoryId, Callback<Integer> callback) {
        taskScheduler.getExecutor().execute(() -> {
            Habit habit = new Habit(name, categoryId);
            long id = habitDao.insert(habit);
            postResult(mainHandler, callback, (int) id);
        });
    }

    public void update(Habit habit, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            habitDao.update(habit);
            postResult(mainHandler, callback, null);
        });
    }

    public void delete(Habit habit, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            habitDao.delete(habit);
            postResult(mainHandler, callback, null);
        });
    }

    public List<Habit> getAll() {
        return habitDao.getAll();
    }

    public Habit getById(int id) {
        return habitDao.getById(id);
    }

    public List<Habit> getByCategory(int categoryId) {
        return habitDao.getByCategory(categoryId);
    }

    public List<Habit> getUncategorized() {
        return habitDao.getUncategorized();
    }

    private <T> void postResult(Handler handler, Callback<T> callback, T result) {
        if (callback != null) {
            handler.post(() -> callback.onComplete(result));
        }
    }
    public List<HabitLog> getLogsForHabit(int habitId) {
        return logDao.getLogsForHabit(habitId);
    }


    public long getTodayDuration(int habitId) {
        long now = timeProvider.currentTimeMillis();
        long startOfDay = now - (now % 86400000);
        long endOfDay = startOfDay + 86400000;
        return logDao.getDurationForPeriod(habitId, startOfDay, endOfDay);
    }

    public void createLog(int habitId, long startTimestamp, int durationSeconds, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            HabitLog log = new HabitLog(habitId, startTimestamp, durationSeconds);
            logDao.insert(log);
            postResult(mainHandler, callback, null);
        });
    }

    public void deleteLog(HabitLog log, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            logDao.delete(log);
            postResult(mainHandler, callback, null);
        });
    }
    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return logDao.getDurationForPeriod(habitId, periodStart, periodEnd);
    }

    public interface Callback<T> {
        void onComplete(T result);
    }
}
