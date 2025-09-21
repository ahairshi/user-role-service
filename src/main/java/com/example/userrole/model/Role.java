package com.example.userrole.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class Role {
    private final String roleId;
    private final String roleName;
    private final String description;
    private final boolean active;

    @JsonCreator
    public Role(
        @JsonProperty("roleId") String roleId,
        @JsonProperty("roleName") String roleName,
        @JsonProperty("description") String description,
        @JsonProperty("active") boolean active
    ) {
        this.roleId = roleId;
        this.roleName = roleName;
        this.description = description;
        this.active = active;
    }

    // Getters
    public String getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return active == role.active && 
               Objects.equals(roleId, role.roleId) && 
               Objects.equals(roleName, role.roleName) && 
               Objects.equals(description, role.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roleId, roleName, description, active);
    }

    @Override
    public String toString() {
        return "Role{" +
                "roleId='" + roleId + '\'' +
                ", roleName='" + roleName + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                '}';
    }
}