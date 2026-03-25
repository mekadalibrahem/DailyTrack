package org.aristonis.dailytrack.app.dialogs;
import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.R;

import java.util.Objects;
public class AddHabitLogDialog extends DialogFragment{
    private TextInputLayout hoursInputLayout, minutesInputLayout;
    private TextInputEditText hoursInput, minutesInput;
    private TextView previewTextView;
    private int totalSeconds = 0;

    public interface OnLogAddedListener {
        void onLogAdded(int durationSeconds);
        void onLogCancelled();
    }

    private OnLogAddedListener listener;

    public void setListener(OnLogAddedListener listener) {
        this.listener = listener;
    }
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_habit_log, null);
        bindViews(dialogView);
        setupPreviewListener();

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_log_entry)
                .setView(dialogView)
                .setPositiveButton(R.string.Save, null)
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    if (listener != null) listener.onLogCancelled();
                    dismiss();
                });

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            MaterialButton btnPositive = (MaterialButton) dialog.getButton(Dialog.BUTTON_POSITIVE);
            btnPositive.setOnClickListener(v -> {
                if (validateAndCalculate()) {
                    if (listener != null) listener.onLogAdded(totalSeconds);
                    dismiss();
                }
            });
        });

        return dialog;
    }
    private void bindViews(View v) {
        hoursInputLayout = v.findViewById(R.id.d_AddLog_textInputLayout_hours);
        minutesInputLayout = v.findViewById(R.id.d_AddLog_textInputLayout_minutes);
        hoursInput = v.findViewById(R.id.d_AddLog_textInput_hours);
        minutesInput = v.findViewById(R.id.d_AddLog_textInput_minutes);
        previewTextView = v.findViewById(R.id.d_AddLog_textView_preview);

        MaterialButton btn15 = v.findViewById(R.id.d_AddLog_button_15min);
        MaterialButton btn30 = v.findViewById(R.id.d_AddLog_button_30min);
        MaterialButton btn60 = v.findViewById(R.id.d_AddLog_button_60min);

        btn15.setOnClickListener(x -> setDuration(0, 15));
        btn30.setOnClickListener(x -> setDuration(0, 30));
        btn60.setOnClickListener(x -> setDuration(1, 0));
    }
    private void setDuration(int hours, int minutes) {
        hoursInput.setText(String.valueOf(hours));
        minutesInput.setText(String.valueOf(minutes));
        hoursInputLayout.setError(null);
        minutesInputLayout.setError(null);
        updatePreview();
    }

    private void setupPreviewListener() {
        View.OnFocusChangeListener previewUpdater = (view, hasFocus) -> updatePreview();
        hoursInput.setOnFocusChangeListener(previewUpdater);
        minutesInput.setOnFocusChangeListener(previewUpdater);
    }

    private boolean validateAndCalculate() {
        String hStr = Objects.requireNonNull(hoursInput.getText()).toString().trim();
        String mStr = Objects.requireNonNull(minutesInput.getText()).toString().trim();

        if (hStr.isEmpty() && mStr.isEmpty()) {
            hoursInputLayout.setError(getString(R.string.duration_required));
            return false;
        }

        try {
            int hours = hStr.isEmpty() ? 0 : Integer.parseInt(hStr);
            int minutes = mStr.isEmpty() ? 0 : Integer.parseInt(mStr);

            if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                if (hours < 0 || hours > 23) hoursInputLayout.setError(getString(R.string.invalid_hours));
                if (minutes < 0 || minutes > 59) minutesInputLayout.setError(getString(R.string.invalid_minutes));
                return false;
            }

            hoursInputLayout.setError(null);
            minutesInputLayout.setError(null);
            totalSeconds = (hours * 3600) + (minutes * 60);
            return true;
        } catch (NumberFormatException e) {
            hoursInputLayout.setError(getString(R.string.invalid_number));
            return false;
        }
    }

    private void updatePreview() {
        if (validateAndCalculate()) {
            previewTextView.setText(formatDuration(totalSeconds));
        } else {
            previewTextView.setText("");
        }
    }

    private String formatDuration(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0 && minutes > 0) return hours + "h " + minutes + "m";
        if (hours > 0) return hours + "h";
        return minutes + "m";
    }

}
