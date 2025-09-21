package com.example.userrole;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("no-redis") // Use no-redis profile for tests to avoid Redis dependency
class UserRoleServiceApplicationTests {

    @Test
    void contextLoads() {
        // Basic test to ensure Spring context loads successfully
    }
}