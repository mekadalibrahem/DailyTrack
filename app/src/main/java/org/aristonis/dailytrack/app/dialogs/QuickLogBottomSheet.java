package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.viewmodels.HabitsViewModel;
import org.aristonis.dailytrack.databinding.DialogQuickLogBinding;

import java.util.Objects;

/**
 * BottomSheet for quick-logging a habit with a duration in minutes.
 * Uses shared HabitsViewModel for operation and state.
 */
public class QuickLogBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_HABIT_ID = "habit_id";
    private static final String ARG_HABIT_NAME = "habit_name";

    private DialogQuickLogBinding binding;
    private HabitsViewModel viewModel;
    private int habitId;
    private String habitName;

    public static QuickLogBottomSheet newInstance(int habitId, String habitName) {
        QuickLogBottomSheet fragment = new QuickLogBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_HABIT_ID, habitId);
        args.putString(ARG_HABIT_NAME, habitName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            habitId = getArguments().getInt(ARG_HABIT_ID);
            habitName = getArguments().getString(ARG_HABIT_NAME);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogQuickLogBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(HabitsViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel.resetDialogState();
        setupUI();
        setupObservers();
    }

    private void setupUI() {
        binding.dQuickLogTextViewHabitName.setText(habitName);
        binding.dQuickLogMaterialButtonCancel.setOnClickListener(v -> dismiss());

        binding.dQuickLogMaterialButtonSave.setOnClickListener(v -> {
            String durationStr = Objects.requireNonNull(binding.dQuickLogTextInputEditTextDuration.getText()).toString().trim();
            try {
                int durationMinutes = durationStr.isEmpty() ? 0 : Integer.parseInt(durationStr);
                viewModel.quickLogHabit(habitId, durationMinutes);
            } catch (NumberFormatException e) {
                binding.dQuickLogTextInputLayoutDuration.setError(getString(R.string.invalid_number));
            }
        });
    }

    private void setupObservers() {
        viewModel.getShouldDismissDialog().observe(getViewLifecycleOwner(), shouldDismiss -> {
            if (Boolean.TRUE.equals(shouldDismiss)) {
                dismiss();
            }
        });

        // Note: Errors are currently handled via Snackbar in HabitsViewModel for Quick Log, 
        // but we can add specific field error observation if needed.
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
