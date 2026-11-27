package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_license_plate;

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
class FindVehicleByLicensePlateUseCaseImplTest {

  @Mock
  private VehicleRepository vehicleRepository;

  @InjectMocks
  private FindVehicleByLicensePlateUseCaseImpl findVehicleByLicensePlateUseCase;

  @Test
  @DisplayName("Deve sanitizar a placa e retornar o veículo correspondente")
  void shouldSanitizePlateAndReturnVehicle() {
    Vehicle vehicle = Vehicle.restore(UUID.randomUUID(), UUID.randomUUID(), "ABC1D23", "HB20", VehicleType.CAR,
        "Branco");
    when(vehicleRepository.findByLicensePlate("ABC1D23")).thenReturn(Optional.of(vehicle));

    Vehicle result = findVehicleByLicensePlateUseCase.execute("  abc-1d23 ");

    assertEquals("ABC1D23", result.getLicensePlate());
    verify(vehicleRepository, times(1)).findByLicensePlate("ABC1D23");
  }

  @Test
  @DisplayName("Deve lançar VehicleNotFoundException quando a placa não existir")
  void shouldThrowWhenPlateDoesNotExist() {
    when(vehicleRepository.findByLicensePlate("XYZ9999")).thenReturn(Optional.empty());

    assertThrows(VehicleNotFoundException.class, () -> findVehicleByLicensePlateUseCase.execute("XYZ-9999"));
  }
}