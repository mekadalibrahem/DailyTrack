package org.aristonis.dailytrack.app.database.entities;

import java.util.List;

public class HabitWithLogs {
    public final Habit habit;
    public final List<HabitLog> logs;

    public HabitWithLogs(Habit habit, List<HabitLog> logs) {
        this.habit = habit;
        this.logs = logs;
    }
}
