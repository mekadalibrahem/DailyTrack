package org.aristonis.dailytrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.dialogs.CreateHabitDialog;
import org.aristonis.dailytrack.app.repositories.CategoryRepository;
import org.aristonis.dailytrack.app.repositories.HabitRepository;
import org.aristonis.dailytrack.app.views.EmptyStateView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitsFragment extends Fragment implements HabitAdapter.OnHabitClickListener {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private MaterialToolbar toolbar;
    private HabitAdapter adapter;
    private HabitRepository habitRepository;
    // State
    private List<Habit> allHabits = new ArrayList<>();
    private Map<Integer, Long> durationMap = new HashMap<>();
    private CategoryRepository categoryRepository;
    private TextInputLayout filterInputLayout;
    private AutoCompleteTextView filterAutoComplete;
    private Integer selectedCategoryId = null;
    private boolean isCategoriesLoaded = false;

    // Data for Dropdown
    private final List<String> categoryNames = new ArrayList<>();
    private final List<Integer> categoryIds = new ArrayList<>();
    // empty state
    private EmptyStateView emptyStateView ;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_habits, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        initializeDependencies();
        setupRecyclerView();
        setupToolbar();
        setupFilterDropdown();
        loadCategories();
        loadHabits();
    }

    private void bindViews(View view) {
        recyclerView = view.findViewById(R.id.f_Habits_recyclerView_habits);
        fabAdd = view.findViewById(R.id.f_Habits_fab_add);
        toolbar = view.findViewById(R.id.f_Habits_toolbar);
        fabAdd.setOnClickListener(v-> createNewHabit());
        filterInputLayout = view.findViewById(R.id.f_Habits_textInputLayout_filter);
        filterAutoComplete = view.findViewById(R.id.f_Habits_autoComplete_filter);
        emptyStateView = view.findViewById(R.id.f_habits_view_emptyState);
        emptyStateView.setState(
                getString(R.string.label_no_habits),
                getString(R.string.desc_create_habit_prompt)
        );
    }

    private void initializeDependencies() {
        AppManager appManager = AppManager.getInstance(getContext());
        habitRepository = new HabitRepository(appManager.getDb(), appManager.getTaskScheduler());
        categoryRepository = new CategoryRepository(appManager.getDb(), appManager.getTaskScheduler());
    }

    private void setupRecyclerView() {
        adapter = new HabitAdapter(null, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupToolbar() {
        toolbar.setTitle(R.string.Habits);
    }

    private void createNewHabit() {
        CreateHabitDialog dialog = new CreateHabitDialog();
        dialog.setListener(new CreateHabitDialog.OnCreateHabitListener() {
            @Override
            public void OnHabitCreated(String name, Integer categoryId) {
                habitRepository.create(name,categoryId, unused -> {
                    requireActivity().runOnUiThread(() ->{
                        loadHabits();
                        Snackbar.make(requireView(),getString(R.string.msg_habit_created), Snackbar.LENGTH_SHORT).show();
                    });
                });
            }
            @Override
            public void onHabitCancelled() {
            }
        });
        dialog.show(getParentFragmentManager(),"CreateHabitDialog");
    }


    private void loadHabits() {
        AppManager.getInstance(requireContext()).getTaskScheduler().getExecutor().execute(() -> {
            List<Habit> habits = habitRepository.getAll();
            Map<Integer, Long> durations = calculateTodayDuration(habits);
            requireActivity().runOnUiThread(() -> {
                this.allHabits = habits;
                this.durationMap = durations;
                filterAndSubmitList();
                updateEmptyState(habits);
            });
        });

    }
    private void loadCategories() {
        if (isCategoriesLoaded) return;
        AppManager.getInstance(requireContext()).getTaskScheduler().getExecutor().execute(() -> {
            List<HabitCategory> categories = categoryRepository.getAllCategories();
            requireActivity().runOnUiThread(() -> {
                categoryNames.clear();
                categoryIds.clear();
                categoryNames.add(getString(R.string.all));
                categoryIds.add(null);
                for (HabitCategory cat : categories) {
                    categoryNames.add(cat.name);
                    categoryIds.add(cat.id);
                }
                categoryNames.add(getString(R.string.uncategorized));
                categoryIds.add(-1);
                if (filterAutoComplete.getAdapter() != null) {
                    ((ArrayAdapter<?>) filterAutoComplete.getAdapter()).notifyDataSetChanged();
                }
                isCategoriesLoaded = true;
            });
        });
    }
    private Map<Integer, Long> calculateTodayDuration(List<Habit> habits) {
        Map<Integer, Long> map = new HashMap<>();
        long startOfDay = getStartOfDayMillis();

        for (Habit habit : habits) {
            List<HabitLog> logs = habitRepository.getLogsForHabit(habit.id);
            long totalSec = 0;
            for (HabitLog log : logs) {
                if (log.start_timestamp >= startOfDay) {
                    totalSec += log.duration_seconds;
                }
            }
            map.put(habit.id, totalSec);
        }
        return map;
    }

    private long getStartOfDayMillis() {
        long now = System.currentTimeMillis();
        return now - (now % 86400000);
    }
    private void setupFilterDropdown() {
        // Initialize with "All"
        categoryNames.clear();
        categoryIds.clear();
        categoryNames.add(getString(R.string.all));
        categoryIds.add(null); // Null ID represents "All"

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                categoryNames
        );
        filterAutoComplete.setAdapter(adapter);
        filterAutoComplete.setText(getString(R.string.all), false);

        filterAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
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
                matches = true; // Show All
            } else if (selectedCategoryId == -1) {
                matches = (habit.category_id == null); // Show Uncategorized
            } else {
                matches = (habit.category_id != null && habit.category_id == selectedCategoryId);
            }

            if (matches) {
                filteredList.add(habit);
            }
        }

        adapter.setHabits(filteredList);
        adapter.setDurationMap(durationMap);
    }
    private void updateEmptyState(List<Habit> habits) {
        boolean isEmpty = habits == null || habits.isEmpty();
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyStateView.show();
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateView.hide();
        }
    }
    @Override
    public void onHabitClick(Habit habit) {
        Bundle bundle = new Bundle();
        bundle.putInt("habit_id", habit.id);
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_habitsFragment_to_habitFragment, bundle);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}