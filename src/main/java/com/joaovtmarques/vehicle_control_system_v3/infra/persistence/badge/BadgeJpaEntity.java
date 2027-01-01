package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.badge;

import java.time.LocalDateTime;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.BadgeStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "badges")
public class BadgeJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "vehicle_id", nullable = false, unique = true)
  private UUID vehicleId;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "created_by_auth_user_id", nullable = false, updatable = false)
  private UUID createdByAuthUserId;

  @Column(name = "badge_number", nullable = false, unique = true)
  Integer badgeNumber;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private BadgeStatus status;

  @Column(name = "rejection_reason")
  private String rejectionReason;

  @Column(name = "deletion_requested", nullable = false)
  private boolean deletionRequested;

  @Column(name = "deletion_request_reason")
  private String deletionRequestReason;

  @Column(name = "reviewed_by_auth_user_id")
  private UUID reviewedByAuthUserId;

  @Column(name = "reviewed_at")
  private LocalDateTime reviewedAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  public BadgeJpaEntity() {
  }

  public BadgeJpaEntity(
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
    this.badgeNumber = badgeNumber;
    this.status = status;
    this.rejectionReason = rejectionReason;
    this.deletionRequested = deletionRequested;
    this.deletionRequestReason = deletionRequestReason;
    this.reviewedByAuthUserId = reviewedByAuthUserId;
    this.reviewedAt = reviewedAt;
    this.createdAt = createdAt;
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
}