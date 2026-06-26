package com.project.ecommerce.controllers;

import com.project.ecommerce.model.Category;
import com.project.ecommerce.service.CategoryService;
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
    public ResponseEntity<List<Category>> getAllCategory(){

        return new ResponseEntity<>(categoryService.getAllCategories() ,  HttpStatus.OK);
    }
    @PostMapping("/api/admin/categories")
    public ResponseEntity<String> addCategory(@RequestBody Category category){
       categoryService.addCategory(category);
        return new ResponseEntity<>("category added successfully" ,  HttpStatus.CREATED);
    }
    @DeleteMapping("/api/admin/categories/{categoryID}")
    public String deleteCategory(@PathVariable("categoryID") Long categoryID){
        String status = categoryService.deleteCategory(categoryID);
        return status;
    }
    @PutMapping("/api/admin/categories/{categoryID}")
    public ResponseEntity<String> updateCategory(@PathVariable("categoryID") Long categoryID, @RequestBody Category category){
        try{
            Category savedCategory=  categoryService.updateCategory(category , categoryID);
            return new ResponseEntity<>("category updated successfully" ,  HttpStatus.OK);

        }catch(ResponseStatusException e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
