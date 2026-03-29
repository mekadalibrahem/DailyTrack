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

/**
 * High-level API for the UI layer to interact with the database services.
 * This class coordinates actions between different services and ensures
 * results are posted back to the main thread.
 */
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

    /**
     * Creates a new habit with the given name.
     */
    public void createHabit(String name, ResultCallback<Integer> callback) {
        habitService.create(name, result -> postResult(callback, result));
    }

    /**
     * Creates a new habit with the given name and category.
     */
    public void createHabit(String name, Integer categoryId, ResultCallback<Integer> callback) {
        habitService.create(name, categoryId, result -> postResult(callback, result));
    }

    /**
     * Updates an existing habit.
     */
    public void updateHabit(Habit habit, ResultCallback<Void> callback) {
        habitService.update(habit, result -> postResult(callback, result));
    }

    /**
     * Deletes a habit and its associated logs.
     */
    public void deleteHabit(Habit habit, ResultCallback<Void> callback) {
        habitService.delete(habit, result -> postResult(callback, result));
    }

    /**
     * Retrieves all habits from the database.
     */
    public List<Habit> getAllHabits() {
        return habitService.getAll();
    }

    /**
     * Retrieves a habit by its ID.
     */
    public Habit getHabitById(int id) {
        return habitService.getById(id);
    }

    /**
     * Retrieves habits belonging to a specific category.
     */
    public List<Habit> getHabitsByCategory(int categoryId) {
        return habitService.getByCategory(categoryId);
    }

    /**
     * Retrieves habits that are not assigned to any category.
     */
    public List<Habit> getUncategorizedHabits() {
        return habitService.getUncategorized();
    }

    /**
     * Retrieves all logs for a specific habit.
     */
    public List<HabitLog> getLogsForHabit(int habitId) {
        return habitService.getLogsForHabit(habitId);
    }

    /**
     * Creates a new log entry for a habit.
     */
    public void createHabitLog(int habitId, long startTimestamp, int durationSeconds, ResultCallback<Void> callback) {
        habitService.createLog(habitId, startTimestamp, durationSeconds, result -> postResult(callback, result));
    }

    /**
     * Deletes a specific habit log entry.
     */
    public void deleteHabitLog(HabitLog log, ResultCallback<Void> callback) {
        habitService.deleteLog(log, result -> postResult(callback, result));
    }

    /**
     * Calculates the total duration of logs for a habit within a time period.
     */
    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return habitService.getDurationForPeriod(habitId, periodStart, periodEnd);
    }

    /**
     * Retrieves a list of habits along with their respective logs.
     */
    public List<HabitWithLogs> getAllHabitsWithLogs(List<Habit> habits) {
        return habitService.getAllHabitsWithLogs(habits);
    }

    /**
     * Retrieves all habits with their logs.
     */
    public List<HabitWithLogs> getAllHabitsWithLogs() {
        return habitService.getAllHabitsWithLogs();
    }

    /**
     * Returns a map of habit IDs to their total duration logged today.
     */
    public Map<Integer, Long> getTodayDurationForHabits(List<Habit> habits) {
        return habitService.getTodayDurationMap(habits);
    }

    /**
     * Retrieves habits with logs filtered by a specific time range.
     */
    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(List<Habit> habits, long startTime, long endTime) {
        return habitService.getAllHabitsWithLogsByTimeRange(habits, startTime, endTime);
    }

    /**
     * Retrieves all habits with logs filtered by a specific time range.
     */
    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(long startTime, long endTime) {
        return habitService.getAllHabitsWithLogsByTimeRange(startTime, endTime);
    }

    /**
     * Creates a new category.
     */
    public void createCategory(String name, String color, long timestamp, ResultCallback<Void> callback) {
        categoryService.addCategory(name, color, timestamp, () -> postResult(callback, null));
    }

    /**
     * Deletes a category.
     */
    public void deleteCategory(HabitCategory category, ResultCallback<Void> callback) {
        categoryService.deleteCategory(category, () -> postResult(callback, null));
    }

    /**
     * Updates an existing category.
     */
    public void updateCategory(HabitCategory category, ResultCallback<Void> callback) {
        categoryService.updateCategory(category, () -> postResult(callback, null));
    }

    /**
     * Retrieves all categories from the database.
     */
    public List<HabitCategory> getAllCategories() {
        return categoryService.getAllCategories();
    }

    /**
     * Helper to post results back to the main UI thread.
     */
    private <T> void postResult(ResultCallback<T> callback, T result) {
        if (callback != null) mainHandler.post(() -> callback.onResult(result));
    }

    /**
     * Returns a map of habit IDs to the number of times they were logged today.
     */
    public Map<Integer, Integer> getTodayCountForHabits(List<Habit> habits) {
        if (habits.isEmpty()) return new HashMap<>();
        long now = appTimeProvider.currentTimeMillis();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now);
        return habitService.getCountMapForPeriod(habits, startOfDay, endOfDay);
    }

    /**
     * Returns the number of logs for a specific habit today.
     */
    public int getCountForHabitToday(int habitId) {
        long now = appTimeProvider.currentTimeMillis();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now);
        return habitService.getCountForPeriod(habitId, startOfDay, endOfDay);
    }

    /**
     * Returns the number of logs for a specific habit within a time range.
     */
    public int getCountForHabitByPeriod(int habitId, long startTime, long endTime) {
        return habitService.getCountForPeriod(habitId, startTime, endTime);
    }

    /**
     * Generic callback interface for database operations.
     */
    public interface ResultCallback<T> {
        void onResult(T result);
    }
}
