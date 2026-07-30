package com.project.ecommerce.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO {
    private Long addressId;
    private String paymentType;
    private String pgName;
    private String pgPaymentId;
    private String pgPaymentStatus;
    private String pgResponseMessage;

}
