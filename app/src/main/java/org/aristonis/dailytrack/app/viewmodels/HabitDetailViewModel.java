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
import org.aristonis.dailytrack.app.utils.DailyLog;
import org.aristonis.dailytrack.app.utils.date.PeriodCalculator;
import org.aristonis.dailytrack.app.utils.date.PeriodType;
import org.aristonis.dailytrack.app.utils.date.TimeRange;
import org.aristonis.dailytrack.app.utils.errors.ErrorFactory;
import org.aristonis.dailytrack.app.utils.errors.ErrorMapper;
import org.aristonis.dailytrack.app.utils.validations.Validator;

import java.util.List;

/**
 * ViewModel for Habit Detail screen.
 * Handles single habit operations, statistics, and edit validation.
 */
public class HabitDetailViewModel extends AndroidViewModel {
    private static final String TAG = "HabitDetailViewModel";
    private final AppManager appManager;
    private final PeriodCalculator periodCalculator;

    private final MutableLiveData<Habit> habit = new MutableLiveData<>();
    private final MutableLiveData<List<HabitLog>> logs = new MutableLiveData<>();
    private final MutableLiveData<List<HabitCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<Long> periodDuration = new MutableLiveData<>();
    private final MutableLiveData<Integer> periodCount = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> navigateBack = new MutableLiveData<>(false);
    
    // Validation & State
    private final MutableLiveData<String> nameError = new MutableLiveData<>();
    private final MutableLiveData<String> hourError = new MutableLiveData<>();
    private final MutableLiveData<String> minuteError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> editModeFinished = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> logCreationFinished = new MutableLiveData<>(false);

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

    /**
     * Validates and adds a manual habit log.
     */
    public void validateAndAddLog(int habitId, String hStr, String mStr, PeriodType currentPeriod) {
        int hours = 0;
        int minutes = 0;
        boolean hasError = false;

        try {
            if (hStr != null && !hStr.trim().isEmpty()) hours = Integer.parseInt(hStr.trim());
            if (mStr != null && !mStr.trim().isEmpty()) minutes = Integer.parseInt(mStr.trim());
        } catch (NumberFormatException e) {
            hourError.setValue(getApplication().getString(R.string.invalid_number));
            return;
        }

        if (hours < 0 || hours > 23) {
            hourError.setValue(getApplication().getString(R.string.invalid_hours));
            hasError = true;
        } else {
            hourError.setValue(null);
        }

        if (minutes < 0 || minutes > 59) {
            minuteError.setValue(getApplication().getString(R.string.invalid_minutes));
            hasError = true;
        } else {
            minuteError.setValue(null);
        }

        if (hasError) return;

        int totalSeconds = (hours * 3600) + (minutes * 60);
        if (totalSeconds <= 0) {
            minuteError.setValue(getApplication().getString(R.string.duration_required));
            return;
        }

        addLog(habitId, totalSeconds, currentPeriod);
    }

