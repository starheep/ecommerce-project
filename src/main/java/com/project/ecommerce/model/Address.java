package com.project.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long addressId;

    @NotBlank
    @Size(min = 1, max = 100)
    private String street;

    @NotBlank
    @Size(min = 1, max = 100)
    private String buildingName;

    @NotBlank
    @Size(min = 1, max = 100)
    private String city;

    @NotBlank
    @Size(min = 1, max = 100)
    private String state;

    @NotBlank
    @Size(min = 1, max = 100)
    private String country;

    @NotBlank
    @Size(min = 1, max = 100)
    private String pincode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public Address(
            String buildingName,
            String street,
            String city,
            String state,
            String country,
            String pincode
    ) {
        this.buildingName = buildingName;
        this.street = street;
        this.city = city;
        this.state = state;
        this.country = country;
        this.pincode = pincode;
    }
}