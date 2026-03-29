package org.aristonis.dailytrack;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.adapters.CategoryAdapter;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.dialogs.CreateCategoryDialog;
import org.aristonis.dailytrack.app.viewmodels.CategoriesViewModel;
import org.aristonis.dailytrack.databinding.FragmentCategoriesBinding;

import java.util.List;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryInteractionListener{
    private FragmentCategoriesBinding fragmentBinding;
    private CategoriesViewModel categoriesViewModel;
    private CategoryAdapter categoryAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        fragmentBinding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        categoriesViewModel = new ViewModelProvider(this).get(CategoriesViewModel.class);

        setupUI();
        setupObservers();

        categoriesViewModel.refreshCategories();
    }

    private void setupUI() {
        fragmentBinding.recyclerCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentBinding.fabAddCategory.setOnClickListener(v -> createNewCategory());
        fragmentBinding.fCategoriesEmptyStateViewEmptyCategories.setState(
                R.drawable.baseline_category_24,
                getString(R.string.label_empty_categories),
                getString(R.string.desc_add_category_prompt)
        );
        
        categoryAdapter = new CategoryAdapter(null, this);
        fragmentBinding.recyclerCategories.setAdapter(categoryAdapter);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setupObservers() {
        categoriesViewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            categoryAdapter.setCategories(categories);
            categoryAdapter.notifyDataSetChanged();
            updateEmptyState(categories);
        });

        categoriesViewModel.getSnackbarMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && fragmentBinding != null) {
                Snackbar.make(fragmentBinding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
                categoriesViewModel.clearSnackbarMessage();
            }
        });
    }

    private void createNewCategory() {
        CreateCategoryDialog dialog = new CreateCategoryDialog();
        dialog.setListener(new CreateCategoryDialog.OnCategoryCreatedListener() {
            @Override
            public void onCategoryCreated(String name, String color) {
                categoriesViewModel.createCategory(name, color);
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
        categoriesViewModel.deleteCategory(category);
    }

    @Override
    public void onInfoClick(HabitCategory category) {
        Bundle args = CategoryFragment.createArguments(category.id, category.name, category.color);
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_fCategories_to_fCategory, args);
    }

    private void updateEmptyState(List<HabitCategory> items) {
        if (fragmentBinding == null) return;
        boolean isEmpty = items == null || items.isEmpty();
        if (isEmpty) {
            fragmentBinding.recyclerCategories.setVisibility(View.GONE);
            fragmentBinding.fCategoriesEmptyStateViewEmptyCategories.show();
        } else {
            fragmentBinding.recyclerCategories.setVisibility(View.VISIBLE);
            fragmentBinding.fCategoriesEmptyStateViewEmptyCategories.hide();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}
