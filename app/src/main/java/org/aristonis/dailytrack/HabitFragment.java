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
import android.widget.ArrayAdapter;

import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.adapters.HabitLogAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.dialogs.CreateHabitLogDialog;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.app.utils.date.PeriodType;
import org.aristonis.dailytrack.app.viewmodels.HabitDetailViewModel;
import org.aristonis.dailytrack.databinding.FragmentHabitBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Fragment for displaying and editing Habit details.
 */
public class HabitFragment extends Fragment {

    private static final String ARG_HABIT_ID = "habit_id";
    private FragmentHabitBinding fragmentBinding;
    private HabitDetailViewModel viewModel;
    private HabitLogAdapter logAdapter;
    private final DateTimeFormater dateTimeFormater = new DateTimeFormater();
    private PeriodType currentPeriodType = PeriodType.TODAY;
    private int habitId;

    private final List<String> categoryNames = new ArrayList<>();
    private final List<Integer> categoryIds = new ArrayList<>();
    private Integer selectedCategoryId;

    public HabitFragment() {
        // Required empty public constructor
    }

    public static Bundle createArguments(int habitId) {
        Bundle args = new Bundle();
        args.putInt(ARG_HABIT_ID, habitId);
        return args;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            habitId = getArguments().getInt(ARG_HABIT_ID, -1);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        fragmentBinding = FragmentHabitBinding.inflate(inflater, container, false);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Scoped to activity if we want to share with a dialog, 
        // but here we use the fragment scope and childFragmentManager for the dialog.
        viewModel = new ViewModelProvider(this).get(HabitDetailViewModel.class);

        setupUI();
        setupObservers();

        viewModel.loadHabitData(habitId, currentPeriodType);
    }

