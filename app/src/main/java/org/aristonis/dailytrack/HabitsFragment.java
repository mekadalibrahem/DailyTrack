package org.aristonis.dailytrack;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.dialogs.CreateHabitDialog;
import org.aristonis.dailytrack.app.dialogs.QuickLogBottomSheet;
import org.aristonis.dailytrack.app.viewmodels.HabitsViewModel;
import org.aristonis.dailytrack.databinding.FragmentHabitsBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitsFragment extends Fragment implements HabitAdapter.OnHabitClickListener {
    private FragmentHabitsBinding fragmentBinding;
    private HabitAdapter adapter;
    private List<Habit> allHabits = new ArrayList<>();
    private Map<Integer, Long> durationMap = new HashMap<>();
    private Map<Integer, Integer> countMap = new HashMap<>();
    private Integer selectedCategoryId = null;

    // Data for Dropdown
    private final List<String> categoryNames = new ArrayList<>();
    private final List<Integer> categoryIds = new ArrayList<>();
    private HabitsViewModel habitsViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        fragmentBinding = FragmentHabitsBinding.inflate(inflater, container, false);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        habitsViewModel = new ViewModelProvider(this).get(HabitsViewModel.class);

        setupObservers();
        bindViews();
        setupRecyclerView();
        setupFilterDropdown();

        habitsViewModel.refreshHabits();
    }

    private void bindViews() {
        fragmentBinding.fHabitsFabAdd.setOnClickListener(v -> createNewHabit());
        fragmentBinding.fHabitsViewEmptyState.setState(
                R.drawable.ic_habit_24,
                getString(R.string.label_no_habits),
                getString(R.string.desc_create_habit_prompt)
        );
    }

    private void setupRecyclerView() {
        adapter = new HabitAdapter(null, this);
        fragmentBinding.fHabitsRecyclerViewHabits.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentBinding.fHabitsRecyclerViewHabits.setAdapter(adapter);
    }

    private void createNewHabit() {
        CreateHabitDialog dialog = new CreateHabitDialog();
        dialog.setListener(new CreateHabitDialog.OnCreateHabitListener() {
            @Override
            public void onHabitCreated(String name, Integer categoryId) {
                habitsViewModel.createHabit(name, categoryId);
            }

            @Override
            public void onHabitCancelled() {
                // No-op
            }
        });
        dialog.show(getParentFragmentManager(), "CreateHabitDialog");
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setupObservers() {
        habitsViewModel.getHabits().observe(getViewLifecycleOwner(), habits -> {
            allHabits = habits;
            filterAndSubmitList();
            updateEmptyState(habits);
        });

        habitsViewModel.getDurations().observe(getViewLifecycleOwner(), durations -> {
            durationMap = durations;
            adapter.setDurationMap(durations);
            adapter.notifyDataSetChanged();
        });

        habitsViewModel.getCounts().observe(getViewLifecycleOwner(), counts -> {
            countMap = counts;
            adapter.setCountMap(counts);
            adapter.notifyDataSetChanged();
        });

        habitsViewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories == null) return;
            updateCategoryDropdown(categories);
        });

        habitsViewModel.getSnackbarMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && fragmentBinding != null) {
                Snackbar.make(fragmentBinding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
                habitsViewModel.clearSnackbarMessage();
            }
        });
    }

    private void updateCategoryDropdown(List<HabitCategory> categoryList) {
        categoryNames.clear();
        categoryIds.clear();
        categoryNames.add(getString(R.string.all));
        categoryIds.add(null);

        for (HabitCategory cat : categoryList) {
            categoryNames.add(cat.name);
            categoryIds.add(cat.id);
        }

        categoryNames.add(getString(R.string.uncategorized));
        categoryIds.add(-1);

        if (fragmentBinding.fHabitsAutoCompleteFilter.getAdapter() != null) {
            ((ArrayAdapter<?>) fragmentBinding.fHabitsAutoCompleteFilter.getAdapter()).notifyDataSetChanged();
        }
    }

    private void setupFilterDropdown() {
        categoryNames.clear();
        categoryIds.clear();
        categoryNames.add(getString(R.string.all));
        categoryIds.add(null);

        ArrayAdapter<String> dropdownAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                categoryNames
        );
        fragmentBinding.fHabitsAutoCompleteFilter.setAdapter(dropdownAdapter);
        fragmentBinding.fHabitsAutoCompleteFilter.setText(getString(R.string.all), false);

        fragmentBinding.fHabitsAutoCompleteFilter.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategoryId = categoryIds.get(position);
            filterAndSubmitList();
        });
    }

    private void filterAndSubmitList() {
        if (allHabits == null) return;
        List<Habit> filteredList = new ArrayList<>();

        for (Habit habit : allHabits) {
            boolean matches = false;

            if (selectedCategoryId == null) {
                matches = true;
            } else if (selectedCategoryId == -1) {
                matches = (habit.category_id == null);
            } else {
                matches = (habit.category_id != null && habit.category_id.equals(selectedCategoryId));
            }

            if (matches) {
                filteredList.add(habit);
            }
        }
        adapter.setHabits(filteredList);
        adapter.setDurationMap(durationMap);
        adapter.setCountMap(countMap);
    }

    private void updateEmptyState(List<Habit> habits) {
        if (fragmentBinding == null) return;
        boolean isEmpty = habits == null || habits.isEmpty();
        if (isEmpty) {
            fragmentBinding.fHabitsRecyclerViewHabits.setVisibility(View.GONE);
            fragmentBinding.fHabitsViewEmptyState.show();
        } else {
            fragmentBinding.fHabitsRecyclerViewHabits.setVisibility(View.VISIBLE);
            fragmentBinding.fHabitsViewEmptyState.hide();
        }
    }

    @Override
    public void onHabitClick(Habit habit) {
        Bundle args = HabitFragment.createArguments(habit.id);
        NavHostFragment.findNavController(this).navigate(R.id.action_fHabits_to_fHabit, args);
    }

    @Override
    public void onQuickLogClick(Habit habit) {
        QuickLogBottomSheet bottomSheet = QuickLogBottomSheet.newInstance(habit.id, habit.name);
        bottomSheet.setListener((habitId, durationMinutes) -> habitsViewModel.quickLogHabit(habitId, durationMinutes));
        bottomSheet.show(getParentFragmentManager(), "QuickLogBottomSheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}
