package org.aristonis.dailytrack;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.app.adapters.CategoryAdapter;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.dialogs.CategoryInputDialog;
import org.aristonis.dailytrack.app.repositories.CategoryRepository;
import org.aristonis.dailytrack.app.views.EmptyStateView;

import java.util.List;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryInteractionListener{
    private RecyclerView recyclerView;
    private CategoryAdapter adapter;
    private CategoryRepository repository;
    private List<HabitCategory> categories;
    private EmptyStateView categoriesEmptyStateView;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_categories, container, false);

        AppManager appManager = AppManager.getInstance(requireContext());
        repository = new CategoryRepository(appManager.getDb(), appManager.getTaskScheduler());

        recyclerView = root.findViewById(R.id.recycler_categories);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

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
        categories = repository.getAllCategories();
        adapter = new CategoryAdapter(categories, this);
        recyclerView.setAdapter(adapter);
        updateEmptyState(categories);
    }

    private void createNewCategory() {
        CategoryInputDialog dialog = new CategoryInputDialog();
        dialog.setListener(new CategoryInputDialog.OnCategoryCreatedListener() {
            @Override
            public void onCategoryCreated(String name, String color) {
                repository.addCategory(name, color, System.currentTimeMillis(), () -> {
                    requireActivity().runOnUiThread(() -> {
                        loadCategories();
                        Snackbar.make(requireView(), getString(R.string.msg_category_created), Snackbar.LENGTH_SHORT).show();
                    });
                });
            }

            @Override
            public void onCategoryCancelled() {
                // No action needed
            }
        });
        dialog.show(getParentFragmentManager(), "CategoryInputDialog");
    }

    @Override
    public void onDelete(HabitCategory category) {
        repository.deleteCategory(category, () -> {
            requireActivity().runOnUiThread(() -> {
                loadCategories();
                Snackbar.make(requireView(), getString(R.string.msg_category_deleted), Snackbar.LENGTH_SHORT).show();
            });
        });
    }

    @Override
    public void onInfoClick(HabitCategory category) {
        // Navigate to category detail fragment
        Bundle bundle = new Bundle();
        Log.d(this.getClass().getName(), "Go to category id :" +  category.id);
        bundle.putInt("category_id", category.id);
        bundle.putString("category_name", category.name);
        bundle.putString("category_color", category.color);
        NavController navController = NavHostFragment.findNavController(this);

        navController.navigate(R.id.action_categoriesFragment_to_categoryDetailFragment, bundle);
    }
    private void updateEmptyState(List<HabitCategory> items) {
        boolean isEmpty = items == null || items.isEmpty();
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            categoriesEmptyStateView.show();
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            categoriesEmptyStateView.hide();
        }
    }
}