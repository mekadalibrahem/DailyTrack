package org.aristonis.dailytrack.app.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;

@Database(
        entities = {Habit.class, HabitLog.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract HabitDao habitDao();
    public abstract HabitLogDao habitLogDao();
}
