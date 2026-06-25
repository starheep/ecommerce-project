package com.project.ecommerce.controllers;

import com.project.ecommerce.model.Category;
import com.project.ecommerce.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class CategoryController {
    CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @GetMapping("/api/public/categories")
    public List<Category> getAllCategory(){

        return categoryService.getAllCategories();
    }
    @PostMapping("/api/admin/categories")
    public String addCategory(@RequestBody Category category){
       categoryService.addCategory(category);
        return "category added successfully";
    }
    @DeleteMapping("/api/admin/categories/{categoryID}")
    public String deleteCategory(@PathVariable("categoryID") int categoryID){
        String status = categoryService.deleteCategory(categoryID);
        return status;
    }

}
