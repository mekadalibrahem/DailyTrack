package org.aristonis.dailytrack.app.database.services;

import android.icu.util.TimeZone;

import org.aristonis.dailytrack.app.database.common.OperationResult;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.database.entities.HabitWithLogs;
import org.aristonis.dailytrack.app.database.repositories.HabitLogRepository;
import org.aristonis.dailytrack.app.database.repositories.HabitRepository;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;
import org.aristonis.dailytrack.app.utils.date.DateTimeUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for managing Habit-related business logic.
 * Orchestrates operations between {@link HabitRepository} and {@link HabitLogRepository}.
 */
public class HabitService {
    private final HabitRepository habitRepository;
    private final HabitLogRepository logRepository;
    private final AppTimeProvider timeProvider;

    public static final int MAX_DURATION_SECONDS = DateTimeUtils.SECONDS_PER_DAY;

    public HabitService(HabitRepository habitRepository, HabitLogRepository logRepository, AppTimeProvider appTimeProvider) {
        this.habitRepository = habitRepository;
        this.logRepository = logRepository;
        this.timeProvider = appTimeProvider;
    }

    /**
     * Creates a new habit without a category.
     */
    public void create(String name, ResultCallback<Integer> callback) {
        habitRepository.create(name, null, timeProvider.currentTimeMillis(), callback);
    }

    /**
     * Creates a new habit with a specific category.
     */
    public void create(String name, Integer categoryId, ResultCallback<Integer> callback) {
        habitRepository.create(name, categoryId, timeProvider.currentTimeMillis(), callback);
    }

    /**
     * Updates an existing habit.
     */
    public void update(Habit habit, ResultCallback<Void> callback) {
        habitRepository.update(habit, callback);
    }

    /**
     * Deletes a habit and its logs.
     */
    public void delete(Habit habit, ResultCallback<Void> callback) {
        habitRepository.delete(habit, callback);
    }

    /**
     * Retrieves all habits.
     */
    public List<Habit> getAll() {
        return habitRepository.getAll();
    }

    /**
     * Retrieves a habit by its ID.
     */
    public Habit getById(int id) {
        return habitRepository.getById(id);
    }

    /**
     * Retrieves habits in a category.
     */
    public List<Habit> getByCategory(int categoryId) {
        return habitRepository.getByCategory(categoryId);
    }

    /**
     * Retrieves uncategorized habits.
     */
    public List<Habit> getUncategorized() {
        return habitRepository.getUncategorized();
    }

    /**
     * Retrieves logs for a specific habit.
     */
    public List<HabitLog> getLogsForHabit(int habitId) {
        return logRepository.getLogsForHabit(habitId);
    }

    /**
     * Logs an activity for a habit with strict business rule validation.
     */
    public void createLog(int habitId, long startTimestamp, int durationSeconds, ResultCallback<Void> callback) {
        // Business Rule 1: No negative or zero duration
        if (durationSeconds <= 0) {
            callback.onResult(new OperationResult<>(new IllegalArgumentException("INVALID_DURATION")));
            return;
        }

        // Business Rule 2: No logs exceeding 24 hours
        if (durationSeconds > MAX_DURATION_SECONDS) {
            callback.onResult(new OperationResult<>(new IllegalArgumentException("DURATION_TOO_LONG")));
            return;
        }

        // Business Rule 3: No future logging (Time Travel)
        long now = timeProvider.currentTimeMillis();
        if (startTimestamp > now + 1000) { // Allowed 1s buffer for clock drift
            callback.onResult(new OperationResult<>(new IllegalArgumentException("FUTURE_TIMESTAMP")));
            return;
        }

        logRepository.create(habitId, startTimestamp, durationSeconds, callback);
    }

    /**
     * Deletes a habit log entry.
     */
    public void deleteLog(HabitLog log, ResultCallback<Void> callback) {
        logRepository.delete(log, callback);
    }