    private void setupUI() {
        fragmentBinding.fHabitDetailRecyclerViewLogs.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentBinding.fHabitDetailMaterialToolbarToolbar.setNavigationIcon(R.drawable.ic_arrow_back_24);
        fragmentBinding.fHabitDetailMaterialToolbarToolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        fragmentBinding.fHabitDetailMaterialButtonEditToggle.setOnClickListener(v -> setEditMode(true));
        fragmentBinding.fHabitDetailMaterialButtonCancel.setOnClickListener(v -> {
            viewModel.resetEditState();
            setEditMode(false);
        });
        fragmentBinding.fHabitDetailMaterialButtonDelete.setOnClickListener(v -> {
            Habit h = viewModel.getHabit().getValue();
            if (h != null) viewModel.deleteHabit(h);
        });
        fragmentBinding.fHabitDetailMaterialButtonSave.setOnClickListener(v -> saveAction());
        fragmentBinding.fHabitDetailMaterialButtonAddLog.setOnClickListener(v -> showAddLogDialog());

        fragmentBinding.fHabitDetailAutoCompleteTextViewCategory.setOnItemClickListener((parent, v, position, id) -> {
            selectedCategoryId = (position < categoryIds.size()) ? categoryIds.get(position) : null;
        });

        fragmentBinding.fHabitDetailEmptyStateViewEmptyLogs.setState(
                R.drawable.ic_history_24,
                getString(R.string.label_no_logs),
                getString(R.string.desc_add_log_prompt)
        );

        setupPeriodSelector();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setupObservers() {
        viewModel.getHabit().observe(getViewLifecycleOwner(), h -> {
            if (h == null) return;
            bindHabitData(h);
        });

        viewModel.getLogs().observe(getViewLifecycleOwner(), logs -> {
            updateEmptyState(logs);
            logAdapter = new HabitLogAdapter(logs, log -> viewModel.deleteLog(habitId, log, currentPeriodType));
            fragmentBinding.fHabitDetailRecyclerViewLogs.setAdapter(logAdapter);
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories == null) return;
            updateCategoryDropdown(categories);
        });

        viewModel.getPeriodDuration().observe(getViewLifecycleOwner(), duration -> {
            fragmentBinding.fHabitDetailTextViewTotalDuration.setText(dateTimeFormater.formatDuration(duration));
        });

        viewModel.getPeriodCount().observe(getViewLifecycleOwner(), count -> {
            fragmentBinding.fHabitDetailTextViewTotalCount.setText(count + " " + getString(R.string.sessions));
        });

        viewModel.getSnackbarMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && fragmentBinding != null) {
                Snackbar.make(fragmentBinding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
                viewModel.clearSnackbarMessage();
            }
        });

        viewModel.getNavigateBack().observe(getViewLifecycleOwner(), shouldNavigate -> {
            if (shouldNavigate) NavHostFragment.findNavController(this).navigateUp();
        });

        // Validation Observers
        viewModel.getNameError().observe(getViewLifecycleOwner(), error -> {
            fragmentBinding.fHabitDetailTextInputLayoutName.setError(error);
        });

        viewModel.getEditModeFinished().observe(getViewLifecycleOwner(), finished -> {
            if (Boolean.TRUE.equals(finished)) {
                setEditMode(false);
                viewModel.resetEditState();
            }
        });
    }

    public void setEditMode(boolean editMode) {
        if (fragmentBinding == null) return;
        fragmentBinding.fHabitDetailLinearLayoutEditAction.setVisibility(editMode ? View.VISIBLE : View.GONE);
        fragmentBinding.fHabitDetailTextInputLayoutName.setVisibility(editMode ? View.VISIBLE : View.GONE);
        fragmentBinding.fHabitDetailTextInputLayoutCategory.setVisibility(editMode ? View.VISIBLE : View.GONE);
        fragmentBinding.fHabitDetailLinearLayoutViewMode.setVisibility(editMode ? View.GONE : View.VISIBLE);
    }

    private void bindHabitData(Habit h) {
        if (fragmentBinding == null) return;
        fragmentBinding.fHabitDetailTextInputEditTextName.setText(h.name);
        fragmentBinding.fHabitDetailTextViewNameDisplay.setText(h.name);
        fragmentBinding.fHabitDetailMaterialToolbarToolbar.setTitle(h.name);

        if (!categoryIds.isEmpty()) {
            int index = categoryIds.indexOf(h.category_id);
            if (index >= 0) {
                fragmentBinding.fHabitDetailAutoCompleteTextViewCategory.setText(categoryNames.get(index), false);
                selectedCategoryId = h.category_id;
            }
        }
    }

    private void updateCategoryDropdown(List<HabitCategory> categories) {
        categoryNames.clear();
        categoryIds.clear();
        categoryNames.add(getString(R.string.none));
        categoryIds.add(null);

        for (HabitCategory cat : categories) {
            categoryNames.add(cat.name);
            categoryIds.add(cat.id);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryNames);
        fragmentBinding.fHabitDetailAutoCompleteTextViewCategory.setAdapter(adapter);

        Habit currentHabit = viewModel.getHabit().getValue();
        if (currentHabit != null) {
            int index = categoryIds.indexOf(currentHabit.category_id);
            if (index >= 0) {
                fragmentBinding.fHabitDetailAutoCompleteTextViewCategory.setText(categoryNames.get(index), false);
                selectedCategoryId = currentHabit.category_id;
            }
        }
    }

    private void saveAction() {
        if (fragmentBinding == null) return;
        String newName = Objects.requireNonNull(fragmentBinding.fHabitDetailTextInputEditTextName.getText()).toString();

        Habit h = viewModel.getHabit().getValue();
        if (h != null) {
            // We create a copy or update fields, the VM will validate
            h.name = newName;
            h.category_id = selectedCategoryId;
            viewModel.updateHabit(h);
        }
    }

    private void showAddLogDialog() {
        CreateHabitLogDialog dialog = new CreateHabitLogDialog();
        // Passing the habit ID. We will update the dialog to use the Shared ViewModel
        dialog.show(getChildFragmentManager(), "CreateHabitLogDialog");
    }

    private void setupPeriodSelector() {
        fragmentBinding.fHabitDetailChipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.f_HabitDetail_Chip_today) currentPeriodType = PeriodType.TODAY;
            else if (checkedId == R.id.f_HabitDetail_Chip_week) currentPeriodType = PeriodType.WEEK;
            else if (checkedId == R.id.f_HabitDetail_Chip_month) currentPeriodType = PeriodType.MONTH;
            else currentPeriodType = PeriodType.YEAR;

            viewModel.refreshStats(habitId, currentPeriodType);
        });
    }

    private void updateEmptyState(List<HabitLog> items) {
        if (fragmentBinding == null) return;
        boolean isEmpty = items == null || items.isEmpty();
        fragmentBinding.fHabitDetailRecyclerViewLogs.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        if (isEmpty) fragmentBinding.fHabitDetailEmptyStateViewEmptyLogs.show();
        else fragmentBinding.fHabitDetailEmptyStateViewEmptyLogs.hide();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}
