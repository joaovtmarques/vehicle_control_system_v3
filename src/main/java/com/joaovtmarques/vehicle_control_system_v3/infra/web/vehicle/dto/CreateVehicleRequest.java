package com.joaovtmarques.vehicle_control_system_v3.infra.web.vehicle.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateVehicleRequest(
    @NotNull(message = "O ID do militar proprietário é obrigatório.") UUID userId,

    @NotBlank(message = "A placa é obrigatória.") @Size(min = 7, max = 8, message = "A placa deve ter entre 7 e 8 caracteres.") String licensePlate,

    @NotBlank(message = "O modelo é obrigatório.") @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres.") String model,

    @NotBlank(message = "O tipo do veículo é obrigatório.") String type,

    @NotBlank(message = "A cor é obrigatória.") @Size(max = 40, message = "A cor deve ter no máximo 40 caracteres.") String color) {
}