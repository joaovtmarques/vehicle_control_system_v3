package com.joaovtmarques.vehicle_control_system_v3.infra.web.user.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotNull(message = "O ID do usuário de autenticação é obrigatório.") UUID authUserId,

    @NotBlank(message = "O nome é obrigatório.") @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.") String name,

    @NotBlank(message = "O nome de guerra é obrigatório.") String warName,

    @NotBlank(message = "O posto/graduação é obrigatório.") String rank,

    @NotBlank(message = "O CPF é obrigatório.") String cpf,

    @NotBlank(message = "A OM/Subunidade é obrigatória.") String militaryOrganization) {
}