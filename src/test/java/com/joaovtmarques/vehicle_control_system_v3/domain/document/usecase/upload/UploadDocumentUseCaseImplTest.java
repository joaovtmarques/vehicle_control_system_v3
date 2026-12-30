package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.UnauthorizedDocumentOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.DocumentType;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class UploadDocumentUseCaseImplTest {

  @Mock
  private DocumentRepository documentRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private VehicleRepository vehicleRepository;

  @Mock
  private FileStoragePort fileStoragePort;

  @InjectMocks
  private UploadDocumentUseCaseImpl uploadDocumentUseCase;

  @Test
  @DisplayName("Deve permitir upload de CNH por Admin/Sargenteante para militar sem conta no auth-service")
  void shouldAllowAdminToUploadCnhForPreRegisteredUser() {
    UUID commanderId = UUID.randomUUID();
    UUID adminAuthId = UUID.randomUUID();
    byte[] content = "pdf-bytes".getBytes();

    User commander = User.restore(
        commanderId,
        null,
        adminAuthId,
        "Comandante Silva",
        "Cel Silva",
        Rank.CEL,
        "12345678900",
        MilitaryOrganization.COMANDO_BRIGADA);

    var command = new UploadDocumentCommand(
        commanderId,
        null,
        "CNH",
        "minha cnh.pdf",
        content,
        adminAuthId,
        true);

    when(userRepository.findById(commanderId)).thenReturn(Optional.of(commander));
    when(fileStoragePort.store(eq("12345678900_cel_silva"), anyString(), eq(content)))
        .thenReturn("12345678900_cel_silva/cnh_123_minha_cnh.pdf");
    when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Document saved = uploadDocumentUseCase.execute(command);

    assertNotNull(saved);
    assertEquals(DocumentType.CNH, saved.getType());
    assertNull(saved.getVehicleId());
    assertEquals(adminAuthId, saved.getUploadedByAuthUserId());
    verify(vehicleRepository, never()).findById(any());
    verify(fileStoragePort, times(1)).store(eq("12345678900_cel_silva"), anyString(), eq(content));
    verify(documentRepository, times(1)).save(any(Document.class));
  }

  @Test
  @DisplayName("Deve permitir upload de CRLV pelo próprio dono quando o veículo pertence a ele")
  void shouldAllowOwnerToUploadCrlv() {
    UUID ownerId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();
    byte[] content = "crlv-bytes".getBytes();

    User owner = User.restore(
        ownerId,
        authUserId,
        authUserId,
        "João Marques",
        "Marques",
        Rank.SGT_3,
        "12345678900",
        MilitaryOrganization.BATALHAO_INFANTARIA);
    Vehicle vehicle = Vehicle.restore(vehicleId, ownerId, "ABC1D23", "Corolla", VehicleType.CAR, "Preto");

    var command = new UploadDocumentCommand(ownerId, vehicleId, "CRLV", "crlv.pdf", content, authUserId, false);

    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
    when(fileStoragePort.store(eq("12345678900_marques"), anyString(), eq(content)))
        .thenReturn("12345678900_marques/crlv.pdf");
    when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Document saved = uploadDocumentUseCase.execute(command);

    assertEquals(DocumentType.CRLV, saved.getType());
    assertEquals(vehicleId, saved.getVehicleId());
    verify(documentRepository, times(1)).save(any(Document.class));
  }

  @Test
  @DisplayName("Deve bloquear upload quando o conteúdo do arquivo estiver vazio")
  void shouldThrowWhenFileContentIsEmpty() {
    var command = new UploadDocumentCommand(
        UUID.randomUUID(), null, "CNH", "cnh.pdf", new byte[0], UUID.randomUUID(), true);

    assertThrows(InvalidDocumentDataException.class, () -> uploadDocumentUseCase.execute(command));
    verify(fileStoragePort, never()).store(any(), any(), any());
  }

  @Test
  @DisplayName("Deve lançar UserNotFoundException quando o militar não existir")
  void shouldThrowWhenUserNotFound() {
    UUID userId = UUID.randomUUID();
    var command = new UploadDocumentCommand(userId, null, "CNH", "cnh.pdf", "pdf".getBytes(), UUID.randomUUID(), true);

    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> uploadDocumentUseCase.execute(command));
  }

  @Test
  @DisplayName("Deve bloquear usuário comum que tente enviar documento para outro militar")
  void shouldThrowWhenNonAdminUploadsForAnotherUser() {
    UUID ownerId = UUID.randomUUID();
    User owner = User.restore(
        ownerId, UUID.randomUUID(), UUID.randomUUID(), "Silva", "Silva", Rank.CB, "12345678900",
        MilitaryOrganization.CIA_PREC);
    var command = new UploadDocumentCommand(
        ownerId, null, "CNH", "cnh.pdf", "pdf".getBytes(), UUID.randomUUID(), false);

    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

    assertThrows(UnauthorizedDocumentOperationException.class, () -> uploadDocumentUseCase.execute(command));
    verify(fileStoragePort, never()).store(any(), any(), any());
  }

  @Test
  @DisplayName("Deve lançar VehicleNotFoundException quando CRLV referenciar veículo inexistente")
  void shouldThrowWhenVehicleNotFoundForCrlv() {
    UUID ownerId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();
    User owner = User.restore(
        ownerId, null, UUID.randomUUID(), "Silva", "Silva", Rank.CB, "12345678900", MilitaryOrganization.CIA_PREC);
    var command = new UploadDocumentCommand(
        ownerId, vehicleId, "CRLV", "crlv.pdf", "pdf".getBytes(), UUID.randomUUID(), true);

    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

    assertThrows(VehicleNotFoundException.class, () -> uploadDocumentUseCase.execute(command));
  }
}