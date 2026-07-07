package com.project.ecommerce.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long ProductId;
    private String ProductName;
    private String ProductDescription;
    private Integer quantity;
    private Double price;
    private Double discount;
    private String image;
    private Double specialPrice;
}
