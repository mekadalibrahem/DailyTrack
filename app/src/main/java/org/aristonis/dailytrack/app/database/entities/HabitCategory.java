package org.aristonis.dailytrack.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "HabitCategory")
public class HabitCategory {
    @PrimaryKey(autoGenerate = true)
    @NonNull
    public int id;

    @NonNull
    public String name;

    public String color; // Hex code

    public long created_at; // Unix timestamp

    public HabitCategory(@NonNull String name, String color, long created_at) {
        this.name = name;
        this.color = color;
        this.created_at = created_at;
    }
}
