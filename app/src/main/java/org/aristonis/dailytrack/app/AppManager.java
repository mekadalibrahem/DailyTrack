package org.aristonis.dailytrack.app;

import android.content.Context;

import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.DatabaseFacade;
import org.aristonis.dailytrack.app.database.DatabaseProvider;
import org.aristonis.dailytrack.app.database.repositories.CategoryRepository;
import org.aristonis.dailytrack.app.database.repositories.HabitLogRepository;
import org.aristonis.dailytrack.app.database.repositories.HabitRepository;
import org.aristonis.dailytrack.app.database.services.CategoryService;
import org.aristonis.dailytrack.app.database.services.HabitService;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;

public class AppManager {
    private final Context appContext;
    private final AppDatabase database;
    private final TaskScheduler taskScheduler;
    private final AppTimeProvider appTimeProvider;
    private final DatabaseFacade facade;
    private static volatile AppManager instance;

    private AppManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.database = DatabaseProvider.getDatabase(appContext);
        this.taskScheduler = new TaskScheduler();
        this.appTimeProvider = new AppTimeProvider();

        HabitRepository habitRepository = new HabitRepository(database, taskScheduler);
        HabitLogRepository logRepository = new HabitLogRepository(database, taskScheduler);
        CategoryRepository categoryRepository = new CategoryRepository(database, taskScheduler);

        HabitService habitService = new HabitService(habitRepository, logRepository, this.appTimeProvider);
        CategoryService categoryService = new CategoryService(categoryRepository, this.appTimeProvider);

        this.facade = new DatabaseFacade(habitService, categoryService, this.appTimeProvider);
    }
    public static  AppManager getInstance(Context context){
        if(instance==null){
            instance = new AppManager(context);
        }
        return instance;
    }

    public Context getAppContext() {
        return appContext;
    }

    public TaskScheduler getTaskScheduler() {
        return taskScheduler;
    }

    public AppTimeProvider getAppTimeProvider() {
        return appTimeProvider;
    }

    public DatabaseFacade getFacade() {
        return facade;
    }

    public void shutdown() {
        database.close();
    }
}