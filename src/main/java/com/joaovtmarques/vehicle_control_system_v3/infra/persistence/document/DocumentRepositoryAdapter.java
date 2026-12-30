package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;

@Repository
public class DocumentRepositoryAdapter implements DocumentRepository {

  private final SpringDataDocumentRepository jpaRepository;

  public DocumentRepositoryAdapter(SpringDataDocumentRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public Document save(Document document) {
    DocumentJpaEntity saved = jpaRepository.save(DocumentPersistenceMapper.toEntity(document));
    return DocumentPersistenceMapper.toDomain(saved);
  }

  @Override
  public Optional<Document> findById(UUID id) {
    return jpaRepository.findById(id).map(DocumentPersistenceMapper::toDomain);
  }

  @Override
  public List<Document> findByUserId(UUID userId) {
    return jpaRepository.findByUserId(userId).stream()
        .map(DocumentPersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public List<Document> findByVehicleId(UUID vehicleId) {
    return jpaRepository.findByVehicleId(vehicleId).stream()
        .map(DocumentPersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public void deleteById(UUID id) {
    jpaRepository.deleteById(id);
  }
}