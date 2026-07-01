package com.project.ecommerce.controllers;

import com.project.ecommerce.model.Category;
import com.project.ecommerce.payload.CategoryDTO;
import com.project.ecommerce.payload.CategoryResponse;
import com.project.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
public class CategoryController {
    CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @GetMapping("/api/public/categories")
    public ResponseEntity<CategoryResponse> getAllCategory(){

        return new ResponseEntity<>(categoryService.getAllCategories() ,  HttpStatus.OK);
    }
    @PostMapping("/api/admin/categories")
    public ResponseEntity<CategoryDTO> addCategory(@Valid @RequestBody CategoryDTO categoryd){
       CategoryDTO categoryDTO = categoryService.addCategory(categoryd);
        return new ResponseEntity<>(categoryDTO ,  HttpStatus.CREATED);
    }
    @DeleteMapping("/api/admin/categories/{categoryID}")
    public CategoryDTO deleteCategory(@PathVariable("categoryID") Long categoryID){
        return categoryService.deleteCategory(categoryID);

    }
    @PutMapping("/api/admin/categories/{categoryID}")
    public CategoryDTO updateCategory(@PathVariable("categoryID") Long categoryID, @Valid @RequestBody CategoryDTO categoryDTO){

            CategoryDTO savedCategoryDTO =  categoryService.updateCategory(categoryDTO , categoryID);
            return  savedCategoryDTO;
    }

}
