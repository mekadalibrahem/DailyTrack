package org.aristonis.dailytrack;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.adapters.HabitLogAdapter;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.dialogs.CreateHabitLogDialog;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.app.utils.date.PeriodCalculator;
import org.aristonis.dailytrack.app.utils.date.PeriodType;
import org.aristonis.dailytrack.app.utils.date.TimeRange;
import org.aristonis.dailytrack.databinding.FragmentHabitBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HabitFragment extends Fragment {

    private static final String ARG_HABIT_ID = "habit_id";
    private FragmentHabitBinding fragmentBinding;
    private Habit habit;
    private HabitLogAdapter logAdapter;
    private final DateTimeFormater dateTimeFormater = new DateTimeFormater();
    private AppManager appManager;
    private PeriodCalculator periodCalculator;
    private PeriodType currentPeriodType = PeriodType.TODAY;

    private List<String> categoryNames;
    private List<Integer> categoryIds;
    private Integer selectedCategoryId;

    public HabitFragment() {
        // Required empty public constructor
    }

    public static HabitFragment newInstance() {
        HabitFragment fragment = new HabitFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    public static Bundle createArguments(int habitId) {
        Bundle args = new Bundle();
        args.putInt(ARG_HABIT_ID, habitId);
        return args;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            int habitId = getArguments().getInt(ARG_HABIT_ID, -1);
            if (habitId != -1) {
                appManager = AppManager.getInstance(requireContext());
                appManager.getTaskScheduler().getExecutor().execute(() -> {
                    habit = appManager.getFacade().getHabitById(habitId);
                    if (habit != null && isAdded()) {
                        Activity activity = getActivity();
                        if (activity != null) {
                            activity.runOnUiThread(this::bindHabitData);
                        }
                    }
                });
            }
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (getArguments() == null || !getArguments().containsKey(ARG_HABIT_ID)) {
            throw new IllegalStateException("Missing required argument");
        }
        fragmentBinding = FragmentHabitBinding.inflate(inflater, container, false);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        appManager = AppManager.getInstance(requireContext());
        periodCalculator = new PeriodCalculator(appManager.getAppTimeProvider());

        setupUI();
        loadCategoriesForDropdown();
    }

    private void setupUI() {
        fragmentBinding.fHabitDetailRecyclerViewLogs.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentBinding.fHabitDetailToolbar.setNavigationIcon(R.drawable.ic_arrow_back_24);
        fragmentBinding.fHabitDetailToolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        fragmentBinding.fHabitDetailButtonEditToggle.setOnClickListener(v -> setEditMode(true));
        fragmentBinding.fHabitDetailButtonCansel.setOnClickListener(v -> setEditMode(false));
        fragmentBinding.fHabitDetailButtonDelete.setOnClickListener(v -> deleteAction());
        fragmentBinding.fHabitDetailButtonSave.setOnClickListener(v -> saveAction());
        fragmentBinding.fHabitDetailButtonAddLog.setOnClickListener(v -> showAddLogDialog());

        fragmentBinding.fHabitDetailAutoCompleteCategory.setOnItemClickListener((parent, v, position, id) -> selectedCategoryId = (position == 0) ? null : categoryIds.get(position));

        fragmentBinding.fHabitEmptyStateViewEmptyLogs.setState(
                getString(R.string.label_no_logs),
                getString(R.string.desc_add_log_prompt)
        );

        setupPeriodSelector();
    }

    public void setEditMode(boolean editMode) {
        FragmentHabitBinding binding = fragmentBinding;
        if (binding == null) return;

        binding.fHabitDetailLayoutEditAction.setVisibility(editMode ? View.VISIBLE : View.GONE);
        binding.fHabitDetailTextInputLayoutName.setVisibility(editMode ? View.VISIBLE : View.GONE);
        binding.fHabitDetailTextInputLayoutCategory.setVisibility(editMode ? View.VISIBLE : View.GONE);
        binding.fHabitDetailLayoutViewMode.setVisibility(editMode ? View.GONE : View.VISIBLE);
    }

    private void bindHabitData() {
        FragmentHabitBinding binding = fragmentBinding;
        if (habit == null || binding == null) return;

        binding.fHabitDetailTextInputName.setText(habit.name);
        binding.fHabitDetailTextViewNameDisplay.setText(habit.name);
        binding.fHabitDetailToolbar.setTitle(habit.name);

        if (categoryIds != null && !categoryIds.isEmpty()) {
            int index = categoryIds.indexOf(habit.category_id);
            if (index >= 0) {
                binding.fHabitDetailAutoCompleteCategory.setText(categoryNames.get(index), false);
                selectedCategoryId = habit.category_id;
            }
        }
        loadHabitLogs();
        updatePeriodTotalDuration();
    }

    private void loadHabitLogs() {
        if (habit == null) return;
        Activity activity = getActivity();
        if (activity == null) return;

        appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<HabitLog> logs = appManager.getFacade().getLogsForHabit(habit.id);
            if (isAdded()) {
                activity.runOnUiThread(() -> {
                    FragmentHabitBinding binding = fragmentBinding;
                    if (binding == null) return;

                    updateEmptyState(logs);
                    logAdapter = new HabitLogAdapter(logs, log -> {
                        appManager.getFacade().deleteHabitLog(log, unused -> {
                            if (isAdded()) {
                                activity.runOnUiThread(() -> {
                                    loadHabitLogs();
                                    updatePeriodTotalDuration();
                                    if (fragmentBinding != null) {
                                        Snackbar.make(fragmentBinding.getRoot(), getString(R.string.log_deleted), Snackbar.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        });
                    });
                    binding.fHabitDetailRecyclerViewLogs.setAdapter(logAdapter);
                });
            }
        });
    }

    private void deleteAction() {
        if (habit == null) return;
        Activity activity = getActivity();
        if (activity == null) return;

        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().deleteHabit(habit, unused -> {
            if (isAdded()) {
                activity.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    NavHostFragment.findNavController(this).navigateUp();
                });
            }
        }));
    }

    private void saveAction() {
        if (habit == null || fragmentBinding == null) return;
        Activity activity = getActivity();
        if (activity == null) return;

        String newName = Objects.requireNonNull(fragmentBinding.fHabitDetailTextInputName.getText()).toString().trim();
        if (newName.isEmpty()) return;

        habit.name = newName;
        habit.category_id = selectedCategoryId;

        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().updateHabit(habit, unused -> {
            if (isAdded()) {
                activity.runOnUiThread(() -> {
                    if (fragmentBinding == null) return;
                    setEditMode(false);
                    fragmentBinding.fHabitDetailToolbar.setTitle(habit.name);
                    fragmentBinding.fHabitDetailTextViewNameDisplay.setText(habit.name);
                    Snackbar.make(fragmentBinding.getRoot(), getString(R.string.msg_habit_updated), Snackbar.LENGTH_SHORT).show();
                });
            }
        }));
    }

    private void loadCategoriesForDropdown() {
        Activity activity = getActivity();
        if (activity == null) return;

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

            activity.runOnUiThread(() -> {
                if (!isAdded() || fragmentBinding == null) return;
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryNames);
                fragmentBinding.fHabitDetailAutoCompleteCategory.setAdapter(adapter);

                if (habit != null) {
                    int index = categoryIds.indexOf(habit.category_id);
                    if (index >= 0) {
                        fragmentBinding.fHabitDetailAutoCompleteCategory.setText(categoryNames.get(index), false);
                        selectedCategoryId = habit.category_id;
                    }
                }
            });
        });
    }

    private void showAddLogDialog() {
        if (habit == null) return;
        Activity activity = getActivity();
        if (activity == null) return;

        CreateHabitLogDialog dialog = new CreateHabitLogDialog();
        dialog.setListener(new CreateHabitLogDialog.OnLogAddedListener() {
            @Override
            public void onLogAdded(int durationSeconds) {
                if (durationSeconds <= 0) return;
                long startTimestamp = appManager.getAppTimeProvider().currentTimeMillis();
                appManager.getFacade().createHabitLog(habit.id, startTimestamp, durationSeconds, unused -> {
                    if (isAdded()) {
                        activity.runOnUiThread(() -> {
                            loadHabitLogs();
                            updatePeriodTotalDuration();
                            if (fragmentBinding != null) {
                                Snackbar.make(fragmentBinding.getRoot(), getString(R.string.msg_log_created), Snackbar.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            }

            @Override
            public void onLogCancelled() {
            }
        });
        dialog.show(getChildFragmentManager(), "CreateHabitLogDialog");
    }

    private void setupPeriodSelector() {
        fragmentBinding.fHabitDetailChipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.f_HabitDetail_chip_today) {
                currentPeriodType = PeriodType.TODAY;
            } else if (checkedId == R.id.f_HabitDetail_chip_week) {
                currentPeriodType = PeriodType.WEEK;
            } else if (checkedId == R.id.f_HabitDetail_chip_month) {
                currentPeriodType = PeriodType.MONTH;
            } else {
                currentPeriodType = PeriodType.YEAR;
            }
            updatePeriodTotalDuration();
        });
    }

    private void updatePeriodTotalDuration() {
        if (habit == null) return;
        Activity activity = getActivity();
        if (activity == null) return;

        appManager.getTaskScheduler().getExecutor().execute(() -> {
            TimeRange range = periodCalculator.calculateRange(currentPeriodType);
            long totalSeconds = appManager.getFacade().getDurationForPeriod(habit.id, range.getStartMillis(), range.getEndMillis());
            int totalCount = appManager.getFacade().getCountForHabitByPeriod(habit.id, range.getStartMillis(), range.getEndMillis());
            String durationDisplay = dateTimeFormater.formatDuration(totalSeconds);
            String countDisplay = totalCount + " sessions";

            if (isAdded()) {
                activity.runOnUiThread(() -> {
                    if (fragmentBinding == null) return;
                    fragmentBinding.fHabitDetailTextViewTotalDuration.setText(durationDisplay);
                    fragmentBinding.fHabitDetailTextViewTotalCount.setText(countDisplay);
                });
            }
        });
    }

    private void updateEmptyState(List<HabitLog> items) {
        FragmentHabitBinding binding = fragmentBinding;
        if (binding == null) return;
        boolean isEmpty = items == null || items.isEmpty();
        if (isEmpty) {
            binding.fHabitDetailRecyclerViewLogs.setVisibility(View.GONE);
            binding.fHabitEmptyStateViewEmptyLogs.show();
        } else {
            binding.fHabitDetailRecyclerViewLogs.setVisibility(View.VISIBLE);
            binding.fHabitEmptyStateViewEmptyLogs.hide();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}
