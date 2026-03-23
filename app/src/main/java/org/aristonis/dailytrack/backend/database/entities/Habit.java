package org.aristonis.dailytrack.backend.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import org.jetbrains.annotations.NotNull;

@Entity(tableName = "habits",indices = {@Index(value="name", unique=true)})
public class Habit {
    @PrimaryKey(autoGenerate=true)
    public int id;
    @ColumnInfo(name="name")
    @NotNull
    public String name;
    public long createdAt = System.currentTimeMillis();

}
