package com.joaovtmarques.vehicle_control_system_v3.infra.web.badge.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record CreateBadgeRequest(
    @NotNull(message = "O ID do veículo é obrigatório.") UUID vehicleId,

    @NotNull(message = "O ID do militar proprietário é obrigatório.") UUID userId) {
}