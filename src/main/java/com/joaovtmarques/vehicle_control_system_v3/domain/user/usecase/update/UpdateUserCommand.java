package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update;

import java.util.UUID;

public record UpdateUserCommand(
        UUID userId,
        String name,
        String warName,
        String rank,
        String militaryOrganization) {
}