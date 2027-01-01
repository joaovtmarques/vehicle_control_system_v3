package com.joaovtmarques.vehicle_control_system_v3.infra.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.DocumentNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;

@Component
public class LocalFileStorageAdapter implements FileStoragePort {

  private final Path rootLocation;

  public LocalFileStorageAdapter(
      @Value("${app.storage.documents-dir:./storage/documents}") String documentsDir) {
    this.rootLocation = Paths.get(documentsDir).toAbsolutePath().normalize();
    try {
      Files.createDirectories(this.rootLocation);
    } catch (IOException e) {
      throw new IllegalStateException("Não foi possível criar o diretório raiz de documentos: " + this.rootLocation, e);
    }
  }

  @Override
  public String store(String userFolderName, String fileName, byte[] content) {
    try {
      Path userFolder = resolveSafePath(userFolderName);
      Files.createDirectories(userFolder);

      Path destinationFile = userFolder.resolve(fileName).normalize();
      if (!destinationFile.startsWith(this.rootLocation)) {
        throw new InvalidDocumentDataException("Caminho de arquivo inválido.");
      }

      Files.write(destinationFile, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
      return this.rootLocation.relativize(destinationFile).toString().replace("\\", "/");
    } catch (IOException e) {
      throw new RuntimeException("Falha ao armazenar o arquivo físico: " + fileName, e);
    }
  }

  @Override
  public byte[] load(String filePath) {
    try {
      Path file = resolveSafePath(filePath);
      if (!Files.exists(file)) {
        throw new DocumentNotFoundException("Arquivo físico não encontrado no servidor: " + filePath);
      }
      return Files.readAllBytes(file);
    } catch (IOException e) {
      throw new RuntimeException("Falha ao ler o arquivo físico: " + filePath, e);
    }
  }

  @Override
  public void delete(String filePath) {
    try {
      Path file = resolveSafePath(filePath);
      Files.deleteIfExists(file);
    } catch (IOException e) {
      throw new RuntimeException("Falha ao remover o arquivo físico: " + filePath, e);
    }
  }

  private Path resolveSafePath(String relativePath) {
    Path resolved = this.rootLocation.resolve(relativePath).normalize();
    if (!resolved.startsWith(this.rootLocation)) {
      throw new InvalidDocumentDataException("Acesso fora do diretório raiz de armazenamento não permitido.");
    }
    return resolved;
  }
}