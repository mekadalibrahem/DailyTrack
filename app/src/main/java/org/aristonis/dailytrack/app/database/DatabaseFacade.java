package org.aristonis.dailytrack.app.database;


import android.icu.util.TimeZone;

import org.aristonis.dailytrack.app.database.common.ResultCallback;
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
    private final AppTimeProvider appTimeProvider;

    public DatabaseFacade(HabitService habitService, CategoryService categoryService, AppTimeProvider appTimeProvider) {
        this.habitService = habitService;
        this.categoryService = categoryService;
        this.appTimeProvider = appTimeProvider;
    }

    /**
     * Creates a new habit with the given name.
     */
    public void createHabit(String name, ResultCallback<Integer> callback) {
        habitService.create(name, callback);
    }

    /**
     * Creates a new habit with the given name and category.
     */
    public void createHabit(String name, Integer categoryId, ResultCallback<Integer> callback) {
        habitService.create(name, categoryId, callback);
    }

    /**
     * Updates an existing habit.
     */
    public void updateHabit(Habit habit, ResultCallback<Void> callback) {
        habitService.update(habit, callback);
    }

    /**
     * Deletes a habit and its associated logs.
     */
    public void deleteHabit(Habit habit, ResultCallback<Void> callback) {
        habitService.delete(habit, callback);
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
        habitService.createLog(habitId, startTimestamp, durationSeconds, callback);
    }

    /**
     * Deletes a specific habit log entry.
     */
    public void deleteHabitLog(HabitLog log, ResultCallback<Void> callback) {
        habitService.deleteLog(log, callback);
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
    public void createCategory(String name, String color, ResultCallback<Integer> callback) {
        categoryService.addCategory(name, color, callback);
    }

    /**
     * Deletes a category.
     */
    public void deleteCategory(HabitCategory category, ResultCallback<Void> callback) {
        categoryService.deleteCategory(category,callback);
    }

    /**
     * Updates an existing category.
     */
    public void updateCategory(HabitCategory category, ResultCallback<Void> callback) {
        categoryService.updateCategory(category, callback);
    }

    /**
     * Retrieves all categories from the database.
     */
    public List<HabitCategory> getAllCategories() {
        return categoryService.getAllCategories();
    }

    /**
     * Returns a map of habit IDs to the number of times they were logged today.
     */
    public Map<Integer, Integer> getTodayCountForHabits(List<Habit> habits) {
        if (habits.isEmpty()) return new HashMap<>();
        long now = appTimeProvider.currentTimeMillis();
        TimeZone tz = appTimeProvider.getUtcTimeZone();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now, tz);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now, tz);
        return habitService.getCountMapForPeriod(habits, startOfDay, endOfDay);
    }

    /**
     * Returns the number of logs for a specific habit today.
     */
    public int getCountForHabitToday(int habitId) {
        long now = appTimeProvider.currentTimeMillis();
        TimeZone tz = appTimeProvider.getUtcTimeZone();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now, tz);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now, tz);
        return habitService.getCountForPeriod(habitId, startOfDay, endOfDay);
    }

    /**
     * Returns the number of logs for a specific habit within a time range.
     */
    public int getCountForHabitByPeriod(int habitId, long startTime, long endTime) {
        return habitService.getCountForPeriod(habitId, startTime, endTime);
    }

}