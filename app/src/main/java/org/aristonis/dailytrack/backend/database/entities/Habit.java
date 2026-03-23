package org.aristonis.dailytrack.backend.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "habits",indices = {@Index(value="name", unique=true)})
public class Habit {
    @PrimaryKey(autoGenerate=true)
    public int id;
    @ColumnInfo(name="name")
    public String name;
    public long createdAt = System.currentTimeMillis();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
