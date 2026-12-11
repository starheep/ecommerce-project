package com.project.ecommerce.controllers;

import com.project.ecommerce.payload.AddressDTO;
import com.project.ecommerce.service.AddressService;
import com.project.ecommerce.model.User;
import com.project.ecommerce.util.AuthUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressController {
     @Autowired
     AuthUtil authUtil;
     @Autowired
     AddressService addressService;

     @PostMapping("/addresses")
  public ResponseEntity<AddressDTO> createAddress(@Valid @RequestBody AddressDTO addressDTO){
      User user = authUtil.loggedInUser();
      AddressDTO savedAddressDTO = addressService.createAddress(addressDTO , user);
      return new  ResponseEntity<>(savedAddressDTO, HttpStatus.CREATED);

  }
  @GetMapping("/addresses")
  public ResponseEntity<List<AddressDTO>> getAllAddresses(){
         User user = authUtil.loggedInUser();
         List<AddressDTO> addresses = addressService.getAllAddresses(user);
         return new ResponseEntity<>(addresses, HttpStatus.OK);

  }
    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> getAllAddresses(@PathVariable Long addressId){
        User user = authUtil.loggedInUser();
        AddressDTO address = addressService.getAddressById(user , addressId);
        return new ResponseEntity<>(address, HttpStatus.OK);
    }
    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO>  updateAddress(@Valid @RequestBody AddressDTO addressDTO, @PathVariable Long addressId){
        User user = authUtil.loggedInUser();
         AddressDTO address = addressService.updateAddress(addressDTO , addressId , user);
         return new ResponseEntity<>(address, HttpStatus.OK);
    }
    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<String> deleteAddress(@PathVariable Long addressId) {

        User user = authUtil.loggedInUser();

        addressService.deleteAddress(addressId, user);

        return ResponseEntity.ok("Address deleted successfully");
    }
}
