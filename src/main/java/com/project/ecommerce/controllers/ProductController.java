package com.project.ecommerce.controllers;

import com.project.ecommerce.configuration.APPCONSTANTS;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.payload.ProductDTO;
import com.project.ecommerce.payload.ProductResponse;
import com.project.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/categories/{categoryId}/product")
    public ResponseEntity<ProductDTO> addProduct(@Valid @RequestBody ProductDTO productDTO ,
                                                 @PathVariable("categoryId") Long categoryID) {
        System.out.println("controller reached");
        ProductDTO response = productService.addProduct(productDTO , categoryID);
        return  new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam(defaultValue = APPCONSTANTS.PAGE_NUMBER , required = false) Integer pageNumber ,
            @RequestParam(defaultValue = APPCONSTANTS.PAGE_SIZE, required = false) Integer pageSize ,
            @RequestParam(defaultValue = APPCONSTANTS.SORT_PRODUCTS_BY , required = false) String sortBy ,
            @RequestParam(defaultValue = APPCONSTANTS.DIR , required = false) String dir

    ){
        ProductResponse productResponse = productService.getAllProducts(pageNumber , pageSize, sortBy, dir);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }
    @GetMapping("/public/{categoryID}/products")
    public ResponseEntity<ProductResponse> getProductByCategory(@PathVariable Long categoryID ,
                                                                @RequestParam(defaultValue = APPCONSTANTS.PAGE_NUMBER , required = false) Integer pageNumber ,
                                                                @RequestParam(defaultValue = APPCONSTANTS.PAGE_SIZE, required = false) Integer pageSize ,
                                                                @RequestParam(defaultValue = APPCONSTANTS.SORT_PRODUCTS_BY , required = false) String sortBy ,
                                                                @RequestParam(defaultValue = APPCONSTANTS.DIR , required = false) String dir
    ){
        ProductResponse productResponse = productService.getProductsByCategory(categoryID , pageNumber , pageSize, sortBy, dir);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);

    }
    @GetMapping("/public/products/keyword/{keyword}")
    public ResponseEntity<ProductResponse> getProductByKeyword(@PathVariable String keyword ,
                                                               @RequestParam(defaultValue = APPCONSTANTS.PAGE_NUMBER , required = false) Integer pageNumber ,
                                                               @RequestParam(defaultValue = APPCONSTANTS.PAGE_SIZE, required = false) Integer pageSize ,
                                                               @RequestParam(defaultValue = APPCONSTANTS.SORT_PRODUCTS_BY , required = false) String sortBy ,
                                                               @RequestParam(defaultValue = APPCONSTANTS.DIR , required = false) String dir){
        ProductResponse productResponse = productService.getProductsByKeyword(keyword , pageNumber , pageSize, sortBy, dir);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/products/{productID}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long productID, @Valid @RequestBody ProductDTO product){
        ProductDTO productDTO = productService.updateProduct(productID , product);
        return  new ResponseEntity<>(productDTO, HttpStatus.OK);

    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/product/{productID}")
    public ResponseEntity<ProductDTO> deleteProduct(@PathVariable Long productID){
        ProductDTO productDTO = productService.deleteProduct(productID);
        return  new ResponseEntity<>(productDTO, HttpStatus.OK);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/products/{productID}/image")
    public ResponseEntity<ProductDTO>  updateProductImage(@PathVariable Long productID,
                                                          @RequestParam("image") MultipartFile image) throws IOException {
        ProductDTO productDTO = productService.updateProductImage(productID , image);
        return new ResponseEntity<>(productDTO ,  HttpStatus.OK);

    }


}