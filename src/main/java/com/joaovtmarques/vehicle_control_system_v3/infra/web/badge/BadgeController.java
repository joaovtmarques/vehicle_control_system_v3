package com.joaovtmarques.vehicle_control_system_v3.infra.web.badge;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.port.BadgeDocumentGeneratorPort;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.approve.ApproveBadgeCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.approve.ApproveBadgeUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create.CreateBadgeCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create.CreateBadgeUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.delete.DeleteBadgeByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.find_all.ListBadgesUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject.RejectBadgeCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject.RejectBadgeUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion.RequestBadgeDeletionCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion.RequestBadgeDeletionUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;
import com.joaovtmarques.vehicle_control_system_v3.infra.security.AuthenticatedUser;
import com.joaovtmarques.vehicle_control_system_v3.infra.web.badge.dto.CreateBadgeRequest;
import com.joaovtmarques.vehicle_control_system_v3.infra.web.badge.dto.ReasonRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/badges")
public class BadgeController {

  private final CreateBadgeUseCase createBadgeUseCase;
  private final ApproveBadgeUseCaseImpl approveBadgeUseCase;
  private final RejectBadgeUseCaseImpl rejectBadgeUseCase;
  private final RequestBadgeDeletionUseCaseImpl requestDeletionUseCase;
  private final ListBadgesUseCaseImpl listBadgesUseCase;
  private final DeleteBadgeByIdUseCaseImpl deleteBadgeUseCase;
  private final BadgeRepository badgeRepository;
  private final UserRepository userRepository;
  private final VehicleRepository vehicleRepository;
  private final BadgeDocumentGeneratorPort badgeDocumentGeneratorPort;

  public BadgeController(
      CreateBadgeUseCase createBadgeUseCase,
      ApproveBadgeUseCaseImpl approveBadgeUseCase,
      RejectBadgeUseCaseImpl rejectBadgeUseCase,
      RequestBadgeDeletionUseCaseImpl requestDeletionUseCase,
      ListBadgesUseCaseImpl listBadgesUseCase,
      DeleteBadgeByIdUseCaseImpl deleteBadgeUseCase,
      BadgeRepository badgeRepository,
      UserRepository userRepository,
      VehicleRepository vehicleRepository,
      BadgeDocumentGeneratorPort badgeDocumentGeneratorPort) {
    this.createBadgeUseCase = createBadgeUseCase;
    this.approveBadgeUseCase = approveBadgeUseCase;
    this.rejectBadgeUseCase = rejectBadgeUseCase;
    this.requestDeletionUseCase = requestDeletionUseCase;
    this.listBadgesUseCase = listBadgesUseCase;
    this.deleteBadgeUseCase = deleteBadgeUseCase;
    this.badgeRepository = badgeRepository;
    this.userRepository = userRepository;
    this.vehicleRepository = vehicleRepository;
    this.badgeDocumentGeneratorPort = badgeDocumentGeneratorPort;
  }

  @PostMapping
  public ResponseEntity<Badge> create(
      @Valid @RequestBody CreateBadgeRequest request,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    Badge created = createBadgeUseCase.execute(
        new CreateBadgeCommand(request.vehicleId(), request.userId(), authUser.authUserId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping
  public ResponseEntity<List<Badge>> list(@AuthenticationPrincipal AuthenticatedUser authUser) {
    List<Badge> badges = authUser.isAdminOrMaster()
        ? listBadgesUseCase.executeAll()
        : listBadgesUseCase.executeByCreator(authUser.authUserId());
    return ResponseEntity.ok(badges);
  }

  @PatchMapping("/{id}/approve")
  public ResponseEntity<Badge> approve(
      @PathVariable UUID id,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    Badge approved = approveBadgeUseCase.execute(
        new ApproveBadgeCommand(id, authUser.authUserId(), authUser.isAdminOrMaster()));
    return ResponseEntity.ok(approved);
  }

  @PatchMapping("/{id}/reject")
  public ResponseEntity<Badge> reject(
      @PathVariable UUID id,
      @Valid @RequestBody ReasonRequest request,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    Badge rejected = rejectBadgeUseCase.execute(
        new RejectBadgeCommand(id, authUser.authUserId(), request.reason(), authUser.isAdminOrMaster()));
    return ResponseEntity.ok(rejected);
  }

  @PatchMapping("/{id}/request-deletion")
  public ResponseEntity<Badge> requestDeletion(
      @PathVariable UUID id,
      @Valid @RequestBody ReasonRequest request,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    Badge updated = requestDeletionUseCase.execute(
        new RequestBadgeDeletionCommand(id, authUser.authUserId(), request.reason(),
            authUser.isAdminOrMaster()));
    return ResponseEntity.ok(updated);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable UUID id,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    deleteBadgeUseCase.execute(id, authUser.isAdminOrMaster());
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/download")
  public ResponseEntity<byte[]> download(@PathVariable UUID id) {
    Badge badge = badgeRepository.findById(id)
        .orElseThrow(() -> new BadgeNotFoundException("Selo não encontrado."));

    User user = userRepository.findById(badge.getUserId())
        .orElseThrow(() -> new UserNotFoundException("Militar proprietário não encontrado."));

    Vehicle vehicle = vehicleRepository.findById(badge.getVehicleId())
        .orElseThrow(() -> new VehicleNotFoundException("Veículo não encontrado."));

    byte[] docxBytes = badgeDocumentGeneratorPort.generateDocx(
        vehicle.getType(),
        user.getRank().getDescription(),
        user.getWarName(),
        user.getMilitaryOrganization(),
        badge.getBadgeNumber(),
        vehicle.getLicensePlate());

    String fileName = String.format("selo_%d_%s.docx", badge.getBadgeNumber(), vehicle.getLicensePlate());

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
        .body(docxBytes);
  }
}