package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class APIResponse {
    @Schema(description = "Human-readable result message", example = "Cart updated successfully")
    private String message;

    @Schema(description = "Indicates whether the request succeeded", example = "true")
    private boolean status;
}
