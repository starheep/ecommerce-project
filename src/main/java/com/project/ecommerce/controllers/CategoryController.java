package com.project.ecommerce.controllers;
import com.project.ecommerce.configuration.APPCONSTANTS;
import com.project.ecommerce.payload.CategoryDTO;
import com.project.ecommerce.payload.CategoryResponse;
import com.project.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
public class CategoryController {
    CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/api/public/categories")
    public ResponseEntity<CategoryResponse> getAllCategory(
            @RequestParam(name="pageNumber" , defaultValue = APPCONSTANTS.PAGE_NUMBER , required = false) Integer pageNumber ,
            @RequestParam(name = "pageSize" , defaultValue = APPCONSTANTS.PAGE_SIZE , required = false) Integer pageSize ,
            @RequestParam(name="sortBy" , defaultValue = APPCONSTANTS.SORT_CATEGORY_BY , required = false)  String sortBy ,
            @RequestParam(name="sortOrder" , defaultValue = APPCONSTANTS.DIR , required = false) String sortOrder
    ){

        return new ResponseEntity<>(categoryService.getAllCategories(pageNumber , pageSize , sortBy , sortOrder) ,  HttpStatus.OK);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/admin/categories")
    public ResponseEntity<CategoryDTO> addCategory(@Valid @RequestBody CategoryDTO categoryd){
       CategoryDTO categoryDTO = categoryService.addCategory(categoryd);
        return new ResponseEntity<>(categoryDTO ,  HttpStatus.CREATED);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/admin/categories/{categoryID}")
    public ResponseEntity<CategoryDTO> deleteCategory(@PathVariable("categoryID") Long categoryID){
        CategoryDTO categoryDTO = categoryService.deleteCategory(categoryID);
        return new ResponseEntity<>(categoryDTO ,  HttpStatus.OK );

    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/admin/categories/{categoryID}")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable("categoryID") Long categoryID, @Valid @RequestBody CategoryDTO categoryDTO){
      CategoryDTO category =  categoryService.updateCategory(categoryDTO , categoryID);
      return new ResponseEntity<>(categoryDTO ,  HttpStatus.OK);
    }

}
