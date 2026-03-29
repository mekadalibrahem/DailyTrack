package org.aristonis.dailytrack.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;

import java.util.List;
import java.util.Map;

/**
 * ViewModel for HabitsFragment.
 * Manages the state of the habits list, today's stats, and category filtering data.
 */
public class HabitsViewModel extends AndroidViewModel {
    private final AppManager appManager;

    private final MutableLiveData<List<Habit>> habits = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Long>> durations = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Integer>> counts = new MutableLiveData<>();
    private final MutableLiveData<List<HabitCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<String> snackBarMessage = new MutableLiveData<>();

    public HabitsViewModel(@NonNull Application application) {
        super(application);
        appManager = AppManager.getInstance(application.getApplicationContext());
    }

    /**
     * Refreshes all data required for the Habits screen from the database.
     */
    public void refreshHabits() {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<Habit> habitsList = appManager.getFacade().getAllHabits();
            Map<Integer, Long> durationsMap = appManager.getFacade().getTodayDurationForHabits(habitsList);
            Map<Integer, Integer> countsMap = appManager.getFacade().getTodayCountForHabits(habitsList);
            List<HabitCategory> categoriesList = appManager.getFacade().getAllCategories();

            habits.postValue(habitsList);
            durations.postValue(durationsMap);
            counts.postValue(countsMap);
            categories.postValue(categoriesList);
        });
    }

    /**
     * Creates a new habit and refreshes the list upon completion.
     * @param name Name of the habit.
     * @param categoryId ID of the category, or null.
     */
    public void createHabit(String name, Integer categoryId) {
        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().createHabit(name, categoryId, unused -> {
            snackBarMessage.postValue(getApplication().getString(R.string.msg_habit_created));
            refreshHabits();
        }));
    }

    // Getters for LiveData
    public LiveData<List<Habit>> getHabits() { return habits; }
    public LiveData<Map<Integer, Long>> getDurations() { return durations; }
    public LiveData<Map<Integer, Integer>> getCounts() { return counts; }
    public LiveData<List<HabitCategory>> getCategories() { return categories; }
    public LiveData<String> getSnackBarMessage() { return snackBarMessage; }

    /**
     * Clears the snackBar message after it has been shown.
     */
    public void clearSnackBarMessage() {
        snackBarMessage.setValue(null);
    }
}
