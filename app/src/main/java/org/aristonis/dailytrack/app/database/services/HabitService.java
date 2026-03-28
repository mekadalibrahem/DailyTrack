package org.aristonis.dailytrack.app.database.services;

import android.util.Log;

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

public class HabitService {
    private final HabitRepository habitRepository;
    private final HabitLogRepository logRepository;
    private final AppTimeProvider timeProvider;

    public HabitService(HabitRepository habitRepository, HabitLogRepository logRepository, AppTimeProvider appTimeProvider) {
        this.habitRepository = habitRepository;
        this.logRepository = logRepository;
        this.timeProvider = appTimeProvider;
    }

    public void create(String name, HabitRepository.Callback<Integer> callback) {
        habitRepository.create(name, null, callback);
    }

    public void create(String name, Integer categoryId, HabitRepository.Callback<Integer> callback) {
        habitRepository.create(name, categoryId, callback);
    }

    public void update(Habit habit, HabitRepository.Callback<Void> callback) {
        habitRepository.update(habit, callback);
    }

    public void delete(Habit habit, HabitRepository.Callback<Void> callback) {
        habitRepository.delete(habit, callback);
    }

    public List<Habit> getAll() {
        return habitRepository.getAll();
    }

    public Habit getById(int id) {
        return habitRepository.getById(id);
    }

    public List<Habit> getByCategory(int categoryId) {
        return habitRepository.getByCategory(categoryId);
    }

    public List<Habit> getUncategorized() {
        return habitRepository.getUncategorized();
    }

    public List<HabitLog> getLogsForHabit(int habitId) {
        return logRepository.getLogsForHabit(habitId);
    }

    public void createLog(int habitId, long startTimestamp, int durationSeconds, HabitLogRepository.Callback<Void> callback) {
        logRepository.create(habitId, startTimestamp, durationSeconds, callback);
    }

    public void deleteLog(HabitLog log, HabitLogRepository.Callback<Void> callback) {
        logRepository.delete(log, callback);
    }

    public long getDurationForPeriod(int habitId, long periodStart, long periodEnd) {
        return logRepository.getDurationForPeriod(habitId, periodStart, periodEnd);
    }

    public List<HabitWithLogs> getAllHabitsWithLogs(List<Habit> habits) {
        if (habits.isEmpty()) return new ArrayList<>();
        List<Integer> habitIds = extractIds(habits);
        List<HabitLog> allLogs = logRepository.getLogsForHabits(habitIds);
        return buildHabitsWithLogs(habits, allLogs);
    }

    public List<HabitWithLogs> getAllHabitsWithLogs() {
        List<Habit> habits = habitRepository.getAll();
        return habits.isEmpty() ? new ArrayList<>() : getAllHabitsWithLogs(habits);
    }

    public Map<Integer, Long> getTodayDurationMap(List<Habit> habits) {
        if (habits.isEmpty()) return new HashMap<>();
        long now = timeProvider.currentTimeMillis();
        long startOfDay = DateTimeUtils.getStartOfDayMillis(now);
        long endOfDay = startOfDay + DateTimeUtils.MILLIS_PER_DAY;
        return getDurationMapForPeriod(habits, startOfDay, endOfDay);
    }

    public List<HabitWithLogs> getAllHabitsWithLogsByTimeRange(List<Habit> habits, long startTime, long endTime) {
        List<Integer> habitIds = extractIds(habits);
        List<HabitLog> filteredLogs = logRepository.getLogsForHabitsByTimeRange(habitIds, startTime, endTime);
        return buildHabitsWithLogs(habits, filteredLogs);
    }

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
    public Map<Integer, Integer> getCountMapForPeriod(List<Habit> habits, long start, long end) {
        if (habits.isEmpty()) return new HashMap<>();
        List<Integer> habitIds = extractIds(habits);
        Map<Integer, Integer> countMap = logRepository.getCountLogsForHabitsByTimeRange(habitIds, start, end);
        for (Habit habit : habits) {
            countMap.putIfAbsent(habit.id, 0);
        }
        return countMap;
    }
    public int getCountForPeriod(int habitId, long start, long end) {
        return logRepository.getCountForHabitByTimeRange(habitId, start, end);
    }

}