package org.aristonis.dailytrack.backend.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "habit_logs",
        foreignKeys = @ForeignKey(
                entity = Habit.class,
                parentColumns = "id",
                childColumns = "habit_id",
                onDelete = ForeignKey.CASCADE))
public class HabitLog {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "habit_id", index = true)
    public int habitId;

    @ColumnInfo(name = "count")
    public int count = 1;

    @ColumnInfo(name = "date")
    @NonNull
    public long date;
}
