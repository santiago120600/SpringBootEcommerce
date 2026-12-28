package com.ecommerce.springecom.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Address;
import com.ecommerce.springecom.model.User;
import com.ecommerce.springecom.payload.AddressDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.repository.AddressRepository;
import com.ecommerce.springecom.repository.UserRepository;
import com.ecommerce.springecom.util.AuthUtil;
import com.ecommerce.springecom.util.PaginationValidator;
import com.ecommerce.springecom.util.SortUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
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
    public ResponseWrapper<AddressDTO> getAllAddresses(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String street, String buildingName, String city, String state, String country, String zipCode) {
        Specification<Address> spec = buildAddressSpecification(street, buildingName, city, state, country, zipCode);
        return getPaginatedAddresses(spec, pageNumber, pageSize, sortBy, sortOrder);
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
    public ResponseWrapper<AddressDTO> getAddressesByUser(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String street, String buildingName, String city, String state, String country, String zipCode) {
        Long userId = authUtil.loggedInUserId();
        Specification<Address> spec = buildAddressSpecification(street, buildingName, city, state, country, zipCode)
                .and((root, query, cb) -> {
                    query.distinct(true);
                    Join<Address, User> users = root.join("users");
                    return cb.equal(users.get("userId"), userId);
                });
        return getPaginatedAddresses(spec, pageNumber, pageSize, sortBy, sortOrder);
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

    private Specification<Address> buildAddressSpecification(String street, String buildingName, String city,
            String state, String country, String zipCode) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            addLikeFilter(predicates, root, cb, "street", street);
            addLikeFilter(predicates, root, cb, "buildingName", buildingName);
            addLikeFilter(predicates, root, cb, "city", city);
            addLikeFilter(predicates, root, cb, "state", state);
            addLikeFilter(predicates, root, cb, "country", country);
            addLikeFilter(predicates, root, cb, "zipCode", zipCode);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void addLikeFilter(List<Predicate> predicates, Root<Address> root,
            jakarta.persistence.criteria.CriteriaBuilder cb, String field, String value) {
        if (value != null && !value.isBlank()) {
            predicates.add(cb.like(cb.lower(root.<String>get(field)),
                    "%" + value.toLowerCase(Locale.ROOT) + "%"));
        }
    }

    private ResponseWrapper<AddressDTO> getPaginatedAddresses(Specification<Address> spec, Integer pageNumber, Integer pageSize,
            String sortBy, String sortOrder) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);
        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Address.class, sortBy, sortOrder);
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Address> addressPage = addressRepository.findAll(spec, pageDetails);
        List<Address> addresses = addressPage.getContent();
        if (addresses.isEmpty()) {
            throw new ResourceNotFoundException("Addresses", "pageNumber", pageNumber.longValue());
        }

        List<AddressDTO> addressDTOs = addresses.stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .toList();
        ResponseWrapper<AddressDTO> response = new ResponseWrapper<>();
        response.setContent(addressDTOs);
        response.setLastPage(addressPage.isLast());
        response.setPageNumber(addressPage.getNumber());
        response.setPageSize(addressPage.getSize());
        response.setTotalElements(addressPage.getTotalElements());
        response.setTotalPages(addressPage.getTotalPages());
        return response;
    }
}
