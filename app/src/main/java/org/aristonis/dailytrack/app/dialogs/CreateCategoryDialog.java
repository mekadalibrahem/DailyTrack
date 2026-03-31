package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.viewmodels.CategoriesViewModel;
import org.aristonis.dailytrack.databinding.DialogCreateCategoryBinding;

public class CreateCategoryDialog extends BottomSheetDialogFragment {
    private DialogCreateCategoryBinding binding;
    private CategoriesViewModel viewModel;
    private String selectedColor = "#b2f8ee";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCreateCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CategoriesViewModel.class);
        
        setupUI();
        setupObservers();
    }

    @Override
    public void onStart() {
        super.onStart();
        viewModel.resetDialogState();
    }

    private void setupUI() {
        // Default values
        binding.dCreateCategoryViewColorPreview.setBackgroundColor(android.graphics.Color.parseColor(selectedColor));

        // Color palette
        int[] colorPalette = {
                ContextCompat.getColor(requireContext(), R.color.md_theme_primary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_secondary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_tertiary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_error),
                ContextCompat.getColor(requireContext(), R.color.md_theme_outline)
        };

        final int[] colorIndex = {0};

        binding.dCreateCategoryMaterialButtonColorPicker.setOnClickListener(v -> {
            colorIndex[0] = (colorIndex[0] + 1) % colorPalette.length;
            selectedColor = String.format("#%06X", (0xFFFFFF & colorPalette[colorIndex[0]]));
            binding.dCreateCategoryViewColorPreview.setBackgroundColor(colorPalette[colorIndex[0]]);
        });

        binding.dCreateCategoryMaterialButtonSave.setOnClickListener(v -> {
            String name = binding.dCreateCategoryTextInputEditTextName.getText().toString().trim();
            viewModel.createCategory(name, selectedColor);
        });

        binding.dCreateCategoryMaterialButtonCancel.setOnClickListener(v -> dismiss());
    }

    private void setupObservers() {
        viewModel.getNameError().observe(getViewLifecycleOwner(), error -> {
            binding.dCreateCategoryTextInputLayoutName.setError(error);
        });

        viewModel.getColorError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_SHORT).show();
            }
        });

        viewModel.getShouldDismissDialog().observe(getViewLifecycleOwner(), shouldDismiss -> {
            if (Boolean.TRUE.equals(shouldDismiss)) {
                dismiss();
            }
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
