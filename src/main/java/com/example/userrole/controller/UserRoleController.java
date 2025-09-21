package com.example.userrole.controller;

import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.dto.UserRoleResponse;
import com.example.userrole.service.UserRoleService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/user-roles")
public class UserRoleController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserRoleController.class);
    
    private final UserRoleService userRoleService;
    
    public UserRoleController(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }
    
    /**
     * Get user roles and entitlements
     */
    @PostMapping("/entitlements")
    public ResponseEntity<UserRoleResponse> getUserRoles(@Valid @RequestBody UserRoleRequest request) {
        logger.info("Getting user roles for request: {}", request);
        
        try {
            UserRoleResponse response = userRoleService.getUserRoles(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error getting user roles for request: {}", request, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get user roles asynchronously
     */
    @PostMapping("/entitlements/async")
    public CompletableFuture<ResponseEntity<UserRoleResponse>> getUserRolesAsync(@Valid @RequestBody UserRoleRequest request) {
        logger.info("Getting user roles asynchronously for request: {}", request);
        
        return userRoleService.getUserRolesAsync(request)
            .thenApply(ResponseEntity::ok)
            .exceptionally(throwable -> {
                logger.error("Error getting user roles asynchronously for request: {}", request, throwable);
                return ResponseEntity.internalServerError().build();
            });
    }
    
    /**
     * Get user roles via GET with query parameters
     */
    @GetMapping("/entitlements")
    public ResponseEntity<UserRoleResponse> getUserRolesByParams(
        @RequestParam("username") String username,
        @RequestParam("ibd") String ibd,
        @RequestParam("productCode") String productCode
    ) {
        UserRoleRequest request = new UserRoleRequest(username, ibd, productCode);
        logger.info("Getting user roles via GET for request: {}", request);
        
        try {
            UserRoleResponse response = userRoleService.getUserRoles(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error getting user roles for request: {}", request, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Refresh user roles (force cache refresh)
     */
    @PostMapping("/entitlements/refresh")
    public ResponseEntity<UserRoleResponse> refreshUserRoles(@Valid @RequestBody UserRoleRequest request) {
        logger.info("Refreshing user roles for request: {}", request);
        
        try {
            UserRoleResponse response = userRoleService.refreshUserRoles(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error refreshing user roles for request: {}", request, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Invalidate cache for specific user
     */
    @DeleteMapping("/entitlements/cache")
    public ResponseEntity<Void> invalidateUserRoles(@Valid @RequestBody UserRoleRequest request) {
        logger.info("Invalidating user roles cache for request: {}", request);
        
        try {
            userRoleService.invalidateUserRoles(request);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error invalidating user roles cache for request: {}", request, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Check if user has cached entitlements
     */
    @PostMapping("/entitlements/exists")
    public ResponseEntity<Boolean> hasEntitlementCacheMap(@Valid @RequestBody UserRoleRequest request) {
        logger.debug("Checking if entitlement cache exists for request: {}", request);
        
        try {
            boolean exists = userRoleService.hasEntitlementCacheMap(request);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            logger.error("Error checking entitlement cache existence for request: {}", request, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get cache statistics and health status
     */
    @GetMapping("/cache/stats")
    public ResponseEntity<UserRoleService.CacheStatistics> getCacheStatistics() {
        logger.debug("Getting cache statistics");
        
        try {
            UserRoleService.CacheStatistics stats = userRoleService.getCacheStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Error getting cache statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}