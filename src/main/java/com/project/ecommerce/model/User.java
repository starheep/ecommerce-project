package com.project.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@Table(name = "users" ,
uniqueConstraints = {
        @UniqueConstraint(columnNames = "username") ,
        @UniqueConstraint(columnNames = "email")

})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="user_id")
    private Long userId;
    @NotBlank
    @Size(min = 3, max = 20)
    @Column(name = "username")
    private String username;
    @NotBlank
    @Column(name = "password")
    @Size(min = 3, max = 20)
    private String password;
    @NotBlank
    @Email
    @Column(name="email")
    private String email;

    public User(String email, String password, String username) {
        this.email = email;
        this.password = password;
        this.username = username;
    }
    @Getter
    @Setter
    @ManyToMany(fetch = FetchType.EAGER , cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "user_role" ,
    joinColumns = @JoinColumn(name = "user_id") ,
    inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @ToString.Exclude
    @OneToMany(mappedBy = "user" , cascade = {CascadeType.MERGE , CascadeType.PERSIST} , orphanRemoval = true)
    private Set<Product> products = new HashSet<>();

    @ToString.Exclude
    @OneToOne(mappedBy = "user" , cascade = {CascadeType.MERGE , CascadeType.PERSIST} , orphanRemoval = true)
    private Cart cart;

     @Getter @Setter
     @ManyToMany(cascade = {CascadeType.PERSIST , CascadeType.MERGE})
    @JoinTable(name="user_address" ,
    joinColumns = @JoinColumn(name = "user_id"),
    inverseJoinColumns = @JoinColumn(name="address_id")
    )
    private List<Address> addresses = new ArrayList<>();
}
