package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.Address;
import com.project.ecommerce.model.User;
import com.project.ecommerce.payload.AddressDTO;
import com.project.ecommerce.repositories.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdressServiceImpl implements AddressService {

    private final ModelMapper modelMapper;
    private final AddressRepository addressRepository;

    @Override
    @Transactional
    public AddressDTO createAddress(AddressDTO addressDTO, User user) {

        Address address = new Address();

        // Explicitly copy fields. Never accept an address ID from the client.
        copyAddressFields(addressDTO, address);

        address.setAddressId(null);
        address.setUser(user);

        if (user.getAddresses() == null) {
            user.setAddresses(new ArrayList<>());
        }

        user.getAddresses().add(address);

        Address savedAddress = addressRepository.save(address);

        return modelMapper.map(savedAddress, AddressDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDTO> getAllAddresses(User user) {

        return user.getAddresses()
                .stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressDTO getAddressById(User user, Long addressId) {

        Address address = findAddressForUser(user, addressId);

        return modelMapper.map(address, AddressDTO.class);
    }

    @Override
    @Transactional
    public AddressDTO updateAddress(
            AddressDTO addressDTO,
            Long addressId,
            User user
    ) {

        Address address = findAddressForUser(user, addressId);

        // Update only permitted fields. Preserve ID and owner.
        copyAddressFields(addressDTO, address);

        Address updatedAddress = addressRepository.save(address);

        return modelMapper.map(updatedAddress, AddressDTO.class);
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId, User user) {

        Address address = findAddressForUser(user, addressId);

        addressRepository.delete(address);
        user.getAddresses().remove(address);
    }

    private Address findAddressForUser(User user, Long addressId) {

        return user.getAddresses()
                .stream()
                .filter(address -> address.getAddressId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address", "addressId", addressId
                ));
    }

    private void copyAddressFields(AddressDTO source, Address target) {

        target.setStreet(source.getStreet());
        target.setBuildingName(source.getBuildingName());
        target.setCity(source.getCity());
        target.setState(source.getState());
        target.setCountry(source.getCountry());
        target.setPincode(source.getPincode());
    }
}