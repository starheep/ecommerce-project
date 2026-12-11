
package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ApiException;
import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.Category;
import com.project.ecommerce.payload.CategoryDTO;
import com.project.ecommerce.payload.CategoryResponse;
import com.project.ecommerce.repositories.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImp implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(
            Integer pageNumber,
            Integer pageSize,
            String sortBy,
            String sortOrder
    ) {

        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(
                pageNumber, pageSize, sort
        );

        Page<Category> categoryPage =
                categoryRepository.findAll(pageable);

        List<CategoryDTO> categoryDTOs =
                categoryPage.getContent().stream()
                        .map(category ->
                                modelMapper.map(category, CategoryDTO.class))
                        .toList();

        CategoryResponse response = new CategoryResponse();

        response.setCategories(categoryDTOs);
        response.setPageNumber(categoryPage.getNumber());
        response.setPageSize(categoryPage.getSize());
        response.setTotalPages(categoryPage.getTotalPages());
        response.setTotalElements(categoryPage.getTotalElements());
        response.setLastPage(categoryPage.isLast());

        return response;
    }

    @Override
    public CategoryDTO addCategory(CategoryDTO categoryDTO) {

        if (categoryDTO.getCategoryName() == null ||
                categoryDTO.getCategoryName().isBlank()) {
            throw new ApiException("Category name is required");
        }

        String categoryName = categoryDTO.getCategoryName().trim();

        if (categoryName.length() < 5 ||
                categoryName.length() > 100) {
            throw new ApiException(
                    "Category name must be between 5 and 100 characters"
            );
        }

        Category existingCategory =
                categoryRepository.findByCategoryName(categoryName);

        if (existingCategory != null) {
            throw new ApiException("Category already exists");
        }

        Category category = new Category();
        category.setCategoryName(categoryName);

        Category savedCategory = categoryRepository.save(category);

        return modelMapper.map(savedCategory, CategoryDTO.class);
    }

    @Override
    @Transactional
    public CategoryDTO deleteCategory(Long categoryID) {

        Category category = categoryRepository.findById(categoryID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category",
                        "categoryID",
                        categoryID.toString()
                ));

        if (category.getProducts() != null &&
                !category.getProducts().isEmpty()) {
            throw new ApiException(
                    "Cannot delete category because it contains products. "
                            + "Remove or reassign its products first."
            );
        }

        CategoryDTO response =
                modelMapper.map(category, CategoryDTO.class);

        categoryRepository.delete(category);

        return response;
    }

    @Override
    @Transactional
    public CategoryDTO updateCategory(
            CategoryDTO categoryDTO,
            Long categoryID
    ) {

        Category existingCategory =
                categoryRepository.findById(categoryID)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Category",
                                "categoryID",
                                categoryID.toString()
                        ));

        if (categoryDTO.getCategoryName() == null ||
                categoryDTO.getCategoryName().isBlank()) {
            throw new ApiException("Category name is required");
        }

        String newName = categoryDTO.getCategoryName().trim();

        if (newName.length() < 5 || newName.length() > 100) {
            throw new ApiException(
                    "Category name must be between 5 and 100 characters"
            );
        }

        Category duplicate =
                categoryRepository.findByCategoryName(newName);

        if (duplicate != null &&
                !duplicate.getCategoryId().equals(categoryID)) {
            throw new ApiException("Category already exists");
        }

        existingCategory.setCategoryName(newName);

        Category updatedCategory =
                categoryRepository.save(existingCategory);

        return modelMapper.map(updatedCategory, CategoryDTO.class);
    }
}
