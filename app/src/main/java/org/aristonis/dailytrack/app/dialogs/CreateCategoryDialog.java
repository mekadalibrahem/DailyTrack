package org.aristonis.dailytrack.app.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.R;

public class CreateCategoryDialog extends DialogFragment {
    public interface OnCategoryCreatedListener {
        void onCategoryCreated(String name, String color);
        void onCategoryCancelled();
    }

    private OnCategoryCreatedListener listener;

    public void setListener(OnCategoryCreatedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_create_category, null);

        TextInputLayout nameInputLayout = dialogView.findViewById(R.id.d_createCategory_layout_category_name);
        EditText nameEditText = dialogView.findViewById(R.id.d_createCategory_edit_category_name);
        MaterialButton btnColorPicker = dialogView.findViewById(R.id.d_createCategory_button_colorPicker);
        View colorPreview = dialogView.findViewById(R.id.d_createCategory_view_color_preview);

        // Default values
        String defaultColor = "#b2f8ee";
        colorPreview.setBackgroundColor(android.graphics.Color.parseColor(defaultColor));
        String[] selectedColor = {defaultColor};

        // Color picker (simplified: cycle through predefined palette)
        int[] colorPalette = {
                ContextCompat.getColor(requireContext(), R.color.md_theme_primary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_secondary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_tertiary),
                ContextCompat.getColor(requireContext(), R.color.md_theme_error),
                ContextCompat.getColor(requireContext(), R.color.md_theme_outline)
        };

        String[] colorHex = {
                "#6750A4", // primary
                "#625B71", // secondary
                "#7D5260", // tertiary
                "#B3261E", // error
                "#79747E"  // outline
        };
        final int[] colorIndex = {0};

        btnColorPicker.setOnClickListener(v -> {
            colorIndex[0] = (colorIndex[0] + 1) % colorPalette.length;
            selectedColor[0] = String.format("#%06X", (0xFFFFFF & colorPalette[colorIndex[0]]));
            colorPreview.setBackgroundColor(colorPalette[colorIndex[0]]);
        });

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_category)
                .setView(dialogView)
                .setPositiveButton(R.string.Create, null) // Override below to prevent auto-dismiss
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    if (listener != null) listener.onCategoryCancelled();
                    dismiss();
                });

        AlertDialog dialog = builder.create();

        // Override positive button to validate input before dismiss
        dialog.setOnShowListener(d -> {
            MaterialButton btnPositive = (MaterialButton) dialog.getButton(Dialog.BUTTON_POSITIVE);
            btnPositive.setOnClickListener(v -> {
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
        });

        return dialog;
    }
}
