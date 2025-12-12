package com.dpardo.strike.domain;

import java.util.Set;

public class AppSession {
    private int userId;
    private String username;
    private String fullName;
    private String ipAddress;
    private long createdAt;

    // Roles y UI cacheados para evitar ir a Postgres
    private Set<String> roles;
    private Set<String> uiAccessComponents;

    public AppSession(int userId, String username, String fullName, String ipAddress, Set<String> roles, Set<String> uiAccessComponents) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.ipAddress = ipAddress;
        this.roles = roles;
        this.uiAccessComponents = uiAccessComponents;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters necesarios para que la App funcione
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Set<String> getRoles() { return roles; }
    public Set<String> getUiAccessComponents() { return uiAccessComponents; }

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    // Verifica si tiene acceso a un componente visual (ej: "adminBorderPane")
    public boolean hasAccessToUi(String componentCode) {
        return uiAccessComponents != null && uiAccessComponents.contains(componentCode);
    }
}