package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.UnauthorizedDocumentOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.DocumentType;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class UploadDocumentUseCaseImpl implements UploadDocumentUseCase {

  private final DocumentRepository documentRepository;
  private final UserRepository userRepository;
  private final VehicleRepository vehicleRepository;
  private final FileStoragePort fileStoragePort;

  public UploadDocumentUseCaseImpl(
      DocumentRepository documentRepository,
      UserRepository userRepository,
      VehicleRepository vehicleRepository,
      FileStoragePort fileStoragePort) {
    this.documentRepository = documentRepository;
    this.userRepository = userRepository;
    this.vehicleRepository = vehicleRepository;
    this.fileStoragePort = fileStoragePort;
  }

  @Override
  public Document execute(UploadDocumentCommand command) {
    if (command.content() == null || command.content().length == 0) {
      throw new InvalidDocumentDataException("O conteúdo do arquivo não pode estar vazio.");
    }

    User owner = userRepository.findById(command.userId())
        .orElseThrow(() -> new UserNotFoundException("Militar proprietário não encontrado."));

    if (!command.hasAdminPrivileges()) {
      if (command.uploadedByAuthUserId() == null || !command.uploadedByAuthUserId().equals(owner.getAuthUserId())) {
        throw new UnauthorizedDocumentOperationException(
            "Você não tem permissão para enviar documentos para outro militar.");
      }
    }

    DocumentType type = DocumentType.fromString(command.type());

    if (type == DocumentType.CRLV) {
      Vehicle vehicle = vehicleRepository.findById(command.vehicleId())
          .orElseThrow(() -> new VehicleNotFoundException("Veículo não encontrado para vincular o CRLV."));
      if (!vehicle.getUserId().equals(owner.getId())) {
        throw new InvalidDocumentDataException("O veículo informado não pertence a este militar.");
      }
    }

    String sanitizedWarName = owner.getWarName().trim().replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase();
    String userFolderName = owner.getCpf() + "_" + sanitizedWarName;
    String storedFileName = type.name().toLowerCase() + "_" + System.currentTimeMillis() + "_"
        + command.fileName().trim().replaceAll("[^a-zA-Z0-9._-]", "_");

    String relativePath = fileStoragePort.store(userFolderName, storedFileName, command.content());

    Document document = Document.create(
        owner.getId(),
        type == DocumentType.CRLV ? command.vehicleId() : null,
        type,
        storedFileName,
        relativePath,
        command.uploadedByAuthUserId());

    return documentRepository.save(document);
  }
}