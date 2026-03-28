package org.aristonis.dailytrack;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.repositories.CategoryRepository;
import org.aristonis.dailytrack.app.database.repositories.HabitRepository;
import org.aristonis.dailytrack.app.views.EmptyStateView;

import java.util.List;
import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CategoryFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CategoryFragment extends Fragment {
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_COLOR = "category_color";

    private int categoryId;
    private String categoryName;
    private String categoryColor;
    private boolean isEditMode = false;

    private TextView headerTitle;
    private TextView durationSummaryTextView;
    private RecyclerView habitsRecyclerView;
    private HabitAdapter habitAdapter;
    private HabitRepository habitRepository;
    private CategoryRepository categoryRepository;

    private View layoutViewMode;
    private View layoutEditName;
    private View layoutEditActions;
    private TextInputEditText editCategoryName;
    private ImageButton btnEditToggle;
    private MaterialButton btnSaveChanges;
    private MaterialButton btnCancelChanges;
    private EmptyStateView habitsEmptyStateView;



    public CategoryFragment() {
        // Required empty public constructor
    }

    /**
     * Build argument bundle required for navigation process
     */
    public static Bundle createArguments(int categoryId, String name, String color) {
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, name);
        args.putString(ARG_CATEGORY_COLOR, color);
        return args;
    }
    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment CategoryFragment.
     */

    public static CategoryFragment newInstance(int categoryId, String name, String color) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, name);
        args.putString(ARG_CATEGORY_COLOR, color);
        fragment.setArguments(args);
        return fragment;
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        if(     getArguments() == null
                || !getArguments().containsKey(ARG_CATEGORY_ID)
                || !getArguments().containsKey(ARG_CATEGORY_NAME)
                || !getArguments().containsKey(ARG_CATEGORY_COLOR)
        ){
            throw new IllegalStateException("Missing required argument");
        }
        return inflater.inflate(R.layout.fragment_category, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        initializeDependencies();
        setupToolbar();
        setupEditListeners();
        loadCategoryData();
    }
    private void bindViews(View view) {
        headerTitle = view.findViewById(R.id.f_category_textView_title);
        durationSummaryTextView = view.findViewById(R.id.f_category_textView_durationSummary);
        habitsRecyclerView = view.findViewById(R.id.f_category_recycler_categoryHabits);
        layoutViewMode = view.findViewById(R.id.f_category_layout_view_mode);
        layoutEditName = view.findViewById(R.id.f_category_layout_edit_name);
        layoutEditActions = view.findViewById(R.id.f_category_layout_edit_actions);
        editCategoryName = view.findViewById(R.id.f_category_editText_category_name);
        btnEditToggle = view.findViewById(R.id.f_category_imageButton_edit_toggle);
        btnSaveChanges = view.findViewById(R.id.f_category_button_saveChanges);
        btnCancelChanges = view.findViewById(R.id.f_category_button_cancelChanges);
        habitsEmptyStateView = view.findViewById(R.id.f_category_emptyStateView_emptyHabits);
        habitsEmptyStateView.setState(
                getString(R.string.label_category_empty_habits),
                getString(R.string.desc_add_category_habit_prompt)
        );
    }

    private void initializeDependencies() {
        AppManager appManager = AppManager.getInstance(requireContext());
        habitRepository = appManager.getHabitRepository();
        categoryRepository =appManager.getCategoryRepository();
    }

    private void setupEditListeners() {
        btnEditToggle.setOnClickListener(v -> setEditMode(true));

        btnCancelChanges.setOnClickListener(v -> {
            editCategoryName.setText(categoryName);
            setEditMode(false);
        });

        btnSaveChanges.setOnClickListener(v -> {
            String newName = Objects.requireNonNull(editCategoryName.getText()).toString().trim();
            if (!newName.isEmpty()) {
                saveCategoryChanges(newName);
            }
        });
    }
    private void setEditMode(boolean editMode) {
        isEditMode = editMode;
        if (isEditMode) {
            layoutViewMode.setVisibility(View.GONE);
            layoutEditName.setVisibility(View.VISIBLE);
            layoutEditActions.setVisibility(View.VISIBLE);
            editCategoryName.requestFocus();
        } else {
            layoutViewMode.setVisibility(View.VISIBLE);
            layoutEditName.setVisibility(View.GONE);
            layoutEditActions.setVisibility(View.GONE);
            headerTitle.setText(categoryName);
        }
    }
    private void saveCategoryChanges(String newName) {
        HabitCategory updatedCategory = new HabitCategory(newName, categoryColor,AppManager.getInstance(requireContext()).getAppTimeProvider().currentTimeMillis());
        updatedCategory.id = categoryId;
        Activity activity = getActivity();
        if(activity==null) return;
        categoryRepository.updateCategory(updatedCategory, () -> {
            categoryName = newName;
            activity.runOnUiThread(() -> {
                if(!isAdded()) return;
                setEditMode(false);
                Snackbar.make(requireView(), getString(R.string.msg_category_updated), Snackbar.LENGTH_SHORT).show();
            });
        });
    }


    private void loadCategoryData() {
        headerTitle.setText(categoryName);
        editCategoryName.setText(categoryName);

        List<Habit> categoryHabits = habitRepository.getByCategory(categoryId);
        durationSummaryTextView.setText(
                categoryHabits.isEmpty() ?
                        getString(R.string.msg_habits_empty) :
                        categoryHabits.size() + getString(R.string.Habits)
        );

        habitAdapter = new HabitAdapter(categoryHabits, null);
        habitsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        habitsRecyclerView.setAdapter(habitAdapter);
        updateEmptyState(categoryHabits);
    }
    private void setupToolbar() {
        MaterialToolbar toolbar = requireView().findViewById(R.id.f_category_toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_24);
        toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed()
        );
    }
    private void updateEmptyState(List<Habit> items) {
        boolean isEmpty = items == null || items.isEmpty();
        if (isEmpty) {
            habitsRecyclerView.setVisibility(View.GONE);
            habitsEmptyStateView.show();
        } else {
            habitsRecyclerView.setVisibility(View.VISIBLE);
            habitsEmptyStateView.hide();
        }
    }
}