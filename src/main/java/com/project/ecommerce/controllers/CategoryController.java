
package com.project.ecommerce.controllers;

import com.project.ecommerce.configuration.APPCONSTANTS;
import com.project.ecommerce.payload.CategoryDTO;
import com.project.ecommerce.payload.CategoryResponse;
import com.project.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/public/categories")
    public ResponseEntity<CategoryResponse> getAllCategory(
            @RequestParam(
                    name = "pageNumber",
                    defaultValue = APPCONSTANTS.PAGE_NUMBER
            ) Integer pageNumber,

            @RequestParam(
                    name = "pageSize",
                    defaultValue = APPCONSTANTS.PAGE_SIZE
            ) Integer pageSize,

            @RequestParam(
                    name = "sortBy",
                    defaultValue = APPCONSTANTS.SORT_CATEGORY_BY
            ) String sortBy,

            @RequestParam(
                    name = "sortOrder",
                    defaultValue = APPCONSTANTS.DIR
            ) String sortOrder
    ) {

        return ResponseEntity.ok(
                categoryService.getAllCategories(
                        pageNumber,
                        pageSize,
                        sortBy,
                        sortOrder
                )
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/categories")
    public ResponseEntity<CategoryDTO> addCategory(
            @Valid @RequestBody CategoryDTO categoryDTO
    ) {

        CategoryDTO response =
                categoryService.addCategory(categoryDTO);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/categories/{categoryID}")
    public ResponseEntity<CategoryDTO> deleteCategory(
            @PathVariable Long categoryID
    ) {

        CategoryDTO response =
                categoryService.deleteCategory(categoryID);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/categories/{categoryID}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long categoryID,
            @Valid @RequestBody CategoryDTO categoryDTO
    ) {

        CategoryDTO response =
                categoryService.updateCategory(categoryDTO, categoryID);

        return ResponseEntity.ok(response);
    }
}
