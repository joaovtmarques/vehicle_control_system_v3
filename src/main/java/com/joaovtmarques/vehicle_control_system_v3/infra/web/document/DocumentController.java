package com.joaovtmarques.vehicle_control_system_v3.infra.web.document;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.delete.DeleteDocumentByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.delete.DeleteDocumentCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_id.FindDocumentByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_user.ListDocumentsByUserUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload.UploadDocumentCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload.UploadDocumentUseCase;
import com.joaovtmarques.vehicle_control_system_v3.infra.security.AuthenticatedUser;

@RestController
@RequestMapping("/documents")
public class DocumentController {

  private final UploadDocumentUseCase uploadDocumentUseCase;
  private final FindDocumentByIdUseCaseImpl findDocumentByIdUseCase;
  private final ListDocumentsByUserUseCaseImpl listDocumentsByUserUseCase;
  private final DeleteDocumentByIdUseCaseImpl deleteDocumentByIdUseCase;
  private final FileStoragePort fileStoragePort;

  public DocumentController(
      UploadDocumentUseCase uploadDocumentUseCase,
      FindDocumentByIdUseCaseImpl findDocumentByIdUseCase,
      ListDocumentsByUserUseCaseImpl listDocumentsByUserUseCase,
      DeleteDocumentByIdUseCaseImpl deleteDocumentByIdUseCase,
      FileStoragePort fileStoragePort) {
    this.uploadDocumentUseCase = uploadDocumentUseCase;
    this.findDocumentByIdUseCase = findDocumentByIdUseCase;
    this.listDocumentsByUserUseCase = listDocumentsByUserUseCase;
    this.deleteDocumentByIdUseCase = deleteDocumentByIdUseCase;
    this.fileStoragePort = fileStoragePort;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Document> upload(
      @RequestParam("userId") UUID userId,
      @RequestParam(value = "vehicleId", required = false) UUID vehicleId,
      @RequestParam("type") String type,
      @RequestParam("file") MultipartFile file,
      @AuthenticationPrincipal AuthenticatedUser authUser) throws IOException {

    Document saved = uploadDocumentUseCase.execute(new UploadDocumentCommand(
        userId,
        vehicleId,
        type,
        file.getOriginalFilename(),
        file.getBytes(),
        authUser.authUserId(),
        authUser.isAdminOrMaster()));

    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
  }

  @GetMapping("/{id}")
  public ResponseEntity<Document> findById(@PathVariable UUID id) {
    return ResponseEntity.ok(findDocumentByIdUseCase.execute(id));
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<List<Document>> listByUser(@PathVariable UUID userId) {
    return ResponseEntity.ok(listDocumentsByUserUseCase.execute(userId));
  }

  @GetMapping("/{id}/download")
  public ResponseEntity<byte[]> download(@PathVariable UUID id) {
    Document doc = findDocumentByIdUseCase.execute(id);
    byte[] content = fileStoragePort.load(doc.getFilePath());

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(content);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable UUID id,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    deleteDocumentByIdUseCase.execute(new DeleteDocumentCommand(
        id,
        authUser.authUserId(),
        authUser.isAdminOrMaster()));
    return ResponseEntity.noContent().build();
  }
}