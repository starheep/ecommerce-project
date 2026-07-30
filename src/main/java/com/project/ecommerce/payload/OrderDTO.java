package com.project.ecommerce.payload;

import com.project.ecommerce.model.Address;
import com.project.ecommerce.model.OrderItem;
import com.project.ecommerce.model.Payment;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long orderId;
    private String email;
    private List<OrderItemDTO> orderItems;

    private LocalDateTime orderDate;
    private Double totalPrice;
    private String orderStatus;
    private Long addressId;

    private PaymentDTO payment;


}