    /**
     * Gets the total duration logged for a habit in a period.
     */
    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return logRepository.getDurationForPeriod(habitId, periodStart, periodEnd);
    }

    /**
     * Wraps a list of habits with their logs.
     */
    public List<HabitWithLogs> getAllHabitsWithLogs(List<Habit> habits) {
        if (habits.isEmpty()) return new ArrayList<>();
        List<Integer> habitIds = extractIds(habits);
        List<HabitLog> allLogs = logRepository.getLogsForHabits(habitIds);
        return buildHabitsWithLogs(habits, allLogs);
    }

    /**
     * Retrieves all habits wrapped with their logs.
     */
    public List<HabitWithLogs> getAllHabitsWithLogs() {
        List<Habit> habits = habitRepository.getAll();
        return habits.isEmpty() ? new ArrayList<>() : getAllHabitsWithLogs(habits);
    }

    /**
     * Returns a map of today's total duration for a list of habits.
     */
    public Map<Integer, Long> getTodayDurationMap(List<Habit> habits) {
        if (habits.isEmpty()) return new HashMap<>();
        long now = timeProvider.currentTimeMillis();
        TimeZone tz = timeProvider.getUtcTimeZone();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now, tz);
        long endOfDay = DateTimeUtils.getEndOfDayMillis(now, tz);
        return getDurationMapForPeriod(habits, startOfDay, endOfDay);
    }

    /**
     * Retrieves habits with logs filtered by a time range.
     */
    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(List<Habit> habits, long startTime, long endTime) {
        List<Integer> habitIds = extractIds(habits);
        List<HabitLog> filteredLogs = logRepository.getLogsForHabitsByTimeRange(habitIds, startTime, endTime);
        return buildHabitsWithLogs(habits, filteredLogs);
    }

    /**
     * Retrieves all habits with logs filtered by a time range.
     */
    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(long startTime, long endTime) {
        List<Habit> habits = habitRepository.getAll();
        return habits.isEmpty() ? new ArrayList<>() : getAllHabitsWithLogsByTimeRange(habits, startTime, endTime);
    }

    private List<HabitWithLogs> buildHabitsWithLogs(List<Habit> habits, List<HabitLog> logs) {
        Map<Integer, List<HabitLog>> logsMap = groupLogsByHabitId(logs);
        List<HabitWithLogs> result = new ArrayList<>();
        for (Habit habit : habits) {
            List<HabitLog> habitLogs = logsMap.getOrDefault(habit.id, new ArrayList<>());
            result.add(new HabitWithLogs(habit, habitLogs));
        }
        return result;
    }

    private List<Integer> extractIds(List<Habit> habits) {
        List<Integer> ids = new ArrayList<>(habits.size());
        for (Habit h : habits) ids.add(h.id);
        return ids;
    }

    private Map<Integer, List<HabitLog>> groupLogsByHabitId(List<HabitLog> logs) {
        Map<Integer, List<HabitLog>> map = new HashMap<>();
        for (HabitLog log : logs) {
            map.computeIfAbsent(log.habit_id, k -> new ArrayList<>()).add(log);
        }
        return map;
    }

    private Map<Integer, Long> getDurationMapForPeriod(List<Habit> habits, long start, long end) {
        List<Integer> habitIds = extractIds(habits);
        List<HabitLog> logs = logRepository.getLogsForHabitsByTimeRange(habitIds, start, end);
        Map<Integer, Long> durationMap = new HashMap<>();
        for (HabitLog log : logs) {
            durationMap.put(log.habit_id, durationMap.getOrDefault(log.habit_id, 0L) + log.duration_seconds);
        }
        for (Habit habit : habits) {
            durationMap.putIfAbsent(habit.id, 0L);
        }
        return durationMap;
    }

    /**
     * Returns a map of log counts for habits in a period.
     */
    public Map<Integer, Integer> getCountMapForPeriod(List<Habit> habits, long start, long end) {
        if (habits.isEmpty()) return new HashMap<>();
        List<Integer> habitIds = extractIds(habits);
        Map<Integer, Integer> countMap = logRepository.getCountLogsForHabitsByTimeRange(habitIds, start, end);
        for (Habit habit : habits) {
            countMap.putIfAbsent(habit.id, 0);
        }
        return countMap;
    }

    /**
     * Returns log count for a specific habit in a period.
     */
    public int getCountForPeriod(int habitId, long start, long end) {
        return logRepository.getCountForHabitByTimeRange(habitId, start, end);
    }

}