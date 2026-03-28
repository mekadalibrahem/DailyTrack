package org.aristonis.dailytrack.app.database.repositories;


import android.os.Handler;
import android.os.Looper;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.database.entities.HabitWithLogs;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;
import org.aristonis.dailytrack.app.utils.date.DateTimeUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitRepository {
    private final HabitDao habitDao;
    private final HabitLogDao logDao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;

    public HabitRepository(AppDatabase database , TaskScheduler taskScheduler) {
        this.habitDao = database.habitDao();
        this.logDao = database.habitLogDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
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
    public List<HabitWithLogs> getAllHabitsWithLogs(List<Habit> habits) {
        if (habits.isEmpty()) return new ArrayList<>();
        List<Integer> habitIds = new ArrayList<>();
        for (Habit habit : habits) habitIds.add(habit.id);
        List<HabitLog> allLogs = logDao.getLogsForHabits(habitIds);
        Map<Integer, List<HabitLog>> logsMap = groupLogsByHabitId(allLogs);
        List<HabitWithLogs> result = new ArrayList<>();
        for (Habit habit : habits) {
            List<HabitLog> logs = logsMap.getOrDefault(habit.id, new ArrayList<>());
            result.add(new HabitWithLogs(habit, logs));
        }
        return result;
    }
    public List<HabitWithLogs> getAllHabitsWithLogs() {
        List<Habit> habits = habitDao.getAll();
        if (habits.isEmpty()) return new ArrayList<>();
        return getAllHabitsWithLogs(habits);
    }
    public Map<Integer, Long> getTodayDurationMap(List<Habit> habits) {
        if (habits.isEmpty()) return new HashMap<>();

        long now = System.currentTimeMillis();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now);
        long endOfDay = startOfDay + DateTimeUtils.MILLIS_PER_DAY;

        List<Integer> habitIds = new ArrayList<>();
        for (Habit habit : habits) habitIds.add(habit.id);

        List<HabitLog> filteredLogs = logDao.getLogsForHabitsByTimeRange(habitIds, startOfDay, endOfDay);

        Map<Integer, Long> durationMap = new HashMap<>();
        for (HabitLog log : filteredLogs) {
            durationMap.put(log.habit_id, durationMap.getOrDefault(log.habit_id, 0L) + log.duration_seconds);
        }

        for (Habit habit : habits) {
            durationMap.putIfAbsent(habit.id, 0L);
        }

        return durationMap;
    }
    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(List<Habit> habits, long startTime, long endTime) {

        List<Integer> habitIds = new ArrayList<>();
        for (Habit habit : habits) habitIds.add(habit.id);

        List<HabitLog> filteredLogs = logDao.getLogsForHabitsByTimeRange(habitIds, startTime, endTime);

        Map<Integer, List<HabitLog>> logsMap = groupLogsByHabitId(filteredLogs);

        List<HabitWithLogs> result = new ArrayList<>();
        for (Habit habit : habits) {
            List<HabitLog> logs = logsMap.getOrDefault(habit.id, new ArrayList<>());
            result.add(new HabitWithLogs(habit, logs));
        }
        return result;
    }
    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(long startTime, long endTime) {
        List<Habit> habits = habitDao.getAll();
        if (habits.isEmpty()) return new ArrayList<>();
        return getAllHabitsWithLogsByTimeRange(habits,startTime,endTime);
    }

    private Map<Integer, List<HabitLog>> groupLogsByHabitId(List<HabitLog> logs) {
        Map<Integer, List<HabitLog>> map = new HashMap<>();
        for (HabitLog log : logs) {
            map.computeIfAbsent(log.habit_id, k -> new ArrayList<>()).add(log);
        }
        return map;
    }

    public interface Callback<T> {
        void onComplete(T result);
    }
}
