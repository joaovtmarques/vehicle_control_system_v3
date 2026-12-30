package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.find_all;

import java.util.List;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;

public interface ListBadgesUseCase {

  List<Badge> executeAll();

  List<Badge> executeByCreator(UUID createdByAuthUserId);

  List<Badge> executeDeletionRequests();

}
