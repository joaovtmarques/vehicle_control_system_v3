package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.badge;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.BadgeStatus;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

@Repository
public class BadgeRepositoryAdapter implements BadgeRepository {

  private final SpringDataBadgeRepository jpaRepository;

  public BadgeRepositoryAdapter(SpringDataBadgeRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public Badge save(Badge badge) {
    BadgeJpaEntity saved = jpaRepository.save(BadgePersistenceMapper.toEntity(badge));
    return BadgePersistenceMapper.toDomain(saved);
  }

  @Override
  public Optional<Badge> findById(UUID id) {
    return jpaRepository.findById(id).map(BadgePersistenceMapper::toDomain);
  }

  @Override
  public Optional<Badge> findByVehicleId(UUID vehicleId) {
    return jpaRepository.findByVehicleId(vehicleId).map(BadgePersistenceMapper::toDomain);
  }

  @Override
  public List<Badge> findAll() {
    return jpaRepository.findAll().stream()
        .map(BadgePersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public List<Badge> findByCreatedByAuthUserId(UUID createdByAuthUserId) {
    return jpaRepository.findByCreatedByAuthUserId(createdByAuthUserId).stream()
        .map(BadgePersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public List<Badge> findByUserId(UUID userId) {
    return jpaRepository.findByUserId(userId).stream()
        .map(BadgePersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public List<Badge> findByStatus(BadgeStatus status) {
    return jpaRepository.findByStatus(status).stream()
        .map(BadgePersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public List<Badge> findByDeletionRequestedTrue() {
    return jpaRepository.findByDeletionRequestedTrue().stream()
        .map(BadgePersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public Integer findMaxBadgeNumber() {
    Integer max = jpaRepository.findMaxBadgeNumber();
    return max != null ? max : 0;
  }

  @Override
  public void deleteById(UUID id) {
    jpaRepository.deleteById(id);
  }
}