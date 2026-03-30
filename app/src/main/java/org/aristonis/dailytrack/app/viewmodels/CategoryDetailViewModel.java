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
 * ViewModel for Category Detail screen.
 * Manages habits within a category and category update validation.
 */
public class CategoryDetailViewModel extends AndroidViewModel {
    private static final String TAG = "CategoryDetailVM";
    private final AppManager appManager;
    private final MutableLiveData<List<Habit>> habits = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Long>> durations = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Integer>> counts = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();
    private final MutableLiveData<String> categoryName = new MutableLiveData<>();
    
    // Validation
    private final MutableLiveData<String> nameError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> editModeFinished = new MutableLiveData<>(false);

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

    /**
     * Updates category with validation.
     */
    public void updateCategory(int categoryId, String newName, String color) {
        String sanitizedName = Validator.sanitize(newName);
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

        appManager.getTaskScheduler().getExecutor().execute(() -> {
            HabitCategory updatedCategory = new HabitCategory(sanitizedName, color, appManager.getAppTimeProvider().currentTimeMillis());
            updatedCategory.id = categoryId;
            appManager.getFacade().updateCategory(updatedCategory, result -> {
                if(result.isSuccess()){
                    categoryName.postValue(sanitizedName);
                    snackbarMessage.postValue(getApplication().getString(R.string.msg_category_updated));
                    editModeFinished.postValue(true);
                }else{
                    Exception e = result.getError();
                    DailyLog.e(TAG, "Error updating category", e);
                    
                    String errorMsg = ErrorMapper.getMessage(getApplication(), e, 
                            R.string.error_msg_database_general, 
                            ErrorFactory.unique(R.string.error_msg_category_name_taken));

                    if (e.getMessage() != null && e.getMessage().toUpperCase().contains("UNIQUE")) {
                        nameError.postValue(errorMsg);
                    } else {
                        snackbarMessage.postValue(errorMsg);
                    }
                }
            });
        });
    }

    public void quickLogHabit(int habitId, int durationMinutes, int categoryId) {
        if (durationMinutes <= 0) {
            snackbarMessage.setValue(getApplication().getString(R.string.validate_msg_invalid_duration));
            return;
        }

        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long startTimestamp = appManager.getAppTimeProvider().currentTimeMillis();
            int durationSeconds = durationMinutes * 60;
            appManager.getFacade().createHabitLog(habitId, startTimestamp, durationSeconds, result -> {
                if(result.isSuccess()){
                    snackbarMessage.postValue(getApplication().getString(R.string.msg_log_created));
                    loadCategoryData(categoryId, categoryName.getValue());
                }else{
                    DailyLog.e(TAG, "Error quick logging habit in category", result.getError());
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

    public LiveData<List<Habit>> getHabits() { return habits; }
    public LiveData<Map<Integer, Long>> getDurations() { return durations; }
    public LiveData<Map<Integer, Integer>> getCounts() { return counts; }
    public LiveData<String> getSnackbarMessage() { return snackbarMessage; }
    public LiveData<String> getCategoryName() { return categoryName; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<Boolean> getEditModeFinished() { return editModeFinished; }
    
    public void clearSnackbarMessage() { snackbarMessage.setValue(null); }
    public void resetEditState() {
        nameError.setValue(null);
        editModeFinished.setValue(false);
    }
}
