package com.project.ecommerce.service;

import com.project.ecommerce.model.Category;
import com.project.ecommerce.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImp implements CategoryService {
    private CategoryRepository categoryRepository;
    public CategoryServiceImp(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }



    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public void addCategory(Category category) {



       categoryRepository.save(category);

    }

    @Override
    public String deleteCategory(Long categoryID) {
        categoryRepository.deleteById(categoryID);
        return "Category deleted successfully";
    }

    @Override
    public Category updateCategory(Category category, Long categoryID) {
        Category existingCategory = categoryRepository.findById(categoryID)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        existingCategory.setCategoryId(category.getCategoryId());
        existingCategory.setCategoryName(category.getCategoryName());
        categoryRepository.save(existingCategory);
        return  existingCategory;
    }
}
