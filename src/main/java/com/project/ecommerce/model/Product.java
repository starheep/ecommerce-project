package com.project.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
@ToString
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long productId;
    @NotBlank
    private String productName;
    @NotBlank
    private String productDescription;
    private Integer quantity;
    private double price;
    private double discount;
    private String image;
    private double specialPrice;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
    @ManyToOne
    @JoinColumn(name="seller_id")
    private User user;
    @OneToMany(mappedBy = "product" , cascade = {CascadeType.PERSIST  , CascadeType.MERGE} , fetch = FetchType.EAGER )
    private List<CartItem> products = new ArrayList<>();
}
