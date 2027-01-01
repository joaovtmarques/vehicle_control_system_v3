package com.joaovtmarques.vehicle_control_system_v3.infra.web.badge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReasonRequest(
    @NotBlank(message = "O motivo é obrigatório.") @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.") String reason) {
}