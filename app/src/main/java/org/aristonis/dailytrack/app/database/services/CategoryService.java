package org.aristonis.dailytrack.app.database.services;

import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.repositories.CategoryRepository;
import java.util.List;

/**
 * Service class for managing Habit Category business logic.
 * Simple wrapper around {@link CategoryRepository}.
 */
public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds a new category.
     */
    public void addCategory(String name, String color, long timestamp, CategoryRepository.Callback callback) {
        repository.addCategory(name, color, timestamp, callback);
    }

    /**
     * Deletes a category and its associated habits (via cascade).
     */
    public void deleteCategory(HabitCategory category, CategoryRepository.Callback callback) {
        repository.deleteCategory(category, callback);
    }

    /**
     * Updates an existing category.
     */
    public void updateCategory(HabitCategory category, CategoryRepository.Callback callback) {
        repository.updateCategory(category, callback);
    }

    /**
     * Retrieves all available categories.
     */
    public List<HabitCategory> getAllCategories() {
        return repository.getAllCategories();
    }
}
