package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.delete;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.DocumentNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.UnauthorizedDocumentOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class DeleteDocumentByIdUseCaseImpl implements DeleteDocumentByIdUseCase {

  private final DocumentRepository documentRepository;
  private final UserRepository userRepository;
  private final FileStoragePort fileStoragePort;

  public DeleteDocumentByIdUseCaseImpl(
      DocumentRepository documentRepository,
      UserRepository userRepository,
      FileStoragePort fileStoragePort) {
    this.documentRepository = documentRepository;
    this.userRepository = userRepository;
    this.fileStoragePort = fileStoragePort;
  }

  public void execute(DeleteDocumentCommand command) {
    Document existing = documentRepository.findById(command.documentId())
        .orElseThrow(() -> new DocumentNotFoundException("Documento não encontrado."));

    if (!command.hasAdminPrivileges()) {
      User owner = userRepository.findById(existing.getUserId())
          .orElseThrow(() -> new UserNotFoundException("Proprietário do documento não encontrado."));

      if (command.requesterAuthUserId() == null || !command.requesterAuthUserId().equals(owner.getAuthUserId())) {
        throw new UnauthorizedDocumentOperationException("Você não tem permissão para excluir este documento.");
      }
    }

    fileStoragePort.delete(existing.getFilePath());
    documentRepository.deleteById(existing.getId());
  }
}