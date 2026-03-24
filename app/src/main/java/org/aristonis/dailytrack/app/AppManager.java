package org.aristonis.dailytrack.app;

import android.content.Context;

import org.aristonis.dailytrack.backend.database.AppDatabase;
import org.aristonis.dailytrack.backend.database.DatabaseProvider;

public class AppManager {
    private Context AppContext ;
    private AppDatabase db;
    public  AppManager(Context context){
        this.AppContext = context;
    }
    public void initApp(){
        if(getAppContext() == null){
            throw new NullPointerException("context can't be null");
        }
        db = DatabaseProvider.getDatabase(getAppContext());
    }
    //setter and getter
    public Context getAppContext() {
        return AppContext;
    }

    public void setAppContext(Context appContext) {
        AppContext = appContext;
    }

    public AppDatabase getDb() {
        return db;
    }
    public static AppDatabase getDB(Context context){
        return  DatabaseProvider.getDatabase(context);
    }
}
