package com.project.ecommerce.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderStatusUpdateRequestDTO {

    @NotBlank(message = "Order status is required")
    private String orderStatus;
}
