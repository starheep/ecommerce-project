package com.project.ecommerce.controllers;

import com.project.ecommerce.model.Cart;
import com.project.ecommerce.payload.CartDTO;
import com.project.ecommerce.repositories.CartRepository;
import com.project.ecommerce.service.CartService;
import com.project.ecommerce.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.Callable;

@RestController
@RequestMapping("/api")
public class CartController {
    @Autowired
    private CartService cartService;
    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private CartRepository cartRepository;

    @PostMapping("/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> addProductToCart(@PathVariable Long productId,
                                                    @PathVariable Integer quantity){
       CartDTO cartDTO = cartService.addProductToCart(productId , quantity);
       return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.CREATED);

    }
    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getAllCarts(){
        List<CartDTO> cartDTOS = cartService.getAllCarts();
        return new ResponseEntity<List<CartDTO>>(cartDTOS, HttpStatus.OK);

    }
    @GetMapping("/carts/user/cart")
    public ResponseEntity<CartDTO> getCartById(){
        String emailId = authUtil.loggedInEmail();
        Cart cart = cartRepository.findCartByEmail(emailId);
        Long cartId = cart.getCartId();
        CartDTO cartDTO = cartService.getCart(emailId , cartId);
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }
    @PutMapping("/cart/products/{productId}/quantity/{operation}")
    public ResponseEntity<CartDTO> updateProductQuantity(@PathVariable Long productId,
                                                         @PathVariable String operation){
                CartDTO cartDTO =      cartService.updateProductQuantityInCart(productId ,
                              operation.equalsIgnoreCase("delete")?-1:1);
                return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }
    @DeleteMapping("/carts/{cartId}/product/{productId}")
    public ResponseEntity<String> deleteProductFromCart(@PathVariable Long cartId ,
                                                        @PathVariable Long productId){
       String status = cartService.deleteProductFromCart(cartId , productId);
       return new ResponseEntity<String>(status, HttpStatus.OK);

    }
}
