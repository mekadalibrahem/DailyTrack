package org.aristonis.dailytrack.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "habit_logs",
        indices = {@Index(value = {"habit_id", "start_timestamp"})},
        foreignKeys = @ForeignKey(
                entity = Habit.class,
                parentColumns = "id",
                childColumns = "habit_id",
                onDelete = ForeignKey.CASCADE
        )
)
public class HabitLog {
    @PrimaryKey(autoGenerate = true)
    @NonNull
    public long id;

    @ColumnInfo(name = "habit_id")
    @NonNull
    public int habit_id;

    @ColumnInfo(name = "start_timestamp")
    @NonNull
    public long start_timestamp;

    @ColumnInfo(name = "duration_seconds")
    @NonNull
    public int duration_seconds;

    public HabitLog(int habit_id, long start_timestamp, int duration_seconds) {
        this.habit_id = habit_id;
        this.start_timestamp = start_timestamp;
        this.duration_seconds = duration_seconds;
    }
}