package com.ecommerce.springecom.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id")
    private Long addressId;

    @NotBlank
    @Size(min = 3, max = 100, message = "Street must be between 3 and 100 characters")
    @Column(name = "street")
    private String street;

    @NotBlank
    @Size(min = 3, max = 100, message = "Building name must be between 3 and 100 characters")
    @Column(name = "building_name")
    private String buildingName;

    @NotBlank
    @Size(min = 3, max = 100, message = "City must be between 3 and 100 characters")
    @Column(name = "city")
    private String city;

    @NotBlank
    @Size(min = 3, max = 100, message = "State must be between 3 and 100 characters")
    @Column(name = "state")
    private String state;

    @NotBlank
    @Size(min = 3, max = 100, message = "Country must be between 3 and 100 characters")
    @Column(name = "country")
    private String country;

    @NotBlank
    @Size(min = 3, max = 20, message = "Zip code must be between 3 and 20 characters")
    @Column(name = "zip_code")
    private String zipCode;

    @ToString.Exclude
    @ManyToMany(mappedBy = "addresses")
    private List<User> users = new ArrayList<>();

    public Address(
            String street,
            String buildingName,
            String city,
            String state,
            String country,
            String zipCode) {
        this.street = street;
        this.buildingName = buildingName;
        this.city = city;
        this.state = state;
        this.country = country;
        this.zipCode = zipCode;
    }

}
