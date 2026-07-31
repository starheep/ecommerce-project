package com.project.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long paymentId;

    @OneToOne(mappedBy = "payment" , cascade = CascadeType.ALL)
    private Order order;
    @NotBlank
    @Size(min = 1, max = 100)
    private String paymentType;
    private String pgPaymentId;
    private String pgPaymentStatus;
    private String pgResponseMessage;
    private String pgName;
    public Payment(String paymentType, String pgPaymentId , String pgPaymentStatus , String pgResponseMessage , String pgName ) {
        this.paymentType = paymentType;
        this.pgPaymentId = pgPaymentId;
        this.pgPaymentStatus = pgPaymentStatus;
        this.pgResponseMessage = pgResponseMessage;
        this.pgName = pgName;

    }
}
