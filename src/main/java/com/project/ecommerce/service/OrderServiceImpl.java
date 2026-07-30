package com.project.ecommerce.service;

import com.project.ecommerce.model.Cart;
import com.project.ecommerce.payload.OrderDTO;
import com.project.ecommerce.repositories.CartRepository;
import com.project.ecommerce.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CartRepository cartRepository;
    @Override
    @Transactional
    public OrderDTO placeOrder(String emailId, Long addressId, String paymentType,
                               String pgName, String pgPaymentId, String pgPaymentStatus,
                               String pgResponseMessage) {
      Cart cart = cartRepository.findCartByEmail(emailId);
      if(cart==null){
          throw new RuntimeException("Cart not found");
      }
    }
}
