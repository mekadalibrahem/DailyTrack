package org.aristonis.dailytrack.backend.database;
import androidx.room.Room;
import android.content.Context;
public class DatabaseProvider {
    private static volatile AppDatabase INSTANCE;
    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseProvider.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "habits.db"
                            )
                            // .addMigrations(Migrations.MIGRATION_1_2)           // add here (chain more later)
                             .fallbackToDestructiveMigration()               // only for dev; never production
                             .allowMainThreadQueries()                       // avoid in prod
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
