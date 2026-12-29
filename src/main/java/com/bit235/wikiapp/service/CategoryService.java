package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** All rules about categories: name length, unique names, lookup. */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No category with id " + id));
    }

    /**
     * Checks the submitted values and saves a new category. Throws
     * IllegalArgumentException with a message the form can display.
     */
    @Transactional
    public Category create(String name, String description) {
        String cleanName = name == null ? "" : name.trim();
        String cleanDescription = description == null ? "" : description.trim();

        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (cleanName.length() < 2 || cleanName.length() > 60) {
            throw new IllegalArgumentException("Category name must be between 2 and 60 characters.");
        }
        if (cleanDescription.length() > 300) {
            throw new IllegalArgumentException("Description must be 300 characters or fewer.");
        }
        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new IllegalArgumentException("A category called " + cleanName + " already exists.");
        }
        return categoryRepository.save(new Category(cleanName, cleanDescription));
    }
}
