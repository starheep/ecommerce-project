package com.project.ecommerce.repositories;

import com.project.ecommerce.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {
            "orderItems",
            "orderItems.product",
            "payment",
            "address"
    })
    List<Order> findAllByEmailOrderByOrderDateDesc(String email);

    @EntityGraph(attributePaths = {
            "orderItems",
            "orderItems.product",
            "payment",
            "address"
    })
    Optional<Order> findByOrderIdAndEmail(Long orderId, String email);
}
