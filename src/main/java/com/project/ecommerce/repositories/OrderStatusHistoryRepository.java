package com.project.ecommerce.repositories;

import com.project.ecommerce.model.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, Long> {

    List<OrderStatusHistory> findAllByOrder_OrderIdOrderByChangedAtAsc(
            Long orderId
    );
}
