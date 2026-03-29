package org.aristonis.dailytrack;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.aristonis.dailytrack.app.adapters.HabitLogAdapter;
import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.entities.HabitLog;
import org.aristonis.dailytrack.app.dialogs.CreateHabitLogDialog;
import org.aristonis.dailytrack.app.utils.date.DateTimeFormater;
import org.aristonis.dailytrack.app.views.EmptyStateView;
import org.aristonis.dailytrack.app.utils.date.PeriodCalculator;
import org.aristonis.dailytrack.app.utils.date.PeriodType;
import org.aristonis.dailytrack.app.utils.date.TimeRange;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HabitFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HabitFragment extends Fragment {

    private static final String ARG_HABIT_ID ="habit_id";
    private Habit habit;
    private HabitLogAdapter logAdapter;
    private RecyclerView logsRecyclerView;
    private TextInputEditText textInputHabitTitle;
    private Button btnSave, btnDelete;
    private MaterialToolbar toolbar;
    private boolean isEditMode = false;
    private TextView nameDisplay;
    private MaterialButton btnEditToggle;
    private Button btnCansel;
    private LinearLayout editActionLayout , viewModeLayout;
    private TextInputLayout editInoutLayout;
    private TextInputLayout categoryInputLayout;
    private AutoCompleteTextView categoryAutoComplete;
    private ArrayAdapter<String> categoryAdapter;
    private List<String> categoryNames;
    private List<Integer> categoryIds;
    private Integer selectedCategoryId;
    // habit log items:
    private ChipGroup periodChipGroup;
    private TextView totalDurationTextView;
    private TextView totalCountTextView;
    private final DateTimeFormater dateTimeFormater = new DateTimeFormater();
    private AppManager appManager ;
    private EmptyStateView logsEmptyStateView;
    private PeriodCalculator periodCalculator;
    private PeriodType currentPeriodType = PeriodType.TODAY;

    public HabitFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment HabitFragment.
     */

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
                        requireActivity().runOnUiThread(this::bindHabitData);
                    }
                });
            }

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if(getArguments() == null || !getArguments().containsKey(ARG_HABIT_ID)){
            throw new IllegalStateException("Missing required argument");
        }
        return inflater.inflate(R.layout.fragment_habit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupButtons();
        setupToolbar();
        loadCategoriesForDropdown();
    }
    private void bindViews(View view) {
        logsRecyclerView = view.findViewById(R.id.f_HabitDetail_recyclerView_logs);
        logsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        textInputHabitTitle = view.findViewById(R.id.f_HabitDetail_textInput_name);
        btnSave = view.findViewById(R.id.f_HabitDetail_button_save);
        btnDelete = view.findViewById(R.id.f_HabitDetail_button_delete);
        toolbar = view.findViewById(R.id.f_HabitDetail_toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_24);
        nameDisplay = view.findViewById(R.id.f_HabitDetail_textView_name_display);
        btnEditToggle = view.findViewById(R.id.f_HabitDetail_button_edit_toggle);
        btnEditToggle.setOnClickListener(v -> setEditMode(true));
        btnCansel= view.findViewById(R.id.f_HabitDetail_button_cansel);
        btnCansel.setOnClickListener(v-> setEditMode(false));
        editActionLayout = view.findViewById(R.id.f_HabitDetail_layout_editAction);
        editInoutLayout = view.findViewById(R.id.f_HabitDetail_textInputLayout_name);
        viewModeLayout = view.findViewById(R.id.f_HabitDetail_layout_viewMode);
        categoryInputLayout = view.findViewById(R.id.f_HabitDetail_textInputLayout_category);
        categoryAutoComplete = view.findViewById(R.id.f_HabitDetail_autoComplete_category);
        categoryAutoComplete.setOnItemClickListener((parent,v ,position,id)-> selectedCategoryId = (position == 0) ? null : categoryIds.get(position));
        // habit logs section
        periodChipGroup = view.findViewById(R.id.f_HabitDetail_chipGroup_period);
        totalDurationTextView = view.findViewById(R.id.f_HabitDetail_textView_totalDuration);
        totalCountTextView = view.findViewById(R.id.f_HabitDetail_textView_totalCount);
        Button btnAddLog = view.findViewById(R.id.f_HabitDetail_button_addLog);
        btnAddLog.setOnClickListener(v -> showAddLogDialog());
        setupPeriodSelector();
        logsEmptyStateView = view.findViewById(R.id.f_Habit_emptyStateView_emptyLogs);
        logsEmptyStateView.setState(
                getString(R.string.label_no_logs),
                getString(R.string.desc_add_log_prompt)
        );
        periodCalculator = new PeriodCalculator(appManager.getAppTimeProvider());
        setupPeriodSelector();
    }
    public void setEditMode(boolean editMode) {
        isEditMode = editMode;
        editActionLayout.setVisibility(isEditMode? View.VISIBLE : View.GONE);
        editInoutLayout.setVisibility(isEditMode? View.VISIBLE : View.GONE);
        categoryInputLayout.setVisibility(isEditMode? View.VISIBLE : View.GONE);
        viewModeLayout.setVisibility(isEditMode? View.GONE : View.VISIBLE);

    }

    private void setupToolbar(){
        toolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
    }

    private void bindHabitData() {
        if (habit == null) return;
        textInputHabitTitle.setText(habit.name);
        nameDisplay.setText(habit.name);
        if (categoryIds != null && !categoryIds.isEmpty()) {
            int index = categoryIds.indexOf(habit.category_id);
            if (index >= 0) {
                categoryAutoComplete.setText(categoryNames.get(index), false);
                selectedCategoryId = habit.category_id;
            }
        }
        loadHabitLogs();
        updatePeriodTotalDuration();
    }

    private void loadHabitLogs() {
        if (habit == null) return;
        Activity activity = getActivity();
        if(activity==null) return;
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            List<HabitLog> logs =  appManager.getFacade().getLogsForHabit(habit.id);

            if (isAdded()) {
                activity.runOnUiThread(() -> {
                    updateEmptyState(logs);
                    logAdapter = new HabitLogAdapter(logs, log -> {
                        appManager.getFacade().deleteHabitLog(log,unused -> {
                                if(isAdded()){
                                    activity.runOnUiThread(()-> {
                                        loadHabitLogs();
                                        updatePeriodTotalDuration();
                                        Snackbar.make(requireView(),getString(R.string.log_deleted), Snackbar.LENGTH_SHORT).show();
                                    });
                                }
                        });
                    });
                    logsRecyclerView.setAdapter(logAdapter);

                });
            }
        });

    }

    private void setupButtons() {
        btnDelete.setOnClickListener(v -> deleteAction());
        btnSave.setOnClickListener(v -> saveAction());
    }

    private void deleteAction() {
        if (habit == null) return;
        Activity activity = getActivity();
        if(activity==null) return;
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
        if (habit == null) return;
        Activity activity = getActivity();
        if(activity==null) return;
        String newName = Objects.requireNonNull(textInputHabitTitle.getText()).toString().trim();
        habit.category_id = selectedCategoryId;
        if (newName.isEmpty()) return;

        habit.name = newName;
        appManager.getTaskScheduler().getExecutor().execute(() -> appManager.getFacade().updateHabit(habit, unused -> {
            if (isAdded()) {
                activity.runOnUiThread(() ->{
                    setEditMode(false);
                    toolbar.setTitle(habit.name);
                    Snackbar.make(requireView(), getString(R.string.msg_habit_updated), Snackbar.LENGTH_SHORT).show();
                });

            }
        }));
        bindHabitData();
    }

    private void loadCategoriesForDropdown() {
        Activity activity = getActivity();
        if(activity==null) return;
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
                if(!isAdded()) return;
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
                if (habit != null && habit.category_id != null) {
                    int index = categoryIds.indexOf(habit.category_id);
                    if (index >= 0) {
                        categoryAutoComplete.setText(categoryNames.get(index), false);
                        selectedCategoryId = habit.category_id;
                    }
                }
            });
        });
    }
    @Override
    public void onDestroy() {
        super.onDestroy();

    }

    // habit logs section :
    private void showAddLogDialog() {
        if (habit == null) return;
        Activity activity = getActivity();
        if(activity==null) return;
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
                            Snackbar.make(requireView(), getString(R.string.msg_log_created), Snackbar.LENGTH_SHORT).show();
                        });
                    }
                });
            }
            @Override
            public void onLogCancelled() {
                // no-op
            }
        });
        dialog.show(getChildFragmentManager(), "CreateHabitLogDialog");
    }
    private void setupPeriodSelector() {
        periodChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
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
        if(activity==null) return;
        appManager.getTaskScheduler().getExecutor().execute(() -> {
            TimeRange range = periodCalculator.calculateRange(currentPeriodType);
            long totalSeconds = appManager.getFacade().getDurationForPeriod(
                    habit.id,
                    range.getStartMillis(),
                    range.getEndMillis()
            );
            int totalCount = appManager.getFacade().getCountForHabitByPeriod(
                    habit.id,
                    range.getStartMillis(),
                    range.getEndMillis()
            );
            String durationDisplay = dateTimeFormater.formatDuration(totalSeconds);
            String countDisplay = totalCount + " sessions";

            if (isAdded()) {
                activity.runOnUiThread(() -> {
                    totalDurationTextView.setText(durationDisplay);
                    totalCountTextView.setText(countDisplay);
                });
            }
        });
    }
    private void updateEmptyState(List<HabitLog> items){
        boolean isEmpty = items == null || items.isEmpty();
        if(isEmpty){
            logsRecyclerView.setVisibility(View.GONE);
            logsEmptyStateView.show();
        }else{
            logsRecyclerView.setVisibility(View.VISIBLE);
            logsEmptyStateView.hide();
        }
    }

}