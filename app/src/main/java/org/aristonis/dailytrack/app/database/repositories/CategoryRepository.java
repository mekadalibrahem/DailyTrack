package org.aristonis.dailytrack.app.database.repositories;

import android.os.Handler;
import android.os.Looper;
import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.common.OperationResult;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.daos.HabitCategoryDao;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import java.util.List;

/**
 * Repository for managing {@link HabitCategory} entities.
 * Operations are executed asynchronously via {@link TaskScheduler}.
 */
public class CategoryRepository {
    private final HabitCategoryDao dao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;

    public CategoryRepository(AppDatabase database, TaskScheduler taskScheduler) {
        this.dao = database.habitCategoryDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Adds a new category asynchronously.
     * @param name Name of the category.
     * @param color Hex color string.
     * @param timestamp Creation timestamp.
     * @param callback Completion callback.
     */
    public void addCategory(String name, String color, long timestamp, ResultCallback<Integer> callback) {
        taskScheduler.getExecutor().execute(() -> {
          try{
              HabitCategory category = new HabitCategory(name, color, timestamp);
              long id =dao.insert(category);
              mainHandler.post(()-> callback.onResult(new OperationResult<>((int) id)));
          } catch (Exception e) {
              mainHandler.post(()->callback.onResult(new OperationResult<>(e)));
          }
        });
    }

    /**
     * Deletes a category asynchronously.
     * @param category The category to delete.
     * @param callback Completion callback.
     */
    public void deleteCategory(HabitCategory category, ResultCallback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try{
                dao.delete(category);
                mainHandler.post(()->callback.onResult(new OperationResult<>(null)));
            } catch (Exception e) {
                mainHandler.post(()->callback.onResult(new OperationResult<>(e)));
            }
        });
    }

    /**
     * Updates an existing category asynchronously.
     * @param category The category to update.
     * @param callback Completion callback.
     */
    public void updateCategory(HabitCategory category, ResultCallback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            try{
                dao.update(category);
                mainHandler.post(()->callback.onResult(new OperationResult<>(null)));
            } catch (Exception e) {
                mainHandler.post(()->callback.onResult(new OperationResult<>(e)));
            }
        });
    }

    /**
     * Retrieves all categories synchronously.
     */
    public List<HabitCategory> getAllCategories() {
        return dao.getAllCategories();
    }

}
