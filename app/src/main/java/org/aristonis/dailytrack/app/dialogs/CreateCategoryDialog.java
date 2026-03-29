package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.databinding.DialogCreateCategoryBinding;

public class CreateCategoryDialog extends BottomSheetDialogFragment {
    private DialogCreateCategoryBinding binding;

    public interface OnCategoryCreatedListener {
        void onCategoryCreated(String name, String color);
        void onCategoryCancelled();
    }

    private OnCategoryCreatedListener listener;

    public void setListener(OnCategoryCreatedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCreateCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Default values
        String defaultColor = "#b2f8ee";
        binding.dCreateCategoryViewColorPreview.setBackgroundColor(android.graphics.Color.parseColor(defaultColor));
        String[] selectedColor = {defaultColor};

        // Color palette
        int[] colorPalette = {
                ContextCompat.getColor(requireContext(), R.color.md_theme_primary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_secondary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_tertiary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_error),
                ContextCompat.getColor(requireContext(), R.color.md_theme_outline)
        };

        final int[] colorIndex = {0};

        binding.dCreateCategoryButtonColorPicker.setOnClickListener(v -> {
            colorIndex[0] = (colorIndex[0] + 1) % colorPalette.length;
            selectedColor[0] = String.format("#%06X", (0xFFFFFF & colorPalette[colorIndex[0]]));
            binding.dCreateCategoryViewColorPreview.setBackgroundColor(colorPalette[colorIndex[0]]);
        });

        binding.dCreateCategoryMaterialButtonSave.setOnClickListener(v -> {
            String name = binding.dCreateCategoryEditCategoryName.getText().toString().trim();
            if (name.isEmpty()) {
                binding.dCreateCategoryLayoutCategoryName.setError(getString(R.string.error_name_required));
                binding.dCreateCategoryEditCategoryName.requestFocus();
                return;
            }
            binding.dCreateCategoryLayoutCategoryName.setError(null);
            if (listener != null) {
                listener.onCategoryCreated(name, selectedColor[0]);
            }
            dismiss();
        });

        binding.dCreateCategoryMaterialButtonCancel.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryCancelled();
            dismiss();
        });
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
