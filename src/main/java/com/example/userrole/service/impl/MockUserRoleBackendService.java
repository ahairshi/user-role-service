package com.example.userrole.service.impl;

import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.model.EntitlementType;
import com.example.userrole.model.Role;
import com.example.userrole.model.UserEntitlement;
import com.example.userrole.service.UserRoleBackendService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mock implementation of UserRoleBackendService for demonstration purposes.
 * In a real implementation, this would fetch data from a database, external API, etc.
 */
@Service
public class MockUserRoleBackendService implements UserRoleBackendService {
    
    private static final Logger logger = LoggerFactory.getLogger(MockUserRoleBackendService.class);
    
    @Override
    public UserEntitlement fetchUserEntitlement(UserRoleRequest request) {
        logger.info("Fetching user entitlement from backend for: {}", request);
        
        // Simulate some processing time
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 500));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return createMockUserEntitlement(request);
    }
    
    @Override
    public CompletableFuture<UserEntitlement> fetchUserEntitlementAsync(UserRoleRequest request) {
        return CompletableFuture.supplyAsync(() -> fetchUserEntitlement(request));
    }
    
    @Override
    public boolean isHealthy() {
        return true; // Mock implementation is always healthy
    }
    
    private UserEntitlement createMockUserEntitlement(UserRoleRequest request) {
        Map<EntitlementType, List<Role>> entitlements = new HashMap<>();
        
        // Create mock roles for each entitlement type
        entitlements.put(EntitlementType.ALL_ENTITLEMENT, Arrays.asList(
            new Role("ROLE_USER", "Standard User", "Basic user access", true),
            new Role("ROLE_VIEWER", "Data Viewer", "View-only access to data", true)
        ));
        
        entitlements.put(EntitlementType.NPNX_ENTITLEMENT, Arrays.asList(
            new Role("NPNX_TRADER", "NPNX Trading Role", "Trading access for NPNX products", true),
            new Role("NPNX_ANALYST", "NPNX Analyst", "Analysis access for NPNX data", true)
        ));
        
        entitlements.put(EntitlementType.ASDS_ENTITLEMENT, Arrays.asList(
            new Role("ASDS_ADMIN", "ASDS Administrator", "Administrative access to ASDS", true),
            new Role("ASDS_OPERATOR", "ASDS Operator", "Operational access to ASDS", true),
            new Role("ASDS_READONLY", "ASDS Read Only", "Read-only access to ASDS", true)
        ));
        
        // Calculate total role count
        int totalRoles = entitlements.values().stream()
            .mapToInt(List::size)
            .sum();
        
        return new UserEntitlement(
            request.username(),
            request.ibd(),
            request.productCode(),
            entitlements,
            Instant.now(),
            totalRoles
        );
    }
}