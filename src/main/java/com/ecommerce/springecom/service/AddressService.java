package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.AddressDTO;
import com.ecommerce.springecom.payload.AddressResponse;

public interface AddressService {

    AddressDTO createAddress(AddressDTO addressDTO);

    AddressResponse getAllAddresses(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String street, String buildingName, String city, String state, String country, String zipCode);

    AddressDTO getAddressById(Long addressId);

    AddressResponse getAddressesByUser(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String street, String buildingName, String city, String state, String country, String zipCode);

    AddressDTO updateAddress(Long addressId, AddressDTO addressDTO);

    AddressDTO deleteAddress(Long addressId);
}
