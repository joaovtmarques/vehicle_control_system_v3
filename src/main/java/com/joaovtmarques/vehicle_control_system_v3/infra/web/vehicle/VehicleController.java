package com.joaovtmarques.vehicle_control_system_v3.infra.web.vehicle;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create.CreateVehicleCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create.CreateVehicleUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete.DeleteVehicleByIdUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete.DeleteVehicleCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_all.ListAllVehiclesUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_id.FindVehicleByIdUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_license_plate.FindVehicleByLicensePlateUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update.UpdateVehicleCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update.UpdateVehicleUseCase;
import com.joaovtmarques.vehicle_control_system_v3.infra.security.AuthenticatedUser;
import com.joaovtmarques.vehicle_control_system_v3.infra.web.vehicle.dto.CreateVehicleRequest;
import com.joaovtmarques.vehicle_control_system_v3.infra.web.vehicle.dto.UpdateVehicleRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

  private final CreateVehicleUseCase createVehicleUseCase;
  private final UpdateVehicleUseCase updateVehicleUseCase;
  private final DeleteVehicleByIdUseCase deleteVehicleByIdUseCase;
  private final FindVehicleByIdUseCase findVehicleByIdUseCase;
  private final FindVehicleByLicensePlateUseCase findVehicleByLicensePlateUseCase;
  private final ListAllVehiclesUseCase listAllVehiclesUseCase;

  public VehicleController(
      CreateVehicleUseCase createVehicleUseCase,
      UpdateVehicleUseCase updateVehicleUseCase,
      DeleteVehicleByIdUseCase deleteVehicleByIdUseCase,
      FindVehicleByIdUseCase findVehicleByIdUseCase,
      FindVehicleByLicensePlateUseCase findVehicleByLicensePlateUseCase,
      ListAllVehiclesUseCase listAllVehiclesUseCase) {
    this.createVehicleUseCase = createVehicleUseCase;
    this.updateVehicleUseCase = updateVehicleUseCase;
    this.deleteVehicleByIdUseCase = deleteVehicleByIdUseCase;
    this.findVehicleByIdUseCase = findVehicleByIdUseCase;
    this.findVehicleByLicensePlateUseCase = findVehicleByLicensePlateUseCase;
    this.listAllVehiclesUseCase = listAllVehiclesUseCase;
  }

  @PostMapping
  public ResponseEntity<Vehicle> create(@Valid @RequestBody CreateVehicleRequest request) {
    Vehicle created = createVehicleUseCase.execute(new CreateVehicleCommand(
        request.userId(),
        request.licensePlate(),
        request.model(),
        request.color(),
        request.type()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Vehicle> update(
      @PathVariable UUID id,
      @Valid @RequestBody UpdateVehicleRequest request,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    Vehicle updated = updateVehicleUseCase.execute(new UpdateVehicleCommand(
        id,
        authUser.authUserId(),
        authUser.isAdminOrMaster(),
        request.licensePlate(),
        request.model(),
        request.color(),
        request.type()));
    return ResponseEntity.ok(updated);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable UUID id,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    deleteVehicleByIdUseCase.execute(new DeleteVehicleCommand(
        id,
        authUser.authUserId(),
        authUser.isAdminOrMaster()));
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Vehicle> findById(@PathVariable UUID id) {
    return ResponseEntity.ok(findVehicleByIdUseCase.execute(id));
  }

  @GetMapping("/plate")
  public ResponseEntity<Vehicle> findByLicensePlate(@RequestParam String licensePlate) {
    return ResponseEntity.ok(findVehicleByLicensePlateUseCase.execute(licensePlate));
  }

  @GetMapping
  public ResponseEntity<List<Vehicle>> findAll() {
    return ResponseEntity.ok(listAllVehiclesUseCase.execute());
  }
}