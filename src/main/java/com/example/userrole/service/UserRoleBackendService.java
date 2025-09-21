package com.example.userrole.service;

import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.model.UserEntitlement;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for backend service that fetches user roles and entitlements
 * from the actual data source (database, external service, etc.)
 */
public interface UserRoleBackendService {
    
    /**
     * Fetches user entitlements from the backend system
     * @param request the user role request containing username, IBD, and product code
     * @return UserEntitlement containing all role information
     */
    UserEntitlement fetchUserEntitlement(UserRoleRequest request);
    
    /**
     * Asynchronously fetches user entitlements from the backend system
     * @param request the user role request containing username, IBD, and product code
     * @return CompletableFuture containing UserEntitlement
     */
    CompletableFuture<UserEntitlement> fetchUserEntitlementAsync(UserRoleRequest request);
    
    /**
     * Health check for the backend service
     * @return true if backend is healthy, false otherwise
     */
    boolean isHealthy();
}