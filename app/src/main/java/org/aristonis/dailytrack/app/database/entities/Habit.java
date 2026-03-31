package org.aristonis.dailytrack.app.database.entities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "habits",
        indices = {@Index(value = "name", unique = true),@Index(value = "category_id")},
        foreignKeys = @ForeignKey(
                entity = HabitCategory.class,
                parentColumns = "id",
                childColumns = "category_id",
                onDelete = ForeignKey.SET_NULL
        )
)
public class Habit {
    @PrimaryKey(autoGenerate = true)
    @NonNull
    public int id;

    @ColumnInfo(name = "name")
    @NonNull
    public String name;

    @ColumnInfo(name = "category_id")
    @Nullable
    public Integer category_id;

    @ColumnInfo(name = "created_at")
    public long created_at;

    public Habit(@NonNull String name, @Nullable Integer category_id, long created_at) {
        this.name = name;
        this.category_id = category_id;
        this.created_at = created_at;
    }
}