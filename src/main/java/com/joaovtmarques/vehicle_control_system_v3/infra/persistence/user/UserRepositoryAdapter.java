package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@Repository
public class UserRepositoryAdapter implements UserRepository {

  private final SpringDataUserRepository jpaRepository;

  public UserRepositoryAdapter(SpringDataUserRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public User save(User user) {
    UserJpaEntity saved = jpaRepository.save(UserPersistenceMapper.toEntity(user));
    return UserPersistenceMapper.toDomain(saved);
  }

  @Override
  public Optional<User> findById(UUID id) {
    return jpaRepository.findById(id).map(UserPersistenceMapper::toDomain);
  }

  @Override
  public Optional<User> findByAuthUserId(UUID authUserId) {
    return jpaRepository.findByAuthUserId(authUserId).map(UserPersistenceMapper::toDomain);
  }

  @Override
  public Optional<User> findByCpf(String cpf) {
    return jpaRepository.findByCpf(cpf).map(UserPersistenceMapper::toDomain);
  }

  @Override
  public List<User> findByWarNameContainingIgnoreCase(String warName) {
    return jpaRepository.findByWarNameContainingIgnoreCase(warName).stream()
        .map(UserPersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public List<User> findAll() {
    return jpaRepository.findAll().stream()
        .map(UserPersistenceMapper::toDomain)
        .toList();
  }
}