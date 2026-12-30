package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.document;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDocumentRepository extends JpaRepository<DocumentJpaEntity, UUID> {
  List<DocumentJpaEntity> findByUserId(UUID userId);

  List<DocumentJpaEntity> findByVehicleId(UUID vehicleId);
}