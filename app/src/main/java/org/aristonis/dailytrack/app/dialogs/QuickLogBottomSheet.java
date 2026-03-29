package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.aristonis.dailytrack.databinding.DialogQuickLogBinding;

import java.util.Objects;

public class QuickLogBottomSheet extends BottomSheetDialogFragment {

    public interface OnLogSavedListener {
        void onLogSaved(int habitId, int durationMinutes);
    }

    private static final String ARG_HABIT_ID = "habit_id";
    private static final String ARG_HABIT_NAME = "habit_name";

    private DialogQuickLogBinding binding;
    private OnLogSavedListener listener;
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

    public void setListener(OnLogSavedListener listener) {
        this.listener = listener;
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
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.dQuickLogTextViewHabitName.setText(habitName);

        binding.dQuickLogMaterialButtonCancel.setOnClickListener(v -> dismiss());

        binding.dQuickLogMaterialButtonSave.setOnClickListener(v -> {
            String durationStr = Objects.requireNonNull(binding.dQuickLogTextInputEditTextDuration.getText()).toString().trim();
            if (durationStr.isEmpty()) {
                binding.dQuickLogTextInputLayoutDuration.setError("Enter duration");
                return;
            }

            try {
                int durationMinutes = Integer.parseInt(durationStr);
                if (durationMinutes <= 0) {
                    binding.dQuickLogTextInputLayoutDuration.setError("Must be > 0");
                    return;
                }

                if (listener != null) {
                    listener.onLogSaved(habitId, durationMinutes);
                }
                dismiss();
            } catch (NumberFormatException e) {
                binding.dQuickLogTextInputLayoutDuration.setError("Invalid number");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
