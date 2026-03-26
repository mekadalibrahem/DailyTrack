package org.aristonis.dailytrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.dialogs.CreateHabitDialog;
import org.aristonis.dailytrack.app.repositories.HabitRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HabitsFragment extends Fragment implements HabitAdapter.OnHabitClickListener {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private MaterialToolbar toolbar;
    private HabitAdapter adapter;
    private HabitRepository habitRepository;
    private ExecutorService executor;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_habit_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        initializeDependencies();
        setupRecyclerView();
        setupToolbar();
        loadHabits();
    }

    private void bindViews(View view) {
        recyclerView = view.findViewById(R.id.f_HabitList_recyclerView_habits);
        fabAdd = view.findViewById(R.id.f_HabitList_fab_add);
        toolbar = view.findViewById(R.id.f_HabitList_toolbar);
        fabAdd.setOnClickListener(v-> createNewHabit());
    }

    private void initializeDependencies() {
        AppManager appManager = AppManager.getInstance(getContext());
        habitRepository = new HabitRepository(appManager.getDb());
        executor = Executors.newSingleThreadExecutor();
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
        executor.execute(() -> {
            List<Habit> habits = habitRepository.getAll();
            Map<Integer, Long> durationMap = calculateTodayDuration(habits);

            requireActivity().runOnUiThread(() -> {
                adapter.setHabits(habits);
                adapter.setDurationMap(durationMap);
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
        if (executor != null) executor.shutdown();
    }
}