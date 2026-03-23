package org.aristonis.dailytrack.backend.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import org.aristonis.dailytrack.backend.database.daos.HabitDao;
import org.aristonis.dailytrack.backend.database.daos.HabitLogDao;
import org.aristonis.dailytrack.backend.database.entities.Habit;
import org.aristonis.dailytrack.backend.database.entities.HabitLog;

@Database(
        entities = {Habit.class, HabitLog.class},
        version = 1,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract HabitDao habitDao();
    public abstract HabitLogDao habitLogDao();
}
