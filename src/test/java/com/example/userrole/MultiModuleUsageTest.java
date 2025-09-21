package com.example.userrole;

import com.example.userrole.api.UserRoleServiceAPI;
import com.example.userrole.client.UserRoleServiceClient;
import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.dto.UserRoleResponse;
import com.example.userrole.model.EntitlementType;
import com.example.userrole.model.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test demonstrating how external modules would use the User Role Service.
 * This shows the getInstance pattern and various API usage scenarios.
 */
class MultiModuleUsageTest {
    
    private UserRoleServiceAPI roleService;
    
    @BeforeEach
    void setUp() {
        // Clean up any existing instances before each test
        UserRoleServiceClient.closeAllInstances();
    }
    
    @AfterEach
    void tearDown() {
        // Clean up instances after each test
        UserRoleServiceClient.closeAllInstances();
    }
    
    @Test
    void testBasicGetInstanceUsage() {
        // This is how external modules would get a service instance
        roleService = UserRoleServiceClient.getInstance();
        
        assertNotNull(roleService);
        assertTrue(roleService.isHealthy());
        
        // Test basic functionality
        UserRoleResponse response = roleService.getUserRoles("testuser", "TRADING", "EQUITIES");
        
        assertNotNull(response);
        assertNotNull(response.entitlements());
        assertTrue(response.totalRoleCount() > 0);
        assertEquals("testuser", response.username());
        assertEquals("TRADING", response.ibd());
        assertEquals("EQUITIES", response.productCode());
    }
    
    @Test
    void testGetInstanceWithoutRedis() {
        // External module using service without Redis
        roleService = UserRoleServiceClient.getInstanceWithoutRedis();
        
        assertNotNull(roleService);
        
        UserRoleResponse response = roleService.getUserRoles("testuser", "RESEARCH", "BONDS");
        
        assertNotNull(response);
        assertEquals("testuser", response.username());
        assertTrue(response.totalRoleCount() > 0);
    }
    
    @Test
    void testCustomRedisConfiguration() {
        // External module with custom Redis configuration
        roleService = UserRoleServiceClient.getInstance(
            "custom-instance", 
            "localhost", 
            6379
        );
        
        assertNotNull(roleService);
        
        UserRoleResponse response = roleService.getUserRoles(
            "testuser", "SALES", "DERIVATIVES"
        );
        
        assertNotNull(response);
        assertEquals("testuser", response.username());
    }
    
    @Test
    void testBuilderPattern() {
        // External module using builder pattern for complex configuration
        roleService = UserRoleServiceClient.builder()
            .instanceName("builder-test")
            .enableRedis(false)  // Disable Redis for this test
            .nearCacheMaxSize(500)
            .nearCacheTtlSeconds(180)
            .build();
        
        assertNotNull(roleService);
        
        UserRoleResponse response = roleService.getUserRoles("buildertestuser", "IT", "SYSTEMS");
        assertNotNull(response);
    }
    
    @Test
    void testAsyncOperations() throws Exception {
        roleService = UserRoleServiceClient.getInstance();
        
        // Test async operations
        CompletableFuture<UserRoleResponse> futureResponse = 
            roleService.getUserRolesAsync("asyncuser", "ASYNC", "TEST");
        
        assertNotNull(futureResponse);
        
        // Wait for completion and verify result
        UserRoleResponse response = futureResponse.get();
        assertNotNull(response);
        assertEquals("asyncuser", response.username());
        assertEquals("ASYNC", response.ibd());
    }
    
    @Test
    void testSpecificEntitlementOperations() {
        roleService = UserRoleServiceClient.getInstance();
        
        // Test getting specific entitlement types
        List<Role> allRoles = roleService.getUserRolesByEntitlement(
            "entitlementuser", "ENTITLE", "TEST", EntitlementType.ALL_ENTITLEMENT
        );
        
        assertNotNull(allRoles);
        assertFalse(allRoles.isEmpty());
        
        // Test getting all entitlements
        Map<EntitlementType, List<Role>> allEntitlements = 
            roleService.getAllUserEntitlements("entitlementuser", "ENTITLE", "TEST");
        
        assertNotNull(allEntitlements);
        assertFalse(allEntitlements.isEmpty());
        assertTrue(allEntitlements.containsKey(EntitlementType.ALL_ENTITLEMENT));
        
        // Test getting total role count
        int totalCount = roleService.getTotalRoleCount("entitlementuser", "ENTITLE", "TEST");
        assertTrue(totalCount > 0);
    }
    
    @Test
    void testCacheOperations() {
        roleService = UserRoleServiceClient.getInstance();
        
        String username = "cacheuser";
        String ibd = "CACHE";
        String product = "TEST";
        
        // Initial request - should create cache entry
        UserRoleResponse response1 = roleService.getUserRoles(username, ibd, product);
        assertNotNull(response1);
        
        // Check if cached
        boolean hasCached = roleService.hasEntitlementCacheMap(username, ibd, product);
        assertTrue(hasCached);
        
        // Refresh cache
        UserRoleResponse refreshed = roleService.refreshUserRoles(username, ibd, product);
        assertNotNull(refreshed);
        assertEquals(username, refreshed.username());
        
        // Invalidate cache
        roleService.invalidateUserRoles(username, ibd, product);
        
        // The service should still work (fetch from backend)
        UserRoleResponse response2 = roleService.getUserRoles(username, ibd, product);
        assertNotNull(response2);
    }
    
    @Test
    void testRequestObjectUsage() {
        roleService = UserRoleServiceClient.getInstance();
        
        // Test using request objects (alternative to individual parameters)
        UserRoleRequest request = new UserRoleRequest("requestuser", "REQUEST", "TEST");
        
        UserRoleResponse response = roleService.getUserRoles(request);
        assertNotNull(response);
        assertEquals("requestuser", response.username());
        
        // Test other methods with request objects
        boolean hasCached = roleService.hasEntitlementCacheMap(request);
        assertNotNull(Boolean.valueOf(hasCached));
        
        UserRoleResponse refreshed = roleService.refreshUserRoles(request);
        assertNotNull(refreshed);
        
        roleService.invalidateUserRoles(request); // Should not throw exception
    }
    
    @Test
    void testInstanceLifecycle() {
        // Test creating and closing instances
        assertEquals(0, UserRoleServiceClient.getInstanceCount());
        
        UserRoleServiceAPI service1 = UserRoleServiceClient.getInstance("lifecycle1");
        assertEquals(1, UserRoleServiceClient.getInstanceCount());
        
        UserRoleServiceAPI service2 = UserRoleServiceClient.getInstance("lifecycle2");
        assertEquals(2, UserRoleServiceClient.getInstanceCount());
        
        assertTrue(UserRoleServiceClient.hasInstance("lifecycle1"));
        assertTrue(UserRoleServiceClient.hasInstance("lifecycle2"));
        
        // Close specific instance
        UserRoleServiceClient.closeInstance("lifecycle1");
        assertEquals(1, UserRoleServiceClient.getInstanceCount());
        assertFalse(UserRoleServiceClient.hasInstance("lifecycle1"));
        assertTrue(UserRoleServiceClient.hasInstance("lifecycle2"));
        
        // Close all instances
        UserRoleServiceClient.closeAllInstances();
        assertEquals(0, UserRoleServiceClient.getInstanceCount());
        assertFalse(UserRoleServiceClient.hasInstance("lifecycle2"));
    }
}