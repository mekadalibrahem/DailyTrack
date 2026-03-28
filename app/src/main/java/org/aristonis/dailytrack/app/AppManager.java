package org.aristonis.dailytrack.app;

import android.content.Context;

import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.DatabaseProvider;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;

public class AppManager {
    private final Context AppContext ;
    private TaskScheduler taskScheduler;
    private AppDatabase db;
    private final AppTimeProvider appTimeProvider;
    private static AppManager instance = null;
    private AppManager(Context context){

        this.AppContext = context;
        appTimeProvider = new AppTimeProvider();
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
        return AppContext;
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
}
