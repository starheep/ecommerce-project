package com.project.ecommerce.repositories;

import com.project.ecommerce.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    Address getAddressByAddressId(Long addressId);

    // Finds an address only if it belongs to the specified user.
    Optional<Address> findByAddressIdAndUser_Email(
            Long addressId,
            String email
    );
}