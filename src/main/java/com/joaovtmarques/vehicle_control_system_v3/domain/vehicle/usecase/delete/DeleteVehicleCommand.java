package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete;

import java.util.UUID;

public record DeleteVehicleCommand(
    UUID vehicleId,
    UUID requesterAuthUserId,
    boolean hasAdminPrivileges) {
}