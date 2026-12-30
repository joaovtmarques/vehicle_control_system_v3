package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.delete;

import java.util.UUID;

public record DeleteDocumentCommand(UUID documentId, UUID requesterAuthUserId, boolean hasAdminPrivileges) {
}
