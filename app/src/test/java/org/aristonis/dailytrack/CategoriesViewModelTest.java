package org.aristonis.dailytrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.util.Log;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.TaskScheduler;
import org.aristonis.dailytrack.app.database.DatabaseFacade;
import org.aristonis.dailytrack.app.database.common.OperationResult;
import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;
import org.aristonis.dailytrack.app.viewmodels.CategoriesViewModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.concurrent.ExecutorService;

/**
 * Unit tests for CategoriesViewModel to verify Task 2: Advanced Error Handling.
 */
public class CategoriesViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private CategoriesViewModel viewModel;
    private Application application;
    private AppManager appManager;
    private DatabaseFacade facade;
    private TaskScheduler taskScheduler;
    private AppTimeProvider timeProvider;
    private MockedStatic<AppManager> mockedAppManager;
    private MockedStatic<Log> mockedLog;

    private static final String ERR_DUPLICATE = "Duplicate Category Error";
    private static final String ERR_DATABASE = "Database Error";
    private static final String MSG_SUCCESS = "Category Created";

    @Before
    public void setUp() {
        application = mock(Application.class);
        appManager = mock(AppManager.class);
        facade = mock(DatabaseFacade.class);
        taskScheduler = mock(TaskScheduler.class);
        timeProvider = mock(AppTimeProvider.class);

        // Mock immediate execution for ExecutorService
        ExecutorService mockExecutor = mock(ExecutorService.class);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(mockExecutor).execute(any(Runnable.class));

        when(taskScheduler.getExecutor()).thenReturn(mockExecutor);
        when(appManager.getFacade()).thenReturn(facade);
        when(appManager.getTaskScheduler()).thenReturn(taskScheduler);
        when(appManager.getAppTimeProvider()).thenReturn(timeProvider);
        when(timeProvider.currentTimeMillis()).thenReturn(1000L);
        when(application.getApplicationContext()).thenReturn(application);

        // Mock resource strings
        when(application.getString(R.string.error_msg_category_name_taken)).thenReturn(ERR_DUPLICATE);
        when(application.getString(R.string.error_msg_database_general)).thenReturn(ERR_DATABASE);
        when(application.getString(R.string.msg_category_created)).thenReturn(MSG_SUCCESS);

        mockedAppManager = mockStatic(AppManager.class);
        mockedAppManager.when(() -> AppManager.getInstance(any())).thenReturn(appManager);

        // Mock Android Log to prevent RuntimeException in tests
        mockedLog = mockStatic(Log.class);
        mockedLog.when(() -> Log.e(anyString(), anyString(), any(Throwable.class))).thenReturn(0);

        viewModel = new CategoriesViewModel(application);
    }

    @After
    public void tearDown() {
        mockedAppManager.close();
        mockedLog.close();
    }

    @Test
    public void createCategory_duplicateName_setsNameError() {
        // Arrange
        String catName = "Work";
        String catColor = "#FF0000";
        Exception uniqueConstraintException = new Exception("UNIQUE constraint failed: habit_categories.name");
        
        doAnswer(invocation -> {
            ResultCallback<Integer> callback = invocation.getArgument(3);
            callback.onResult(new OperationResult<>(uniqueConstraintException));
            return null;
        }).when(facade).createCategory(eq(catName), eq(catColor), anyLong(), any());

        // Act
        viewModel.createCategory(catName, catColor);

        // Assert
        assertEquals(ERR_DUPLICATE, viewModel.getNameError().getValue());
    }

    @Test
    public void createCategory_success_refreshesAndDismisses() {
        // Arrange
        String catName = "Work";
        String catColor = "#FF0000";
        doAnswer(invocation -> {
            ResultCallback<Integer> callback = invocation.getArgument(3);
            callback.onResult(new OperationResult<>(1));
            return null;
        }).when(facade).createCategory(eq(catName), eq(catColor), anyLong(), any());

        // Act
        viewModel.createCategory(catName, catColor);

        // Assert
        assertTrue(viewModel.getShouldDismissDialog().getValue());
        assertEquals(MSG_SUCCESS, viewModel.getSnackbarMessage().getValue());
        assertNull(viewModel.getNameError().getValue());
    }
}
