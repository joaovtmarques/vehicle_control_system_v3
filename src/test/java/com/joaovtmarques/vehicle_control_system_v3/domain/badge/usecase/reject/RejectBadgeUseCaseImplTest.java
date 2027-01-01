package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.BadgeStatus;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

@ExtendWith(MockitoExtension.class)
class RejectBadgeUseCaseImplTest {

  @Mock
  private BadgeRepository badgeRepository;

  @InjectMocks
  private RejectBadgeUseCaseImpl rejectBadgeUseCase;

  @Test
  @DisplayName("Deve permitir que ADMIN/MASTER rejeite um selo informando o motivo")
  void shouldAllowAdminToRejectBadgeWithReason() {
    UUID badgeId = UUID.randomUUID();
    UUID adminId = UUID.randomUUID();
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1);

    when(badgeRepository.findById(badgeId)).thenReturn(Optional.of(badge));
    when(badgeRepository.save(any(Badge.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Badge rejected = rejectBadgeUseCase.execute(new RejectBadgeCommand(badgeId, adminId, "CNH vencida", true));

    assertEquals(BadgeStatus.REJECTED, rejected.getStatus());
    assertEquals("CNH vencida", rejected.getRejectionReason());
    assertEquals(adminId, rejected.getReviewedByAuthUserId());
    verify(badgeRepository, times(1)).save(badge);
  }

  @Test
  @DisplayName("Deve bloquear rejeição por usuário sem permissão de ADMIN/MASTER")
  void shouldThrowWhenNonAdminTriesToReject() {
    assertThrows(UnauthorizedBadgeOperationException.class,
        () -> rejectBadgeUseCase.execute(new RejectBadgeCommand(UUID.randomUUID(), UUID.randomUUID(), "Erro", false)));
    verify(badgeRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar BadgeNotFoundException quando o selo não existir")
  void shouldThrowWhenBadgeNotFound() {
    UUID badgeId = UUID.randomUUID();
    when(badgeRepository.findById(badgeId)).thenReturn(Optional.empty());

    assertThrows(BadgeNotFoundException.class,
        () -> rejectBadgeUseCase.execute(new RejectBadgeCommand(badgeId, UUID.randomUUID(), "Erro", true)));
  }
}