package com.joaovtmarques.vehicle_control_system_v3.domain.document.port;

public interface FileStoragePort {
  String store(String userFolderName, String fileName, byte[] content);

  byte[] load(String filePath);

  void delete(String filePath);
}