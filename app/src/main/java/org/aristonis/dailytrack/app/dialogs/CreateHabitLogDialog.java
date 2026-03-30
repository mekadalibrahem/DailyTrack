package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.app.utils.date.PeriodType;
import org.aristonis.dailytrack.app.viewmodels.HabitDetailViewModel;
import org.aristonis.dailytrack.databinding.DialogCreateHabitLogBinding;

import java.util.Objects;

/**
 * BottomSheet for creating a manual habit log entry.
 * Uses shared ViewModel from parent HabitFragment.
 */
public class CreateHabitLogDialog extends BottomSheetDialogFragment {
    private DialogCreateHabitLogBinding binding;
    private HabitDetailViewModel viewModel;
    private int totalSeconds = 0;
    private final DateTimeFormater formater = new DateTimeFormater();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCreateHabitLogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Shared with HabitFragment
        viewModel = new ViewModelProvider(requireParentFragment()).get(HabitDetailViewModel.class);
        setupUI();
    }

    private void setupUI() {
        binding.dCreateHabitLogButton15min.setOnClickListener(x -> setDuration(0, 15));
        binding.dCreateHabitLogButton30min.setOnClickListener(x -> setDuration(0, 30));
        binding.dCreateHabitLogButton60min.setOnClickListener(x -> setDuration(1, 0));

        TextWatcher previewWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { updatePreview(); }
        };

        binding.dCreateHabitLogTextInputHours.addTextChangedListener(previewWatcher);
        binding.dCreateHabitLogTextInputMinutes.addTextChangedListener(previewWatcher);

        binding.dCreateHabitLogMaterialButtonSave.setOnClickListener(v -> {
            if (validateAndCalculate()) {
                Habit h = viewModel.getHabit().getValue();
                if (h != null) {
                    viewModel.addLog(h.id, totalSeconds, PeriodType.TODAY);
                    dismiss();
                }
            }
        });

        binding.dCreateHabitLogMaterialButtonCancel.setOnClickListener(v -> dismiss());
    }

    private void setDuration(int hours, int minutes) {
        binding.dCreateHabitLogTextInputHours.setText(String.valueOf(hours));
        binding.dCreateHabitLogTextInputMinutes.setText(String.valueOf(minutes));
        binding.dCreateHabitLogTextInputLayoutHours.setError(null);
        binding.dCreateHabitLogTextInputLayoutMinutes.setError(null);
        updatePreview();
    }

    private boolean validateAndCalculate() {
        String hStr = Objects.requireNonNull(binding.dCreateHabitLogTextInputHours.getText()).toString().trim();
        String mStr = Objects.requireNonNull(binding.dCreateHabitLogTextInputMinutes.getText()).toString().trim();

        int hours = 0;
        int minutes = 0;

        try {
            if (!hStr.isEmpty()) hours = Integer.parseInt(hStr);
            if (!mStr.isEmpty()) minutes = Integer.parseInt(mStr);
        } catch (NumberFormatException e) {
            binding.dCreateHabitLogTextInputLayoutHours.setError(getString(R.string.invalid_number));
            return false;
        }

        boolean hasError = false;
        if (hours < 0 || hours > 23) {
            binding.dCreateHabitLogTextInputLayoutHours.setError(getString(R.string.invalid_hours));
            hasError = true;
        } else {
            binding.dCreateHabitLogTextInputLayoutHours.setError(null);
        }

        if (minutes < 0 || minutes > 59) {
            binding.dCreateHabitLogTextInputLayoutMinutes.setError(getString(R.string.invalid_minutes));
            hasError = true;
        } else {
            binding.dCreateHabitLogTextInputLayoutMinutes.setError(null);
        }

        if (hasError) return false;

        totalSeconds = (hours * 3600) + (minutes * 60);
        if (totalSeconds <= 0) {
            binding.dCreateHabitLogTextInputLayoutMinutes.setError(getString(R.string.duration_required));
            return false;
        }

        return true;
    }

    private void updatePreview() {
        String hStr = Objects.requireNonNull(binding.dCreateHabitLogTextInputHours.getText()).toString().trim();
        String mStr = Objects.requireNonNull(binding.dCreateHabitLogTextInputMinutes.getText()).toString().trim();
        
        try {
            int h = hStr.isEmpty() ? 0 : Integer.parseInt(hStr);
            int m = mStr.isEmpty() ? 0 : Integer.parseInt(mStr);
            if (h >= 0 && h <= 23 && m >= 0 && m <= 59 && (h > 0 || m > 0)) {
                binding.dCreateHabitLogTextViewPreview.setText(formater.formatDuration((h * 3600) + (m * 60)));
            } else {
                binding.dCreateHabitLogTextViewPreview.setText("");
            }
        } catch (Exception e) {
            binding.dCreateHabitLogTextViewPreview.setText("");
        }
    }

    @Override
    public int getTheme() {
        return R.style.Theme_DailyTrack;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
