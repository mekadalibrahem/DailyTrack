package org.aristonis.dailytrack.app.database.repositories;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import java.util.List;

/**
 * Repository for managing {@link Habit} entities.
 * Handles database operations on a background thread using a {@link TaskScheduler}.
 */
public class HabitRepository extends BaseRepository {
    private final HabitDao dao;

    public HabitRepository(AppDatabase database, TaskScheduler taskScheduler) {
        super(taskScheduler);
        this.dao = database.habitDao();
    }

    /**
     * Creates a new habit asynchronously.
     * @param name Name of the habit.
     * @param categoryId ID of the associated category (can be null).
     * @param createdAt The timestamp when the habit was created.
     * @param callback ResultCallback to receive the ID of the newly created habit.
     */
    public void create(String name, Integer categoryId, long createdAt, ResultCallback<Integer> callback) {
        executeAsync(() -> {
            Habit habit = new Habit(name, categoryId, createdAt);
            return (int) dao.insert(habit);
        }, callback);
    }

    /**
     * Updates an existing habit asynchronously.
     * @param habit The habit to update.
     * @param callback ResultCallback to signal completion.
     */
    public void update(Habit habit, ResultCallback<Void> callback) {
        executeAsyncVoid(() -> dao.update(habit), callback);
    }

    /**
     * Deletes a habit asynchronously.
     * @param habit The habit to delete.
     * @param callback ResultCallback to signal completion.
     */
    public void delete(Habit habit, ResultCallback<Void> callback) {
        executeAsyncVoid(() -> dao.delete(habit), callback);
    }

    /**
     * Retrieves all habits.
     */
    public List<Habit> getAll() {
        return dao.getAll();
    }

    /**
     * Retrieves a habit by its ID.
     */
    public Habit getById(int id) {
        return dao.getById(id);
    }

    /**
     * Retrieves habits belonging to a specific category.
     */
    public List<Habit> getByCategory(int categoryId) {
        return dao.getByCategory(categoryId);
    }

    /**
     * Retrieves habits not assigned to any category.
     */
    public List<Habit> getUncategorized() {
        return dao.getUncategorized();
    }
}