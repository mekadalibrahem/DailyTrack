package org.aristonis.dailytrack.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;

import java.util.List;

public class CategoriesViewModel extends AndroidViewModel {
    private final AppManager appManager;
    private final MutableLiveData<List<HabitCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<String> snackbarMessage = new MutableLiveData<>();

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

    public void createCategory(String name, String color) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            long timestamp = appManager.getAppTimeProvider().currentTimeMillis();
            appManager.getFacade().createCategory(name, color, timestamp, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.msg_category_created));
                refreshCategories();
            });
        });
    }

    public void deleteCategory(HabitCategory category) {
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            appManager.getFacade().deleteCategory(category, unused -> {
                snackbarMessage.postValue(getApplication().getString(R.string.msg_category_deleted));
                refreshCategories();
            });
        });
    }

    public LiveData<List<HabitCategory>> getCategories() {
        return categories;
    }

    public LiveData<String> getSnackbarMessage() {
        return snackbarMessage;
    }

    public void clearSnackbarMessage() {
        snackbarMessage.setValue(null);
    }
}
