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
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.repositories.CategoryRepository;

import java.util.List;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryInteractionListener{
    private RecyclerView recyclerView;
    private CategoryAdapter adapter;
    private CategoryRepository repository;
    private List<HabitCategory> categories;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_categories, container, false);

        AppDatabase db = AppManager.getDB(getContext());
        repository = new CategoryRepository(db);

        recyclerView = root.findViewById(R.id.recycler_categories);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        FloatingActionButton fab = root.findViewById(R.id.fab_add_category);
        fab.setOnClickListener(v -> createNewCategory());

        loadCategories();
        return root;
    }

    private void loadCategories() {
        categories = repository.getAllCategories();
        adapter = new CategoryAdapter(categories, this);
        recyclerView.setAdapter(adapter);
    }

    private void createNewCategory() {
        // Implement DialogFragment for input here
        repository.addCategory("New Category", "#FFFFFF", System.currentTimeMillis(), () -> {
            requireActivity().runOnUiThread(this::loadCategories);
        });
    }

    @Override
    public void onDelete(HabitCategory category) {
        repository.deleteCategory(category, () -> {
            requireActivity().runOnUiThread(() -> {
                loadCategories();
                Snackbar.make(requireView(), "Category deleted", Snackbar.LENGTH_SHORT).show();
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
}