package org.aristonis.dailytrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
import org.aristonis.dailytrack.app.viewmodels.HabitsViewModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.concurrent.ExecutorService;

/**
 * Unit tests for HabitsViewModel to verify Task 2: Advanced Error Handling.
 */
public class HabitsViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private HabitsViewModel viewModel;
    private Application application;
    private AppManager appManager;
    private DatabaseFacade facade;
    private TaskScheduler taskScheduler;
    private MockedStatic<AppManager> mockedAppManager;
    private MockedStatic<Log> mockedLog;

    private static final String ERR_DUPLICATE = "Duplicate Name Error";
    private static final String ERR_DATABASE = "Database Error";
    private static final String MSG_SUCCESS = "Habit Created";

    @Before
    public void setUp() {
        application = mock(Application.class);
        appManager = mock(AppManager.class);
        facade = mock(DatabaseFacade.class);
        taskScheduler = mock(TaskScheduler.class);

        // Mock immediate execution for ExecutorService to avoid ClassCastException
        ExecutorService mockExecutor = mock(ExecutorService.class);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(mockExecutor).execute(any(Runnable.class));

        when(taskScheduler.getExecutor()).thenReturn(mockExecutor);

        when(appManager.getFacade()).thenReturn(facade);
        when(appManager.getTaskScheduler()).thenReturn(taskScheduler);
        when(application.getApplicationContext()).thenReturn(application);

        // Mock resource strings
        when(application.getString(R.string.error_msg_habit_name_taken)).thenReturn(ERR_DUPLICATE);
        when(application.getString(R.string.error_msg_database_general)).thenReturn(ERR_DATABASE);
        when(application.getString(R.string.msg_habit_created)).thenReturn(MSG_SUCCESS);

        mockedAppManager = mockStatic(AppManager.class);
        mockedAppManager.when(() -> AppManager.getInstance(any())).thenReturn(appManager);
        
        // Mock Android Log to prevent RuntimeException in tests
        mockedLog = mockStatic(Log.class);
        mockedLog.when(() -> Log.e(anyString(), anyString(), any(Throwable.class))).thenReturn(0);

        viewModel = new HabitsViewModel(application);
    }

    @After
    public void tearDown() {
        mockedAppManager.close();
        mockedLog.close();
    }

    @Test
    public void createHabit_success_refreshesAndDismisses() {
        // Arrange
        String habitName = "Exercise";
        doAnswer(invocation -> {
            ResultCallback<Integer> callback = invocation.getArgument(2);
            callback.onResult(new OperationResult<>(1));
            return null;
        }).when(facade).createHabit(eq(habitName), any(), any());

        // Act
        viewModel.createHabit(habitName, null);

        // Assert
        assertTrue(viewModel.getShouldDismissDialog().getValue());
        assertEquals(MSG_SUCCESS, viewModel.getSnackbarMessage().getValue());
        assertNull(viewModel.getNameError().getValue());
    }

    @Test
    public void createHabit_duplicateName_setsNameError() {
        // Arrange
        String habitName = "Exercise";
        Exception uniqueConstraintException = new Exception("UNIQUE constraint failed: habits.name");
        
        doAnswer(invocation -> {
            ResultCallback<Integer> callback = invocation.getArgument(2);
            callback.onResult(new OperationResult<>(uniqueConstraintException));
            return null;
        }).when(facade).createHabit(eq(habitName), any(), any());

        // Act
        viewModel.createHabit(habitName, null);

        // Assert
        assertEquals(ERR_DUPLICATE, viewModel.getNameError().getValue());
    }

    @Test
    public void createHabit_generalError_setsSnackbar() {
        // Arrange
        String habitName = "Exercise";
        Exception genericException = new Exception("Disk Full");
        
        doAnswer(invocation -> {
            ResultCallback<Integer> callback = invocation.getArgument(2);
            callback.onResult(new OperationResult<>(genericException));
            return null;
        }).when(facade).createHabit(eq(habitName), any(), any());

        // Act
        viewModel.createHabit(habitName, null);

        // Assert
        assertEquals(ERR_DATABASE, viewModel.getSnackbarMessage().getValue());
    }
}
