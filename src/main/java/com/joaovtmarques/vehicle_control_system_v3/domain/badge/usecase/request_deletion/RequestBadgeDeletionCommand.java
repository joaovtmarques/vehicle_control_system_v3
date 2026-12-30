package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion;

import java.util.UUID;

public record RequestBadgeDeletionCommand(
    UUID badgeId,
    UUID requesterAuthUserId,
    String reason,
    boolean isAdminOrMaster) {
}