package org.aristonis.dailytrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.aristonis.dailytrack.app.database.common.ResultCallback;
import org.aristonis.dailytrack.app.database.repositories.HabitLogRepository;
import org.aristonis.dailytrack.app.database.repositories.HabitRepository;
import org.aristonis.dailytrack.app.database.services.HabitService;
import org.aristonis.dailytrack.app.utils.date.AppTimeProvider;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

/**
 * Unit tests for HabitService to verify Task 3: Data Integrity & Business Logic.
 */
public class HabitServiceTest {

    private HabitService habitService;
    private HabitRepository habitRepository;
    private HabitLogRepository logRepository;
    private AppTimeProvider timeProvider;

    @Before
    public void setUp() {
        habitRepository = mock(HabitRepository.class);
        logRepository = mock(HabitLogRepository.class);
        timeProvider = mock(AppTimeProvider.class);
        habitService = new HabitService(habitRepository, logRepository, timeProvider);
    }

    @Test
    public void createLog_futureTimestamp_returnsError() {
        // Arrange
        long now = 1000000L;
        long future = now + 5000L;
        when(timeProvider.currentTimeMillis()).thenReturn(now);
        ResultCallback<Void> callback = mock(ResultCallback.class);

        // Act
        habitService.createLog(1, future, 60, callback);

        // Assert
        ArgumentCaptor<org.aristonis.dailytrack.app.database.common.OperationResult> captor = 
                ArgumentCaptor.forClass(org.aristonis.dailytrack.app.database.common.OperationResult.class);
        verify(callback).onResult(captor.capture());
        assertFalse(captor.getValue().isSuccess());
        assertEquals("FUTURE_TIMESTAMP", captor.getValue().getError().getMessage());
        verify(logRepository, never()).create(anyInt(), anyLong(), anyInt(), any());
    }

    @Test
    public void createLog_invalidDuration_returnsError() {
        // Arrange
        long now = 1000000L;
        when(timeProvider.currentTimeMillis()).thenReturn(now);
        ResultCallback<Void> callback = mock(ResultCallback.class);

        // Act
        habitService.createLog(1, now, 0, callback);

        // Assert
        ArgumentCaptor<org.aristonis.dailytrack.app.database.common.OperationResult> captor = 
                ArgumentCaptor.forClass(org.aristonis.dailytrack.app.database.common.OperationResult.class);
        verify(callback).onResult(captor.capture());
        assertFalse(captor.getValue().isSuccess());
        assertEquals("INVALID_DURATION", captor.getValue().getError().getMessage());
    }

    @Test
    public void createLog_durationTooLong_returnsError() {
        // Arrange
        long now = 1000000L;
        when(timeProvider.currentTimeMillis()).thenReturn(now);
        ResultCallback<Void> callback = mock(ResultCallback.class);

        // Act
        habitService.createLog(1, now, HabitService.MAX_DURATION_SECONDS + 1, callback);

        // Assert
        ArgumentCaptor<org.aristonis.dailytrack.app.database.common.OperationResult> captor = 
                ArgumentCaptor.forClass(org.aristonis.dailytrack.app.database.common.OperationResult.class);
        verify(callback).onResult(captor.capture());
        assertFalse(captor.getValue().isSuccess());
        assertEquals("DURATION_TOO_LONG", captor.getValue().getError().getMessage());
    }

    @Test
    public void createLog_validData_callsRepository() {
        // Arrange
        long now = 1000000L;
        when(timeProvider.currentTimeMillis()).thenReturn(now);
        ResultCallback<Void> callback = mock(ResultCallback.class);

        // Act
        habitService.createLog(1, now, 3600, callback);

        // Assert
        verify(logRepository).create(eq(1), eq(now), eq(3600), eq(callback));
    }
}
