package com.example.userrole.api.impl;

import com.example.userrole.api.UserRoleServiceAPI;
import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.dto.UserRoleResponse;
import com.example.userrole.model.EntitlementType;
import com.example.userrole.model.Role;
import com.example.userrole.service.UserRoleService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Implementation of UserRoleServiceAPI that delegates to the underlying UserRoleService.
 * This provides a clean API for external modules while encapsulating the internal service logic.
 */
public class UserRoleServiceAPIImpl implements UserRoleServiceAPI {
    
    private final UserRoleService userRoleService;
    
    public UserRoleServiceAPIImpl(UserRoleService userRoleService) {
        if (userRoleService == null) {
            throw new IllegalArgumentException("UserRoleService cannot be null");
        }
        this.userRoleService = userRoleService;
    }
    
    @Override
    public UserRoleResponse getUserRoles(String username, String ibd, String productCode) {
        UserRoleRequest request = new UserRoleRequest(username, ibd, productCode);
        return userRoleService.getUserRoles(request);
    }
    
    @Override
    public UserRoleResponse getUserRoles(UserRoleRequest request) {
        return userRoleService.getUserRoles(request);
    }
    
    @Override
    public CompletableFuture<UserRoleResponse> getUserRolesAsync(String username, String ibd, String productCode) {
        UserRoleRequest request = new UserRoleRequest(username, ibd, productCode);
        return userRoleService.getUserRolesAsync(request);
    }
    
    @Override
    public CompletableFuture<UserRoleResponse> getUserRolesAsync(UserRoleRequest request) {
        return userRoleService.getUserRolesAsync(request);
    }
    
    @Override
    public UserRoleResponse refreshUserRoles(String username, String ibd, String productCode) {
        UserRoleRequest request = new UserRoleRequest(username, ibd, productCode);
        return userRoleService.refreshUserRoles(request);
    }
    
    @Override
    public UserRoleResponse refreshUserRoles(UserRoleRequest request) {
        return userRoleService.refreshUserRoles(request);
    }
    
    @Override
    public void invalidateUserRoles(String username, String ibd, String productCode) {
        UserRoleRequest request = new UserRoleRequest(username, ibd, productCode);
        userRoleService.invalidateUserRoles(request);
    }
    
    @Override
    public void invalidateUserRoles(UserRoleRequest request) {
        userRoleService.invalidateUserRoles(request);
    }
    
    @Override
    public boolean hasEntitlementCacheMap(String username, String ibd, String productCode) {
        UserRoleRequest request = new UserRoleRequest(username, ibd, productCode);
        return userRoleService.hasEntitlementCacheMap(request);
    }
    
    @Override
    public boolean hasEntitlementCacheMap(UserRoleRequest request) {
        return userRoleService.hasEntitlementCacheMap(request);
    }
    
    @Override
    public List<Role> getUserRolesByEntitlement(String username, String ibd, String productCode, 
                                               EntitlementType entitlementType) {
        try {
            UserRoleResponse response = getUserRoles(username, ibd, productCode);
            Map<EntitlementType, List<Role>> entitlements = response.entitlements();
            return entitlements.getOrDefault(entitlementType, Collections.emptyList());
        } catch (Exception e) {
            // Return empty list in case of any exception
            return Collections.emptyList();
        }
    }
    
    @Override
    public Map<EntitlementType, List<Role>> getAllUserEntitlements(String username, String ibd, String productCode) {
        try {
            UserRoleResponse response = getUserRoles(username, ibd, productCode);
            return response.entitlements();
        } catch (Exception e) {
            // Return empty map in case of any exception
            return Collections.emptyMap();
        }
    }
    
    @Override
    public int getTotalRoleCount(String username, String ibd, String productCode) {
        try {
            UserRoleResponse response = getUserRoles(username, ibd, productCode);
            return response.totalRoleCount() != null ? response.totalRoleCount() : 0;
        } catch (Exception e) {
            // Return 0 in case of any exception
            return 0;
        }
    }
    
    @Override
    public Object getCacheStatistics() {
        return userRoleService.getCacheStatistics();
    }
    
    @Override
    public boolean isHealthy() {
        try {
            userRoleService.getCacheStatistics();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}