package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_user;

import java.util.List;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;

public class ListDocumentsByUserUseCaseImpl implements ListDocumentsByUserUseCase {
  private final DocumentRepository documentRepository;

  public ListDocumentsByUserUseCaseImpl(DocumentRepository documentRepository) {
    this.documentRepository = documentRepository;
  }

  public List<Document> execute(UUID userId) {
    return documentRepository.findByUserId(userId);
  }
}