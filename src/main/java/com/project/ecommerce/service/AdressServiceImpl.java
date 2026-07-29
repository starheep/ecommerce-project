package com.project.ecommerce.service;

import com.project.ecommerce.exceptions.ResourceNotFoundException;
import com.project.ecommerce.model.Address;
import com.project.ecommerce.model.User;
import com.project.ecommerce.payload.AddressDTO;
import com.project.ecommerce.repositories.AddressRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdressServiceImpl implements AddressService {
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    AddressRepository addressRepository;
    @Override
    public AddressDTO createAddress(AddressDTO addressDTO, User user) {
        Address address = modelMapper.map(addressDTO, Address.class);
        List<Address> addresses = user.getAddresses();
        addresses.add(address);
        user.setAddresses(addresses);
        address.setUser(user);
        addressRepository.save(address);
        return modelMapper.map(address, AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAllAddresses(User user) {

        List<Address> addresses = user.getAddresses();
       List<AddressDTO> result = addresses.stream().map(address -> modelMapper.map(address, AddressDTO.class)).toList();
        return result;
    }

    @Override
    public AddressDTO getAddressById(User user, Long addressId) {
        List<Address> addresses = user.getAddresses();
        for(Address address : addresses){
            if(address.getAddressId().equals(addressId)){
                return modelMapper.map(address, AddressDTO.class);
            }
        }
        throw new ResourceNotFoundException("Address", "addressId", addressId);
    }

    @Override
    public AddressDTO updateAddress(AddressDTO addressDTO, Long addressId , User user) {
        List<Address> addresses = user.getAddresses();
        for(Address address : addresses){
            if(address.getAddressId().equals(addressId)){
                modelMapper.map(addressDTO, address);
                addressRepository.save(address);
                return modelMapper.map(address, AddressDTO.class);

            }
        }
            throw new ResourceNotFoundException("Address", "addressId", addressId);

    }

    @Override
    public void deleteAddress(Long addressId, User user) {
        for (Address address : user.getAddresses()) {
            if (address.getAddressId().equals(addressId)) {

                addressRepository.delete(address);
                return;
            }
        }

        throw new ResourceNotFoundException("Address", "addressId", addressId);
    }


}