    public void addLog(int habitId, int durationSeconds, PeriodType currentPeriod) {
        if (durationSeconds <= 0) {
            snackbarMessage.postValue(getApplication().getString(R.string.validate_msg_invalid_duration));
            return;
        }

        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long startTimestamp = appManager.getAppTimeProvider().currentTimeMillis();
            appManager.getFacade().createHabitLog(habitId, startTimestamp, durationSeconds, result -> {
                if(result.isSuccess()){
                    snackbarMessage.postValue(getApplication().getString(R.string.msg_log_created));
                    logCreationFinished.postValue(true);
                    loadHabitData(habitId, currentPeriod);
                }else{
                    DailyLog.e(TAG, "Error adding habit log", result.getError());
                    String errorMsg = ErrorMapper.getMessage(getApplication(), result.getError(), 
                            R.string.error_msg_database_general,
                            ErrorFactory.contains("FUTURE_TIMESTAMP", R.string.error_msg_invalid_timestamp),
                            ErrorFactory.contains("DURATION_TOO_LONG", R.string.error_msg_duration_too_long),
                            ErrorFactory.contains("INVALID_DURATION", R.string.validate_msg_invalid_duration));
                    
                    snackbarMessage.postValue(errorMsg);
                }
            });
        });
    }

    public void deleteLog(int habitId, HabitLog log, PeriodType currentPeriod) {
        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().deleteHabitLog(log, result -> {
            if(result.isSuccess()){
                snackbarMessage.postValue(getApplication().getString(R.string.log_deleted));
                loadHabitData(habitId, currentPeriod);
            }else{
                DailyLog.e(TAG, "Error deleting habit log", result.getError());
                snackbarMessage.postValue(ErrorMapper.getMessage(getApplication(), result.getError(), R.string.error_msg_database_general));
            }
        }));
    }

    /**
     * Updates habit with validation.
     */
    public void updateHabit(Habit habitToUpdate) {
        String sanitizedName = Validator.sanitize(habitToUpdate.name);
        boolean hasError = false;

        if (!Validator.required(sanitizedName)) {
            nameError.setValue(getApplication().getString(R.string.validate_msg_field_required));
            hasError = true;
        } else if (!Validator.minLength(sanitizedName, 3)) {
            nameError.setValue(getApplication().getString(R.string.validate_msg_field_min, 3));
            hasError = true;
        } else {
            nameError.setValue(null);
        }

        if (hasError) return;

        habitToUpdate.name = sanitizedName;
        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().updateHabit(habitToUpdate, result -> {
            if(result.isSuccess()){
                snackbarMessage.postValue(getApplication().getString(R.string.msg_habit_updated));
                habit.postValue(habitToUpdate);
                editModeFinished.postValue(true);
            }else{
                Exception e = result.getError();
                DailyLog.e(TAG, "Error updating habit", e);

                String errorMsg = ErrorMapper.getMessage(getApplication(), e, 
                        R.string.error_msg_database_general, 
                        ErrorFactory.unique(R.string.error_msg_habit_name_taken));

                if (e.getMessage() != null && e.getMessage().toUpperCase().contains("UNIQUE")) {
                    nameError.postValue(errorMsg);
                } else {
                    snackbarMessage.postValue(errorMsg);
                }
            }
        }));
    }

    public void deleteHabit(Habit habitToDelete) {
        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().deleteHabit(habitToDelete, result -> {
           if(result.isSuccess()){
               snackbarMessage.postValue(getApplication().getString(R.string.msg_habit_deleted));
               navigateBack.postValue(true);
           }else{
               DailyLog.e(TAG, "Error deleting habit", result.getError());
               snackbarMessage.postValue(ErrorMapper.getMessage(getApplication(), result.getError(), R.string.error_msg_database_general));
           }
        }));
    }

    public LiveData<Habit> getHabit() { return habit; }
    public LiveData<List<HabitLog>> getLogs() { return logs; }
    public LiveData<List<HabitCategory>> getCategories() { return categories; }
    public LiveData<Long> getPeriodDuration() { return periodDuration; }
    public LiveData<Integer> getPeriodCount() { return periodCount; }
    public LiveData<String> getSnackbarMessage() { return snackbarMessage; }
    public LiveData<Boolean> getNavigateBack() { return navigateBack; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<String> getHourError() { return hourError; }
    public LiveData<String> getMinuteError() { return minuteError; }
    public LiveData<Boolean> getEditModeFinished() { return editModeFinished; }
    public LiveData<Boolean> getLogCreationFinished() { return logCreationFinished; }
    
    public void clearSnackbarMessage() { snackbarMessage.setValue(null); }
    public void resetEditState() {
        nameError.setValue(null);
        editModeFinished.setValue(false);
    }
    public void resetLogState() {
        hourError.setValue(null);
        minuteError.setValue(null);
        logCreationFinished.setValue(false);
    }
}
