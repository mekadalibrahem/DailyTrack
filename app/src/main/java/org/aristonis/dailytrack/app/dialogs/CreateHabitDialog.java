package org.aristonis.dailytrack.app.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;

import java.util.ArrayList;
import java.util.List;

public class CreateHabitDialog extends BottomSheetDialogFragment {
    private TextInputLayout habitNameTextInputLayout, categoryTextInputLayout;
    private EditText    habitNameEditText ;
    private MaterialButton btnSave,btnCancel;
    private AutoCompleteTextView categoryAutoComplete;
    private ArrayAdapter<String> categoryAdapter;
    private List<String> categoryNames;
    private List<Integer> categoryIds;
    private Integer selectedCategoryId;
    public interface OnCreateHabitListener {
        void onHabitCreated(String name, @Nullable Integer categoryId);
        void onHabitCancelled();
    }
    private OnCreateHabitListener listener;
    public void setListener(OnCreateHabitListener listener){
        this.listener = listener;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        View view =  inflater.inflate(R.layout.dialog_create_habit, container, false);
        bindView(view);
        loadCategoriesForDropdown();
        return  view;
    }
    @Override
    public int getTheme() {
        return R.style.Theme_DailyTrack;
    }
    private void bindView(View v){
        btnSave = v.findViewById(R.id.d_CreateHabit_MaterialButton_save);
        btnCancel = v.findViewById(R.id.d_CreateHabit_MaterialButton_cancel);
        habitNameTextInputLayout = v.findViewById(R.id.d_createHabit_textInputLayout_habitName);
        habitNameEditText = v.findViewById(R.id.d_createHabit_textInputEditText_habitName);
        categoryAutoComplete = v.findViewById(R.id.d_createHabit_autoComplete_category);
        categoryTextInputLayout = v.findViewById(R.id.d_createHabit_textInputLayout_category);
        categoryAutoComplete.setOnItemClickListener((parent,view ,position,id)-> selectedCategoryId = (position == 0) ? null : categoryIds.get(position));
        btnSave.setOnClickListener(v1 -> {
            String name = habitNameEditText.getText().toString().trim();
                if (name.isEmpty()) {
                    habitNameTextInputLayout.setError("Habit name is required");
                    habitNameTextInputLayout.requestFocus();
                    return;
                }
                habitNameTextInputLayout.setError(null);

                if (listener != null) {
                    listener.onHabitCreated(name, selectedCategoryId);
                }
                dismiss();
        });
        btnCancel.setOnClickListener(v12 -> {
            if(listener != null ) listener.onHabitCancelled();
            dismiss();
        });
    }
    private void loadCategoriesForDropdown() {
        AppManager appManager = AppManager.getInstance(getContext());

        appManager.getTaskScheduler().getExecutor().execute(() -> {

            List<HabitCategory> categories = appManager.getFacade().getAllCategories();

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
