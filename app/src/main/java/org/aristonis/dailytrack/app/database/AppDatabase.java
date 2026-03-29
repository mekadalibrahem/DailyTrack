package org.aristonis.dailytrack.app.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import org.aristonis.dailytrack.app.database.daos.HabitCategoryDao;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.entities.HabitLog;


/**
 * The Room database for the application.
 * Defines the tables (entities) and provides access to the DAOs.
 */
@Database(entities = {HabitCategory.class, Habit.class, HabitLog.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    /**
     * @return The Data Access Object for Habit Categories.
     */
    public abstract HabitCategoryDao habitCategoryDao();

    /**
     * @return The Data Access Object for Habits.
     */
    public abstract HabitDao habitDao();

    /**
     * @return The Data Access Object for Habit Logs.
     */
    public abstract HabitLogDao habitLogDao();
}
