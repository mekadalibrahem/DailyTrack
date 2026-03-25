package org.aristonis.dailytrack.app.repositories;

import android.os.Handler;
import android.os.Looper;

import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.daos.HabitCategoryDao;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryRepository {private final HabitCategoryDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public CategoryRepository(AppDatabase database) {
        this.dao = database.habitCategoryDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void addCategory(String name, String color, long timestamp, Callback callback) {
        executor.execute(() -> {
            HabitCategory category = new HabitCategory(name, color, timestamp);
            dao.insert(category);
            if (callback != null) {
                mainHandler.post(callback::onComplete);
            }
        });
    }

    public void deleteCategory(HabitCategory category, Callback callback) {
        executor.execute(() -> {
            dao.delete(category);
            if (callback != null) {
                mainHandler.post(callback::onComplete);
            }
        });
    }
    public void updateCategory(HabitCategory category, Callback callback) {
        executor.execute(() -> {
            dao.update(category);
            if (callback != null) {
                mainHandler.post(callback::onComplete);
            }
        });
    }
    public List<HabitCategory> getAllCategories() {
        return dao.getAllCategories();
    }

    public interface Callback {
        void onComplete();
    }
}
