
package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ApiException;
import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.Cart;
import com.project.ecommerce.model.Category;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.payload.CartDTO;
import com.project.ecommerce.payload.ProductDTO;
import com.project.ecommerce.payload.ProductResponse;
import com.project.ecommerce.repositories.CartRepository;
import com.project.ecommerce.repositories.CategoryRepository;
import com.project.ecommerce.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    private final CartRepository cartRepository;
    private final CartService cartService;

    @Value("${project.image}")
    private String path;

    @Override
    public ProductDTO addProduct(ProductDTO productDTO, Long categoryID) {

        Category category = categoryRepository.findById(categoryID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category", "CategoryID", categoryID.toString()
                ));

        if (productDTO.getProductName() == null ||
                productDTO.getProductName().isBlank()) {
            throw new ApiException("Product name is required");
        }

        if (productDTO.getProductDescription() == null ||
                productDTO.getProductDescription().isBlank()) {
            throw new ApiException("Product description is required");
        }

        if (productDTO.getPrice() == null || productDTO.getPrice() <= 0) {
            throw new ApiException("Product price must be greater than zero");
        }

        if (productDTO.getDiscount() == null ||
                productDTO.getDiscount() < 0 ||
                productDTO.getDiscount() > 100) {
            throw new ApiException("Discount must be between 0 and 100");
        }

        if (productDTO.getQuantity() == null ||
                productDTO.getQuantity() < 0) {
            throw new ApiException("Product quantity cannot be negative");
        }

        boolean productExists = category.getProducts().stream()
                .anyMatch(product ->
                        product.getProductName().equalsIgnoreCase(
                                productDTO.getProductName().trim()
                        )
                );

        if (productExists) {
            throw new ApiException("Product already exists");
        }

        Product product = modelMapper.map(productDTO, Product.class);

        product.setProductName(productDTO.getProductName().trim());
        product.setProductDescription(
                productDTO.getProductDescription().trim()
        );
        product.setCategory(category);
        product.setImage("default.png");

        double specialPrice = product.getPrice()
                - (product.getPrice() * product.getDiscount() / 100);

        product.setSpecialPrice(specialPrice);

        Product savedProduct = productRepository.save(product);

        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts(
            Integer pageNumber,
            Integer pageSize,
            String sortBy,
            String sortOrder
    ) {

        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Page<Product> page = productRepository.findAll(pageable);

        List<Product> products = page.getContent();

        if (products.isEmpty()) {
            return new ProductResponse();
        }

        List<ProductDTO> productDTOs = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        ProductResponse response = new ProductResponse();

        response.setResponse(productDTOs);
        response.setLastPage(page.isLast());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());

        return response;
    }

    @Override
    public ProductResponse getProductsByCategory(
            Long categoryID,
            Integer pageNumber,
            Integer pageSize,
            String sortBy,
            String sortOrder
    ) {

        Category category = categoryRepository.findById(categoryID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category", "categoryID", categoryID.toString()
                ));

        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Page<Product> page = productRepository.findByCategory(
                category, pageable
        );

        List<Product> products = page.getContent();

        if (products.isEmpty()) {
            return new ProductResponse();
        }

        List<ProductDTO> productDTOs = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        ProductResponse response = new ProductResponse();

        response.setResponse(productDTOs);
        response.setLastPage(page.isLast());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());

        return response;
    }

    @Override
    public ProductResponse getProductsByKeyword(
            String keyword,
            Integer pageNumber,
            Integer pageSize,
            String sortBy,
            String sortOrder
    ) {

        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Page<Product> page = productRepository.findByProductNameLikeIgnoreCase(
                '%' + keyword + '%', pageable
        );

        List<Product> products = page.getContent();

        if (products.isEmpty()) {
            return new ProductResponse();
        }

        List<ProductDTO> productDTOs = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        ProductResponse response = new ProductResponse();

        response.setResponse(productDTOs);
        response.setLastPage(page.isLast());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());

        return response;
    }

    // PATCH: Update only the fields supplied by the frontend.
    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {

        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "productId", productId
                ));

        if (productDTO.getProductName() != null) {

            if (productDTO.getProductName().isBlank()) {
                throw new ApiException("Product name cannot be blank");
            }

            existingProduct.setProductName(
                    productDTO.getProductName().trim()
            );
        }

        if (productDTO.getProductDescription() != null) {

            if (productDTO.getProductDescription().isBlank()) {
                throw new ApiException(
                        "Product description cannot be blank"
                );
            }

            existingProduct.setProductDescription(
                    productDTO.getProductDescription().trim()
            );
        }

        if (productDTO.getQuantity() != null) {

            if (productDTO.getQuantity() < 0) {
                throw new ApiException(
                        "Product quantity cannot be negative"
                );
            }

            existingProduct.setQuantity(productDTO.getQuantity());
        }

        if (productDTO.getPrice() != null) {

            if (productDTO.getPrice() <= 0) {
                throw new ApiException(
                        "Product price must be greater than zero"
                );
            }

            existingProduct.setPrice(productDTO.getPrice());
        }

        if (productDTO.getDiscount() != null) {

            if (productDTO.getDiscount() < 0 ||
                    productDTO.getDiscount() > 100) {
                throw new ApiException(
                        "Discount must be between 0 and 100"
                );
            }

            existingProduct.setDiscount(productDTO.getDiscount());
        }

        // Recalculate special price using the current price and discount.
        existingProduct.setSpecialPrice(
                existingProduct.getPrice()
                        - (existingProduct.getPrice()
                        * existingProduct.getDiscount() / 100)
        );

        Product updatedProduct = productRepository.save(existingProduct);

        // Synchronize the updated product price with customer carts.
        List<Cart> carts = cartRepository.findCartByProductId(productId);

        carts.forEach(cart ->
                cartService.updateProductInCarts(
                        cart.getCartId(),
                        productId
                )
        );

        return modelMapper.map(updatedProduct, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productID) {

        Product product = productRepository.findById(productID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "productId", productID
                ));

        List<Cart> carts = cartRepository.findCartByProductId(productID);

        carts.forEach(cart ->
                cartService.removeProductFromAnyCart(
                        cart.getCartId(),
                        productID
                )
        );

        productRepository.delete(product);

        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(
            Long productID,
            MultipartFile image
    ) throws IOException {

        Product product = productRepository.findById(productID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "productId", productID
                ));

        if (image == null || image.isEmpty()) {
            throw new ApiException("Image file cannot be empty");
        }

        String originalFileName = image.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.contains(".")) {
            throw new ApiException("Invalid image file");
        }

        String extension = originalFileName.substring(
                originalFileName.lastIndexOf(".")
        ).toLowerCase();

        if (!List.of(".jpg", ".jpeg", ".png", ".webp")
                .contains(extension)) {
            throw new ApiException("Only JPG, JPEG, PNG and WEBP images are allowed");
        }

        String fileName = uploadImage(path, image);

        product.setImage(fileName);

        Product updatedProduct = productRepository.save(product);

        return modelMapper.map(updatedProduct, ProductDTO.class);
    }

    private String uploadImage(String uploadPath, MultipartFile file)
            throws IOException {

        String originalFileName = file.getOriginalFilename();

        String extension = originalFileName.substring(
                originalFileName.lastIndexOf(".")
        ).toLowerCase();

        String imageName = UUID.randomUUID() + extension;

        Path directory = Paths.get(uploadPath);
        Files.createDirectories(directory);

        Path filePath = directory.resolve(imageName);

        Files.copy(file.getInputStream(), filePath);

        return imageName;
    }
}
