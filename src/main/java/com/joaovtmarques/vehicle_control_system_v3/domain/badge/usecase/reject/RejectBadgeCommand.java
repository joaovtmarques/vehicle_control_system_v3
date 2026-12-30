package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject;

import java.util.UUID;

public record RejectBadgeCommand(UUID badgeId, UUID reviewedByAuthUserId, String reason, boolean isAdminOrMaster) {
}