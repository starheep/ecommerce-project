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
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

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

    @Override
    public CartDTO getCart(String emailId, Long cartId) {
        Cart cart = cartRepository.findCartByEmailAndCartId(emailId ,cartId);
        if(cart==null){
            throw new ResourceNotFoundException("Cart" , "cartId", cartId);
        }
        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        cart.getItems().forEach(c -> c.getProduct().setQuantity(c.getQuantity()));
        List<ProductDTO> productDTOS = cart.getItems().stream()
                .map(p->modelMapper.map(p.getProduct() , ProductDTO.class)).toList();
        cartDTO.setProducts(productDTOS);
        return cartDTO;
    }

    @Override
    @Transactional
    public CartDTO updateProductQuantityInCart(Long productId, Integer quantity) {
        String emailId = authUtil.loggedInEmail();
        Cart userCart = cartRepository.findCartByEmail(emailId);
        Long cartId = userCart.getCartId();
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()->new ResourceNotFoundException("Cart" , "cartId", cartId));
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product" , "productId", productId));
        if(product.getQuantity()==0){
            throw new ApiException("Product not available");
        }
        if(product.getQuantity()<quantity){
            throw new ApiException("Make order of Product" + product.getProductName());
        }
        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId , productId);
        if(cartItem!=null){
            throw new ApiException("Product is not available in the cart");
        }
        cartItem.setProductPrice(product.getSpecialPrice());
        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        cartItem.setDiscount(product.getDiscount());
        cart.setTotalPrice(cart.getTotalPrice()+(cartItem.getProductPrice()*quantity));
        cartRepository.save(cart);
        CartItem updatedCartItem = cartItemRepository.save(cartItem);
        if(updatedCartItem.getQuantity()==0){
            cartItemRepository.deleteById(updatedCartItem.getCartItemId());

        }
        CartDTO cartDTO = modelMapper.map(updatedCartItem, CartDTO.class);
        List<CartItem> cartItems = cart.getItems();
        Stream<ProductDTO> productDTOStream = cartItems.stream().map(items ->{
            ProductDTO dto = modelMapper.map(items.getProduct(), ProductDTO.class);
            return dto;
        });
        cartDTO.setProducts(productDTOStream.toList());
        return cartDTO;

    }

    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()->new ResourceNotFoundException("Cart" , "cartId", cartId));
        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId , productId);
        if(cartItem==null){
            throw new ResourceNotFoundException("Cart" , "cartId", cartId);
        }
        cart.setTotalPrice(cart.getTotalPrice()-(cartItem.getProductPrice()*cartItem.getQuantity()));
        cartItemRepository.deleteCartItemByProductIdAndCartId(cartId , productId);
        return "Product" + cartItem.getProduct().getProductName() + " remove from the cart !!!";
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()->new ResourceNotFoundException("Cart" , "cartId", cartId));
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product" , "productId", productId));
        CartItem cartItem =  cartItemRepository.findCartItemByProductIdAndCartId(cartId , productId);
        if(cartItem==null){
            throw new ApiException("Product not available");

        }
        double cartPrice = cart.getTotalPrice() -  (cartItem.getProductPrice()*cartItem.getQuantity());
        cartItem.setProductPrice(product.getSpecialPrice());
        cart.setTotalPrice(cartPrice +
                ((cartItem.getProductPrice()*cartItem.getQuantity())));
        cartItemRepository.save(cartItem);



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
