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
import org.aristonis.dailytrack.app.utils.DailyLog;
import org.aristonis.dailytrack.app.utils.errors.ErrorFactory;
import org.aristonis.dailytrack.app.utils.errors.ErrorMapper;
import org.aristonis.dailytrack.app.utils.validations.Validator;

import java.util.List;
import java.util.Map;

/**
 * ViewModel for HabitsFragment.
 * Manages the state of the habits list, today's stats, and category filtering data.
 */
public class HabitsViewModel extends AndroidViewModel {
    private static final String TAG = "HabitsViewModel";
    private final AppManager appManager;

    private final MutableLiveData<List<Habit>> habits = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Long>> durations = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Integer>> counts = new MutableLiveData<>();
    private final MutableLiveData<List<HabitCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();
    private final MutableLiveData<String> nameError = new MutableLiveData<>();
    MutableLiveData<Boolean> shouldDismissDialog = new MutableLiveData<>(false);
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
        boolean hasError = false;
        String sanitizedName = Validator.sanitize(name);
        if(!Validator.required(sanitizedName)){
            nameError.postValue(getApplication().getString(R.string.validate_msg_field_required));
            hasError = true;
        }
        if(!Validator.minLength(sanitizedName, 4) && !hasError){
            nameError.postValue(getApplication().getString(R.string.validate_msg_field_min, 4));
            hasError = true;
        }
        if(hasError) {
            shouldDismissDialog.postValue(false);
        }else{
            nameError.postValue(null);
            appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().createHabit(name, categoryId, result -> {
               if(result.isSuccess()){
                   snackbarMessage.postValue(getApplication().getString(R.string.msg_habit_created));
                   shouldDismissDialog.postValue(true);
                   refreshHabits();
               }else{
                   Exception e = result.getError();
                   DailyLog.e(TAG, "Error creating habit", e);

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

    }

    /**
     * Logs progress for a habit (Quick Log feature).
     */
    public void quickLogHabit(int habitId, int durationMinutes) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long startTimestamp = appManager.getAppTimeProvider().currentTimeMillis();
            int durationSeconds = durationMinutes * 60;
            appManager.getFacade().createHabitLog(habitId, startTimestamp, durationSeconds, result -> {
                if(result.isSuccess()){
                    snackbarMessage.postValue(getApplication().getString(R.string.msg_log_created));
                    shouldDismissDialog.postValue(true);
                    refreshHabits();
                }else{
                    DailyLog.e(TAG, "Error quick logging habit", result.getError());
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

    // Getters for LiveData
    public LiveData<List<Habit>> getHabits() { return habits; }
    public LiveData<Map<Integer, Long>> getDurations() { return durations; }
    public LiveData<Map<Integer, Integer>> getCounts() { return counts; }
    public LiveData<List<HabitCategory>> getCategories() { return categories; }
    public LiveData<String> getSnackbarMessage() { return snackbarMessage; }
    public MutableLiveData<String> getNameError() {return nameError;}
    public MutableLiveData<Boolean> getShouldDismissDialog() {return shouldDismissDialog;}

    /**
     * Clears the snackbar message after it has been shown.
     */
    public void clearSnackbarMessage() {
        snackbarMessage.setValue(null);
    }
    public void resetDialogState(){
        shouldDismissDialog.setValue(false);
    }
}
