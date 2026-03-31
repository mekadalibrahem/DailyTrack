package org.aristonis.dailytrack;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.dialogs.QuickLogBottomSheet;
import org.aristonis.dailytrack.app.viewmodels.CategoryDetailViewModel;
import org.aristonis.dailytrack.app.viewmodels.HabitsViewModel;
import org.aristonis.dailytrack.databinding.FragmentCategoryBinding;

import java.util.List;
import java.util.Objects;

/**
 * Fragment for displaying and editing Category details and its habits.
 */
public class CategoryFragment extends Fragment implements HabitAdapter.OnHabitClickListener {
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_COLOR = "category_color";

    private FragmentCategoryBinding fragmentBinding;
    private CategoryDetailViewModel viewModel;
    private HabitsViewModel sharedHabitsViewModel;
    private HabitAdapter habitAdapter;

    private int categoryId;
    private String categoryName;
    private String categoryColor;

    public CategoryFragment() {
        // Required empty public constructor
    }

    public static Bundle createArguments(int categoryId, String name, String color) {
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, name);
        args.putString(ARG_CATEGORY_COLOR, color);
        return args;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryId = getArguments().getInt(ARG_CATEGORY_ID, -1);
            categoryName = getArguments().getString(ARG_CATEGORY_NAME, "Unknown");
            categoryColor = getArguments().getString(ARG_CATEGORY_COLOR, "#000000");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        fragmentBinding = FragmentCategoryBinding.inflate(inflater, container, false);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CategoryDetailViewModel.class);
        // Shared to listen for Quick Log completions
        sharedHabitsViewModel = new ViewModelProvider(requireActivity()).get(HabitsViewModel.class);

        setupUI();
        setupObservers();

        viewModel.loadCategoryData(categoryId, categoryName);
    }

    private void setupUI() {
        fragmentBinding.fCategoryDetailMaterialToolbarToolbar.setNavigationIcon(R.drawable.ic_arrow_back_24);
        fragmentBinding.fCategoryDetailMaterialToolbarToolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        fragmentBinding.fCategoryDetailRecyclerViewHabits.setLayoutManager(new LinearLayoutManager(getContext()));
        habitAdapter = new HabitAdapter(null, this);
        fragmentBinding.fCategoryDetailRecyclerViewHabits.setAdapter(habitAdapter);

        fragmentBinding.fCategoryDetailEmptyStateViewEmptyHabits.setState(
                R.drawable.ic_habit_24,
                getString(R.string.label_category_empty_habits),
                getString(R.string.desc_add_category_habit_prompt)
        );

        fragmentBinding.fCategoryDetailMaterialButtonEditToggle.setOnClickListener(v -> setEditMode(true));
        fragmentBinding.fCategoryDetailMaterialButtonCancel.setOnClickListener(v -> {
            viewModel.resetEditState();
            setEditMode(false);
        });
        fragmentBinding.fCategoryDetailMaterialButtonSave.setOnClickListener(v -> {
            String newName = Objects.requireNonNull(fragmentBinding.fCategoryDetailTextInputEditTextName.getText()).toString().trim();
            viewModel.updateCategory(categoryId, newName, categoryColor);
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setupObservers() {
        viewModel.getCategoryName().observe(getViewLifecycleOwner(), name -> {
            categoryName = name;
            fragmentBinding.fCategoryDetailTextViewNameDisplay.setText(name);
            fragmentBinding.fCategoryDetailTextInputEditTextName.setText(name);
            fragmentBinding.fCategoryDetailMaterialToolbarToolbar.setTitle(name);
        });

        viewModel.getHabits().observe(getViewLifecycleOwner(), habits -> {
            habitAdapter.setHabits(habits);
            habitAdapter.notifyDataSetChanged();
            updateEmptyState(habits);
            
            fragmentBinding.fCategoryDetailTextViewDurationSummary.setText(
                    habits.isEmpty() ? getString(R.string.msg_habits_empty) : habits.size() + " " + getString(R.string.Habits)
            );
        });

        viewModel.getDurations().observe(getViewLifecycleOwner(), durations -> {
            habitAdapter.setDurationMap(durations);
            habitAdapter.notifyDataSetChanged();
        });

        viewModel.getCounts().observe(getViewLifecycleOwner(), counts -> {
            habitAdapter.setCountMap(counts);
            habitAdapter.notifyDataSetChanged();
        });

        viewModel.getSnackbarMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && fragmentBinding != null) {
                Snackbar.make(fragmentBinding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
                viewModel.clearSnackbarMessage();
            }
        });

        viewModel.getEditModeFinished().observe(getViewLifecycleOwner(), finished -> {
            if (Boolean.TRUE.equals(finished)) {
                setEditMode(false);
                viewModel.resetEditState();
            }
        });

        // Observe the shared ViewModel to refresh category data when a quick log is added via the bottom sheet
        sharedHabitsViewModel.getShouldDismissDialog().observe(getViewLifecycleOwner(), dismiss -> {
            if (Boolean.TRUE.equals(dismiss)) {
                viewModel.loadCategoryData(categoryId, categoryName);
            }
        });
    }

    private void setEditMode(boolean editMode) {
        if (fragmentBinding == null) return;
        fragmentBinding.fCategoryDetailLinearLayoutViewMode.setVisibility(editMode ? View.GONE : View.VISIBLE);
        fragmentBinding.fCategoryDetailTextInputLayoutName.setVisibility(editMode ? View.VISIBLE : View.GONE);
        fragmentBinding.fCategoryDetailLinearLayoutEditActions.setVisibility(editMode ? View.VISIBLE : View.GONE);
        if (editMode) fragmentBinding.fCategoryDetailTextInputEditTextName.requestFocus();
    }

    private void updateEmptyState(List<Habit> items) {
        if (fragmentBinding == null) return;
        boolean isEmpty = items == null || items.isEmpty();
        fragmentBinding.fCategoryDetailRecyclerViewHabits.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        if (isEmpty) fragmentBinding.fCategoryDetailEmptyStateViewEmptyHabits.show();
        else fragmentBinding.fCategoryDetailEmptyStateViewEmptyHabits.hide();
    }

    @Override
    public void onHabitClick(Habit habit) {
        Bundle args = HabitFragment.createArguments(habit.id);
        NavHostFragment.findNavController(this).navigate(R.id.action_fCategory_to_fHabit, args);
    }

    @Override
    public void onQuickLogClick(Habit habit) {
        QuickLogBottomSheet.newInstance(habit.id, habit.name)
                .show(getChildFragmentManager(), "QuickLogBottomSheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}
