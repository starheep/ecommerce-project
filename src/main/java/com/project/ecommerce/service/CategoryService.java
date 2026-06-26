package com.project.ecommerce.service;

import com.project.ecommerce.model.Category;

import java.util.List;

public interface CategoryService {
    public List<Category> getAllCategories();
    public void addCategory(Category category);

    String deleteCategory(int categoryID);

    Category updateCategory(Category category, int categoryID);
}
