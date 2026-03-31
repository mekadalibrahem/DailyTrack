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
 * Uses shared HabitDetailViewModel from Activity scope.
 */
public class CreateHabitLogDialog extends BottomSheetDialogFragment {
    private DialogCreateHabitLogBinding binding;
    private HabitDetailViewModel viewModel;
    private final DateTimeFormater formater = new DateTimeFormater();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCreateHabitLogBinding.inflate(inflater, container, false);
        // Shared with HabitFragment via Activity scope
        viewModel = new ViewModelProvider(requireActivity()).get(HabitDetailViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel.resetLogState();
        setupUI();
        setupObservers();
    }

    private void setupUI() {
        binding.dCreateHabitLogMaterialButtonPreset15.setOnClickListener(x -> setDuration(0, 15));
        binding.dCreateHabitLogMaterialButtonPreset30.setOnClickListener(x -> setDuration(0, 30));
        binding.dCreateHabitLogMaterialButtonPreset60.setOnClickListener(x -> setDuration(1, 0));

        TextWatcher previewWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { updatePreview(); }
        };

        binding.dCreateHabitLogTextInputEditTextHours.addTextChangedListener(previewWatcher);
        binding.dCreateHabitLogTextInputEditTextMinutes.addTextChangedListener(previewWatcher);

        binding.dCreateHabitLogMaterialButtonSave.setOnClickListener(v -> {
            Habit h = viewModel.getHabit().getValue();
            if (h != null) {
                String hours = Objects.requireNonNull(binding.dCreateHabitLogTextInputEditTextHours.getText()).toString();
                String minutes = Objects.requireNonNull(binding.dCreateHabitLogTextInputEditTextMinutes.getText()).toString();
                viewModel.validateAndAddLog(h.id, hours, minutes, PeriodType.TODAY);
            }
        });

        binding.dCreateHabitLogMaterialButtonCancel.setOnClickListener(v -> dismiss());
    }

    private void setupObservers() {
        viewModel.getHourError().observe(getViewLifecycleOwner(), error -> {
            binding.dCreateHabitLogTextInputLayoutHours.setError(error);
        });

        viewModel.getMinuteError().observe(getViewLifecycleOwner(), error -> {
            binding.dCreateHabitLogTextInputLayoutMinutes.setError(error);
        });

        viewModel.getLogCreationFinished().observe(getViewLifecycleOwner(), finished -> {
            if (Boolean.TRUE.equals(finished)) {
                dismiss();
            }
        });
    }

    private void setDuration(int hours, int minutes) {
        binding.dCreateHabitLogTextInputEditTextHours.setText(String.valueOf(hours));
        binding.dCreateHabitLogTextInputEditTextMinutes.setText(String.valueOf(minutes));
        updatePreview();
    }

    private void updatePreview() {
        String hStr = Objects.requireNonNull(binding.dCreateHabitLogTextInputEditTextHours.getText()).toString().trim();
        String mStr = Objects.requireNonNull(binding.dCreateHabitLogTextInputEditTextMinutes.getText()).toString().trim();
        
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
