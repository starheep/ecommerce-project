
package com.project.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @OneToOne(mappedBy = "payment")
    private Order order;

    @NotBlank
    @Size(min = 1, max = 100)
    private String paymentType;

    @Column(unique = true)
    private String pgOrderId;

    @Column(unique = true)
    private String pgPaymentId;

    private String pgPaymentStatus;

    private String pgResponseMessage;

    private String pgName;

    public Payment(
            String paymentType,
            String pgOrderId,
            String pgPaymentId,
            String pgPaymentStatus,
            String pgResponseMessage,
            String pgName
    ) {
        this.paymentType = paymentType;
        this.pgOrderId = pgOrderId;
        this.pgPaymentId = pgPaymentId;
        this.pgPaymentStatus = pgPaymentStatus;
        this.pgResponseMessage = pgResponseMessage;
        this.pgName = pgName;
    }
}
