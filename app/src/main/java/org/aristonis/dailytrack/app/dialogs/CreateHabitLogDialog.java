package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.databinding.DialogCreateHabitLogBinding;

import java.util.Objects;

public class CreateHabitLogDialog extends BottomSheetDialogFragment {
    private DialogCreateHabitLogBinding binding;
    private int totalSeconds = 0;
    private final DateTimeFormater formater = new DateTimeFormater();

    public interface OnLogAddedListener {
        void onLogAdded(int durationSeconds);
        void onLogCancelled();
    }

    private OnLogAddedListener listener;

    public void setListener(OnLogAddedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCreateHabitLogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupUI();
    }

    private void setupUI() {
        binding.dCreateHabitLogButton15min.setOnClickListener(x -> setDuration(0, 15));
        binding.dCreateHabitLogButton30min.setOnClickListener(x -> setDuration(0, 30));
        binding.dCreateHabitLogButton60min.setOnClickListener(x -> setDuration(1, 0));

        binding.dCreateHabitLogTextInputHours.setOnFocusChangeListener((v, hasFocus) -> updatePreview());
        binding.dCreateHabitLogTextInputMinutes.setOnFocusChangeListener((v, hasFocus) -> updatePreview());

        binding.dCreateHabitLogMaterialButtonSave.setOnClickListener(v -> {
            if (validateAndCalculate()) {
                if (listener != null) listener.onLogAdded(totalSeconds);
                dismiss();
            }
        });

        binding.dCreateHabitLogMaterialButtonCancel.setOnClickListener(v -> {
            if (listener != null) listener.onLogCancelled();
            dismiss();
        });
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

        if (hStr.isEmpty() && mStr.isEmpty()) {
            binding.dCreateHabitLogTextInputLayoutHours.setError(getString(R.string.duration_required));
            return false;
        }

        try {
            int hours = hStr.isEmpty() ? 0 : Integer.parseInt(hStr);
            int minutes = mStr.isEmpty() ? 0 : Integer.parseInt(mStr);

            if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                if (hours < 0 || hours > 23) binding.dCreateHabitLogTextInputLayoutHours.setError(getString(R.string.invalid_hours));
                if (minutes < 0 || minutes > 59) binding.dCreateHabitLogTextInputLayoutMinutes.setError(getString(R.string.invalid_minutes));
                return false;
            }

            binding.dCreateHabitLogTextInputLayoutHours.setError(null);
            binding.dCreateHabitLogTextInputLayoutMinutes.setError(null);
            totalSeconds = (hours * 3600) + (minutes * 60);
            return true;
        } catch (NumberFormatException e) {
            binding.dCreateHabitLogTextInputLayoutHours.setError(getString(R.string.invalid_number));
            return false;
        }
    }

    private void updatePreview() {
        if (validateAndCalculate()) {
            binding.dCreateHabitLogTextViewPreview.setText(formater.formatDuration(totalSeconds));
        } else {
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
