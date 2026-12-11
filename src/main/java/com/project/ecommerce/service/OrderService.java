
package com.project.ecommerce.service;

import com.project.ecommerce.payload.OrderDTO;
import com.project.ecommerce.payload.OrderStatusHistoryDTO;

import java.util.List;

public interface OrderService {

    OrderDTO placeOrder(
            String emailId,
            Long addressId,
            String paymentType,
            String pgName,
            String pgPaymentId,
            String pgPaymentStatus,
            String pgResponseMessage
    );

    List<OrderDTO> getUserOrders(String emailId);

    OrderDTO getUserOrderById(String emailId, Long orderId);

    OrderDTO updateOrderStatus(
            Long orderId,
            String newStatus,
            String adminEmail
    );

    List<OrderStatusHistoryDTO> getOrderStatusHistory(
            String emailId,
            Long orderId
    );
}
