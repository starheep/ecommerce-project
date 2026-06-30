package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ApiException;
import com.project.ecommerce.exceptions.ResourceNotFoundException;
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

        List<Category> categories = categoryRepository.findAll();
        if(categories.size()==0){
            throw new ApiException("Catwgory list is empty");
        }
        return categories;
    }

    @Override
    public void addCategory(Category category) {
        Category savedCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if (savedCategory != null) {
            throw  new ApiException("Category already exists");
        }
       categoryRepository.save(category);
    }

    @Override
    public String deleteCategory(Long categoryID) {
//        if(!categoryRepository.existsById(categoryID)){
//            throw new ResourceNotFoundException("category" , "categoryID", categoryID.toString());
//        }
//        categoryRepository.deleteById(categoryID);
//        return "Category deleted successfully";
        Category category = categoryRepository.findById(categoryID).orElseThrow( () ->
                new ResourceNotFoundException("category" , "categoryID" , categoryID.toString())
        );
        categoryRepository.delete(category);
        return "category has been deleted";
    }

    @Override
    public String updateCategory(Category category, Long categoryID) {
        Category existingCategory = categoryRepository.findById(categoryID)
                .orElseThrow(() -> new ResourceNotFoundException("Category" ,  "categoryId" ,  categoryID.toString()));
        existingCategory.setCategoryId(category.getCategoryId());
        existingCategory.setCategoryName(category.getCategoryName());
        categoryRepository.save(existingCategory);
        return  "Updates successfully";
    }
}
