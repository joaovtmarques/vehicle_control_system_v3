package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

@ExtendWith(MockitoExtension.class)
class RequestBadgeDeletionUseCaseImplTest {

  @Mock
  private BadgeRepository badgeRepository;

  @InjectMocks
  private RequestBadgeDeletionUseCaseImpl requestDeletionUseCase;

  @Test
  @DisplayName("Deve permitir que o Sargenteante criador solicite exclusão de selo rejeitado")
  void shouldAllowCreatorToRequestDeletionForRejectedBadge() {
    UUID badgeId = UUID.randomUUID();
    UUID sargenteanteId = UUID.randomUUID();
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), sargenteanteId, 1);
    badge.reject(UUID.randomUUID(), "Placa incorreta");

    when(badgeRepository.findById(badgeId)).thenReturn(Optional.of(badge));
    when(badgeRepository.save(any(Badge.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Badge updated = requestDeletionUseCase
        .execute(new RequestBadgeDeletionCommand(badgeId, sargenteanteId, "Vou cadastrar novamente", false));

    assertTrue(updated.isDeletionRequested());
    assertEquals("Vou cadastrar novamente", updated.getDeletionRequestReason());
    verify(badgeRepository, times(1)).save(badge);
  }

  @Test
  @DisplayName("Deve bloquear usuário comum que tente solicitar exclusão de selo criado por outro operador")
  void shouldThrowWhenNonCreatorNonAdminRequestsDeletion() {
    UUID badgeId = UUID.randomUUID();
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1);
    badge.reject(UUID.randomUUID(), "Erro");

    when(badgeRepository.findById(badgeId)).thenReturn(Optional.of(badge));

    assertThrows(UnauthorizedBadgeOperationException.class, () -> requestDeletionUseCase
        .execute(new RequestBadgeDeletionCommand(badgeId, UUID.randomUUID(), "Motivo", false)));
    verify(badgeRepository, never()).save(any());
  }
}