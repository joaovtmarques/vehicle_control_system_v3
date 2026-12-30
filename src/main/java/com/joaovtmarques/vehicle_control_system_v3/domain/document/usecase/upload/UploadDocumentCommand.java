package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload;

import java.util.UUID;

public record UploadDocumentCommand(
    UUID userId,
    UUID vehicleId,
    String type,
    String fileName,
    byte[] content,
    UUID uploadedByAuthUserId,
    boolean hasAdminPrivileges) {
}