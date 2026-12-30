package com.joaovtmarques.vehicle_control_system_v3.domain.document.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;

public interface DocumentRepository {
  Document save(Document document);

  Optional<Document> findById(UUID id);

  List<Document> findByUserId(UUID userId);

  List<Document> findByVehicleId(UUID vehicleId);

  void deleteById(UUID id);
}