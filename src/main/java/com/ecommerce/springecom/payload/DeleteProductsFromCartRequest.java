package com.ecommerce.springecom.payload;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteProductsFromCartRequest {
    @NotEmpty(message = "At least one productId is required")
    private List<@NotNull(message = "ProductId is required") @Positive(message = "ProductId must be greater than zero") Long> productIds;
}
