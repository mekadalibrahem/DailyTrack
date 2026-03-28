package org.aristonis.dailytrack.app.database.repositories;

import android.os.Handler;
import android.os.Looper;
import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.entities.Habit;
import java.util.List;

public class HabitRepository {
    private final HabitDao dao;
    private final TaskScheduler taskScheduler;
    private final Handler mainHandler;

    public HabitRepository(AppDatabase database, TaskScheduler taskScheduler) {
        this.dao = database.habitDao();
        this.taskScheduler = taskScheduler;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void create(String name, Integer categoryId, Callback<Integer> callback) {
        taskScheduler.getExecutor().execute(() -> {
            Habit habit = new Habit(name, categoryId);
            long id = dao.insert(habit);
            postResult(callback, (int) id);
        });
    }

    public void update(Habit habit, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            dao.update(habit);
            postResult(callback, null);
        });
    }

    public void delete(Habit habit, Callback<Void> callback) {
        taskScheduler.getExecutor().execute(() -> {
            dao.delete(habit);
            postResult(callback, null);
        });
    }

    public List<Habit> getAll() {
        return dao.getAll();
    }

    public Habit getById(int id) {
        return dao.getById(id);
    }

    public List<Habit> getByCategory(int categoryId) {
        return dao.getByCategory(categoryId);
    }

    public List<Habit> getUncategorized() {
        return dao.getUncategorized();
    }

    private <T> void postResult(Callback<T> callback, T result) {
        if (callback != null) mainHandler.post(() -> callback.onComplete(result));
    }

    public interface Callback<T> {
        void onComplete(T result);
    }
}