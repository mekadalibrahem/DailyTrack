package org.aristonis.dailytrack.app.database;

import android.os.Handler;
import android.os.Looper;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.database.entities.HabitWithLogs;
import org.aristonis.dailytrack.app.database.services.CategoryService;
import org.aristonis.dailytrack.app.database.services.HabitService;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;
import org.aristonis.dailytrack.app.utils.date.DateTimeUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseFacade {
    private final HabitService habitService;
    private final CategoryService categoryService;
    private final Handler mainHandler;
    private final AppTimeProvider appTimeProvider;

    public DatabaseFacade(HabitService habitService, CategoryService categoryService, AppTimeProvider appTimeProvider) {
        this.habitService = habitService;
        this.categoryService = categoryService;
        this.appTimeProvider = appTimeProvider;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void createHabit(String name, ResultCallback<Integer> callback) {
        habitService.create(name, result -> postResult(callback, result));
    }

    public void createHabit(String name, Integer categoryId, ResultCallback<Integer> callback) {
        habitService.create(name, categoryId, result -> postResult(callback, result));
    }

    public void updateHabit(Habit habit, ResultCallback<Void> callback) {
        habitService.update(habit, result -> postResult(callback, result));
    }

    public void deleteHabit(Habit habit, ResultCallback<Void> callback) {
        habitService.delete(habit, result -> postResult(callback, result));
    }

    public List<Habit> getAllHabits() {
        return habitService.getAll();
    }

    public Habit getHabitById(int id) {
        return habitService.getById(id);
    }

    public List<Habit> getHabitsByCategory(int categoryId) {
        return habitService.getByCategory(categoryId);
    }

    public List<Habit> getUncategorizedHabits() {
        return habitService.getUncategorized();
    }

    public List<HabitLog> getLogsForHabit(int habitId) {
        return habitService.getLogsForHabit(habitId);
    }

    public void createHabitLog(int habitId, long startTimestamp, int durationSeconds, ResultCallback<Void> callback) {
        habitService.createLog(habitId, startTimestamp, durationSeconds, result -> postResult(callback, result));
    }

    public void deleteHabitLog(HabitLog log, ResultCallback<Void> callback) {
        habitService.deleteLog(log, result -> postResult(callback, result));
    }

    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return habitService.getDurationForPeriod(habitId, periodStart, periodEnd);
    }

    public List<HabitWithLogs> getAllHabitsWithLogs(List<Habit> habits) {
        return habitService.getAllHabitsWithLogs(habits);
    }

    public List<HabitWithLogs> getAllHabitsWithLogs() {
        return habitService.getAllHabitsWithLogs();
    }

    public Map<Integer, Long> getTodayDurationForHabits(List<Habit> habits) {
        return habitService.getTodayDurationMap(habits);
    }

    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(List<Habit> habits, long startTime, long endTime) {
        return habitService.getAllHabitsWithLogsByTimeRange(habits, startTime, endTime);
    }

    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(long startTime, long endTime) {
        return habitService.getAllHabitsWithLogsByTimeRange(startTime, endTime);
    }

    public void createCategory(String name, String color, long timestamp, ResultCallback<Void> callback) {
        categoryService.addCategory(name, color, timestamp, () -> postResult(callback, null));
    }

    public void deleteCategory(HabitCategory category, ResultCallback<Void> callback) {
        categoryService.deleteCategory(category, () -> postResult(callback, null));
    }

    public void updateCategory(HabitCategory category, ResultCallback<Void> callback) {
        categoryService.updateCategory(category, () -> postResult(callback, null));
    }

    public List<HabitCategory> getAllCategories() {
        return categoryService.getAllCategories();
    }

    private <T> void postResult(ResultCallback<T> callback, T result) {
        if (callback != null) mainHandler.post(() -> callback.onResult(result));
    }
    public Map<Integer, Integer> getTodayCountForHabits(List<Habit> habits) {
        if (habits.isEmpty()) return new HashMap<>();
        long now = appTimeProvider.currentTimeMillis();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now);
        return habitService.getCountMapForPeriod(habits, startOfDay, endOfDay);
    }
    public int getCountForHabitToday(int habitId) {
        long now = appTimeProvider.currentTimeMillis();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now);
        return habitService.getCountForPeriod(habitId, startOfDay, endOfDay);
    }

    public int getCountForHabitByPeriod(int habitId, long startTime, long endTime) {
        return habitService.getCountForPeriod(habitId, startTime, endTime);
    }
    public interface ResultCallback<T> {
        void onResult(T result);
    }
}