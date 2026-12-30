package com.joaovtmarques.vehicle_control_system_v3.domain.badge.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeStatusException;

class BadgeTest {

  @Test
  @DisplayName("Deve criar selo com status inicial PENDING")
  void shouldCreateBadgeWithPendingStatus() {
    UUID vehicleId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    UUID createdBy = UUID.randomUUID();

    Badge badge = Badge.create(vehicleId, userId, createdBy);

    assertNull(badge.getId());
    assertEquals(vehicleId, badge.getVehicleId());
    assertEquals(userId, badge.getUserId());
    assertEquals(createdBy, badge.getCreatedByAuthUserId());
    assertEquals(BadgeStatus.PENDING, badge.getStatus());
    assertNull(badge.getRejectionReason());
    assertFalse(badge.isDeletionRequested());
    assertNull(badge.getDeletionRequestReason());
    assertNull(badge.getReviewedByAuthUserId());
    assertNull(badge.getReviewedAt());
    assertNotNull(badge.getCreatedAt());
  }

  @Test
  @DisplayName("Deve aprovar selo limpando motivo de rejeição e solicitação de exclusão")
  void shouldApproveBadgeAndClearRejectionFields() {
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    UUID adminId = UUID.randomUUID();
    badge.reject(adminId, "CNH ilegível");
    badge.requestDeletion("Preciso reenviar a foto");

    badge.approve(adminId);

    assertEquals(BadgeStatus.APPROVED, badge.getStatus());
    assertNull(badge.getRejectionReason());
    assertFalse(badge.isDeletionRequested());
    assertNull(badge.getDeletionRequestReason());
    assertEquals(adminId, badge.getReviewedByAuthUserId());
    assertNotNull(badge.getReviewedAt());
  }

  @Test
  @DisplayName("Deve rejeitar selo informando o motivo obrigatório")
  void shouldRejectBadgeWithReason() {
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    UUID adminId = UUID.randomUUID();

    badge.reject(adminId, "  CRLV vencido  ");

    assertEquals(BadgeStatus.REJECTED, badge.getStatus());
    assertEquals("CRLV vencido", badge.getRejectionReason());
    assertEquals(adminId, badge.getReviewedByAuthUserId());
    assertNotNull(badge.getReviewedAt());
  }

  @Test
  @DisplayName("Deve lançar exceção ao rejeitar selo sem motivo")
  void shouldThrowWhenRejectingWithoutReason() {
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

    assertThrows(InvalidBadgeDataException.class, () -> badge.reject(UUID.randomUUID(), "   "));
  }

  @Test
  @DisplayName("Deve permitir solicitar exclusão apenas para selo REJECTED")
  void shouldAllowDeletionRequestOnlyWhenRejected() {
    Badge badge = Badge.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

    assertThrows(InvalidBadgeDataException.class, () -> badge.requestDeletion("Dados errados"));

    badge.reject(UUID.randomUUID(), "Placa divergente");
    badge.requestDeletion("  Refazer cadastro completo  ");

    assertTrue(badge.isDeletionRequested());
    assertEquals("Refazer cadastro completo", badge.getDeletionRequestReason());
  }

  @Test
  @DisplayName("Deve converter string case-insensitive para BadgeStatus")
  void shouldConvertStringToBadgeStatus() {
    assertEquals(BadgeStatus.PENDING, BadgeStatus.fromString("  pending "));
    assertEquals(BadgeStatus.APPROVED, BadgeStatus.fromString("APPROVED"));
    assertEquals(BadgeStatus.REJECTED, BadgeStatus.fromString("rejected"));
  }

  @Test
  @DisplayName("Deve lançar InvalidBadgeStatusException para status inexistente")
  void shouldThrowForInvalidBadgeStatus() {
    assertThrows(InvalidBadgeStatusException.class, () -> BadgeStatus.fromString("CANCELLED"));
  }
}