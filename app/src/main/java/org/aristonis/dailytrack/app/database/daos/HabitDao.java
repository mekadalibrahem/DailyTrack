package org.aristonis.dailytrack.app.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;

import java.util.List;

@Dao
public interface HabitDao {
    @Insert
    long insert(Habit habit);

    @Update
    void update(Habit habit);

    @Delete
    void delete(Habit habit);

    @Query("SELECT * FROM habits ORDER BY created_at ASC")
    List<Habit> getAll();

    @Query("SELECT * FROM habits WHERE id = :id")
    Habit getById(int id);

    @Query("SELECT * FROM habits WHERE category_id = :categoryId ORDER BY created_at ASC")
    List<Habit> getByCategory(int categoryId);

    @Query("SELECT * FROM habits WHERE category_id IS NULL ORDER BY created_at ASC")
    List<Habit> getUncategorized();
    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId")
    List<HabitLog> getLogsForHabit(int habitId);
}