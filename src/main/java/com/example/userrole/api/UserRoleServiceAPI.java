package com.example.userrole.api;

import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.dto.UserRoleResponse;
import com.example.userrole.model.EntitlementType;
import com.example.userrole.model.Role;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Public API interface for User Role Service that can be used by other modules.
 * This interface provides a clean abstraction for external consumers.
 */
public interface UserRoleServiceAPI {
    
    /**
     * Gets user roles and entitlements synchronously
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @return UserRoleResponse containing roles and entitlements
     */
    UserRoleResponse getUserRoles(String username, String ibd, String productCode);
    
    /**
     * Gets user roles and entitlements using request object
     * @param request the user role request
     * @return UserRoleResponse containing roles and entitlements
     */
    UserRoleResponse getUserRoles(UserRoleRequest request);
    
    /**
     * Gets user roles and entitlements asynchronously
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @return CompletableFuture containing UserRoleResponse
     */
    CompletableFuture<UserRoleResponse> getUserRolesAsync(String username, String ibd, String productCode);
    
    /**
     * Gets user roles and entitlements asynchronously using request object
     * @param request the user role request
     * @return CompletableFuture containing UserRoleResponse
     */
    CompletableFuture<UserRoleResponse> getUserRolesAsync(UserRoleRequest request);
    
    /**
     * Refreshes user roles (forces cache refresh)
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @return UserRoleResponse with refreshed data
     */
    UserRoleResponse refreshUserRoles(String username, String ibd, String productCode);
    
    /**
     * Refreshes user roles using request object
     * @param request the user role request
     * @return UserRoleResponse with refreshed data
     */
    UserRoleResponse refreshUserRoles(UserRoleRequest request);
    
    /**
     * Invalidates cache for specific user
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     */
    void invalidateUserRoles(String username, String ibd, String productCode);
    
    /**
     * Invalidates cache using request object
     * @param request the user role request
     */
    void invalidateUserRoles(UserRoleRequest request);
    
    /**
     * Checks if user has cached entitlements
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @return true if entitlements exist in cache
     */
    boolean hasEntitlementCacheMap(String username, String ibd, String productCode);
    
    /**
     * Checks if user has cached entitlements using request object
     * @param request the user role request
     * @return true if entitlements exist in cache
     */
    boolean hasEntitlementCacheMap(UserRoleRequest request);
    
    /**
     * Gets specific entitlement type roles for user
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @param entitlementType the specific entitlement type
     * @return List of roles for the specified entitlement type
     */
    List<Role> getUserRolesByEntitlement(String username, String ibd, String productCode, 
                                        EntitlementType entitlementType);
    
    /**
     * Gets all entitlements as a map for user
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @return Map of entitlement types to roles
     */
    Map<EntitlementType, List<Role>> getAllUserEntitlements(String username, String ibd, String productCode);
    
    /**
     * Gets total role count for user
     * @param username the username
     * @param ibd the IBD (Investment Banking Division)
     * @param productCode the product code
     * @return total number of roles across all entitlements
     */
    int getTotalRoleCount(String username, String ibd, String productCode);
    
    /**
     * Gets cache statistics
     * @return cache statistics object
     */
    Object getCacheStatistics();
    
    /**
     * Health check method
     * @return true if service is healthy
     */
    boolean isHealthy();
}