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
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.utils.date.PeriodCalculator;
import org.aristonis.dailytrack.app.utils.date.PeriodType;
import org.aristonis.dailytrack.app.utils.date.TimeRange;

import java.util.List;

public class HabitDetailViewModel extends AndroidViewModel {
    private final AppManager appManager;
    private final PeriodCalculator periodCalculator;

    private final MutableLiveData<Habit> habit = new MutableLiveData<>();
    private final MutableLiveData<List<HabitLog>> logs = new MutableLiveData<>();
    private final MutableLiveData<List<HabitCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<Long> periodDuration = new MutableLiveData<>();
    private final MutableLiveData<Integer> periodCount = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> navigateBack = new MutableLiveData<>(false);

    public HabitDetailViewModel(@NonNull Application application) {
        super(application);
        appManager = AppManager.getInstance(application.getApplicationContext());
        periodCalculator = new PeriodCalculator(appManager.getAppTimeProvider());
    }

    public void loadHabitData(int habitId, PeriodType periodType) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            Habit h = appManager.getFacade().getHabitById(habitId);
            List<HabitLog> l = appManager.getFacade().getLogsForHabit(habitId);
            List<HabitCategory> c = appManager.getFacade().getAllCategories();
            
            habit.postValue(h);
            logs.postValue(l);
            categories.postValue(c);
            
            refreshStats(habitId, periodType);
        });
    }

    public void refreshStats(int habitId, PeriodType periodType) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            TimeRange range = periodCalculator.calculateRange(periodType);
            long duration = appManager.getFacade().getDurationForPeriod(habitId, range.getStartMillis(), range.getEndMillis());
            int count = appManager.getFacade().getCountForHabitByPeriod(habitId, range.getStartMillis(), range.getEndMillis());
            
            periodDuration.postValue(duration);
            periodCount.postValue(count);
        });
    }

    public void addLog(int habitId, int durationSeconds, PeriodType currentPeriod) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long startTimestamp = appManager.getAppTimeProvider().currentTimeMillis();
            appManager.getFacade().createHabitLog(habitId, startTimestamp, durationSeconds, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.msg_log_created));
                loadHabitData(habitId, currentPeriod);
            });
        });
    }

    public void deleteLog(int habitId, HabitLog log, PeriodType currentPeriod) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            appManager.getFacade().deleteHabitLog(log, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.log_deleted));
                loadHabitData(habitId, currentPeriod);
            });
        });
    }

    public void updateHabit(Habit habitToUpdate) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            appManager.getFacade().updateHabit(habitToUpdate, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.msg_habit_updated));
                habit.postValue(habitToUpdate);
            });
        });
    }

    public void deleteHabit(Habit habitToDelete) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            appManager.getFacade().deleteHabit(habitToDelete, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.msg_habit_deleted));
                navigateBack.postValue(true);
            });
        });
    }

    public LiveData<Habit> getHabit() { return habit; }
    public LiveData<List<HabitLog>> getLogs() { return logs; }
    public LiveData<List<HabitCategory>> getCategories() { return categories; }
    public LiveData<Long> getPeriodDuration() { return periodDuration; }
    public LiveData<Integer> getPeriodCount() { return periodCount; }
    public LiveData<String> getSnackbarMessage() { return snackbarMessage; }
    public LiveData<Boolean> getNavigateBack() { return navigateBack; }
    
    public void clearSnackbarMessage() { snackbarMessage.setValue(null); }
}
