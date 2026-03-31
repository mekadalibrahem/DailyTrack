package org.aristonis.dailytrack.app.dialogs;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.aristonis.dailytrack.R;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.viewmodels.HabitsViewModel;
import org.aristonis.dailytrack.databinding.DialogCreateHabitBinding;

import java.util.ArrayList;
import java.util.List;

public class CreateHabitDialog extends BottomSheetDialogFragment {
    private DialogCreateHabitBinding binding;
    private List<String> categoryNames;
    private List<Integer> categoryIds;
    private Integer selectedCategoryId;
    private HabitsViewModel viewModel;

    public interface OnCreateHabitListener {
        void onHabitCreated(String name, @Nullable Integer categoryId);
        void onHabitCancelled();
    }

    private OnCreateHabitListener listener;

    public void setListener(OnCreateHabitListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCreateHabitBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(HabitsViewModel.class);
        viewModel.resetDialogState();
        setupObservers();
        return binding.getRoot();
    }
    private void setupObservers(){
        viewModel.getNameError().observe(getViewLifecycleOwner(), error -> {
            binding.dCreateHabitTextInputLayoutName.setError(error);
        });
        viewModel.getShouldDismissDialog().observe(getViewLifecycleOwner(), dismiss -> {
            if(dismiss){
                dismiss();
            }
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupUI();
        loadCategoriesForDropdown();
    }

    private void setupUI() {
        binding.dCreateHabitAutoCompleteTextViewCategory.setOnItemClickListener((parent, view, position, id) -> selectedCategoryId = (position == 0) ? null : categoryIds.get(position));

        binding.dCreateHabitMaterialButtonSave.setOnClickListener(v -> {
            String name = binding.dCreateHabitTextInputEditTextName.getText().toString().trim();
            viewModel.createHabit(name, selectedCategoryId);
            if (listener != null) {
                listener.onHabitCreated(name, selectedCategoryId);
            }
        });

        binding.dCreateHabitMaterialButtonCancel.setOnClickListener(v -> {
            if (listener != null) listener.onHabitCancelled();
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

            Activity activity = getActivity();
            if (activity != null && isAdded()) {
                activity.runOnUiThread(() -> {
                    if (binding == null) return;
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            categoryNames
                    );
                    binding.dCreateHabitAutoCompleteTextViewCategory.setAdapter(adapter);
                });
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
