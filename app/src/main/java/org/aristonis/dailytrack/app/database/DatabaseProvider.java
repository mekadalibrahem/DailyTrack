package org.aristonis.dailytrack.app.database;

import androidx.room.Room;
import android.content.Context;

/**
 * Singleton provider for the AppDatabase instance.
 * Ensures that only one instance of the database is created and used across the application.
 */
public class DatabaseProvider {
    private static volatile AppDatabase INSTANCE;

    /**
     * Retrieves the singleton instance of AppDatabase.
     * @param context The application context.
     * @return The AppDatabase instance.
     */
    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseProvider.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "habits.db"
                            )
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
