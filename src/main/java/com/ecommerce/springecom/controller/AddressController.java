package com.ecommerce.springecom.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.springecom.payload.AddressDTO;
import com.ecommerce.springecom.service.AddressService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@Tag(name = "Addresses", description = "Endpoints for managing addresses")
@AllArgsConstructor
public class AddressController {

    private AddressService addressService;

    @PostMapping("/addresses")
    @Operation(summary = "Create address", description = "Creates a new address for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Address created successfully")
    })
    public ResponseEntity<AddressDTO> createAddress(@Valid @RequestBody AddressDTO addressDTO) {
        return new ResponseEntity<>(addressService.createAddress(addressDTO), HttpStatus.CREATED);
    }

    @GetMapping("/addresses")
    @Operation(summary = "Get all addresses", description = "Returns a list of all addresses")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Addresses retrieved successfully")
    })
    public ResponseEntity<List<AddressDTO>> getAllAddresses() {
        return new ResponseEntity<>(addressService.getAllAddresses(), HttpStatus.OK);
    }

    @GetMapping("/addresses/{addressId}")
    @Operation(summary = "Get address by ID", description = "Returns a single address by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Address retrieved successfully")
    })
    public ResponseEntity<AddressDTO> getAddressById(
            @Parameter(description = "Address ID") @PathVariable Long addressId) {
        return new ResponseEntity<>(addressService.getAddressById(addressId), HttpStatus.OK);
    }

    @GetMapping("/users/addresses")
    @Operation(summary = "Get user addresses", description = "Returns addresses for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User addresses retrieved successfully")
    })
    public ResponseEntity<List<AddressDTO>> getAddressbyUser() {
        return new ResponseEntity<>(addressService.getAddressesByUser(), HttpStatus.OK);
    }

    @PutMapping("/addresses/{addressId}")
    @Operation(summary = "Update address", description = "Updates an existing address by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Address updated successfully")
    })
    public ResponseEntity<AddressDTO> updateAddress(
            @Parameter(description = "Address ID") @PathVariable Long addressId,
            @Valid @RequestBody AddressDTO addressDTO) {
        return new ResponseEntity<>(addressService.updateAddress(addressId, addressDTO), HttpStatus.OK);
    }

    @DeleteMapping("/addresses/{addressId}")
    @Operation(summary = "Delete address", description = "Deletes an address by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Address deleted successfully")
    })
    public ResponseEntity<AddressDTO> deleteAddress(
            @Parameter(description = "Address ID") @PathVariable Long addressId) {
        return new ResponseEntity<>(addressService.deleteAddress(addressId), HttpStatus.OK);
    }
}
