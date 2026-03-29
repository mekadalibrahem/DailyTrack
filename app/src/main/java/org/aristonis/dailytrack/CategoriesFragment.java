package org.aristonis.dailytrack;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.CategoryAdapter;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.dialogs.CreateCategoryDialog;
import org.aristonis.dailytrack.databinding.FragmentCategoriesBinding;

import java.util.List;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryInteractionListener{
    private FragmentCategoriesBinding fragmentBinding;
    private AppManager appManager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        fragmentBinding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        appManager = AppManager.getInstance(requireContext());

        fragmentBinding.recyclerCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentBinding.fabAddCategory.setOnClickListener(v -> createNewCategory());
        fragmentBinding.fCategoriesEmptyStateViewEmptyCategories.setState(
                getString(R.string.label_empty_categories),
                getString(R.string.desc_add_category_prompt)
        );

        loadCategories();
    }

    private void loadCategories() {
        List<HabitCategory> categories = appManager.getFacade().getAllCategories();
        CategoryAdapter categoryAdapter = new CategoryAdapter(categories, this);
        fragmentBinding.recyclerCategories.setAdapter(categoryAdapter);
        updateEmptyState(categories);
    }

    private void createNewCategory() {
        CreateCategoryDialog dialog = new CreateCategoryDialog();
        dialog.setListener(new CreateCategoryDialog.OnCategoryCreatedListener() {
            @Override
            public void onCategoryCreated(String name, String color) {
                appManager.getFacade().createCategory(name, color, appManager.getAppTimeProvider().currentTimeMillis(), unused -> {
                    Activity activity = getActivity();
                    if (activity == null || fragmentBinding == null || !isAdded()) return;
                    activity.runOnUiThread(() -> {
                        loadCategories();
                        Snackbar.make(fragmentBinding.getRoot(), getString(R.string.msg_category_created), Snackbar.LENGTH_SHORT).show();
                    });
                });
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
        if (activity == null || fragmentBinding == null) return;
        appManager.getFacade().deleteCategory(category, unused -> activity.runOnUiThread(() -> {
            if (!isAdded() || fragmentBinding == null) return;
            loadCategories();
            Snackbar.make(fragmentBinding.getRoot(), getString(R.string.msg_category_deleted), Snackbar.LENGTH_SHORT).show();
        }));
    }

    @Override
    public void onInfoClick(HabitCategory category) {
        // Navigate to category detail fragment
        Bundle args = CategoryFragment.createArguments(category.id, category.name, category.color);
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_fCategories_to_fCategory, args);
    }

    private void updateEmptyState(List<HabitCategory> items) {
        FragmentCategoriesBinding binding = fragmentBinding;
        if (binding == null) return;
        boolean isEmpty = items == null || items.isEmpty();
        if (isEmpty) {
            binding.recyclerCategories.setVisibility(View.GONE);
            binding.fCategoriesEmptyStateViewEmptyCategories.show();
        } else {
            binding.recyclerCategories.setVisibility(View.VISIBLE);
            binding.fCategoriesEmptyStateViewEmptyCategories.hide();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentBinding = null;
    }
}
