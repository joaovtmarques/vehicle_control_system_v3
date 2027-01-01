package com.joaovtmarques.vehicle_control_system_v3.infra.storage;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.DocumentNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;

class LocalFileStorageAdapterTest {

  @TempDir
  Path tempDir;

  private LocalFileStorageAdapter storageAdapter;

  @BeforeEach
  void setUp() {
    storageAdapter = new LocalFileStorageAdapter(tempDir.toString());
  }

  @Test
  @DisplayName("Deve salvar, ler e excluir um arquivo dentro da pasta do militar")
  void shouldStoreLoadAndDeleteFileSuccessfully() {
    byte[] content = "conteudo-pdf-cnh".getBytes(StandardCharsets.UTF_8);

    String relativePath = storageAdapter.store("12345678900_marques", "cnh.pdf", content);

    assertEquals("12345678900_marques/cnh.pdf", relativePath);
    assertTrue(Files.exists(tempDir.resolve(relativePath)));

    byte[] loaded = storageAdapter.load(relativePath);
    assertArrayEquals(content, loaded);

    storageAdapter.delete(relativePath);
    assertFalse(Files.exists(tempDir.resolve(relativePath)));
  }

  @Test
  @DisplayName("Deve lançar DocumentNotFoundException ao tentar ler arquivo inexistente")
  void shouldThrowWhenLoadingNonExistentFile() {
    assertThrows(DocumentNotFoundException.class, () -> storageAdapter.load("pasta/nao_existe.pdf"));
  }

  @Test
  @DisplayName("Deve bloquear tentativa de path traversal no store, load e delete")
  void shouldBlockPathTraversal() {
    byte[] content = "malicious".getBytes(StandardCharsets.UTF_8);

    assertThrows(InvalidDocumentDataException.class,
        () -> storageAdapter.store("../fora_da_raiz", "evil.txt", content));
    assertThrows(InvalidDocumentDataException.class,
        () -> storageAdapter.load("../../etc/passwd"));
    assertThrows(InvalidDocumentDataException.class,
        () -> storageAdapter.delete("../../arquivo_qualquer.txt"));
  }
}