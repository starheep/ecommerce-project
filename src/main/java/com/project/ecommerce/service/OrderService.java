package com.project.ecommerce.service;

import com.project.ecommerce.payload.OrderDTO;
import jakarta.transaction.Transactional;

public interface OrderService {
    @Transactional
    OrderDTO placeOrder(String emailId, Long addressId, String paymentType, String pgName, String pgPaymentId, String pgPaymentStatus, String pgResponseMessage);
}
