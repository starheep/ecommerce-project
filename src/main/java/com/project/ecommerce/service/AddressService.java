package com.project.ecommerce.service;

import com.project.ecommerce.model.User;
import com.project.ecommerce.payload.AddressDTO;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.List;


public interface AddressService {
    AddressDTO createAddress(AddressDTO addressDTO, User user);

    List<AddressDTO> getAllAddresses(User user);

    AddressDTO getAddressById(User user, Long addressId);

    AddressDTO updateAddress(@Valid AddressDTO addressDTO, Long addressId , User user);

    void deleteAddress(Long addressId, User user);
}
