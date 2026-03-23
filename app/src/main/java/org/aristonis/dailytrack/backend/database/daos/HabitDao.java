package org.aristonis.dailytrack.backend.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import org.aristonis.dailytrack.backend.database.entities.Habit;

import java.util.List;

@Dao
public interface HabitDao {
    @Insert
    long insertHabit(Habit habit);

    @Update
    void updateHabit(Habit habit);

    @Delete
    void deleteHabit(Habit habit);

    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    List<Habit> getAllHabits();

    @Query("SELECT * FROM habits WHERE id = :habitId")
    Habit getHabitById(int habitId);

    @Query("SELECT COUNT(*) FROM habits")
    int getHabitCount();

}
