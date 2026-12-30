package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create;

import java.util.UUID;

public record CreateBadgeCommand(
    UUID vehicleId,
    UUID userId,
    UUID createdByAuthUserId) {
}