package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.document;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;

public class DocumentPersistenceMapper {

  private DocumentPersistenceMapper() {
  }

  public static DocumentJpaEntity toEntity(Document document) {
    return new DocumentJpaEntity(
        document.getId(),
        document.getUserId(),
        document.getVehicleId(),
        document.getType(),
        document.getFileName(),
        document.getFilePath(),
        document.getUploadedAt(),
        document.getUploadedByAuthUserId());
  }

  public static Document toDomain(DocumentJpaEntity entity) {
    return Document.restore(
        entity.getId(),
        entity.getUserId(),
        entity.getVehicleId(),
        entity.getType(),
        entity.getFileName(),
        entity.getFilePath(),
        entity.getUploadedAt(),
        entity.getUploadedByAuthUserId());
  }
}