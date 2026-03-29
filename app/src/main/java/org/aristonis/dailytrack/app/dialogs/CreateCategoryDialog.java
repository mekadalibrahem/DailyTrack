package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.R;

public class CreateCategoryDialog extends BottomSheetDialogFragment {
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
        return inflater.inflate(R.layout.dialog_create_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputLayout nameInputLayout = view.findViewById(R.id.d_createCategory_layout_category_name);
        EditText nameEditText = view.findViewById(R.id.d_createCategory_edit_category_name);
        MaterialButton btnColorPicker = view.findViewById(R.id.d_createCategory_button_colorPicker);
        View colorPreview = view.findViewById(R.id.d_createCategory_view_color_preview);
        MaterialButton btnSave = view.findViewById(R.id.d_CreateCategory_MaterialButton_save);
        MaterialButton btnCancel = view.findViewById(R.id.d_CreateCategory_MaterialButton_cancel);

        // Default values
        String defaultColor = "#b2f8ee";
        colorPreview.setBackgroundColor(android.graphics.Color.parseColor(defaultColor));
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

        btnColorPicker.setOnClickListener(v -> {
            colorIndex[0] = (colorIndex[0] + 1) % colorPalette.length;
            selectedColor[0] = String.format("#%06X", (0xFFFFFF & colorPalette[colorIndex[0]]));
            colorPreview.setBackgroundColor(colorPalette[colorIndex[0]]);
        });

        btnSave.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            if (name.isEmpty()) {
                nameInputLayout.setError(getString(R.string.error_name_required));
                nameEditText.requestFocus();
                return;
            }
            nameInputLayout.setError(null);
            if (listener != null) {
                listener.onCategoryCreated(name, selectedColor[0]);
            }
            dismiss();
        });

        btnCancel.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryCancelled();
            dismiss();
        });
    }

    @Override
    public int getTheme() {
        return R.style.Theme_DailyTrack;
    }
}
