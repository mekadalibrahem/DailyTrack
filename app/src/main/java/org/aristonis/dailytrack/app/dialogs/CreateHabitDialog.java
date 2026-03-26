package org.aristonis.dailytrack.app.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.repositories.CategoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateHabitDialog extends DialogFragment {
    private TextInputLayout habitNameTextInputLayout, categoryTextInputLayout;
    private EditText    habitNameEditText ;
    private ExecutorService executor;
    private AutoCompleteTextView categoryAutoComplete;
    private ArrayAdapter<String> categoryAdapter;
    private List<String> categoryNames;
    private List<Integer> categoryIds;
    private Integer selectedCategoryId;
    public interface OnCreateHabitListener {
        void OnHabitCreated(String name, @Nullable Integer categoryId);
        void onHabitCancelled();
    }
    private OnCreateHabitListener listener;
    public void setListener(OnCreateHabitListener listener){
        this.listener = listener;
    }
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState){
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_create_habit, null);
        bindView(dialogView);
        loadCategoriesForDropdown();
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_habit)
                .setView(dialogView)
                .setPositiveButton(R.string.Save,null)
                .setNegativeButton(R.string.cancel, (dialog , which)-> {
                   if(listener != null ) listener.onHabitCancelled();
                   dismiss();
                });
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            MaterialButton btnPositive = (MaterialButton) dialog.getButton(Dialog.BUTTON_POSITIVE);
            btnPositive.setOnClickListener(v -> {
                String name = habitNameEditText.getText().toString().trim();
                if (name.isEmpty()) {
                    habitNameTextInputLayout.setError("Category name is required");
                    habitNameTextInputLayout.requestFocus();
                    return;
                }
                habitNameTextInputLayout.setError(null);

                if (listener != null) {
                    listener.OnHabitCreated(name, selectedCategoryId);
                }
                dismiss();
            });
        });
        return dialog;
    }

    private void bindView(View v){
        habitNameTextInputLayout = v.findViewById(R.id.d_createHabit_textInputLayout_habitName);
        habitNameEditText = v.findViewById(R.id.d_createHabit_textInputEditText_habitName);
        categoryAutoComplete = v.findViewById(R.id.d_createHabit_autoComplete_category);
        categoryTextInputLayout = v.findViewById(R.id.d_createHabit_textInputLayout_category);
        categoryAutoComplete.setOnItemClickListener((parent,view ,position,id)-> selectedCategoryId = (position == 0) ? null : categoryIds.get(position));
        executor = Executors.newSingleThreadExecutor();
    }
    private void loadCategoriesForDropdown() {
        CategoryRepository categoryRepository= new CategoryRepository(AppManager.getInstance(getContext()).getDb());
        executor.execute(() -> {

            List<HabitCategory> categories = categoryRepository.getAllCategories();

            categoryNames = new ArrayList<>();
            categoryIds = new ArrayList<>();

            categoryNames.add("None");
            categoryIds.add(null);

            for (HabitCategory cat : categories) {
                categoryNames.add(cat.name);
                categoryIds.add(cat.id);
            }

            requireActivity().runOnUiThread(() -> {

                if (categoryAdapter == null) {
                    categoryAdapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            categoryNames
                    );
                    categoryAutoComplete.setAdapter(categoryAdapter);
                } else {
                    categoryAdapter.notifyDataSetChanged();
                }

            });
        });
    }
}
