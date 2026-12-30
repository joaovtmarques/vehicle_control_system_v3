package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.document;

import java.time.LocalDateTime;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.DocumentType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "documents")
public class DocumentJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "vehicle_id")
  private UUID vehicleId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private DocumentType type;

  @Column(name = "file_name", nullable = false)
  private String fileName;

  @Column(name = "file_path", nullable = false)
  private String filePath;

  @Column(name = "uploaded_at", nullable = false)
  private LocalDateTime uploadedAt;

  @Column(name = "uploaded_by_auth_user_id", nullable = false)
  private UUID uploadedByAuthUserId;

  public DocumentJpaEntity() {
  }

  public DocumentJpaEntity(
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
}