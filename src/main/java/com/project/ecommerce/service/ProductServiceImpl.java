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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartService cartService;


  @Value("${project.image}")
    private String path;
//
//    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository, ModelMapper modelMapper) {
//        this.productRepository = productRepository;
//        this.categoryRepository = categoryRepository;
//        this.modelMapper = modelMapper;
//    }


    @Override
    public ProductDTO addProduct(ProductDTO productDTO ,  Long CategoryID) {
        Category category = categoryRepository.findById(CategoryID).
                orElseThrow(()->new ResourceNotFoundException("Category" , "CategoryID", CategoryID.toString()));
        List<Product> products = category.getProducts();
        boolean isNotPresent = true;
        for(Product product: products){
            if(product.getProductName().equals(productDTO.getProductName())){
                isNotPresent = false;
                break;
            }
        }
        if(isNotPresent){
            Product product = modelMapper.map(productDTO , Product.class);
            product.setCategory(category);
            double specialPrice = product.getPrice() - ((product.getDiscount()*0.01) * product.getPrice());
            product.setImage("default.png");
            product.setSpecialPrice(specialPrice);
            Product product1 =  productRepository.save(product);
            return modelMapper.map(product1,ProductDTO.class);
        }
        else{
            throw new ApiException("Product already exists");
        }


    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber , Integer pageSize , String sortBy , String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber , pageSize , sort);
        Page<Product> page = productRepository.findAll(pageable);

        List<Product> products = page.getContent();
        if(products.isEmpty()){
            return new ProductResponse();
        }
        List<ProductDTO> productDTOS = products.stream().map(product ->
                modelMapper.map(product , ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setResponse(productDTOS);
        productResponse.setLastPage(page.isLast());
        productResponse.setTotalElements(page.getTotalElements());
        productResponse.setTotalPages(page.getTotalPages());
        productResponse.setPageNumber(page.getNumber());
        productResponse.setPageSize(page.getSize());

        return productResponse;

    }

    @Override
    public ProductResponse getProductsByCategory(Long categoryID , Integer pageNumber , Integer pageSize , String sortBy , String sortOrder) {
        Category category = categoryRepository.findById(categoryID).orElseThrow(()->new ResourceNotFoundException("Category" , "CategoryID", categoryID.toString()));
        Sort sort = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber , pageSize , sort);
        Page<Product> page = productRepository.findByCategory(category , pageable);

          List<Product> products = page.getContent();
//        List<Product> products = productRepository.findByCategory(category);
        List<ProductDTO> productDTOS = products.stream().map(product ->
                modelMapper.map(product , ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setResponse(productDTOS);
        productResponse.setLastPage(page.isLast());
        productResponse.setTotalElements(page.getTotalElements());
        productResponse.setTotalPages(page.getTotalPages());
        productResponse.setPageNumber(page.getNumber());
        productResponse.setPageSize(page.getSize());
        return productResponse;
    }

    @Override
    public ProductResponse getProductsByKeyword(String keyword , Integer pageNumber , Integer pageSize , String sortBy , String sortOrder) {

        Sort sort = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber , pageSize , sort);
        Page<Product> page = productRepository.findByProductNameLikeIgnoreCase('%' + keyword  + '%', pageable);

        List<Product> products = page.getContent();
//        List<Product> products = productRepository.findByProductNameLikeIgnoreCase('%' + keyword + '%');
        List<ProductDTO> productDTOS = products.stream().map(product ->
                modelMapper.map(product , ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setResponse(productDTOS);
        productResponse.setLastPage(page.isLast());
        productResponse.setTotalElements(page.getTotalElements());
        productResponse.setTotalPages(page.getTotalPages());
        productResponse.setPageNumber(page.getNumber());
        productResponse.setPageSize(page.getSize());
        return productResponse;
  }
    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {

        Product product = modelMapper.map(productDTO, Product.class);

        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "ProductID", productId.toString()));

        // Copy updated fields
        modelMapper.map(product, existingProduct);

        // Prevent changing the ID
        existingProduct.setProductId(productId);

        // Save updated product
        productRepository.save(existingProduct);

        // Find all carts containing this product
        List<Cart> carts = cartRepository.findCartByProductId(productId);

        // Convert carts to DTOs
        List<CartDTO> cartDTOs = carts.stream()
                .map(cart -> {
                    CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

                    List<ProductDTO> products = cart.getItems()
                            .stream()
                            .map(item -> modelMapper.map(item.getProduct(), ProductDTO.class))
                            .toList();

                    cartDTO.setProducts(products);

                    return cartDTO;
                })
                .toList();

        // Update each cart
        cartDTOs.forEach(cartDTO ->
                cartService.updateProductInCarts(cartDTO.getCartId(), productId));

        return modelMapper.map(existingProduct, ProductDTO.class);
    }



    @Override
    public ProductDTO deleteProduct(Long productID) {
        Product product = productRepository.findById(productID).orElseThrow(()->new ResourceNotFoundException("Product" , "ProductID", productID.toString()));
        List<Cart> carts = cartRepository.findCartByProductId(productID);
        carts.forEach(cart->cartService.deleteProductFromCart(cart.getCartId() , productID));
        productRepository.delete(product);
        return modelMapper.map(product,ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productID, MultipartFile image) throws IOException {
        Product product = productRepository.findById(productID).orElseThrow(()->new ResourceNotFoundException("Product" , "ProductID", productID.toString()));
//        String path = "images/";
        //This upload image method uploads any image on any path
        String fileName = uploadImage(path , image);
        product.setImage(fileName);
        productRepository.save(product);
        return modelMapper.map(product,ProductDTO.class);
    }

    private String uploadImage(String path, MultipartFile file) throws IOException {
        //file name of current original file
        String orignalFileName = file.getOriginalFilename();

        //generate a unique file name
        String randomID = UUID.randomUUID().toString();
        String image = randomID.concat(orignalFileName.substring(orignalFileName.lastIndexOf(".")));
        String filePath = path + File.separator + image;


        //check if file exist and create
        File folder = new File(path);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        //upload to server
        Files.copy(file.getInputStream() , Paths.get(filePath));

        //returning file name
        return image;

    }

}

