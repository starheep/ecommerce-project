package com.project.ecommerce.service;

import com.project.ecommerce.model.Product;
import com.project.ecommerce.payload.ProductDTO;
import com.project.ecommerce.payload.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
    ProductDTO addProduct(@Valid ProductDTO productDTO , Long CategoryID);

    ProductResponse getAllProducts(Integer pageNumber , Integer pageSize , String sortBy , String sortOrder);

    ProductResponse getProductsByCategory(Long categoryID , Integer pageNumber , Integer pageSize , String sortBy , String sortOrder);

    ProductResponse getProductsByKeyword(String keyword , Integer pageNumber , Integer pageSize , String sortBy , String sortOrder);

    ProductDTO updateProduct(Long productID, @Valid ProductDTO product);

    ProductDTO deleteProduct(Long productID);

    ProductDTO updateProductImage(Long productID, MultipartFile image) throws IOException;
}
