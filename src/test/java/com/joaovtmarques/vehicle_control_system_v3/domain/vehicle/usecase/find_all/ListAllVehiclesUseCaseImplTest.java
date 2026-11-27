package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_all;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class ListAllVehiclesUseCaseImplTest {

  @Mock
  private VehicleRepository vehicleRepository;

  @InjectMocks
  private ListAllVehiclesUseCaseImpl listAllVehiclesUseCase;

  @Test
  @DisplayName("Deve retornar todos os veículos cadastrados")
  void shouldReturnAllVehicles() {
    Vehicle v1 = Vehicle.restore(UUID.randomUUID(), UUID.randomUUID(), "ABC1234", "Gol", VehicleType.CAR, "Branco");
    Vehicle v2 = Vehicle.restore(UUID.randomUUID(), UUID.randomUUID(), "XYZ9K88", "Fazer 250", VehicleType.MOTORCYCLE,
        "Azul");

    when(vehicleRepository.findAll()).thenReturn(List.of(v1, v2));

    List<Vehicle> result = listAllVehiclesUseCase.execute();

    assertEquals(2, result.size());
    verify(vehicleRepository, times(1)).findAll();
  }
}