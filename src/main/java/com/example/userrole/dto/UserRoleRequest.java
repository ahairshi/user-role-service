package com.example.userrole.dto;

import jakarta.validation.constraints.NotBlank;

public record UserRoleRequest(
    @NotBlank(message = "Username is required")
    String username,
    
    @NotBlank(message = "IBD is required")
    String ibd,
    
    @NotBlank(message = "Product code is required")
    String productCode
) {
    
    /**
     * Creates a cache key from the user role request components
     */
    public String toCacheKey() {
        return String.join(":", username, ibd, productCode);
    }
}