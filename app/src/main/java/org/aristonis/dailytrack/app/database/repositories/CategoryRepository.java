package org.aristonis.dailytrack.app.database.repositories;

import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.daos.HabitCategoryDao;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import java.util.List;

/**
 * Repository for managing {@link HabitCategory} entities.
 * Inherits thread management and error handling from {@link BaseRepository}.
 */
public class CategoryRepository extends BaseRepository {
    private final HabitCategoryDao dao;

    public CategoryRepository(AppDatabase database, TaskScheduler taskScheduler) {
        super(taskScheduler);
        this.dao = database.habitCategoryDao();
    }

    /**
     * Adds a new category asynchronously.
     * @param name Name of the category.
     * @param color Hex color string.
     * @param timestamp Creation timestamp.
     * @param callback Completion callback.
     */
    public void addCategory(String name, String color, long timestamp, ResultCallback<Integer> callback) {
        executeAsync(() -> {
            HabitCategory category = new HabitCategory(name, color, timestamp);
            return (int) dao.insert(category);
        }, callback);
    }

    /**
     * Deletes a category asynchronously.
     * @param category The category to delete.
     * @param callback Completion callback.
     */
    public void deleteCategory(HabitCategory category, ResultCallback<Void> callback) {
        executeAsyncVoid(() -> dao.delete(category), callback);
    }

    /**
     * Updates an existing category asynchronously.
     * @param category The category to update.
     * @param callback Completion callback.
     */
    public void updateCategory(HabitCategory category, ResultCallback<Void> callback) {
        executeAsyncVoid(() -> dao.update(category), callback);
    }

    /**
     * Retrieves all categories synchronously.
     */
    public List<HabitCategory> getAllCategories() {
        return dao.getAllCategories();
    }

}
