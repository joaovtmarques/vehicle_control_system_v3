package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.delete;

import static org.junit.jupiter.api.Assertions.*;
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
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

@ExtendWith(MockitoExtension.class)
class DeleteBadgeByIdUseCaseImplTest {

  @Mock
  private BadgeRepository badgeRepository;

  @InjectMocks
  private DeleteBadgeByIdUseCaseImpl deleteBadgeUseCase;

  @Test
  @DisplayName("Deve permitir exclusão definitiva por ADMIN/MASTER")
  void shouldAllowAdminToDeleteBadge() {
    UUID badgeId = UUID.randomUUID();
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1);

    when(badgeRepository.findById(badgeId)).thenReturn(Optional.of(badge));

    deleteBadgeUseCase.execute(badgeId, true);

    verify(badgeRepository, times(1)).deleteById(badgeId);
  }

  @Test
  @DisplayName("Deve bloquear exclusão definitiva por não-admin")
  void shouldThrowWhenNonAdminTriesToDelete() {
    assertThrows(UnauthorizedBadgeOperationException.class,
        () -> deleteBadgeUseCase.execute(UUID.randomUUID(), false));
    verify(badgeRepository, never()).deleteById(any());
  }

  @Test
  @DisplayName("Deve lançar BadgeNotFoundException se o selo não existir")
  void shouldThrowWhenBadgeNotFound() {
    UUID badgeId = UUID.randomUUID();
    when(badgeRepository.findById(badgeId)).thenReturn(Optional.empty());

    assertThrows(BadgeNotFoundException.class, () -> deleteBadgeUseCase.execute(badgeId, true));
  }
}