package org.aristonis.dailytrack.app;

import android.content.Context;

import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.DatabaseProvider;
import org.aristonis.dailytrack.app.database.repositories.CategoryRepository;
import org.aristonis.dailytrack.app.database.repositories.HabitRepository;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;

public class AppManager {
    private final Context appContext ;
    private TaskScheduler taskScheduler;
    private AppDatabase db;
    private final AppTimeProvider appTimeProvider;
    private final HabitRepository habitRepository;
    private final CategoryRepository categoryRepository;
    private static AppManager instance = null;
    private AppManager(Context context){
        this.appContext = context.getApplicationContext();
        this.db = DatabaseProvider.getDatabase(context);
        this.taskScheduler = new TaskScheduler();
        this.appTimeProvider = new AppTimeProvider();

        this.habitRepository = new HabitRepository(db, taskScheduler);
        this.categoryRepository = new CategoryRepository(db, taskScheduler);
    }
    public static  AppManager getInstance(Context context){
        if(instance==null){
            instance = new AppManager(context);
        }
        return instance;
    }
    public void initApp(){
        if(getAppContext() == null){
            throw new NullPointerException("context can't be null");
        }
        db = DatabaseProvider.getDatabase(getAppContext());
        taskScheduler = new TaskScheduler();
    }
    //setter and getter
    public Context getAppContext() {
        return appContext;
    }

    public AppDatabase getDb() {
        return db;
    }

    public TaskScheduler getTaskScheduler() {
        return taskScheduler;
    }

    public AppTimeProvider getAppTimeProvider() {
        return appTimeProvider;
    }
    public HabitRepository getHabitRepository() {
        return habitRepository;
    }

    public CategoryRepository getCategoryRepository() {
        return categoryRepository;
    }
}
