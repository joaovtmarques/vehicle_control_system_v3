package com.joaovtmarques.vehicle_control_system_v3.domain.badge.port;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;

public interface BadgeDocumentGeneratorPort {
  byte[] generateDocx(
      VehicleType vehicleType,
      String rankDescription,
      String warName,
      MilitaryOrganization militaryOrganization,
      Integer badgeNumber,
      String licensePlate);
}