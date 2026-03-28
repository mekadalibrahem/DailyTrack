package org.aristonis.dailytrack.app.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.MapColumn;
import androidx.room.MapInfo;
import androidx.room.Query;

import org.aristonis.dailytrack.app.database.entities.HabitLog;

import java.util.List;
import java.util.Map;

@Dao
public interface HabitLogDao {
    @Insert
    long insert(HabitLog log);

    @Delete
    void delete(HabitLog log);

    // Period aggregations: SUM(duration_seconds) per spec
    @Query("SELECT COALESCE(SUM(duration_seconds), 0) FROM habit_logs WHERE habit_id = :habitId AND start_timestamp >= :periodStart AND start_timestamp < :periodEnd")
    long getDurationForPeriod(int habitId, long periodStart, long periodEnd);

    // Convenience: Today's duration
    @Query("SELECT COALESCE(SUM(duration_seconds), 0) FROM habit_logs WHERE habit_id = :habitId AND start_timestamp >= :dayStart AND start_timestamp < :dayEnd")
    long getTodayDuration(int habitId, long dayStart, long dayEnd);

    // List all logs for habit detail screen
    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId ORDER BY start_timestamp DESC")
    List<HabitLog> getLogsForHabit(int habitId);

    // Get single log by ID (for delete confirmation)
    @Query("SELECT * FROM habit_logs WHERE id = :logId")
    HabitLog getLogById(long logId);
    @Query("SELECT * FROM habit_logs WHERE habit_id IN (:habitIds) ORDER BY start_timestamp DESC")
    List<HabitLog> getLogsForHabits(List<Integer> habitIds);

    @Query("SELECT * FROM habit_logs WHERE habit_id IN (:habitIds) AND start_timestamp >= :startTime AND start_timestamp <= :endTime ORDER BY start_timestamp DESC")
    List<HabitLog> getLogsForHabitsByTimeRange(List<Integer> habitIds, long startTime, long endTime);

    @Query("SELECT habit_id, COUNT(*) AS log_count FROM habit_logs " +
            "WHERE habit_id IN (:habitIds) " +
            "AND start_timestamp >= :startTime " +
            "AND start_timestamp <= :endTime " +
            "GROUP BY habit_id")
    Map<@MapColumn(columnName = "habit_id") Long,
            @MapColumn(columnName = "log_count") Integer> getCountLogsForHabitsByTimeRange(List<Integer> habitIds, long startTime, long endTime);
    @Query("SELECT COUNT(*) FROM habit_logs WHERE habit_id = :habitId AND start_timestamp >= :startTime AND start_timestamp <= :endTime")
    int getCountForHabitByTimeRange(int habitId, long startTime, long endTime);
}