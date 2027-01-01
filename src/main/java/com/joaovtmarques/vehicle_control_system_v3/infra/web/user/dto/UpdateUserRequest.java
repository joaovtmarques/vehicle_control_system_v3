package com.joaovtmarques.vehicle_control_system_v3.infra.web.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @NotBlank(message = "O nome é obrigatório.") @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.") String name,

    @NotBlank(message = "O nome de guerra é obrigatório.") @Size(max = 50, message = "O nome de guerra deve ter no máximo 50 caracteres.") String warName,

    @NotBlank(message = "O posto/graduação é obrigatório.") String rank,

    @NotBlank(message = "A OM/Subunidade é obrigatória.") String militaryOrganization) {
}