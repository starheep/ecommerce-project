package com.project.ecommerce.service;

import com.project.ecommerce.model.Category;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImp implements CategoryService {
    private List<Category> categories = new ArrayList<>();
    private Long ID = 1L;
    @Override
    public List<Category> getAllCategories() {
        return categories;
    }

    @Override
    public void addCategory(Category category) {
        category.setCategoryId(ID++);


        categories.add(category);

    }

    @Override
    public String deleteCategory(int categoryID) {
        return "";
    }

    @Override
    public Category updateCategory(Category category, int categoryID) {
        return null;
    }
}
