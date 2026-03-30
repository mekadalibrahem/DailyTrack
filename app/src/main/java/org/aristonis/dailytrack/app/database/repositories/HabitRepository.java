package org.aristonis.dailytrack.app.database.repositories;

import android.os.Handler;
import android.os.Looper;
import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.common.OperationResult;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import java.util.List;

/**
 * Repository for managing {@link Habit} entities.
 * Handles database operations on a background thread using a {@link TaskScheduler}.
 */
public class HabitRepository {
    private final HabitDao dao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;

    public HabitRepository(AppDatabase database, TaskScheduler taskScheduler) {
        this.dao = database.habitDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Creates a new habit asynchronously.
     * @param name Name of the habit.
     * @param categoryId ID of the associated category (can be null).
     * @param callback ResultCallback to receive the ID of the newly created habit.
     */
    public void create(String name, Integer categoryId, ResultCallback<Integer> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try {
                Habit habit = new Habit(name, categoryId);
                long id = dao.insert(habit);
                mainHandler.post(()->callback.onResult(new OperationResult<>((int)id)));
            }catch (Exception e){
                mainHandler.post(()->callback.onResult(new OperationResult<>(e)));
            }
        });
    }

    /**
     * Updates an existing habit asynchronously.
     * @param habit The habit to update.
     * @param callback ResultCallback to signal completion.
     */
    public void update(Habit habit, ResultCallback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try {
                dao.update(habit);
                mainHandler.post(()->callback.onResult(new OperationResult<>(null)));
            }catch (Exception e){
                mainHandler.post(()->callback.onResult(new OperationResult<>(e)));
            }
        });
    }

    /**
     * Deletes a habit asynchronously.
     * @param habit The habit to delete.
     * @param callback ResultCallback to signal completion.
     */
    public void delete(Habit habit, ResultCallback<Void> callback) {

        taskScheduler.getExecutor().execute(() -> {
            try{
                dao.delete(habit);
                mainHandler.post(()->callback.onResult(new OperationResult<>(null)));
            }catch (Exception e){
                mainHandler.post(()->callback.onResult(new OperationResult<>(e)));
            }
        });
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
