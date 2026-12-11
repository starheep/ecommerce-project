package com.project.ecommerce.payload;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderStatusHistoryDTO {

    private Long historyId;
    private String previousStatus;
    private String newStatus;
    private LocalDateTime changedAt;
    private String changedBy;
}
