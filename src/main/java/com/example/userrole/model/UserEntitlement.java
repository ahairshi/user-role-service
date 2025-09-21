package com.example.userrole.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UserEntitlement {
    private final String username;
    private final String ibd;
    private final String productCode;
    private final Map<EntitlementType, List<Role>> entitlements;
    private final Instant lastUpdated;
    private final Integer totalRoleCount;

    @JsonCreator
    public UserEntitlement(
        @JsonProperty("username") String username,
        @JsonProperty("ibd") String ibd,
        @JsonProperty("productCode") String productCode,
        @JsonProperty("entitlements") Map<EntitlementType, List<Role>> entitlements,
        @JsonProperty("lastUpdated") Instant lastUpdated,
        @JsonProperty("totalRoleCount") Integer totalRoleCount
    ) {
        this.username = username;
        this.ibd = ibd;
        this.productCode = productCode;
        this.entitlements = entitlements;
        this.lastUpdated = lastUpdated;
        this.totalRoleCount = totalRoleCount;
    }

    // Getters
    public String getUsername() { return username; }
    public String getIbd() { return ibd; }
    public String getProductCode() { return productCode; }
    public Map<EntitlementType, List<Role>> getEntitlements() { return entitlements; }
    public Instant getLastUpdated() { return lastUpdated; }
    public Integer getTotalRoleCount() { return totalRoleCount; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserEntitlement that = (UserEntitlement) o;
        return Objects.equals(username, that.username) && 
               Objects.equals(ibd, that.ibd) && 
               Objects.equals(productCode, that.productCode) && 
               Objects.equals(entitlements, that.entitlements) && 
               Objects.equals(lastUpdated, that.lastUpdated) && 
               Objects.equals(totalRoleCount, that.totalRoleCount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, ibd, productCode, entitlements, lastUpdated, totalRoleCount);
    }

    @Override
    public String toString() {
        return "UserEntitlement{" +
                "username='" + username + '\'' +
                ", ibd='" + ibd + '\'' +
                ", productCode='" + productCode + '\'' +
                ", entitlements=" + entitlements +
                ", lastUpdated=" + lastUpdated +
                ", totalRoleCount=" + totalRoleCount +
                '}';
    }
}