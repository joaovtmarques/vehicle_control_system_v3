package com.joaovtmarques.vehicle_control_system_v3.domain.badge.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeDataException;

public class Badge {

  private final UUID id;
  private final UUID vehicleId;
  private final UUID userId;
  private final UUID createdByAuthUserId;
  private BadgeStatus status;
  private final Integer badgeNumber;
  private String rejectionReason;
  private boolean deletionRequested;
  private String deletionRequestReason;
  private UUID reviewedByAuthUserId;
  private LocalDateTime reviewedAt;
  private final LocalDateTime createdAt;

  private Badge(
      UUID id,
      UUID vehicleId,
      UUID userId,
      UUID createdByAuthUserId,
      Integer badgeNumber,
      BadgeStatus status,
      String rejectionReason,
      boolean deletionRequested,
      String deletionRequestReason,
      UUID reviewedByAuthUserId,
      LocalDateTime reviewedAt,
      LocalDateTime createdAt) {
    this.id = id;
    this.vehicleId = vehicleId;
    this.userId = userId;
    this.createdByAuthUserId = createdByAuthUserId;
    this.status = status;
    this.badgeNumber = badgeNumber;
    this.rejectionReason = rejectionReason;
    this.deletionRequested = deletionRequested;
    this.deletionRequestReason = deletionRequestReason;
    this.reviewedByAuthUserId = reviewedByAuthUserId;
    this.reviewedAt = reviewedAt;
    this.createdAt = createdAt;
  }

  public static Badge create(UUID vehicleId, UUID userId, UUID createdByAuthUserId, Integer badgeNumber) {
    if (vehicleId == null) {
      throw new InvalidBadgeDataException("O ID do veículo é obrigatório.");
    }
    if (userId == null) {
      throw new InvalidBadgeDataException("O ID do militar proprietário é obrigatório.");
    }
    if (createdByAuthUserId == null) {
      throw new InvalidBadgeDataException("O ID do operador responsável pela criação é obrigatório.");
    }
    if (badgeNumber == null || badgeNumber < 1) {
      throw new InvalidBadgeDataException("O número de ordem do selo deve ser maior que zero.");
    }

    return new Badge(
        null,
        vehicleId,
        userId,
        createdByAuthUserId,
        badgeNumber,
        BadgeStatus.PENDING,
        null,
        false,
        null,
        null,
        null,
        LocalDateTime.now());
  }

  public static Badge restore(
      UUID id,
      UUID vehicleId,
      UUID userId,
      UUID createdByAuthUserId,
      BadgeStatus status,
      Integer badgeNumber,
      String rejectionReason,
      boolean deletionRequested,
      String deletionRequestReason,
      UUID reviewedByAuthUserId,
      LocalDateTime reviewedAt,
      LocalDateTime createdAt) {
    return new Badge(
        id,
        vehicleId,
        userId,
        createdByAuthUserId,
        badgeNumber,
        status,
        rejectionReason,
        deletionRequested,
        deletionRequestReason,
        reviewedByAuthUserId,
        reviewedAt,
        createdAt);
  }

  public void approve(UUID adminAuthUserId) {
    if (adminAuthUserId == null) {
      throw new InvalidBadgeDataException("O ID do administrador avaliador é obrigatório.");
    }
    this.status = BadgeStatus.APPROVED;
    this.rejectionReason = null;
    this.deletionRequested = false;
    this.deletionRequestReason = null;
    this.reviewedByAuthUserId = adminAuthUserId;
    this.reviewedAt = LocalDateTime.now();
  }

  public void reject(UUID adminAuthUserId, String reason) {
    if (adminAuthUserId == null) {
      throw new InvalidBadgeDataException("O ID do administrador avaliador é obrigatório.");
    }
    if (reason == null || reason.isBlank()) {
      throw new InvalidBadgeDataException("O motivo da rejeição é obrigatório.");
    }
    this.status = BadgeStatus.REJECTED;
    this.rejectionReason = reason.trim();
    this.reviewedByAuthUserId = adminAuthUserId;
    this.reviewedAt = LocalDateTime.now();
  }

  public void requestDeletion(String reason) {
    if (this.status != BadgeStatus.REJECTED) {
      throw new InvalidBadgeDataException("Apenas selos rejeitados podem ter exclusão solicitada.");
    }
    if (reason == null || reason.isBlank()) {
      throw new InvalidBadgeDataException("O motivo da solicitação de exclusão é obrigatório.");
    }
    this.deletionRequested = true;
    this.deletionRequestReason = reason.trim();
  }

  public UUID getId() {
    return id;
  }

  public UUID getVehicleId() {
    return vehicleId;
  }

  public UUID getUserId() {
    return userId;
  }

  public UUID getCreatedByAuthUserId() {
    return createdByAuthUserId;
  }

  public Integer getBadgeNumber() {
    return badgeNumber;
  }

  public BadgeStatus getStatus() {
    return status;
  }

  public String getRejectionReason() {
    return rejectionReason;
  }

  public boolean isDeletionRequested() {
    return deletionRequested;
  }

  public String getDeletionRequestReason() {
    return deletionRequestReason;
  }

  public UUID getReviewedByAuthUserId() {
    return reviewedByAuthUserId;
  }

  public LocalDateTime getReviewedAt() {
    return reviewedAt;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    Badge badge = (Badge) o;
    return Objects.equals(id, badge.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}