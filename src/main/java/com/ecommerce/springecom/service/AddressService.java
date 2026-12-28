package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.AddressDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;

public interface AddressService {

    AddressDTO createAddress(AddressDTO addressDTO);

    ResponseWrapper<AddressDTO> getAllAddresses(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String street, String buildingName, String city, String state, String country, String zipCode);

    AddressDTO getAddressById(Long addressId);

    ResponseWrapper<AddressDTO> getAddressesByUser(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String street, String buildingName, String city, String state, String country, String zipCode);

    AddressDTO updateAddress(Long addressId, AddressDTO addressDTO);

    AddressDTO deleteAddress(Long addressId);
}
