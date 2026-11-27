package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update;

import java.util.UUID;

public record UpdateVehicleCommand(
                UUID id,
                UUID requesterAuthUserId,
                boolean hasAdminPrivileges,
                String licensePlate,
                String model,
                String color,
                String type) {
}