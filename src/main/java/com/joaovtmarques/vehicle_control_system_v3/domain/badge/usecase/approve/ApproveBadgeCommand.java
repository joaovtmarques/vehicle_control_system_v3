package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.approve;

import java.util.UUID;

public record ApproveBadgeCommand(UUID badgeId, UUID reviewedByAuthUserId, boolean isAdminOrMaster) {
}