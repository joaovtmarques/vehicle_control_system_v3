package com.joaovtmarques.vehicle_control_system_v3.infra.security;

import java.util.UUID;

public record AuthenticatedUser(UUID authUserId, String role) {
  public boolean isAdminOrMaster() {
    return "ADMIN".equalsIgnoreCase(role) || "MASTER".equalsIgnoreCase(role);
  }
}