package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, UUID> {
  Optional<UserJpaEntity> findByAuthUserId(UUID authUserId);

  Optional<UserJpaEntity> findByCpf(String cpf);

  List<UserJpaEntity> findByWarNameContainingIgnoreCase(String warName);
}