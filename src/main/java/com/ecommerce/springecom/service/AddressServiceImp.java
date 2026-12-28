package com.ecommerce.springecom.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Address;
import com.ecommerce.springecom.model.User;
import com.ecommerce.springecom.payload.AddressDTO;
import com.ecommerce.springecom.repository.AddressRepository;
import com.ecommerce.springecom.repository.UserRepository;
import com.ecommerce.springecom.util.AuthUtil;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AddressServiceImp implements AddressService {

    private AddressRepository addressRepository;

    private UserRepository userRepository;

    private ModelMapper modelMapper;

    private AuthUtil authUtil;

    @Override
    @Transactional
    public AddressDTO createAddress(AddressDTO addressDTO) {
        Address address = modelMapper.map(addressDTO, Address.class);
        address.setAddressId(null);
        Address savedAddress = addressRepository.save(address);

        User user = authUtil.loggedInUser();
        user.getAddresses().add(savedAddress);
        userRepository.save(user);

        return modelMapper.map(savedAddress, AddressDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDTO> getAllAddresses() {
        return addressRepository.findAll().stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressDTO getAddressById(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));
        return modelMapper.map(address, AddressDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDTO> getAddressesByUser() {
        return authUtil.loggedInUser().getAddresses().stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public AddressDTO updateAddress(Long addressId, AddressDTO addressDTO) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));
        address.setStreet(addressDTO.getStreet());
        address.setBuildingName(addressDTO.getBuildingName());
        address.setCity(addressDTO.getCity());
        address.setState(addressDTO.getState());
        address.setCountry(addressDTO.getCountry());
        address.setZipCode(addressDTO.getZipCode());
        Address savedAddress = addressRepository.save(address);
        return modelMapper.map(savedAddress, AddressDTO.class);
    }

    @Override
    @Transactional
    public AddressDTO deleteAddress(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        // Addresses are shared through the user_addresses join table, so detach first.
        List<User> users = userRepository.findAll();
        users.forEach(user -> user.getAddresses().removeIf(a -> a.getAddressId().equals(addressId)));
        userRepository.saveAll(users);

        addressRepository.delete(address);
        return modelMapper.map(address, AddressDTO.class);
    }
}
