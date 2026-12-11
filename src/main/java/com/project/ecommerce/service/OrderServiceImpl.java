
package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ApiException;
import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.*;
import com.project.ecommerce.payload.*;
import com.project.ecommerce.repositories.*;

import lombok.RequiredArgsConstructor;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public OrderDTO placeOrder(
            String emailId,
            Long addressId,
            String paymentType,
            String pgName,
            String pgPaymentId,
            String pgPaymentStatus,
            String pgResponseMessage
    ) {

        // 1. Validate payment type
        if (paymentType == null || paymentType.isBlank()) {
            throw new ApiException("Payment type is required");
        }

        String normalizedPaymentType = paymentType.trim().toUpperCase();

        if (!normalizedPaymentType.equals("RAZORPAY")
                && !normalizedPaymentType.equals("COD")) {
            throw new ApiException("Unsupported payment type");
        }

        // 2. Find the logged-in user's cart
        Cart cart = cartRepository.findCartByEmail(emailId);

        if (cart == null || cart.getItems() == null
                || cart.getItems().isEmpty()) {
            throw new ApiException("Cart is empty");
        }

        // 3. Verify address ownership
        Address address = addressRepository
                .findByAddressIdAndUser_Email(addressId, emailId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address", "addressId", addressId
                ));

        // 4. Copy cart items
        List<CartItem> cartItems = new ArrayList<>(cart.getItems());

        // 5. Lock products and validate stock
        List<Product> lockedProducts = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findByIdForUpdate(
                            cartItem.getProduct().getProductId()
                    )
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product",
                            "productId",
                            cartItem.getProduct().getProductId()
                    ));

            if (cartItem.getQuantity() == null
                    || cartItem.getQuantity() <= 0) {
                throw new ApiException("Invalid product quantity");
            }

            if (product.getQuantity() == null
                    || product.getQuantity() < cartItem.getQuantity()) {
                throw new ApiException(
                        "Insufficient stock for " + product.getProductName()
                );
            }

            lockedProducts.add(product);
        }

        // 6. Calculate total price
        double totalPrice = 0.0;

        for (CartItem item : cartItems) {
            totalPrice += item.getProductPrice() * item.getQuantity();
        }

        if (totalPrice <= 0) {
            throw new ApiException("Invalid order amount");
        }

        // 7. Generate mock payment references
        String mockOrderId = "MOCK_ORDER_" + UUID.randomUUID();

        String finalPaymentId;
        String finalPaymentStatus;
        String finalResponseMessage;

        if (normalizedPaymentType.equals("RAZORPAY")) {

            finalPaymentId = "MOCK_PAYMENT_" + UUID.randomUUID();
            finalPaymentStatus = "SUCCESS";
            finalResponseMessage =
                    "Mock Razorpay payment completed successfully";

        } else {

            finalPaymentId = null;
            finalPaymentStatus = "PENDING";
            finalResponseMessage = "Cash on Delivery selected";
        }

        // 8. Create payment record
        Payment payment = new Payment(
                normalizedPaymentType,
                mockOrderId,
                finalPaymentId,
                finalPaymentStatus,
                finalResponseMessage,
                normalizedPaymentType.equals("RAZORPAY")
                        ? "MOCK_RAZORPAY"
                        : "COD"
        );

        payment = paymentRepository.save(payment);

        // 9. Create order
        Order order = new Order();

        order.setEmail(emailId);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalPrice(totalPrice);

        String initialStatus =
                normalizedPaymentType.equals("RAZORPAY")
                        ? "ORDER_PLACED"
                        : "ORDER_PLACED_COD";

        order.setOrderStatus(initialStatus);
        order.setAddress(address);
        order.setPayment(payment);

        Order savedOrder = orderRepository.save(order);

        // 10. Save initial order status history
        OrderStatusHistory initialHistory = new OrderStatusHistory();

        initialHistory.setOrder(savedOrder);
        initialHistory.setPreviousStatus("NONE");
        initialHistory.setNewStatus(initialStatus);
        initialHistory.setChangedAt(LocalDateTime.now());
        initialHistory.setChangedBy(emailId);

        orderStatusHistoryRepository.save(initialHistory);

        // 11. Create order items and reduce inventory
        List<OrderItem> orderItems = new ArrayList<>();

        for (int i = 0; i < cartItems.size(); i++) {

            CartItem cartItem = cartItems.get(i);
            Product product = lockedProducts.get(i);

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setOrderedProductPrice(
                    cartItem.getProductPrice()
            );
            orderItem.setOrder(savedOrder);

            orderItems.add(orderItem);

            product.setQuantity(
                    product.getQuantity() - cartItem.getQuantity()
            );
        }

        productRepository.saveAll(lockedProducts);

        orderItems = orderItemRepository.saveAll(orderItems);

        // 12. Clear cart
        cart.getItems().clear();
        cart.setTotalPrice(0.0);

        cartRepository.save(cart);

        // 13. Prepare response
        OrderDTO orderDTO = convertToOrderDTO(savedOrder);

        orderDTO.setOrderItems(new ArrayList<>());

        for (OrderItem orderItem : orderItems) {

            orderDTO.getOrderItems().add(
                    convertToOrderItemDTO(orderItem)
            );
        }

        orderDTO.setAddressId(addressId);

        return orderDTO;
    }

    // Get all orders belonging to the logged-in user
    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrders(String emailId) {

        List<Order> orders =
                orderRepository.findAllByEmailOrderByOrderDateDesc(emailId);

        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            orderDTOs.add(convertToOrderDTO(order));
        }

        return orderDTOs;
    }

    // Get one order, only if it belongs to the logged-in user
    @Override
    @Transactional(readOnly = true)
    public OrderDTO getUserOrderById(String emailId, Long orderId) {

        Order order = orderRepository
                .findByOrderIdAndEmail(orderId, emailId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order", "orderId", orderId
                ));

        return convertToOrderDTO(order);
    }

    // Admin: Update order status and record history
    @Override
    @Transactional
    public OrderDTO updateOrderStatus(
            Long orderId,
            String newStatus,
            String adminEmail
    ) {

        if (newStatus == null || newStatus.isBlank()) {
            throw new ApiException("Order status is required");
        }

        String requestedStatus = newStatus.trim().toUpperCase();

        List<String> allowedStatuses = List.of(
                "PROCESSING",
                "SHIPPED",
                "OUT_FOR_DELIVERY",
                "DELIVERED",
                "CANCELLED"
        );

        if (!allowedStatuses.contains(requestedStatus)) {
            throw new ApiException("Invalid order status");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order", "orderId", orderId
                ));

        String currentStatus = order.getOrderStatus();

        if (currentStatus == null) {
            throw new ApiException("Current order status is invalid");
        }

        boolean validTransition = switch (currentStatus) {

            case "ORDER_PLACED", "ORDER_PLACED_COD" ->
                    requestedStatus.equals("PROCESSING")
                            || requestedStatus.equals("CANCELLED");

            case "PROCESSING" ->
                    requestedStatus.equals("SHIPPED")
                            || requestedStatus.equals("CANCELLED");

            case "SHIPPED" ->
                    requestedStatus.equals("OUT_FOR_DELIVERY");

            case "OUT_FOR_DELIVERY" ->
                    requestedStatus.equals("DELIVERED");

            default -> false;
        };

        if (!validTransition) {
            throw new ApiException(
                    "Invalid order status transition: "
                            + currentStatus + " -> " + requestedStatus
            );
        }

        // Update current order status
        order.setOrderStatus(requestedStatus);

        Order updatedOrder = orderRepository.save(order);

        // Save status history
        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrder(updatedOrder);
        history.setPreviousStatus(currentStatus);
        history.setNewStatus(requestedStatus);
        history.setChangedAt(LocalDateTime.now());
        history.setChangedBy(adminEmail);

        orderStatusHistoryRepository.save(history);

        return convertToOrderDTO(updatedOrder);
    }

    // Customer: Get status history for their own order
    @Override
    @Transactional(readOnly = true)
    public List<OrderStatusHistoryDTO> getOrderStatusHistory(
            String emailId,
            Long orderId
    ) {

        // Verify order ownership
        orderRepository.findByOrderIdAndEmail(orderId, emailId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order", "orderId", orderId
                ));

        List<OrderStatusHistory> historyRecords =
                orderStatusHistoryRepository
                        .findAllByOrder_OrderIdOrderByChangedAtAsc(orderId);

        List<OrderStatusHistoryDTO> historyDTOs = new ArrayList<>();

        for (OrderStatusHistory history : historyRecords) {

            OrderStatusHistoryDTO dto = new OrderStatusHistoryDTO();

            dto.setHistoryId(history.getHistoryId());
            dto.setPreviousStatus(history.getPreviousStatus());
            dto.setNewStatus(history.getNewStatus());
            dto.setChangedAt(history.getChangedAt());
            dto.setChangedBy(history.getChangedBy());

            historyDTOs.add(dto);
        }

        return historyDTOs;
    }

    // Convert Order entity to OrderDTO
    private OrderDTO convertToOrderDTO(Order order) {

        OrderDTO dto = new OrderDTO();

        dto.setOrderId(order.getOrderId());
        dto.setEmail(order.getEmail());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setOrderStatus(order.getOrderStatus());

        if (order.getAddress() != null) {
            dto.setAddressId(order.getAddress().getAddressId());
        }

        if (order.getPayment() != null) {
            dto.setPayment(
                    modelMapper.map(order.getPayment(), PaymentDTO.class)
            );
        }

        List<OrderItemDTO> itemDTOs = new ArrayList<>();

        if (order.getOrderItems() != null) {

            for (OrderItem item : order.getOrderItems()) {
                itemDTOs.add(convertToOrderItemDTO(item));
            }
        }

        dto.setOrderItems(itemDTOs);

        return dto;
    }

    // Convert OrderItem entity to OrderItemDTO
    private OrderItemDTO convertToOrderItemDTO(OrderItem item) {

        OrderItemDTO dto = new OrderItemDTO();

        dto.setOrderItemId(item.getOrderItemId());
        dto.setQuantity(item.getQuantity());
        dto.setDiscount(item.getDiscount());
        dto.setOrderedProductPrice(item.getOrderedProductPrice());

        if (item.getProduct() != null) {

            dto.setProduct(
                    modelMapper.map(item.getProduct(), ProductDTO.class)
            );
        }

        return dto;
    }
}
