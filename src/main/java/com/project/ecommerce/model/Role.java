package com.project.ecommerce.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Integer roleId;



    @Enumerated(EnumType.STRING)
    @Column(name = "role_name")
    private AppRole roleName;
    public Role(AppRole roleName) {
        this.roleName = roleName;
    }

}
