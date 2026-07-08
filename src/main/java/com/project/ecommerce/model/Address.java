package com.project.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "addresses")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int addressId;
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

    public Address(String buildingName, String street, String city, String state, String country, String pincode) {
        this.buildingName = buildingName;
        this.street = street;
        this.city = city;
        this.state = state;
        this.country = country;
        this.pincode = pincode;
    }

    @NotBlank
    @Size(min = 1, max = 100)
    private String pincode;
     @ToString.Exclude
    @ManyToMany(mappedBy = "addresses")
    private List<User> user = new ArrayList<>();
}
