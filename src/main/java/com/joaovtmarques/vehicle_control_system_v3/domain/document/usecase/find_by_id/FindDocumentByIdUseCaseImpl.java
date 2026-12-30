package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_id;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.DocumentNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;

public class FindDocumentByIdUseCaseImpl implements FindDocumentByIdUseCase {
  private final DocumentRepository documentRepository;

  public FindDocumentByIdUseCaseImpl(DocumentRepository documentRepository) {
    this.documentRepository = documentRepository;
  }

  public Document execute(UUID id) {
    return documentRepository.findById(id)
        .orElseThrow(() -> new DocumentNotFoundException("Documento com o ID " + id + " não encontrado."));
  }
}