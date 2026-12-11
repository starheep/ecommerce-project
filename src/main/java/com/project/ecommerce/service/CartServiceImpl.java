package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ApiException;
import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.Cart;
import com.project.ecommerce.model.CartItem;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.payload.CartDTO;
import com.project.ecommerce.payload.ProductDTO;
import com.project.ecommerce.repositories.CartItemRepository;
import com.project.ecommerce.repositories.CartRepository;
import com.project.ecommerce.repositories.ProductRepository;
import com.project.ecommerce.util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ModelMapper modelMapper;

    // Add a product or increase its existing cart quantity.
    @Override
    @Transactional
    public CartDTO addProductToCart(Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ApiException("Quantity must be greater than zero");
        }

        Cart cart = createCart();

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "productId", productId
                ));

        if (product.getQuantity() == null || product.getQuantity() <= 0) {
            throw new ApiException("Product not available");
        }

        CartItem cartItem =
                cartItemRepository.findCartItemByProductIdAndCartId(
                        cart.getCartId(), productId
                );

        int currentQuantity = cartItem == null ? 0 : cartItem.getQuantity();
        int newQuantity = currentQuantity + quantity;

        if (newQuantity > product.getQuantity()) {
            throw new ApiException(
                    "Only " + product.getQuantity()
                            + " units are currently available"
            );
        }

        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
        } else {
            cartItem.setQuantity(newQuantity);
        }

        cartItem.setDiscount(product.getDiscount());
        cartItem.setProductPrice(getSellingPrice(product));

        cartItemRepository.save(cartItem);

        // Stock is NOT reduced when adding a product to the cart.
        recalculateCartTotal(cart);

        cartRepository.save(cart);

        return convertToCartDTO(cart);
    }

    // This method should be exposed only to administrators.
    @Override
    @Transactional
    public List<CartDTO> getAllCarts() {

        return cartRepository.findAll()
                .stream()
                .map(this::convertToCartDTO)
                .toList();
    }

    @Override
    @Transactional
    public CartDTO getCart(String emailId, Long cartId) {

        Cart cart = cartRepository.findCartByEmailAndCartId(
                emailId, cartId
        );

        if (cart == null) {
            throw new ResourceNotFoundException(
                    "Cart", "cartId", cartId
            );
        }

        return convertToCartDTO(cart);
    }

    // Controller sends +1 for increase and -1 for decrease.
    @Override
    @Transactional
    public CartDTO updateProductQuantityInCart(
            Long productId, Integer quantity) {

        if (quantity == null || (quantity != 1 && quantity != -1)) {
            throw new ApiException("Invalid quantity operation");
        }

        String emailId = authUtil.loggedInEmail();

        Cart cart = cartRepository.findCartByEmail(emailId);

        if (cart == null) {
            throw new ResourceNotFoundException(
                    "Cart", "user", emailId
            );
        }

        CartItem cartItem =
                cartItemRepository.findCartItemByProductIdAndCartId(
                        cart.getCartId(), productId
                );

        if (cartItem == null) {
            throw new ApiException("Product is not available in the cart");
        }

        Product product = cartItem.getProduct();

        int updatedQuantity = cartItem.getQuantity() + quantity;

        // Remove the item when its quantity becomes zero.
        if (updatedQuantity <= 0) {

            cart.getItems().removeIf(item ->
                    item.getCartItemId().equals(cartItem.getCartItemId())
            );

            cartItemRepository.delete(cartItem);

        } else {

            // Check stock only when increasing quantity.
            if (quantity > 0) {

                if (product.getQuantity() == null
                        || updatedQuantity > product.getQuantity()) {

                    throw new ApiException(
                            "Only " + product.getQuantity()
                                    + " units are currently available"
                    );
                }
            }

            cartItem.setQuantity(updatedQuantity);
            cartItem.setProductPrice(getSellingPrice(product));
            cartItem.setDiscount(product.getDiscount());

            cartItemRepository.save(cartItem);
        }

        recalculateCartTotal(cart);
        cartRepository.save(cart);

        return convertToCartDTO(cart);
    }

    // Remove a complete product from the logged-in user's cart.
    @Override
    @Transactional
    public String deleteProductFromCart(Long cartId, Long productId) {

        String emailId = authUtil.loggedInEmail();

        Cart cart = cartRepository.findCartByEmailAndCartId(
                emailId, cartId
        );

        if (cart == null) {
            throw new ResourceNotFoundException(
                    "Cart", "cartId", cartId
            );
        }

        CartItem cartItem =
                cartItemRepository.findCartItemByProductIdAndCartId(
                        cartId, productId
                );

        if (cartItem == null) {
            throw new ResourceNotFoundException(
                    "CartItem", "productId", productId
            );
        }

        String productName = cartItem.getProduct().getProductName();

        cart.getItems().removeIf(item ->
                item.getCartItemId().equals(cartItem.getCartItemId())
        );

        cartItemRepository.delete(cartItem);

        recalculateCartTotal(cart);
        cartRepository.save(cart);

        return "Product " + productName + " removed from the cart!";
    }

    // Internal operation: remove a product from any customer's cart
    // when an administrator deletes that product.
    @Override
    @Transactional
    public void removeProductFromAnyCart(Long cartId, Long productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart", "cartId", cartId
                ));

        CartItem cartItem =
                cartItemRepository.findCartItemByProductIdAndCartId(
                        cartId, productId
                );

        if (cartItem == null) {
            return;
        }

        cart.getItems().removeIf(item ->
                item.getCartItemId().equals(cartItem.getCartItemId())
        );

        // Cart uses orphanRemoval = true, so removing from the
        // collection automatically deletes the CartItem.
        recalculateCartTotal(cart);
        cartRepository.save(cart);
    }


    // Recalculate the price when a product's selling price changes.
    @Override
    @Transactional
    public void updateProductInCarts(Long cartId, Long productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart", "cartId", cartId
                ));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "productId", productId
                ));

        CartItem cartItem =
                cartItemRepository.findCartItemByProductIdAndCartId(
                        cartId, productId
                );

        if (cartItem == null) {
            throw new ApiException("Product not available in the cart");
        }

        cartItem.setProductPrice(getSellingPrice(product));
        cartItem.setDiscount(product.getDiscount());

        cartItemRepository.save(cartItem);

        recalculateCartTotal(cart);
        cartRepository.save(cart);
    }

    // Create a cart for the logged-in user if one does not exist.
    private Cart createCart() {

        Cart cart = cartRepository.findCartByEmail(
                authUtil.loggedInEmail()
        );

        if (cart != null) {
            return cart;
        }

        cart = new Cart();
        cart.setTotalPrice(0.0);
        cart.setUser(authUtil.loggedInUser());

        return cartRepository.save(cart);
    }

    // Use discounted price when available.
    private double getSellingPrice(Product product) {

        if (product.getSpecialPrice() > 0) {
            return product.getSpecialPrice();
        }

        if (product.getPrice() <= 0) {
            throw new ApiException("Product has an invalid selling price");
        }

        return product.getPrice();
    }

    // Always calculate total from the actual cart items.
    private void recalculateCartTotal(Cart cart) {

        double total = cart.getItems()
                .stream()
                .mapToDouble(item ->
                        item.getProductPrice() * item.getQuantity()
                )
                .sum();

        cart.setTotalPrice(total);
    }

    // Convert cart entity to the existing frontend response structure.
    private CartDTO convertToCartDTO(Cart cart) {

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<ProductDTO> products = cart.getItems()
                .stream()
                .map(item -> {

                    ProductDTO productDTO = modelMapper.map(
                            item.getProduct(), ProductDTO.class
                    );

                    // In the existing CartDTO structure, quantity
                    // represents the quantity in the cart.
                    productDTO.setQuantity(item.getQuantity());

                    return productDTO;
                })
                .toList();

        cartDTO.setProducts(products);

        return cartDTO;
    }
}