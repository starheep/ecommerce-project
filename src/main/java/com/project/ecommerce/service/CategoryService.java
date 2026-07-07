package com.project.ecommerce.service;

import com.project.ecommerce.model.Category;
import com.project.ecommerce.payload.CategoryDTO;
import com.project.ecommerce.payload.CategoryResponse;

import java.util.List;

public interface CategoryService {
    public CategoryResponse getAllCategories(Integer pageNumber , Integer pageSize , String sortBy , String sortOrder);
    public CategoryDTO addCategory(CategoryDTO categoryDto);

    CategoryDTO deleteCategory(Long categoryID);

    CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryID);
}
