package org.aristonis.dailytrack.app.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import org.aristonis.dailytrack.app.database.entities.HabitCategory;

import java.util.List;

@Dao
public interface HabitCategoryDao {
    @Insert
    void insert(HabitCategory category);

    @Delete
    void delete(HabitCategory category);
    @Update
    void update(HabitCategory category);
    @Query("SELECT * FROM HabitCategory ORDER BY created_at DESC")
    List<HabitCategory> getAllCategories();

    @Query("SELECT * FROM HabitCategory WHERE id = :id")
    HabitCategory getCategoryById(int id);
}
