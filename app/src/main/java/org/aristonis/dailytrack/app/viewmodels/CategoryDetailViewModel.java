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

public class CategoryDetailViewModel extends AndroidViewModel {
    private final AppManager appManager;
    private final MutableLiveData<List<Habit>> habits = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Long>> durations = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Integer>> counts = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();
    private final MutableLiveData<String> categoryName = new MutableLiveData<>();

    public CategoryDetailViewModel(@NonNull Application application) {
        super(application);
        appManager = AppManager.getInstance(application.getApplicationContext());
    }

    public void loadCategoryData(int categoryId, String initialName) {
        if (categoryName.getValue() == null) {
            categoryName.setValue(initialName);
        }
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<Habit> habitList = appManager.getFacade().getHabitsByCategory(categoryId);
            Map<Integer, Long> durationsMap = appManager.getFacade().getTodayDurationForHabits(habitList);
            Map<Integer, Integer> countsMap = appManager.getFacade().getTodayCountForHabits(habitList);
            
            habits.postValue(habitList);
            durations.postValue(durationsMap);
            counts.postValue(countsMap);
        });
    }

    public void updateCategory(int categoryId, String newName, String color) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            HabitCategory updatedCategory = new HabitCategory(newName, color, appManager.getAppTimeProvider().currentTimeMillis());
            updatedCategory.id = categoryId;
            appManager.getFacade().updateCategory(updatedCategory, unused -> {
                categoryName.postValue(newName);
                snackbarMessage.postValue(getApplication().getString(R.string.msg_category_updated));
            });
        });
    }

    public void quickLogHabit(int habitId, int durationMinutes, int categoryId) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long startTimestamp = appManager.getAppTimeProvider().currentTimeMillis();
            int durationSeconds = durationMinutes * 60;
            appManager.getFacade().createHabitLog(habitId, startTimestamp, durationSeconds, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.msg_log_created));
                loadCategoryData(categoryId, categoryName.getValue());
            });
        });
    }

    public LiveData<List<Habit>> getHabits() { return habits; }
    public LiveData<Map<Integer, Long>> getDurations() { return durations; }
    public LiveData<Map<Integer, Integer>> getCounts() { return counts; }
    public LiveData<String> getSnackbarMessage() { return snackbarMessage; }
    public LiveData<String> getCategoryName() { return categoryName; }
    
    public void clearSnackbarMessage() { snackbarMessage.setValue(null); }
}
