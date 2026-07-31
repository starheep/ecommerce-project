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
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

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

    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        Cart cart =  createCart();
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product" , "productId", productId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(

          cart.getCartId() ,
                 productId
        );
        if(cartItem!=null){
            throw new ApiException("Product already exists");
        }
        if(product.getQuantity()==0){
            throw new ApiException("Product not available");
        }
        if(product.getQuantity()<quantity){
            throw new ApiException("Make order of Product" + product.getProductName());
        }
        CartItem newCartItem = new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setQuantity(quantity);
        newCartItem.setCart(cart);
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setProductPrice(product.getPrice());
        cartItemRepository.save(newCartItem);
        product.setQuantity(product.getQuantity() - quantity); //stock reduced when item added to the cart

        cart.setTotalPrice((product.getPrice()*quantity) + cart.getTotalPrice());
        cartRepository.save(cart);
        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        List<CartItem> cartItems = cart.getItems();
        Stream<ProductDTO> cartItemStream = cartItems.stream().map(item ->{
          ProductDTO map = modelMapper.map(item.getProduct(),ProductDTO.class);
          map.setQuantity(item.getQuantity());
          return map;
        });
        cartDTO.setProducts(cartItemStream.toList());
        return cartDTO;

    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();

        return carts.stream().map(cart -> {
            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

            List<ProductDTO> products = cart.getItems().stream()
                    .map(item -> {
                        ProductDTO dto = modelMapper.map(item.getProduct(), ProductDTO.class);
                        dto.setQuantity(item.getQuantity());
                        return dto;
                    })
                    .toList();

            cartDTO.setProducts(products);

            return cartDTO;
        }).toList();
    }

    private Cart createCart(){
        Cart cart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if(cart != null){
            return cart;
        }
        cart = new Cart();
        cart.setTotalPrice(0.00);
        cart.setUser(authUtil.loggedInUser());
        return cartRepository.save(cart);
    }
}
