package org.aristonis.dailytrack.app.database.services;

import org.aristonis.dailytrack.app.database.entities.HabitCategory;
import org.aristonis.dailytrack.app.database.repositories.CategoryRepository;
import java.util.List;

public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public void addCategory(String name, String color, long timestamp, CategoryRepository.Callback callback) {
        repository.addCategory(name, color, timestamp, callback);
    }

    public void deleteCategory(HabitCategory category, CategoryRepository.Callback callback) {
        repository.deleteCategory(category, callback);
    }

    public void updateCategory(HabitCategory category, CategoryRepository.Callback callback) {
        repository.updateCategory(category, callback);
    }

    public List<HabitCategory> getAllCategories() {
        return repository.getAllCategories();
    }
}