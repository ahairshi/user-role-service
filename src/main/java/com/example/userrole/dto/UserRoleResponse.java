package com.example.userrole.dto;

import com.example.userrole.model.EntitlementType;
import com.example.userrole.model.Role;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserRoleResponse(
    String username,
    String ibd,
    String productCode,
    Map<EntitlementType, List<Role>> entitlements,
    Integer totalRoleCount,
    Instant lastUpdated,
    String source, // "cache" or "backend"
    Boolean fromCache
) {}