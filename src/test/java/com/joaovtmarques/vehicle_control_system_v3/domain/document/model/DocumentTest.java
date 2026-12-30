package com.joaovtmarques.vehicle_control_system_v3.domain.document.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentTypeException;

class DocumentTest {

  @Test
  @DisplayName("Deve criar documento CNH válido sem vehicleId")
  void shouldCreateValidCnhDocumentWithoutVehicleId() {
    UUID userId = UUID.randomUUID();
    UUID operatorId = UUID.randomUUID();

    Document doc = Document.create(
        userId,
        null,
        DocumentType.CNH,
        "  cnh_joao.pdf  ",
        "  12345678900_marques/cnh_joao.pdf  ",
        operatorId);

    assertNull(doc.getId());
    assertEquals(userId, doc.getUserId());
    assertNull(doc.getVehicleId());
    assertEquals(DocumentType.CNH, doc.getType());
    assertEquals("cnh_joao.pdf", doc.getFileName());
    assertEquals("12345678900_marques/cnh_joao.pdf", doc.getFilePath());
    assertEquals(operatorId, doc.getUploadedByAuthUserId());
    assertNotNull(doc.getUploadedAt());
  }

  @Test
  @DisplayName("Deve criar documento CRLV válido vinculado a um vehicleId")
  void shouldCreateValidCrlvDocumentWithVehicleId() {
    UUID userId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();
    UUID operatorId = UUID.randomUUID();

    Document doc = Document.create(
        userId,
        vehicleId,
        DocumentType.CRLV,
        "crlv_corolla.pdf",
        "12345678900_marques/crlv_corolla.pdf",
        operatorId);

    assertEquals(vehicleId, doc.getVehicleId());
    assertEquals(DocumentType.CRLV, doc.getType());
  }

  @Test
  @DisplayName("Deve lançar exceção quando CRLV não tiver vehicleId")
  void shouldThrowWhenCrlvHasNoVehicleId() {
    assertThrows(InvalidDocumentDataException.class,
        () -> Document.create(UUID.randomUUID(), null, DocumentType.CRLV, "crlv.pdf", "path/crlv.pdf",
            UUID.randomUUID()));
  }

  @Test
  @DisplayName("Deve lançar exceção quando CNH tentar ser vinculada a um vehicleId")
  void shouldThrowWhenCnhHasVehicleId() {
    assertThrows(InvalidDocumentDataException.class,
        () -> Document.create(UUID.randomUUID(), UUID.randomUUID(), DocumentType.CNH, "cnh.pdf", "path/cnh.pdf",
            UUID.randomUUID()));
  }

  @Test
  @DisplayName("Deve converter string case-insensitive para DocumentType")
  void shouldConvertStringToDocumentType() {
    assertEquals(DocumentType.CNH, DocumentType.fromString("  cnh "));
    assertEquals(DocumentType.CRLV, DocumentType.fromString("CRLV"));
  }

  @Test
  @DisplayName("Deve lançar exceção para DocumentType inválido")
  void shouldThrowForInvalidDocumentType() {
    assertThrows(InvalidDocumentTypeException.class, () -> DocumentType.fromString("RG"));
  }
}