package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ApiException;
import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.Category;
import com.project.ecommerce.payload.CategoryDTO;
import com.project.ecommerce.payload.CategoryResponse;
import com.project.ecommerce.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImp implements CategoryService {
    private CategoryRepository categoryRepository;
    private ModelMapper modelmapper;
    public CategoryServiceImp(CategoryRepository categoryRepository , ModelMapper modelmapper) {
        this.categoryRepository = categoryRepository;
        this.modelmapper = modelmapper;
    }



    @Override
    public CategoryResponse getAllCategories(Integer pageNumber , Integer pageSize ,  String sortBy , String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber ,  pageSize , sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageable);

        List<Category> categories = categoryPage.getContent();
        if(categories.size()==0){
            throw new ApiException("Category list is empty");
        }
        List<CategoryDTO> categoryDTOS = categories.stream()
                .map(category -> modelmapper.map(category , CategoryDTO.class)).toList();
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setCategories(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO addCategory(CategoryDTO categoryDTO) {
        Category category = modelmapper.map(categoryDTO, Category.class);
        Category savedCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if (savedCategory != null) {
            throw  new ApiException("Category already exists");
        }
       Category updatedCategory = categoryRepository.save(category);
        CategoryDTO updatedCategoryDTO = modelmapper.map(updatedCategory, CategoryDTO.class);
        return updatedCategoryDTO;
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryID) {
//        if(!categoryRepository.existsById(categoryID)){
//            throw new ResourceNotFoundException("category" , "categoryID", categoryID.toString());
//        }
//        categoryRepository.deleteById(categoryID);
//        return "Category deleted successfully";
        Category category = categoryRepository.findById(categoryID).orElseThrow( () ->
                new ResourceNotFoundException("category" , "categoryID" , categoryID.toString())
        );
       categoryRepository.delete(category);
       return modelmapper.map(category , CategoryDTO.class);

    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryID) {
        Category existingCategory = categoryRepository.findById(categoryID)
                .orElseThrow(() -> new ResourceNotFoundException("Category" ,  "categoryId" ,  categoryID.toString()));
        Category category = modelmapper.map(categoryDTO, Category.class);
        category.setCategoryId(categoryID);

        Category newCategory  = categoryRepository.save(category);
        CategoryDTO updatedCategoryDTO = modelmapper.map(newCategory, CategoryDTO.class);
        return updatedCategoryDTO;

    }
}
