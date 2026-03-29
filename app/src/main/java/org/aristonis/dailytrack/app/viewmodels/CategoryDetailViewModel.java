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

public class CategoryDetailViewModel extends AndroidViewModel {
    private final AppManager appManager;
    private final MutableLiveData<List<Habit>> habits = new MutableLiveData<>();
    private final MutableLiveData<String> snackBarMessage = new MutableLiveData<>();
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
            List<Habit> list = appManager.getFacade().getHabitsByCategory(categoryId);
            habits.postValue(list);
        });
    }

    public void updateCategory(int categoryId, String newName, String color) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            HabitCategory updatedCategory = new HabitCategory(newName, color, appManager.getAppTimeProvider().currentTimeMillis());
            updatedCategory.id = categoryId;
            appManager.getFacade().updateCategory(updatedCategory, unused -> {
                categoryName.postValue(newName);
                snackBarMessage.postValue(getApplication().getString(R.string.msg_category_updated));
                // Reload habits if necessary, though category change doesn't affect list membership
            });
        });
    }

    public LiveData<List<Habit>> getHabits() { return habits; }
    public LiveData<String> getSnackBarMessage() { return snackBarMessage; }
    public LiveData<String> getCategoryName() { return categoryName; }
    public void clearSnackBarMessage() { snackBarMessage.setValue(null); }
}
