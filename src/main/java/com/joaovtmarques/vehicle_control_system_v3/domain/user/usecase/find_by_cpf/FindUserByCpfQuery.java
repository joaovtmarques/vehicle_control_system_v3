package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf;

import java.util.UUID;

public record FindUserByCpfQuery(UUID authenticatedUserId, String cpf) {
}