package org.aristonis.dailytrack.app.database;

import android.content.Context;

import org.aristonis.dailytrack.app.database.daos.HabitCategoryDao;
import org.aristonis.dailytrack.app.database.daos.HabitDao;
import org.aristonis.dailytrack.app.database.daos.HabitLogDao;

public class DatabaseService {
    private final AppDatabase database;
    private DatabaseService(Context context){
        this.database = DatabaseProvider.getDatabase(context);
    }
    public static DatabaseService create(Context context) {
        return new DatabaseService(context);
    }

    public HabitDao habitDao() {
        return database.habitDao();
    }

    public HabitCategoryDao habitCategoryDao() {
        return database.habitCategoryDao();
    }

    public HabitLogDao habitLogDao() {
        return database.habitLogDao();
    }

    public void executeTransaction(Runnable transaction) {
        database.runInTransaction(transaction);
    }

    public void close() {
        database.close();
    }
}
