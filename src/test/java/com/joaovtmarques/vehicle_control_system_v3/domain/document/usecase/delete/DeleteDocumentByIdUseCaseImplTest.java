package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.delete;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.DocumentNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.UnauthorizedDocumentOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.DocumentType;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class DeleteDocumentByIdUseCaseImplTest {

  @Mock
  private DocumentRepository documentRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private FileStoragePort fileStoragePort;

  @InjectMocks
  private DeleteDocumentByIdUseCaseImpl deleteDocumentUseCase;

  @Test
  @DisplayName("Deve excluir arquivo físico e registro no banco quando solicitado pelo próprio dono")
  void shouldAllowOwnerToDeleteOwnDocument() {
    UUID docId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();

    Document doc = Document.restore(docId, ownerId, null, DocumentType.CNH, "cnh.pdf", "folder/cnh.pdf",
        LocalDateTime.now(), authUserId);
    User owner = User.restore(ownerId, authUserId, authUserId, "João", "Marques", Rank.SGT_3, "12345678900",
        MilitaryOrganization.BASE_ADM);

    when(documentRepository.findById(docId)).thenReturn(Optional.of(doc));
    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

    deleteDocumentUseCase.execute(new DeleteDocumentCommand(docId, authUserId, false));

    verify(fileStoragePort, times(1)).delete("folder/cnh.pdf");
    verify(documentRepository, times(1)).deleteById(docId);
  }

  @Test
  @DisplayName("Deve bloquear usuário comum que tente excluir documento de terceiro")
  void shouldThrowWhenNonAdminDeletesAnotherUsersDocument() {
    UUID docId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();

    Document doc = Document.restore(docId, ownerId, null, DocumentType.CNH, "cnh.pdf", "folder/cnh.pdf",
        LocalDateTime.now(), UUID.randomUUID());
    User owner = User.restore(ownerId, UUID.randomUUID(), UUID.randomUUID(), "Silva", "Silva", Rank.CB, "12345678900",
        MilitaryOrganization.PEL_PE);

    when(documentRepository.findById(docId)).thenReturn(Optional.of(doc));
    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

    assertThrows(UnauthorizedDocumentOperationException.class,
        () -> deleteDocumentUseCase.execute(new DeleteDocumentCommand(docId, UUID.randomUUID(), false)));
    verify(fileStoragePort, never()).delete(any());
    verify(documentRepository, never()).deleteById(any());
  }

  @Test
  @DisplayName("Deve lançar DocumentNotFoundException quando documento não existir")
  void shouldThrowWhenDocumentNotFound() {
    UUID docId = UUID.randomUUID();
    when(documentRepository.findById(docId)).thenReturn(Optional.empty());

    assertThrows(DocumentNotFoundException.class,
        () -> deleteDocumentUseCase.execute(new DeleteDocumentCommand(docId, UUID.randomUUID(), true)));
    verify(fileStoragePort, never()).delete(any());
  }
}