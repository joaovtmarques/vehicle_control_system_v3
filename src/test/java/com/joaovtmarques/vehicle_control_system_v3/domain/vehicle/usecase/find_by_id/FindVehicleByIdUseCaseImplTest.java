package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_id;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class FindVehicleByIdUseCaseImplTest {

  @Mock
  private VehicleRepository vehicleRepository;

  @InjectMocks
  private FindVehicleByIdUseCaseImpl findVehicleByIdUseCase;

  @Test
  @DisplayName("Deve retornar veículo quando o ID existir")
  void shouldReturnVehicleWhenIdExists() {
    UUID vehicleId = UUID.randomUUID();
    Vehicle vehicle = Vehicle.restore(vehicleId, UUID.randomUUID(), "ABC1234", "Civic", VehicleType.CAR, "Preto");
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));

    Vehicle result = findVehicleByIdUseCase.execute(vehicleId);

    assertEquals(vehicleId, result.getId());
    assertEquals("ABC1234", result.getLicensePlate());
  }

  @Test
  @DisplayName("Deve lançar VehicleNotFoundException quando o ID não existir")
  void shouldThrowWhenIdDoesNotExist() {
    UUID vehicleId = UUID.randomUUID();
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

    assertThrows(VehicleNotFoundException.class, () -> findVehicleByIdUseCase.execute(vehicleId));
  }
}