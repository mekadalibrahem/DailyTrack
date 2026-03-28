package org.aristonis.dailytrack;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.CategoryAdapter;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.dialogs.CreateCategoryDialog;
import org.aristonis.dailytrack.app.database.repositories.CategoryRepository;
import org.aristonis.dailytrack.app.views.EmptyStateView;

import java.util.List;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryInteractionListener{
    private RecyclerView categoriesRecyclerView;
    private CategoryRepository categoryRepository;
    private EmptyStateView categoriesEmptyStateView;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_categories, container, false);

        AppManager appManager = AppManager.getInstance(requireContext());
        categoryRepository = appManager.getCategoryRepository();

        categoriesRecyclerView = root.findViewById(R.id.recycler_categories);
        categoriesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        FloatingActionButton fab = root.findViewById(R.id.fab_add_category);
        fab.setOnClickListener(v -> createNewCategory());
        categoriesEmptyStateView = root.findViewById(R.id.f_categories_emptyStateView_emptyCategories);
        categoriesEmptyStateView.setState(
                getString(R.string.label_empty_categories),
                getString(R.string.desc_add_category_prompt)

        );

        loadCategories();
        return root;
    }

    private void loadCategories() {
        List<HabitCategory> categories = categoryRepository.getAllCategories();
        CategoryAdapter categoryAdapter = new CategoryAdapter(categories, this);
        categoriesRecyclerView.setAdapter(categoryAdapter);
        updateEmptyState(categories);
    }

    private void createNewCategory() {
        CreateCategoryDialog dialog = new CreateCategoryDialog();
        dialog.setListener(new CreateCategoryDialog.OnCategoryCreatedListener() {
            @Override
            public void onCategoryCreated(String name, String color) {
                categoryRepository.addCategory(name, color, AppManager.getInstance(requireContext()).getAppTimeProvider().currentTimeMillis(), () -> requireActivity().runOnUiThread(() -> {
                    loadCategories();
                    Snackbar.make(requireView(), getString(R.string.msg_category_created), Snackbar.LENGTH_SHORT).show();
                }));
            }

            @Override
            public void onCategoryCancelled() {
                // No action needed
            }
        });
        dialog.show(getParentFragmentManager(), "CreateCategoryDialog");
    }

    @Override
    public void onDelete(HabitCategory category) {
        Activity activity = getActivity();
        if(activity==null) return;
        categoryRepository.deleteCategory(category, () -> activity.runOnUiThread(() -> {
            if(!isAdded()) return;
            loadCategories();
            Snackbar.make(requireView(), getString(R.string.msg_category_deleted), Snackbar.LENGTH_SHORT).show();
        }));
    }

    @Override
    public void onInfoClick(HabitCategory category) {
        // Navigate to category detail fragment
        Bundle args = CategoryFragment.createArguments(category.id,category.name,category.color);
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_fCategories_to_fCategory, args);
    }
    private void updateEmptyState(List<HabitCategory> items) {
        boolean isEmpty = items == null || items.isEmpty();
        if (isEmpty) {
            categoriesRecyclerView.setVisibility(View.GONE);
            categoriesEmptyStateView.show();
        } else {
            categoriesRecyclerView.setVisibility(View.VISIBLE);
            categoriesEmptyStateView.hide();
        }
    }
}