package org.aristonis.dailytrack.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.utils.DailyLog;
import org.aristonis.dailytrack.app.utils.errors.ErrorFactory;
import org.aristonis.dailytrack.app.utils.errors.ErrorMapper;
import org.aristonis.dailytrack.app.utils.validations.Validator;

import java.util.List;

/**
 * ViewModel for CategoriesFragment.
 * Manages the state of the categories list and creation validation.
 */
public class CategoriesViewModel extends AndroidViewModel {
    private static final String TAG = "CategoriesViewModel";
    private final AppManager appManager;
    private final MutableLiveData<List<HabitCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();
    
    // Validation LiveData
    private final MutableLiveData<String> nameError = new MutableLiveData<>();
    private final MutableLiveData<String> colorError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> shouldDismissDialog = new MutableLiveData<>(false);

    public CategoriesViewModel(@NonNull Application application) {
        super(application);
        appManager = AppManager.getInstance(application.getApplicationContext());
    }

    public void refreshCategories() {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<HabitCategory> list = appManager.getFacade().getAllCategories();
            categories.postValue(list);
        });
    }

    /**
     * Creates a new category with validation.
     */
    public void createCategory(String name, String color) {
        String sanitizedName = Validator.sanitize(name);
        boolean hasError = false;

        // Name Validation
        if (!Validator.required(sanitizedName)) {
            nameError.setValue(getApplication().getString(R.string.validate_msg_field_required));
            hasError = true;
        } else if (!Validator.minLength(sanitizedName, 3)) {
            nameError.setValue(getApplication().getString(R.string.validate_msg_field_min, 3));
            hasError = true;
        } else if (!Validator.maxLength(sanitizedName, Validator.MAX_NAME_LENGTH)) {
            nameError.setValue(getApplication().getString(R.string.validate_msg_field_max, Validator.MAX_NAME_LENGTH));
            hasError = true;
        } else {
            nameError.setValue(null);
        }

        // Color Validation
        if (!Validator.isValidHexColor(color)) {
            colorError.setValue(getApplication().getString(R.string.validate_msg_invalid_color));
            hasError = true;
        } else {
            colorError.setValue(null);
        }

        if (hasError) return;

        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long timestamp = appManager.getAppTimeProvider().currentTimeMillis();
            appManager.getFacade().createCategory(sanitizedName, color, timestamp, result -> {
                if(result.isSuccess()){
                    snackbarMessage.postValue(getApplication().getString(R.string.msg_category_created));
                    shouldDismissDialog.postValue(true);
                    refreshCategories();
                }else{
                    Exception e = result.getError();
                    DailyLog.e(TAG, "Error creating category", e);
                    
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

    public void deleteCategory(HabitCategory category) {
        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().deleteCategory(category, result -> {
            if(result.isSuccess()){
                snackbarMessage.postValue(getApplication().getString(R.string.msg_category_deleted));
                refreshCategories();
            }else{
                DailyLog.e(TAG, "Error deleting category", result.getError());
                snackbarMessage.postValue(ErrorMapper.getMessage(getApplication(), result.getError(), R.string.error_msg_database_general));
            }
        }));
    }

    public LiveData<List<HabitCategory>> getCategories() { return categories; }
    public LiveData<String> getSnackbarMessage() { return snackbarMessage; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<String> getColorError() { return colorError; }
    public LiveData<Boolean> getShouldDismissDialog() { return shouldDismissDialog; }

    public void clearSnackbarMessage() {
        snackbarMessage.setValue(null);
    }

    public void resetDialogState() {
        shouldDismissDialog.setValue(false);
        nameError.setValue(null);
        colorError.setValue(null);
    }
}
