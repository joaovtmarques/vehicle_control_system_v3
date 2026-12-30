package com.joaovtmarques.vehicle_control_system_v3.domain.document.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;

public class Document {

  private final UUID id;
  private final UUID userId;
  private final UUID vehicleId;
  private final DocumentType type;
  private final String fileName;
  private final String filePath;
  private final LocalDateTime uploadedAt;
  private final UUID uploadedByAuthUserId;

  private Document(
      UUID id,
      UUID userId,
      UUID vehicleId,
      DocumentType type,
      String fileName,
      String filePath,
      LocalDateTime uploadedAt,
      UUID uploadedByAuthUserId) {
    this.id = id;
    this.userId = userId;
    this.vehicleId = vehicleId;
    this.type = type;
    this.fileName = fileName;
    this.filePath = filePath;
    this.uploadedAt = uploadedAt;
    this.uploadedByAuthUserId = uploadedByAuthUserId;
  }

  public static Document create(
      UUID userId,
      UUID vehicleId,
      DocumentType type,
      String fileName,
      String filePath,
      UUID uploadedByAuthUserId) {
    if (userId == null) {
      throw new InvalidDocumentDataException("O ID do militar proprietário é obrigatório.");
    }
    if (type == null) {
      throw new InvalidDocumentDataException("O tipo de documento é obrigatório.");
    }
    if (type == DocumentType.CRLV && vehicleId == null) {
      throw new InvalidDocumentDataException("O ID do veículo é obrigatório para documentos do tipo CRLV.");
    }
    if (type == DocumentType.CNH && vehicleId != null) {
      throw new InvalidDocumentDataException("Documentos do tipo CNH não devem ser vinculados a um veículo.");
    }
    if (fileName == null || fileName.isBlank()) {
      throw new InvalidDocumentDataException("O nome do arquivo é obrigatório.");
    }
    if (filePath == null || filePath.isBlank()) {
      throw new InvalidDocumentDataException("O caminho do arquivo é obrigatório.");
    }
    if (uploadedByAuthUserId == null) {
      throw new InvalidDocumentDataException("O ID do operador responsável pelo upload é obrigatório.");
    }

    return new Document(
        null,
        userId,
        vehicleId,
        type,
        fileName.trim(),
        filePath.trim(),
        LocalDateTime.now(),
        uploadedByAuthUserId);
  }

  public static Document restore(
      UUID id,
      UUID userId,
      UUID vehicleId,
      DocumentType type,
      String fileName,
      String filePath,
      LocalDateTime uploadedAt,
      UUID uploadedByAuthUserId) {
    return new Document(id, userId, vehicleId, type, fileName, filePath, uploadedAt, uploadedByAuthUserId);
  }

  public UUID getId() {
    return id;
  }

  public UUID getUserId() {
    return userId;
  }

  public UUID getVehicleId() {
    return vehicleId;
  }

  public DocumentType getType() {
    return type;
  }

  public String getFileName() {
    return fileName;
  }

  public String getFilePath() {
    return filePath;
  }

  public LocalDateTime getUploadedAt() {
    return uploadedAt;
  }

  public UUID getUploadedByAuthUserId() {
    return uploadedByAuthUserId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    Document document = (Document) o;
    return Objects.equals(id, document.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}