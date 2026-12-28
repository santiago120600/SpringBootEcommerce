package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AddressDTO {
    @Schema(description = "Unique identifier of the address", example = "1")
    private Long addressId;

    @Schema(description = "Street address", example = "123 Main Street")
    @NotBlank(message = "Street is required")
    @Size(min = 3, max = 100, message = "Street must be between 3 and 100 characters")
    private String street;

    @Schema(description = "Building name", example = "santiago Residence")
    @NotBlank(message = "Building name is required")
    @Size(min = 3, max = 100, message = "Building name must be between 3 and 100 characters")
    private String buildingName;

    @Schema(description = "City", example = "Austin")
    @NotBlank(message = "City is required")
    @Size(min = 3, max = 100, message = "City must be between 3 and 100 characters")
    private String city;

    @Schema(description = "State or province", example = "Texas")
    @NotBlank(message = "State is required")
    @Size(min = 3, max = 100, message = "State must be between 3 and 100 characters")
    private String state;

    @Schema(description = "Country", example = "United States")
    @NotBlank(message = "Country is required")
    @Size(min = 3, max = 100, message = "Country must be between 3 and 100 characters")
    private String country;

    @Schema(description = "Postal or ZIP code", example = "78701")
    @NotBlank(message = "Zip code is required")
    @Size(min = 3, max = 20, message = "Zip code must be between 3 and 20 characters")
    private String zipCode;
}
