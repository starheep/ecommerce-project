package com.project.ecommerce.controllers;

import com.project.ecommerce.model.Category;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class CategoryController {
    private List<Category> categories = new ArrayList<>();

    @GetMapping("/api/public/categories")
    public List<Category> getAllCategory(){
        return categories;
    }
    @PostMapping("/api/admin/categories")
    public String addCategory(@RequestBody Category category){
        categories.add(category);
        return "category added successfully";
    }

}
