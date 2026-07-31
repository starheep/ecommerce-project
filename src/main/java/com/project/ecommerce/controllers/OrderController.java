package com.project.ecommerce.controllers;

import com.project.ecommerce.payload.OrderDTO;
import com.project.ecommerce.payload.OrderRequestDTO;
import com.project.ecommerce.service.OrderService;
import com.project.ecommerce.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private AuthUtil authUtil;

    @PostMapping("/order/user/payment/{paymentType}")
    public ResponseEntity<OrderDTO> orderProducts(@PathVariable String paymentType ,
                                                  @RequestBody OrderRequestDTO orderDTO){
        String emailId = authUtil.loggedInEmail();
        OrderDTO order = orderService.placeOrder(
                emailId  ,
                orderDTO.getAddressId() ,
                paymentType ,
                orderDTO.getPgName() ,
                orderDTO.getPgPaymentId() ,
                orderDTO.getPgPaymentStatus() ,
                orderDTO.getPgResponseMessage()
 );
        return new ResponseEntity<>(order, HttpStatus.CREATED);


    }
}
