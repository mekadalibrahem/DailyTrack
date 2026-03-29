package org.aristonis.dailytrack;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.snackbar.Snackbar;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.dialogs.CreateHabitDialog;
import org.aristonis.dailytrack.databinding.FragmentHabitsBinding;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitsFragment extends Fragment implements HabitAdapter.OnHabitClickListener {
    private FragmentHabitsBinding fragmentBinding;
    private AppManager appManager;
    private HabitAdapter adapter;
    private List<Habit> allHabits = new ArrayList<>();
    private Map<Integer, Long> durationMap = new HashMap<>();
    private Map<Integer,Integer> countMap = new HashMap<>();
    private Integer selectedCategoryId = null;
    private boolean isCategoriesLoaded = false;
    // Data for Dropdown
    private final List<String> categoryNames = new ArrayList<>();
    private final List<Integer> categoryIds = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        fragmentBinding =  FragmentHabitsBinding.inflate(inflater, container,false);
        return  fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews();
        initializeDependencies();
        setupRecyclerView();
        setupFilterDropdown();
        loadCategories();
        loadHabits();
    }
    private void initializeDependencies(){
        appManager = AppManager.getInstance(requireContext());
    }

    private void bindViews() {
       fragmentBinding.fHabitsFabAdd.setOnClickListener(v->createNewHabit());
       fragmentBinding.fHabitsViewEmptyState.setState(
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
        FragmentHabitsBinding binding = fragmentBinding;
        if (binding == null) return;

        CreateHabitDialog dialog = new CreateHabitDialog();
        dialog.setListener(new CreateHabitDialog.OnCreateHabitListener() {
            @Override
            public void onHabitCreated(String name, Integer categoryId) {
                appManager.getFacade().createHabit(name, categoryId, unused -> {
                    Activity activity = getActivity();
                    if (activity == null || fragmentBinding == null || !isAdded()) return;

                    activity.runOnUiThread(() -> {
                        loadHabits();
                        Snackbar.make(binding.getRoot(), getString(R.string.msg_habit_created), Snackbar.LENGTH_SHORT).show();
                    });
                });
            }

            @Override
            public void onHabitCancelled() {
                // No-op
            }
        });
        dialog.show(getParentFragmentManager(), "CreateHabitDialog");
    }


    private void loadHabits() {
        Activity activity = getActivity();
        if(activity==null) return;
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<Habit> habits = appManager.getFacade().getAllHabits();
            Map<Integer, Long> durations = appManager.getFacade().getTodayDurationForHabits(habits);
            Map<Integer, Integer> counts = appManager.getFacade().getTodayCountForHabits(habits);
            activity.runOnUiThread(() -> {
                if(!isAdded() ||fragmentBinding == null) return;
                this.allHabits = habits;
                this.durationMap = durations;
                this.countMap = counts;
                filterAndSubmitList();
                updateEmptyState(habits);
            });
        });

    }
    private void loadCategories() {
        if (isCategoriesLoaded) return;
        Activity activity = getActivity();
        if(activity==null) return;
       appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<HabitCategory> categories =appManager.getFacade().getAllCategories();
            activity.runOnUiThread(() -> {
                if(!isAdded() ||fragmentBinding == null) return ;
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
                if ( fragmentBinding.fHabitsAutoCompleteFilter.getAdapter() != null) {
                    ((ArrayAdapter<?>)  fragmentBinding.fHabitsAutoCompleteFilter.getAdapter()).notifyDataSetChanged();
                }
                isCategoriesLoaded = true;
            });
        });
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
         fragmentBinding.fHabitsAutoCompleteFilter.setAdapter(adapter);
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
                matches = true; // Show All
            } else if (selectedCategoryId == -1) {
                matches = (habit.category_id == null); // Show Uncategorized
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
        FragmentHabitsBinding binding = fragmentBinding; // Capture the reference
        if (binding == null) return;
        boolean isEmpty = habits == null || habits.isEmpty();
        if (isEmpty) {
            binding.fHabitsRecyclerViewHabits.setVisibility(View.GONE);
            binding.fHabitsViewEmptyState.show();
        } else {
            binding.fHabitsRecyclerViewHabits.setVisibility(View.VISIBLE);
            binding.fHabitsViewEmptyState.hide();
        }
    }
    @Override
    public void onHabitClick(Habit habit) {
        Bundle args = HabitFragment.createArguments(habit.id);
        NavHostFragment.findNavController(this).navigate(R.id.action_fHabits_to_fHabit, args);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}