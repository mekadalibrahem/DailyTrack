package org.aristonis.dailytrack.backend.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import org.aristonis.dailytrack.backend.database.entities.HabitLog;

import java.util.List;

@Dao
public interface HabitLogDao {
    @Insert
    long insertLog(HabitLog log);            // returns new row id

    @Update
    void updateLog(HabitLog log);

    @Delete
    void deleteLog(HabitLog log);

    // Today (current day only)
    @Query("SELECT SUM(count) FROM habit_logs WHERE habit_id = :habitId AND date >= :dayStart AND date < :dayEnd")
    Integer getTodayCount(int habitId, long dayStart, long dayEnd);

    // This week (Monday to Sunday or your week definition)
    @Query("SELECT SUM(count) FROM habit_logs WHERE habit_id = :habitId AND date >= :weekStart AND date < :weekEnd")
    Integer getThisWeekCount(int habitId, long weekStart, long weekEnd);

    // This month
    @Query("SELECT SUM(count) FROM habit_logs WHERE habit_id = :habitId AND date >= :monthStart AND date < :monthEnd")
    Integer getThisMonthCount(int habitId, long monthStart, long monthEnd);

    // This year
    @Query("SELECT SUM(count) FROM habit_logs WHERE habit_id = :habitId AND date >= :yearStart AND date < :yearEnd")
    Integer getThisYearCount(int habitId, long yearStart, long yearEnd);

    // All logs for one habit (for detail screen list / edit/delete)
    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId ORDER BY date DESC")
    List<HabitLog> getLogsForHabit(int habitId);

    // Single log entry by id (for edit/delete)
    @Query("SELECT * FROM habit_logs WHERE id = :logId")
    HabitLog getLogById(long logId);

    // Count of distinct days a habit was done (useful later for streaks)
    @Query("SELECT COUNT(DISTINCT strftime('%Y-%m-%d', date / 1000, 'unixepoch')) " +
            "FROM habit_logs WHERE habit_id = :habitId")
    int getDistinctDaysDone(int habitId);
}
