package com.joaovtmarques.vehicle_control_system_v3.domain.user.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public interface UserRepository {

  User save(User user);

  Optional<User> findById(UUID userId);

  Optional<User> findByCpf(String cpf);

  List<User> findAll();

  List<User> findByWarNameContainingIgnoreCase(String warName);

  Optional<User> findByAuthUserId(UUID authUserId);
}